package com.dkb.interview_loop_app.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ApplicationCreateRequest(
        @NotBlank(message = "회사명은 필수입니다.") String companyName,
        @NotBlank(message = "포지션은 필수입니다.") String position,
        @NotNull(message = "지원 경로는 필수입니다.") ApplicationSource source,
        String jobPostingUrl,
        LocalDate deadline,
        LocalDate appliedAt,
        @NotNull(message = "단계는 필수입니다.") StageType stageType,
        @Size(max = 100, message = "단계 이름은 100자 이하로 입력하세요") String stageName,
        @Size(max = 1000, message = "메모는 1000자 이하로 입력하세요") String memo) {

    public Application toEntity() {
        return new Application(companyName, position, source, jobPostingUrl, deadline, appliedAt, stageType, stageName, memo);
    }
}
