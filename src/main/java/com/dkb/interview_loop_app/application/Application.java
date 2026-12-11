package com.dkb.interview_loop_app.application;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class Application {
    private Long id;
    private String companyName;
    private String position;
    private ApplicationSource source;
    private String jobPostingUrl;
    private LocalDate deadline;
    private LocalDate appliedAt;
    private StageType stageType;
    private String stageName;
    private ApplicationResult result;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Application(String companyName, String position, ApplicationSource source, String jobPostingUrl, LocalDate deadline, LocalDate appliedAt, StageType stageType, String stageName, String memo) {
        this.companyName = companyName;
        this.position = position;
        this.source = source;
        this.jobPostingUrl = jobPostingUrl;
        this.deadline = deadline;
        this.appliedAt = appliedAt;
        this.stageType = stageType;
        this.stageName = stageName;
        this.result = ApplicationResult.IN_PROGRESS;
        this.memo = memo;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void assignId(Long id) {
        this.id = id;
    }

    public void changeStage(StageType stageType, String stageName){
        if (this.result != ApplicationResult.IN_PROGRESS) {
            throw new IllegalStateException("현재 결과="+this.result);
        }
        this.stageType = stageType;
        this.stageName = stageName;
        this.updatedAt = LocalDateTime.now();
    }

    public void changeResult(ApplicationResult result){
        this.result = result;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateBasicInfo(String companyName, String position, ApplicationSource source, String jobPostingUrl, LocalDate deadline ,LocalDate appliedAt, String memo){
        this.companyName = companyName;
        this.position = position;
        this.source = source;
        this.jobPostingUrl = jobPostingUrl;
        this.deadline = deadline;
        this.appliedAt = appliedAt;
        this.memo = memo;
        this.updatedAt = LocalDateTime.now();
    }
}
