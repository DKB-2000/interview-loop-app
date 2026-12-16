package com.dkb.interview_loop_app.category;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(Long id) {
        super("카테고리가 없습니다. id=" + id);
    }
}