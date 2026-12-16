package com.dkb.interview_loop_app.question;

import java.time.LocalDateTime;

public record QuestionResponse(
        Long id,
        Long interviewId,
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
                question.getContent(),
                question.getAnswer(),
                question.getRating(),
                question.getCreatedAt(),
                question.getUpdatedAt()
        );
    }
}
