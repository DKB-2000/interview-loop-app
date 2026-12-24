package com.dkb.interview_loop_app.embedding;

import java.util.List;

public record SimilarQuestionsResponse(SimilarityStatus status, List<SimilarQuestionItemResponse> items) {
    public static SimilarQuestionsResponse pending() {
        return new SimilarQuestionsResponse(SimilarityStatus.PENDING, List.of());
    }
}
