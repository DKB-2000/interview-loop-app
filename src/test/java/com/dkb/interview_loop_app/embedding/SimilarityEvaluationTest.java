package com.dkb.interview_loop_app.embedding;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// 실제 모델 + 사전 + 묶기로 정답 묶음(eval-groups.yml)을 얼마나 맞히는지 잰다.
// 사전이나 가중치를 바꾼 뒤 결과가 나빠지지 않았는지 확인하는 용도. 모델 파일이 없으면 건너뛴다.
class SimilarityEvaluationTest {

    static final Path MODEL_DIR = Path.of("models/ko-sroberta-multitask");
    static final SimilarityProperties PROPS = new SimilarityProperties(0.20, 0.25, 0.55, 10, 50, 0.15);

    static EmbeddingService embeddingService;
    static List<String> questions;            // 평가 질문 전체
    static Map<String, Integer> goldGroup;    // 질문 → 정답 묶음 번호 (singles는 각자 다른 번호)
    static double[][] score;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void setUp() throws Exception {
        assumeTrue(Files.exists(MODEL_DIR.resolve("model.onnx")), "모델 파일이 없어 평가를 건너뜀");
        embeddingService = new EmbeddingService(new EmbeddingProperties(MODEL_DIR, 128));
        ConceptDictionary dictionary = new ConceptDictionary(PROPS);

        Map<String, Object> yaml;
        try (InputStream in = new ClassPathResource("embedding/eval-groups.yml").getInputStream()) {
            yaml = new Yaml().load(in);
        }
        questions = new ArrayList<>();
        goldGroup = new HashMap<>();
        int id = 0;
        for (List<String> group : (List<List<String>>) yaml.get("groups")) {
            for (String q : group) { questions.add(q); goldGroup.put(q, id); }
            id++;
        }
        for (String q : (List<String>) yaml.get("singles")) {
            questions.add(q); goldGroup.put(q, id++);
        }

        int n = questions.size();
        List<float[]> vectors = questions.stream().map(embeddingService::embed).toList();
        List<Set<String>> concepts = questions.stream().map(dictionary::conceptsOf).toList();
        score = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dot = 0;
                for (int k = 0; k < vectors.get(i).length; k++) dot += vectors.get(i)[k] * vectors.get(j)[k];
                score[i][j] = score[j][i] = dot + dictionary.adjust(concepts.get(i), concepts.get(j));
            }
        }
    }

    @AfterAll
    static void tearDown() throws Exception {
        if (embeddingService != null) embeddingService.close();
    }

    @Test
    @DisplayName("묶음: 정답과 비교한 쌍 단위 정밀도·재현율")
    void grouping() {
        int n = questions.size();
        int[] predicted = new int[n];
        Arrays.fill(predicted, -1);
        List<List<Integer>> groups = SimilarGroupCalculator.group(score, PROPS.threshold());
        for (int g = 0; g < groups.size(); g++) for (int i : groups.get(g)) predicted[i] = g;

        int truePositive = 0, falsePositive = 0, falseNegative = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                boolean gold = goldGroup.get(questions.get(i)).equals(goldGroup.get(questions.get(j)));
                boolean pred = predicted[i] >= 0 && predicted[i] == predicted[j];
                if (gold && pred) truePositive++;
                else if (pred) falsePositive++;
                else if (gold) falseNegative++;
            }
        }
        double precision = truePositive / (double) (truePositive + falsePositive);
        double recall = truePositive / (double) (truePositive + falseNegative);
        System.out.printf("[평가] 묶음 %d개 | 정밀도 %.2f (잘못 묶은 쌍 %d) | 재현율 %.2f (놓친 쌍 %d)%n",
                groups.size(), precision, falsePositive, recall, falseNegative);
        for (List<Integer> group : groups) {
            long goldIds = group.stream().map(i -> goldGroup.get(questions.get(i))).distinct().count();
            if (goldIds > 1) System.out.println("  섞인 묶음: " + group.stream().map(questions::get).toList());
        }

        // 기준: 2026-12-24 처음 잰 값에서 조금 여유를 둠. 사전을 고쳐 좋아지면 올린다
        assertThat(precision).isGreaterThanOrEqualTo(BASELINE_PRECISION);
        assertThat(recall).isGreaterThanOrEqualTo(BASELINE_RECALL);
    }

    @Test
    @DisplayName("후보: 묶음에 속한 질문의 1등 후보가 같은 정답 묶음인 비율")
    void topCandidate() {
        int n = questions.size(), total = 0, hit = 0;
        for (int i = 0; i < n; i++) {
            int gi = goldGroup.get(questions.get(i));
            int finalI = i;
            boolean hasPartner = goldGroup.entrySet().stream()
                    .anyMatch(e -> e.getValue() == gi && !e.getKey().equals(questions.get(finalI)));
            if (!hasPartner) continue;
            int best = -1;
            for (int j = 0; j < n; j++) if (j != i && (best < 0 || score[i][j] > score[i][best])) best = j;
            total++;
            if (goldGroup.get(questions.get(best)) == gi) hit++;
            else System.out.println("  1등 오답: " + questions.get(i) + " → " + questions.get(best));
        }
        double accuracy = hit / (double) total;
        System.out.printf("[평가] 1등 후보 정답률 %.2f (%d/%d)%n", accuracy, hit, total);
        assertThat(accuracy).isGreaterThanOrEqualTo(BASELINE_TOP1);
    }

    static final double BASELINE_PRECISION = 0.84;   // 처음 잰 값 0.86
    static final double BASELINE_RECALL = 0.88;      // 처음 잰 값 0.90
    static final double BASELINE_TOP1 = 0.92;        // 처음 잰 값 0.94
}
