package com.dkb.interview_loop_app.embedding;

// 묶음은 요청 때마다 다시 계산되므로, 질문이 바뀌면 예전 groupId가 없어질 수 있다
public class SimilarGroupNotFoundException extends RuntimeException {
    public SimilarGroupNotFoundException(Long groupId) {
        super("비슷한 질문 묶음을 찾을 수 없습니다. id=" + groupId);
    }
}
