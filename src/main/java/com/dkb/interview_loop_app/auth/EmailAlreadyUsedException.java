package com.dkb.interview_loop_app.auth;

// IllegalStateException을 상속해서 GlobalExceptionHandler가 409로 응답한다
public class EmailAlreadyUsedException extends IllegalStateException {
    public EmailAlreadyUsedException() {
        super("이미 가입된 이메일입니다.");
    }
}