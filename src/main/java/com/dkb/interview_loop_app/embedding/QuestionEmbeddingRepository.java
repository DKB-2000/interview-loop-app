package com.dkb.interview_loop_app.embedding;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionEmbeddingRepository extends JpaRepository<QuestionEmbedding, Long> {

    // 질문 하나(target)와 나머지 모든 질문(other)의 코사인 유사도를 계산해 높은 순으로.
    // <=> 는 pgvector의 코사인 거리(0 = 같은 방향)라서 1 - 거리 = 유사도.
    // 기준 질문의 벡터가 아직 없으면 빈 목록이 나온다.
    @Query(value = """
            select other.question_id as questionId,
                   1 - (other.embedding <=> target.embedding) as similarity
            from question_embedding target
            join question_embedding other on other.question_id <> target.question_id
            where target.question_id = :questionId
            order by other.embedding <=> target.embedding
            limit :limit
            """, nativeQuery = true)
    List<SimilarQuestion> findMostSimilar(@Param("questionId") Long questionId, @Param("limit") int limit);
}
