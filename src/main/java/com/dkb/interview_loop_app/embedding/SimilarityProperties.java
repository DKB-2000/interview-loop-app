package com.dkb.interview_loop_app.embedding;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// 비슷한 질문 점수 설정. 코드가 아니라 설정에 두어 기준값 조정 때 코드를 고치지 않게 한다
@ConfigurationProperties("embedding.similarity")
public record SimilarityProperties(
        @DefaultValue("0.20") double alpha,        // 같은 개념이 있으면 더하는 값
        @DefaultValue("0.25") double beta,         // 반대 개념 쌍이 있으면 빼는 값
        @DefaultValue("0.55") double threshold,    // 이 점수 이상만 후보로 보여 준다
        @DefaultValue("10") int limit,             // 최대 후보 개수
        @DefaultValue("50") int candidatePool,     // DB에서 먼저 뽑을 개수 (사전 점수로 다시 정렬하기 전)
        @DefaultValue("0.15") double gamma         // 주제가 다르면 빼는 값 (겹치는 개념 없음, 또는 한쪽만 직무 개념)
) {}
