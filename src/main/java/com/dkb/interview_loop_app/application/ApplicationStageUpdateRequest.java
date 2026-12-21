package com.dkb.interview_loop_app.application;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationStageUpdateRequest(
        @NotNull(message = "단계는 필수입니다.") StageType stageType,
        @Size(max = 100, message = "단계 이름은 100자 이하로 입력하세요") String stageName
){}