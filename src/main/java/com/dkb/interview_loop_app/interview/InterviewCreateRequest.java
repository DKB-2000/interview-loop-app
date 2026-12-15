package com.dkb.interview_loop_app.interview;

import com.dkb.interview_loop_app.application.Application;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record InterviewCreateRequest(
        @NotNull(message = "면접 차수는 필수입니다.")
        @Positive(message = "면접 차수는 1 이상이어야 합니다.")
        Integer round,

        @NotNull(message = "면접 형식은 필수입니다.")
        InterviewFormat format,

        @NotNull(message = "면접 일시는 필수입니다.")
        LocalDateTime interviewedAt,

        @Size(max = 2000, message = "면접 후기는 2000자 이하로 입력하세요.")
        String review
) {
    public Interview toEntity(Application application) {
        return new Interview(application, round, format, interviewedAt, review);
    }
}