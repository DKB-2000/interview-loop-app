package com.dkb.interview_loop_app.interview;

import com.dkb.interview_loop_app.application.Application;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Application application;

    @Column(nullable = false)
    private Integer round;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewFormat format;

    @Column(nullable = false)
    private LocalDateTime interviewedAt;

    @Column(length = 2000)
    private String review;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Interview(Application application, Integer round, InterviewFormat format,
                     LocalDateTime interviewedAt, String review) {
        this.application = application;
        this.round = round;
        this.format = format;
        this.interviewedAt = interviewedAt;
        this.review = review;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void update(Integer round, InterviewFormat format,
                       LocalDateTime interviewedAt, String review) {
        this.round = round;
        this.format = format;
        this.interviewedAt = interviewedAt;
        this.review = review;
        this.updatedAt = LocalDateTime.now();
    }
}