package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.question.Question;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

// 질문 1개당 임베딩 벡터 1개. 질문 쪽에는 필드를 두지 않는다(단방향): 질문을 조회할 때 768개 배열이 따라오지 않게
@Entity
@Table(name = "question_embedding")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionEmbedding {

    @Id
    private Long questionId;                 // 질문 id를 그대로 PK로 사용

    @MapsId                                  // PK 값을 이 연관관계(question)의 id에서 가져옴
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id")
    @OnDelete(action = OnDeleteAction.CASCADE)   // 질문을 지우면 DB가 벡터도 지움
    private Question question;

    @JdbcTypeCode(SqlTypes.VECTOR)               // DB 타입: pgvector의 vector
    @Array(length = EmbeddingService.DIMENSION)  // → vector(768)
    @Column(nullable = false)
    private float[] embedding;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public QuestionEmbedding(Question question, float[] embedding, String model) {
        this.question = question;
        this.embedding = embedding;
        this.model = model;
        this.updatedAt = LocalDateTime.now();
    }

    // 질문 내용이 수정됐거나 모델이 바뀌었을 때 다시 계산한 벡터로 교체
    public void update(float[] embedding, String model) {
        this.embedding = embedding;
        this.model = model;
        this.updatedAt = LocalDateTime.now();
    }
}
