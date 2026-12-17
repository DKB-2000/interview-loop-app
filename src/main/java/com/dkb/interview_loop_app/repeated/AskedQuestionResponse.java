package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.question.Question;

import java.time.LocalDateTime;

public record AskedQuestionResponse(
        Long questionId,
        String content,
        String answer,
        Integer rating,
        Long interviewId,
        Integer round,
        LocalDateTime interviewedAt,
        Long applicationId,
        String companyName,
        String position
) {
    public static AskedQuestionResponse from(Question question) {
        Interview interview = question.getInterview();
        Application application = interview.getApplication();
        return new AskedQuestionResponse(
                question.getId(),
                question.getContent(),
                question.getAnswer(),
                question.getRating(),
                interview.getId(),
                interview.getRound(),
                interview.getInterviewedAt(),
                application.getId(),
                application.getCompanyName(),
                application.getPosition()
        );
    }
}