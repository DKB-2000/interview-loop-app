package com.dkb.interview_loop_app.auth;

public record TokenResponse(
        String accessToken,
        long expiresIn   // access token 수명(초). refreshToken은 4단계에서 추가
) {
}