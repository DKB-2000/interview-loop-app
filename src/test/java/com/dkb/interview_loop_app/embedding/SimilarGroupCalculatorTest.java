package com.dkb.interview_loop_app.embedding;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// DB 없이 점수 행렬만으로 묶는 규칙을 확인
class SimilarGroupCalculatorTest {

    static final double THRESHOLD = 0.55;

    @Test
    @DisplayName("A~B, B~C가 비슷해도 A와 C가 멀면 C는 따로 남는다 (줄줄이 연결 방지)")
    void averageLinkage_doesNotChain() {
        double[][] score = {
                //  A    B    C
                {0.0, 0.9, 0.2},   // A
                {0.9, 0.0, 0.6},   // B
                {0.2, 0.6, 0.0},   // C
        };
        // A+B가 먼저 합쳐지고, (A,B)와 C의 평균 = (0.2 + 0.6) / 2 = 0.4 < 0.55
        assertThat(SimilarGroupCalculator.group(score, THRESHOLD)).containsExactly(List.of(0, 1));
    }

    @Test
    @DisplayName("셋이 서로 비슷하면 한 묶음")
    void allSimilar_oneGroup() {
        double[][] score = {
                {0.0, 0.8, 0.7},
                {0.8, 0.0, 0.6},
                {0.7, 0.6, 0.0},
        };
        List<List<Integer>> groups = SimilarGroupCalculator.group(score, THRESHOLD);
        assertThat(groups).hasSize(1);
        assertThat(groups.getFirst()).containsExactlyInAnyOrder(0, 1, 2);
    }

    @Test
    @DisplayName("기준값 이상인 쌍이 없으면 묶음 없음 (1개짜리는 돌려주지 않음)")
    void belowThreshold_noGroups() {
        double[][] score = {
                {0.0, 0.5, 0.1},
                {0.5, 0.0, 0.54},
                {0.1, 0.54, 0.0},
        };
        assertThat(SimilarGroupCalculator.group(score, THRESHOLD)).isEmpty();
    }

    @Test
    @DisplayName("서로 먼 두 쌍은 묶음 두 개")
    void twoPairs_twoGroups() {
        double[][] score = {
                {0.0, 0.9, 0.1, 0.0},
                {0.9, 0.0, 0.0, 0.1},
                {0.1, 0.0, 0.0, 0.7},
                {0.0, 0.1, 0.7, 0.0},
        };
        assertThat(SimilarGroupCalculator.group(score, THRESHOLD)).containsExactlyInAnyOrder(List.of(0, 1), List.of(2, 3));
    }

    @Test
    @DisplayName("질문이 없거나 하나면 빈 목록")
    void tinyInput() {
        assertThat(SimilarGroupCalculator.group(new double[0][0], THRESHOLD)).isEmpty();
        assertThat(SimilarGroupCalculator.group(new double[][]{{0.0}}, THRESHOLD)).isEmpty();
    }
}
