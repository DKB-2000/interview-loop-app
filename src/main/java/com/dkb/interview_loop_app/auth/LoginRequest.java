package com.dkb.interview_loop_app.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record LoginRequest(
        @NotBlank(message = "이메일을 입력하세요.")
        String email,

        @NotEmpty(message = "비밀번호를 입력하세요.")
        String password
) {
}