package com.dkb.interview_loop_app.question;

public class QuestionNotFoundException extends RuntimeException {
    public QuestionNotFoundException(Long id) {
        super("질문 기록이 없습니다. id=" + id);
    }
}
