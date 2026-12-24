package com.dkb.interview_loop_app.embedding;

import java.time.LocalDateTime;
import java.util.List;

public record SimilarGroupResponse(
        Long groupId,                            // 대표 질문 id (다시 계산되면 바뀔 수 있음)
        String representativeContent,
        List<SimilarGroupCategory> categories,   // 묶인 질문들의 카테고리, 많이 나온 순, 중복 없음
        int questionCount,
        long companyCount,                       // 회사 이름 기준 (반복 질문과 같은 규칙)
        Double averageRating,                    // 점수가 있는 질문만 평균, 하나도 없으면 null
        LocalDateTime lastAskedAt
) {}
