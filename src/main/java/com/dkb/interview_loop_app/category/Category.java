package com.dkb.interview_loop_app.category;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "category",
        uniqueConstraints = @UniqueConstraint(columnNames = {"type", "name"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(nullable = false)
    private boolean builtIn;   // true = 기본 제공 (수정·삭제 불가)

    private LocalDateTime createdAt;

    private Category(QuestionType type, String name, boolean builtIn) {
        this.type = type;
        this.name = name;
        this.builtIn = builtIn;
        this.createdAt = LocalDateTime.now();
    }

    public static Category builtIn(QuestionType type, String name) {
        return new Category(type, name, true);
    }

    public static Category custom(QuestionType type, String name) {
        return new Category(type, name, false);
    }

    public void rename(String name) {
        if (builtIn) {
            throw new IllegalStateException("기본 카테고리는 수정할 수 없습니다.");
        }
        this.name = name;
    }
}