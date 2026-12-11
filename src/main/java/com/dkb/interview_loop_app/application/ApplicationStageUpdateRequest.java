package com.dkb.interview_loop_app.application;

public record ApplicationStageUpdateRequest(
        StageType stageType,
        String stageName
){}