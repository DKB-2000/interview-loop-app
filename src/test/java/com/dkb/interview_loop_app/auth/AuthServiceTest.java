package com.dkb.interview_loop_app.auth;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.user.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// 실제 PostgreSQL에서 가입, 로그인, 토큰 갱신, 로그아웃을 확인
// 테스트 트랜잭션을 끄고 Service의 @Transactional(readOnly 등)이 그대로 적용되게 한다
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Import({AuthService.class, TokenService.class, RefreshTokenService.class, AuthServiceTest.AuthConfig.class})
class AuthServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("pgvector/pgvector:pg18");

    // @DataJpaTest는 SecurityConfig를 읽지 않으므로 필요한 Bean만 만든다
    @TestConfiguration
    static class AuthConfig {
        private final SecretKey key = new SecretKeySpec(
                "test-secret-test-secret-test-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256");

        @Bean
        JwtEncoder jwtEncoder() {
            return new NimbusJwtEncoder(new ImmutableSecret<>(key));
        }

        @Bean
        JwtDecoder jwtDecoder() {
            return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        }

        @Bean
        PasswordEncoder passwordEncoder() {
            return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        }
    }

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtDecoder jwtDecoder;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();   // refresh token은 ON DELETE CASCADE로 함께 삭제
    }

    private TokenResponse signup() {
        return authService.signup(new SignupRequest("me@example.com", "password1"));
    }

    private TokenResponse refresh(String refreshToken) {
        return authService.refresh(new RefreshRequest(refreshToken));
    }

    @Test
    @DisplayName("이메일은 소문자로, 비밀번호는 해시로 저장한다")
    void signup_savesNormalizedEmailAndHash() {
        authService.signup(new SignupRequest("Me@Example.com", "password1"));

        User user = userRepository.findByEmail("me@example.com").orElseThrow();
        assertThat(user.getPasswordHash()).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches("password1", user.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("대소문자만 다른 이메일은 중복으로 처리한다")
    void signup_duplicateIgnoringCase() {
        authService.signup(new SignupRequest("me@example.com", "password1"));

        assertThatThrownBy(() -> authService.signup(new SignupRequest("ME@example.com", "password2")))
                .isInstanceOf(EmailAlreadyUsedException.class);
    }

    @Test
    @DisplayName("로그인하면 사용자 id가 담긴 30분짜리 토큰을 준다 (이메일 대소문자는 구분하지 않음)")
    void login_success() {
        authService.signup(new SignupRequest("me@example.com", "password1"));

        TokenResponse response = authService.login(new LoginRequest("ME@example.com", "password1"));

        User user = userRepository.findByEmail("me@example.com").orElseThrow();
        Jwt jwt = jwtDecoder.decode(response.accessToken());
        assertThat(jwt.getSubject()).isEqualTo(user.getId().toString());
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(30));
        assertThat(response.expiresIn()).isEqualTo(1800);
    }

    @Test
    @DisplayName("틀린 비밀번호와 없는 이메일은 같은 예외로 처리한다")
    void login_invalid() {
        authService.signup(new SignupRequest("me@example.com", "password1"));

        assertThatThrownBy(() -> authService.login(new LoginRequest("me@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@example.com", "password1")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("갱신하면 새 토큰을 주고, 새 토큰으로 다시 갱신할 수 있다")
    void refresh_rotates() {
        TokenResponse first = signup();
        TokenResponse second = refresh(first.refreshToken());

        assertThat(second.refreshToken()).isNotEqualTo(first.refreshToken());
        assertThat(jwtDecoder.decode(second.accessToken()).getSubject())
                .isEqualTo(jwtDecoder.decode(first.accessToken()).getSubject());
        assertThat(refresh(second.refreshToken())).isNotNull();
    }

    @Test
    @DisplayName("이미 쓴 토큰은 유예 시간 안에는 다시 쓸 수 있고, 지나면 거절한다")
    void refresh_reuseGrace() {
        String used = signup().refreshToken();
        refresh(used);
        assertThat(refresh(used)).isNotNull();

        jdbcTemplate.update("update refresh_token set used_at = used_at - interval '61 seconds'");
        assertThatThrownBy(() -> refresh(used)).isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    @DisplayName("만료된 토큰과 모르는 토큰은 거절한다")
    void refresh_expiredOrUnknown() {
        String token = signup().refreshToken();
        jdbcTemplate.update("update refresh_token set expires_at = now() - interval '1 second'");

        assertThatThrownBy(() -> refresh(token)).isInstanceOf(InvalidRefreshTokenException.class);
        assertThatThrownBy(() -> refresh("unknown")).isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    @DisplayName("로그아웃한 토큰은 쓸 수 없고, 다른 기기의 로그인은 유지된다")
    void logout_revokesOnlyThatToken() {
        String phone = signup().refreshToken();
        String tablet = authService.login(new LoginRequest("me@example.com", "password1")).refreshToken();

        authService.logout(new RefreshRequest(phone));
        authService.logout(new RefreshRequest(phone));   // 다시 해도 오류 없음

        assertThatThrownBy(() -> refresh(phone)).isInstanceOf(InvalidRefreshTokenException.class);
        assertThat(refresh(tablet)).isNotNull();
    }

    @Test
    @DisplayName("DB에는 refresh token 원문이 아니라 해시만 저장한다")
    void refreshToken_storedAsHash() {
        String token = signup().refreshToken();
        String stored = jdbcTemplate.queryForObject("select token_hash from refresh_token", String.class);
        assertThat(stored).hasSize(64).isNotEqualTo(token);
    }
}
