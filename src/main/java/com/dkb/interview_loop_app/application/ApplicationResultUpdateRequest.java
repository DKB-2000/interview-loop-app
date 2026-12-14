package com.dkb.interview_loop_app.application;

import jakarta.validation.constraints.NotNull;

public record ApplicationResultUpdateRequest(
        @NotNull(message = "지원 결과는 필수입니다.")ApplicationResult result
) {
}