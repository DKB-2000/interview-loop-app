package com.dkb.interview_loop_app.application;

public class InvalidSortPropertyException extends RuntimeException {
    public InvalidSortPropertyException(String property) {
        super("정렬할 수 없는 필드입니다: " + property);
    }
}