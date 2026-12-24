package com.dkb.interview_loop_app.embedding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// average linkage: 평균 점수가 가장 높은 두 묶음을 합치기를, 기준값 이상인 쌍이 없을 때까지 반복.
// "하나라도 비슷하면 연결"(single)은 A~B~C~D처럼 줄줄이 이어져 거대한 묶음이 생겨서 쓰지 않는다
public final class SimilarGroupCalculator {

    private SimilarGroupCalculator() {}

    // score[i][j]: 질문 i와 j의 점수 (대칭). 반환: 2개 이상인 묶음들 (각 묶음 = 질문 인덱스 목록)
    public static List<List<Integer>> group(double[][] score, double threshold) {
        int n = score.length;
        double[][] sim = new double[n][];          // 묶음 사이 평균 점수 (원본은 건드리지 않게 복사)
        for (int i = 0; i < n; i++) sim[i] = score[i].clone();
        int[] size = new int[n];
        Arrays.fill(size, 1);
        boolean[] alive = new boolean[n];
        Arrays.fill(alive, true);
        List<List<Integer>> members = new ArrayList<>();
        for (int i = 0; i < n; i++) members.add(new ArrayList<>(List.of(i)));

        while (true) {
            // ① 살아 있는 묶음 쌍 중 평균 점수가 가장 높은 쌍
            int bestA = -1, bestB = -1;
            double best = Double.NEGATIVE_INFINITY;
            for (int a = 0; a < n; a++) {
                if (!alive[a]) continue;
                for (int b = a + 1; b < n; b++) {
                    if (alive[b] && sim[a][b] > best) {
                        best = sim[a][b];
                        bestA = a;
                        bestB = b;
                    }
                }
            }
            if (bestA < 0 || best < threshold) break;

            // ② b를 a에 합치기. 합친 묶음과 k의 평균 = 크기로 가중한 두 평균의 평균
            int a = bestA, b = bestB;
            for (int k = 0; k < n; k++) {
                if (!alive[k] || k == a || k == b) continue;
                double merged = (size[a] * sim[a][k] + size[b] * sim[b][k]) / (size[a] + size[b]);
                sim[a][k] = merged;
                sim[k][a] = merged;
            }
            size[a] += size[b];
            alive[b] = false;
            members.get(a).addAll(members.get(b));
        }

        // ③ 2개 이상 묶인 것만
        List<List<Integer>> groups = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (alive[i] && size[i] >= 2) groups.add(members.get(i));
        }
        return groups;
    }
}
