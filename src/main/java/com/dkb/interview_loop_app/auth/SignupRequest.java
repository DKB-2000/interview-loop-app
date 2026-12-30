package com.dkb.interview_loop_app.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank(message = "이메일을 입력하세요.")
        @Email(message = "올바른 이메일 주소를 입력하세요.")
        @Size(max = 254, message = "이메일은 254자 이하로 입력하세요.")
        String email,

        @NotNull(message = "비밀번호를 입력하세요.")
        @Size(min = 8, max = 64, message = "비밀번호는 8자 이상 64자 이하로 입력하세요.")
        @MaxBytes(value = 72, message = "비밀번호가 너무 깁니다. 한글은 24자까지 쓸 수 있습니다.")
        String password
) {
}