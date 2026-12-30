package com.dkb.interview_loop_app.auth;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// 실제 PostgreSQL에서 저장 결과와 중복 처리를 확인
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Import({AuthService.class, AuthServiceTest.PasswordConfig.class})
class AuthServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("pgvector/pgvector:pg18");

    // @DataJpaTest는 SecurityConfig를 읽지 않으므로 필요한 Bean만 만든다
    @TestConfiguration
    static class PasswordConfig {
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
}
