package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.question.Question;

import java.time.LocalDateTime;

// 반복 질문 상세(12) 항목과 같은 필드 + 질문 유형·카테고리
public record SimilarGroupMemberResponse(
        Long questionId,
        String content,
        String answer,
        Integer rating,
        QuestionType questionType,
        String categoryName,
        Long interviewId,
        Integer round,
        LocalDateTime interviewedAt,
        Long applicationId,
        String companyName,
        String position
) {
    public static SimilarGroupMemberResponse from(Question question) {
        Category category = question.getCategory();
        Interview interview = question.getInterview();
        Application application = interview.getApplication();
        return new SimilarGroupMemberResponse(
                question.getId(),
                question.getContent(),
                question.getAnswer(),
                question.getRating(),
                category.getType(),
                category.getName(),
                interview.getId(),
                interview.getRound(),
                interview.getInterviewedAt(),
                application.getId(),
                application.getCompanyName(),
                application.getPosition()
        );
    }
}
