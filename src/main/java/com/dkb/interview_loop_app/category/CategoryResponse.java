package com.dkb.interview_loop_app.category;

public record CategoryResponse(
        Long id,
        QuestionType type,
        String name,
        boolean builtIn
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getType(), category.getName(), category.isBuiltIn());
    }
}