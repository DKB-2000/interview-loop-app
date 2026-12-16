package com.dkb.interview_loop_app.question;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    // 질문을 가져올 때 카테고리도 같이 가져온다 (응답에 카테고리 이름이 필요)
    @EntityGraph(attributePaths = "category")
    List<Question> findByInterviewIdOrderByIdAsc(Long interviewId);

    @EntityGraph(attributePaths = "category")
    Optional<Question> findById(Long id);

    boolean existsByCategoryId(Long categoryId);
}