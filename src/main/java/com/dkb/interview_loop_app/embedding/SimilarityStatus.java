package com.dkb.interview_loop_app.embedding;

public enum SimilarityStatus {
    PENDING,   // 이 질문의 벡터를 아직 계산하지 않음 (앱: "찾고 있어요")
    READY      // 계산 끝. items가 비어 있으면 후보 없음
}
