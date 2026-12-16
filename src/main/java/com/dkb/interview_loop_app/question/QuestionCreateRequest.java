package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.interview.Interview;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuestionCreateRequest(
        @NotNull(message = "카테고리를 선택하세요.")
        Long categoryId,

        @NotBlank(message = "질문을 입력하세요.")
        @Size(max = 500, message = "질문은 500자 이하로 입력하세요.")
        String content,

        @Size(max = 3000, message = "답변은 3000자 이하로 입력하세요.")
        String answer,

        @NotNull(message = "자기 평가를 선택하세요.")
        @Min(value = 1, message = "자기 평가는 1~5점입니다.")
        @Max(value = 5, message = "자기 평가는 1~5점입니다.")
        Integer rating
) {
    public Question toEntity(Interview interview, Category category) {
        return new Question(interview, category, content, answer, rating);
    }
}