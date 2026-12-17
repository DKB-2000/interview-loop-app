package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.category.QuestionType;

import java.time.LocalDateTime;

public record RepeatedCategoryResponse(
        Long categoryId,
        QuestionType questionType,
        String categoryName,
        Long questionCount,          // count(q): 받은 횟수
        Long companyCount,           // count(distinct a.companyName): 회사 이름 기준
        Double averageRating,        // avg(q.rating): 평균 자기 평가
        LocalDateTime lastAskedAt    // max(i.interviewedAt): 가장 최근에 받은 면접 일시
) {
}
