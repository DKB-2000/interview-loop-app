package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.auth.CurrentUserId;
import com.dkb.interview_loop_app.category.QuestionType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "반복 질문", description = "여러 면접에서 반복해서 받은 질문을 카테고리별로 모아 보기")
@RestController
public class RepeatedQuestionController {
    private final RepeatedQuestionService repeatedQuestionService;

    public RepeatedQuestionController(RepeatedQuestionService repeatedQuestionService) {
        this.repeatedQuestionService = repeatedQuestionService;
    }

    @Operation(summary = "반복 질문 카테고리 목록",
            description = "minCount곳 이상의 회사에서 받은 카테고리. 질문을 많이 받은 순, 같으면 평균 점수가 낮은 순")
    @GetMapping("/repeated-questions")
    public List<RepeatedCategoryResponse> findRepeatedCategories(@CurrentUserId Long userId,
            @RequestParam(required = false) QuestionType type,
            @RequestParam(defaultValue = "2") @Min(value = 1, message = "minCount는 1 이상입니다.") int minCount) {
        return repeatedQuestionService.findRepeatedCategories(userId, type, minCount);
    }

    @Operation(summary = "카테고리의 질문 모아 보기",
            description = "이 카테고리로 받은 질문 전체와 회사·면접 정보. 최근 면접 순")
    @GetMapping("/repeated-questions/{categoryId}")
    public List<AskedQuestionResponse> findByCategory(@CurrentUserId Long userId, @PathVariable Long categoryId) {
        return repeatedQuestionService.findByCategory(userId, categoryId).stream()
                .map(AskedQuestionResponse::from)
                .toList();
    }
}