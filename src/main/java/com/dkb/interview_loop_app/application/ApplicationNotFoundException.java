package com.dkb.interview_loop_app.application;

public class ApplicationNotFoundException extends RuntimeException {
    public ApplicationNotFoundException(Long id){
        super("지원 내역이 없습니다. id=" + id);
    }
}
