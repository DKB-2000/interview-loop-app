package com.dkb.interview_loop_app.application;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        String companyName,
        String position,
        ApplicationSource source,
        String jobPostingUrl,
        LocalDate deadline,
        LocalDate appliedAt,
        StageType stageType,
        String stageName,
        String memo,
        LocalDateTime createdAt,
        ApplicationResult result,
        LocalDateTime updatedAt
) {
    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getCompanyName(),
                application.getPosition(),
                application.getSource(),
                application.getJobPostingUrl(),
                application.getDeadline(),
                application.getAppliedAt(),
                application.getStageType(),
                application.getStageName(),
                application.getMemo(),
                application.getCreatedAt(),
                application.getResult(),
                application.getUpdatedAt()
        );
    }
}