package com.dkb.interview_loop_app.user;

import com.dkb.interview_loop_app.auth.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserRepository userRepository;

    @Test
    @DisplayName("토큰이 있으면 내 id와 이메일을 응답하고, 비밀번호 해시는 응답하지 않는다")
    void me_success() throws Exception {
        User user = new User("me@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        mockMvc.perform(get("/me").with(jwt().jwt(token -> token.subject("1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("me@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("토큰이 없으면 401")
    void me_withoutToken() throws Exception {
        mockMvc.perform(get("/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("서명이 맞지 않는 토큰이면 401")
    void me_invalidToken() throws Exception {
        mockMvc.perform(get("/me").header("Authorization", "Bearer a.b.c"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("탈퇴한 사용자의 토큰이면 401")
    void me_deletedUser() throws Exception {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        mockMvc.perform(get("/me").with(jwt().jwt(token -> token.subject("1"))))
                .andExpect(status().isUnauthorized());
    }
}
