package com.dkb.interview_loop_app.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryUpdateRequest(
        @NotBlank(message = "카테고리 이름을 입력하세요.")
        @Size(max = 30, message = "카테고리 이름은 30자 이하로 입력하세요.")
        String name
) {
}