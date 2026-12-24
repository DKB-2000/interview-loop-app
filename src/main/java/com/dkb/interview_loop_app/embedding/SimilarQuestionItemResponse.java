package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.question.Question;

import java.time.LocalDateTime;

// 반복 질문 상세(AskedQuestionResponse)의 회사·면접 정보 + 질문 유형·카테고리. 점수는 화면에 안 보여서 넣지 않음
public record SimilarQuestionItemResponse(
        Long questionId,
        String content,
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
    public static SimilarQuestionItemResponse from(Question question) {
        Category category = question.getCategory();
        Interview interview = question.getInterview();
        Application application = interview.getApplication();
        return new SimilarQuestionItemResponse(
                question.getId(),
                question.getContent(),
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
