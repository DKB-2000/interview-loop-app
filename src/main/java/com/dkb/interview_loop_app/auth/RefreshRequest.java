package com.dkb.interview_loop_app.auth;

import jakarta.validation.constraints.NotBlank;

// 갱신과 로그아웃에서 함께 사용
public record RefreshRequest(
        @NotBlank(message = "refreshToken을 입력하세요.")
        String refreshToken
) {
}