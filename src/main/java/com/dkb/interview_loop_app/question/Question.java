package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.interview.Interview;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.dkb.interview_loop_app.category.Category;
import java.time.LocalDateTime;

@Entity
@Table(name = "question")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "interview_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Interview interview;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(length = 3000)
    private String answer;

    @Column(nullable = false)
    private Integer rating;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Question(Interview interview, Category category, String content, String answer, Integer rating) {
        this.interview = interview;
        this.category = category;
        this.content = content;
        this.answer = answer;
        this.rating = rating;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void update(Category category, String content, String answer, Integer rating) {
        this.category = category;
        this.content = content;
        this.answer = answer;
        this.rating = rating;
        this.updatedAt = LocalDateTime.now();
    }
}