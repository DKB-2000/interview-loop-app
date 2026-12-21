package com.dkb.interview_loop_app.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ApplicationUpdateRequest(
        @Size(max = 100, message = "회사명은 100자 이하로 입력하세요") @NotBlank(message = "회사명은 필수입니다.") String companyName,
        @Size(max = 100, message = "포지션은 100자 이하로 입력하세요") @NotBlank(message = "포지션은 필수입니다.") String position,
        @NotNull(message = "지원 경로는 필수입니다.") ApplicationSource source,
        @Size(max = 2000, message = "공고 링크는 2000자 이하로 입력하세요") String jobPostingUrl,
        LocalDate deadline,
        LocalDate appliedAt,
        @Size(max = 1000, message = "메모는 1000자 이하로 입력하세요") String memo) {
}
