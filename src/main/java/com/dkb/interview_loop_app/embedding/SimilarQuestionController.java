package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.auth.CurrentUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "비슷한 질문", description = "문장이 비슷한 다른 질문 후보 (같은 질문이 아닐 수도 있음)")
@RestController
public class SimilarQuestionController {

    private final SimilarQuestionService similarQuestionService;

    public SimilarQuestionController(SimilarQuestionService similarQuestionService) {
        this.similarQuestionService = similarQuestionService;
    }

    @Operation(summary = "비슷한 질문 후보",
            description = "문장이 비슷한 다른 질문을 점수 높은 순으로 최대 10개. 이 질문의 벡터를 아직 계산하지 않았으면 status=PENDING")
    @GetMapping("/questions/{id}/similar")
    public SimilarQuestionsResponse findSimilar(@CurrentUserId Long userId, @PathVariable Long id) {
        return similarQuestionService.findSimilar(userId, id);
    }
}
