package com.dkb.interview_loop_app.question;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    // 질문을 가져올 때 카테고리도 같이 가져온다 (응답에 카테고리 이름이 필요)
    @EntityGraph(attributePaths = "category")
    List<Question> findByInterviewIdOrderByIdAsc(Long interviewId);

    @EntityGraph(attributePaths = "category")
    Optional<Question> findById(Long id);

    // 비슷한 질문 후보를 면접·지원 내역·카테고리와 함께 쿼리 1번으로 (N+1 방지). 순서는 보장되지 않음
    @EntityGraph(attributePaths = {"interview", "interview.application", "category"})
    List<Question> findByIdIn(Collection<Long> ids);

    @EntityGraph(attributePaths = "category")
    Optional<Question> findByIdAndInterviewApplicationUserId(Long id, Long userId);

    boolean existsByCategoryId(Long categoryId);
}