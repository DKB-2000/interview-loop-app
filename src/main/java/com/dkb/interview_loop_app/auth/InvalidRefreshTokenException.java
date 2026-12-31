package com.dkb.interview_loop_app.auth;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException() {
        super("로그인이 만료되었습니다. 다시 로그인하세요.");
    }
}