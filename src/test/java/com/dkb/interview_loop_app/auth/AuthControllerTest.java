package com.dkb.interview_loop_app.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AuthService authService;

    private ResultActions signup(String email, String password) throws Exception {
        return send("/auth/signup", email, password);
    }

    private ResultActions login(String email, String password) throws Exception {
        return send("/auth/login", email, password);
    }

    private ResultActions send(String path, String email, String password) throws Exception {
        return mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password)));
    }

    @Test
    @DisplayName("가입에 성공하면 201과 토큰")
    void signup_success() throws Exception {
        given(authService.signup(any())).willReturn(new TokenResponse("access", "refresh", 1800));
        signup("me@example.com", "password1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.refreshToken").value("refresh"))
                .andExpect(jsonPath("$.expiresIn").value(1800));
    }

    @Test
    @DisplayName("이메일 형식이 틀리고 비밀번호가 짧으면 400과 필드 에러 2개, Service는 호출하지 않는다")
    void signup_invalid() throws Exception {
        signup("me", "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
        then(authService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("64자 이하여도 72바이트를 넘으면 400")
    void signup_passwordTooManyBytes() throws Exception {
        signup("me@example.com", "가".repeat(25))   // 75바이트
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("이미 가입된 이메일이면 409")
    void signup_duplicate() throws Exception {
        given(authService.signup(any())).willThrow(new EmailAlreadyUsedException());
        signup("me@example.com", "password1").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("로그인에 성공하면 200과 토큰")
    void login_success() throws Exception {
        given(authService.login(any())).willReturn(new TokenResponse("access", "refresh", 1800));
        login("me@example.com", "password1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access"));
    }

    @Test
    @DisplayName("이메일이나 비밀번호가 틀리면 401 (짧은 비밀번호도 400이 아님)")
    void login_invalidCredentials() throws Exception {
        given(authService.login(any())).willThrow(new InvalidCredentialsException());
        login("me@example.com", "short").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("로그인 값이 비어 있으면 400과 필드 에러 2개, Service는 호출하지 않는다")
    void login_empty() throws Exception {
        login("", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
        then(authService).shouldHaveNoInteractions();
    }

    private ResultActions sendRefreshToken(String path, String refreshToken) throws Exception {
        return mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"refreshToken": "%s"}
                        """.formatted(refreshToken)));
    }

    @Test
    @DisplayName("갱신에 성공하면 200과 새 토큰 한 쌍")
    void refresh_success() throws Exception {
        given(authService.refresh(any())).willReturn(new TokenResponse("access2", "refresh2", 1800));
        sendRefreshToken("/auth/refresh", "refresh")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access2"))
                .andExpect(jsonPath("$.refreshToken").value("refresh2"));
    }

    @Test
    @DisplayName("쓸 수 없는 refresh token이면 401")
    void refresh_invalid() throws Exception {
        given(authService.refresh(any())).willThrow(new InvalidRefreshTokenException());
        sendRefreshToken("/auth/refresh", "refresh").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("refresh token이 비어 있으면 400, Service는 호출하지 않는다")
    void refresh_empty() throws Exception {
        sendRefreshToken("/auth/refresh", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.refreshToken").exists());
        then(authService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("로그아웃하면 204")
    void logout_success() throws Exception {
        sendRefreshToken("/auth/logout", "refresh").andExpect(status().isNoContent());
        then(authService).should().logout(new RefreshRequest("refresh"));
    }
}
