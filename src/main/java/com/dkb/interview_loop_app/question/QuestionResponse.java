package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.category.QuestionType;

import java.time.LocalDateTime;

public record QuestionResponse(
        Long id,
        Long interviewId,
        QuestionType questionType,   // 추가: 대분류
        Long categoryId,             // 추가
        String categoryName,         // 추가: 중분류 이름
        String content,
        String answer,
        Integer rating,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
                question.getId(),
                question.getInterview().getId(),
                question.getCategory().getType(),   // 추가
                question.getCategory().getId(),     // 추가
                question.getCategory().getName(),   // 추가
                question.getContent(),
                question.getAnswer(),
                question.getRating(),
                question.getCreatedAt(),
                question.getUpdatedAt()
        );
    }
}
