package com.dkb.interview_loop_app.application;

import java.time.LocalDate;

public record ApplicationCreateRequest(String companyName, String position, ApplicationSource source, String jobPostingUrl, LocalDate deadline, LocalDate appliedAt, StageType stageType, String stageName, String memo) {

    public Application toEntity(){
        return new Application(companyName, position, source, jobPostingUrl, deadline, appliedAt, stageType, stageName, memo);
    }
}
