package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.question.Question;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

// 조회만 하므로 save/delete가 없는 Repository를 상속한다
public interface RepeatedQuestionRepository extends Repository<Question, Long> {

    @Query("""
            select new com.dkb.interview_loop_app.repeated.RepeatedCategoryResponse(
                c.id, c.type, c.name, count(q), count(distinct a.companyName), avg(q.rating), max(i.interviewedAt))
            from Question q
                join q.category c
                join q.interview i
                join i.application a
            where a.user.id = :userId
              and (:type is null or c.type = :type)
            group by c.id, c.type, c.name
            having count(distinct a.companyName) >= :minCount
            order by count(q) desc, avg(q.rating) asc
            """)
    List<RepeatedCategoryResponse> findRepeatedCategories(@Param("userId") Long userId,
                                                          @Param("type") QuestionType type,
                                                          @Param("minCount") long minCount);

    // 질문 → 면접 → 지원 내역까지 한 번에 join해서 가져온다
    @EntityGraph(attributePaths = {"interview", "interview.application"})
    List<Question> findByCategoryIdAndInterviewApplicationUserIdOrderByInterviewInterviewedAtDesc(Long categoryId, Long userId);
}