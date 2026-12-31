package com.dkb.interview_loop_app.embedding;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionEmbeddingRepository extends JpaRepository<QuestionEmbedding, Long> {

    // 질문 하나(target)와 내 다른 질문(other)의 코사인 유사도를 계산해 높은 순으로.
    // <=> 는 pgvector의 코사인 거리(0 = 같은 방향)라서 1 - 거리 = 유사도.
    // 기준 질문의 벡터가 아직 없으면 빈 목록이 나온다.
    @Query(value = """
            select other.question_id as questionId,
                   1 - (other.embedding <=> target.embedding) as similarity
            from question_embedding target
            join question_embedding other on other.question_id <> target.question_id
            join question q on q.id = other.question_id
            join interview i on i.id = q.interview_id
            join application a on a.id = i.application_id
            where target.question_id = :questionId
              and a.user_id = :userId
            order by other.embedding <=> target.embedding
            limit :limit
            """, nativeQuery = true)
    List<SimilarQuestion> findMostSimilar(@Param("userId") Long userId, @Param("questionId") Long questionId, @Param("limit") int limit);

    // 벡터가 없거나, 다른 모델로 만든 벡터만 있는 질문의 id (서버 시작 시 보충용)
    @Query("""
            select q.id from Question q
            where not exists (
                select 1 from QuestionEmbedding e
                where e.questionId = q.id and e.model = :model)
            order by q.id
            """)
    List<Long> findQuestionIdsNeedingEmbedding(@Param("model") String model);

    // 묶음 계산용: 내 질문 중 현재 모델의 벡터를 질문·면접·회사·카테고리와 함께 (쿼리 1번)
    @EntityGraph(attributePaths = {"question", "question.interview", "question.interview.application", "question.category"})
    List<QuestionEmbedding> findAllByModelAndQuestionInterviewApplicationUserId(String model, Long userId);
}
