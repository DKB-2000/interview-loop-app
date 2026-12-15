package com.dkb.interview_loop_app.interview;

import java.time.LocalDateTime;

public record InterviewResponse(
        Long id,
        Long applicationId,
        Integer round,
        InterviewFormat format,
        LocalDateTime interviewedAt,
        String review,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static InterviewResponse from(Interview interview) {
        return new InterviewResponse(
                interview.getId(),
                interview.getApplication().getId(),
                interview.getRound(),
                interview.getFormat(),
                interview.getInterviewedAt(),
                interview.getReview(),
                interview.getCreatedAt(),
                interview.getUpdatedAt()
        );
    }
}