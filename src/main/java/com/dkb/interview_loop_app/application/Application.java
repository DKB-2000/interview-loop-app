package com.dkb.interview_loop_app.application;

import com.dkb.interview_loop_app.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="application")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String companyName;

    @Column(nullable = false, length = 100)
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationSource source;
    @Column(length = 2000)
    private String jobPostingUrl;
    private LocalDate deadline;
    private LocalDate appliedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StageType stageType;

    @Column(length = 100)
    private String stageName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationResult result;

    @Column(length = 1000)
    private String memo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)   // 탈퇴하면 지원 내역도 삭제
    private User user;

    public Application(User user, String companyName, String position, ApplicationSource source, String jobPostingUrl, LocalDate deadline, LocalDate appliedAt, StageType stageType, String stageName, String memo) {
        this.user = user;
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
