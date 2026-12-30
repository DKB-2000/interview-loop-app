package com.dkb.interview_loop_app.auth;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("이메일 또는 비밀번호가 맞지 않습니다.");
    }
}