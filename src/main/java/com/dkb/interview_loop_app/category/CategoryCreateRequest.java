package com.dkb.interview_loop_app.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryCreateRequest(
        @NotNull(message = "대분류는 필수입니다.")
        QuestionType type,

        @NotBlank(message = "카테고리 이름을 입력하세요.")
        @Size(max = 30, message = "카테고리 이름은 30자 이하로 입력하세요.")
        String name
) {
}
