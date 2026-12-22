package com.dkb.interview_loop_app.embedding;

// 네이티브 쿼리 결과 한 줄: select 절의 별칭(questionId, similarity)과 getter 이름이 같아야 함
public interface SimilarQuestion {
    Long getQuestionId();
    Double getSimilarity();
}
