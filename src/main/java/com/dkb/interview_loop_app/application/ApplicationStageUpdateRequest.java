package com.dkb.interview_loop_app.application;

import jakarta.validation.constraints.NotNull;

public record ApplicationStageUpdateRequest(
        @NotNull(message = "단계는 필수입니다.") StageType stageType,
        String stageName
){}