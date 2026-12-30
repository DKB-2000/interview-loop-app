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
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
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
        return mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password)));
    }

    @Test
    @DisplayName("가입에 성공하면 201")
    void signup_success() throws Exception {
        signup("me@example.com", "password1").andExpect(status().isCreated());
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
        willThrow(new EmailAlreadyUsedException()).given(authService).signup(any());
        signup("me@example.com", "password1").andExpect(status().isConflict());
    }
}
