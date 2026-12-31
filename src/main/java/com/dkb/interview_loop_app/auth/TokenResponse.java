package com.dkb.interview_loop_app.auth;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        long expiresIn   // access token 수명(초)
) {
}