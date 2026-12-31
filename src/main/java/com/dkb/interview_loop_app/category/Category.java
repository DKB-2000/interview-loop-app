package com.dkb.interview_loop_app.category;

import com.dkb.interview_loop_app.user.User;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "category",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "type", "name"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")               // null = 기본 제공 (모두에게 보임)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(nullable = false)
    private boolean builtIn;   // true = 기본 제공 (수정·삭제 불가)

    private LocalDateTime createdAt;

    private Category(User user, QuestionType type, String name, boolean builtIn) {
        this.user = user;
        this.type = type;
        this.name = name;
        this.builtIn = builtIn;
        this.createdAt = LocalDateTime.now();
    }

    public static Category builtIn(QuestionType type, String name) {
        return new Category(null, type, name, true);
    }

    public static Category custom(User user, QuestionType type, String name) {
        return new Category(user, type, name, false);
    }

    public void rename(String name) {
        if (builtIn) {
            throw new IllegalStateException("기본 카테고리는 수정할 수 없습니다.");
        }
        this.name = name;
    }
}