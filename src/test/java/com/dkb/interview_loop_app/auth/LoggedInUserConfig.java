package com.dkb.interview_loop_app.auth;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

// Controller 테스트의 모든 요청을 사용자 1로 로그인한 상태로 보낸다
@TestConfiguration
public class LoggedInUserConfig {
    public static final Long USER_ID = 1L;

    @Bean
    MockMvcBuilderCustomizer loggedInUser() {
        return builder -> builder.defaultRequest(
                get("/").with(jwt().jwt(token -> token.subject(USER_ID.toString()))));
    }
}
