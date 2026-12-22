package com.dkb.interview_loop_app.embedding;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class EmbeddingServiceTest {

    static final Path MODEL_DIR = Path.of("models/ko-sroberta-multitask");
    static EmbeddingService service;

    @BeforeAll
    static void setUp() throws Exception {
        assumeTrue(Files.exists(MODEL_DIR.resolve("model.onnx")), "모델 파일 없음 → 건너뜀");
        service = new EmbeddingService(new EmbeddingProperties(MODEL_DIR, 128));
    }

    @AfterAll
    static void tearDown() throws Exception {
        if (service != null) service.close();
    }

    static double cos(float[] a, float[] b) {
        double d = 0;
        for (int i = 0; i < a.length; i++) d += a[i] * b[i];
        return d;   // 둘 다 길이 1이라 내적 = 코사인
    }

    @Test
    @DisplayName("768차원이고 길이가 1로 정규화된 벡터를 돌려준다")
    void embed_returns768NormalizedVector() {
        float[] v = service.embed("자기소개 부탁드립니다.");

        assertThat(v).hasSize(EmbeddingService.DIMENSION);
        assertThat(Math.sqrt(cos(v, v))).isCloseTo(1.0, within(1e-4));
    }

    @Test
    @DisplayName("뜻이 같은 질문이 관련 없는 질문보다 유사도가 높다")
    void similarQuestions_scoreHigherThanUnrelated() {
        float[] salary = service.embed("희망 연봉이 어떻게 되나요?");
        float[] compensation = service.embed("원하시는 처우 수준을 말씀해 주세요.");
        float[] process = service.embed("프로세스와 스레드의 차이는?");

        double similar = cos(salary, compensation);
        double unrelated = cos(salary, process);

        assertThat(similar).isGreaterThan(unrelated);
        assertThat(similar - unrelated).isGreaterThan(0.2);   // 시험값 0.680 vs 0.310
    }

    @Test
    @DisplayName("최대 토큰 수보다 긴 문장도 잘라서 처리한다")
    void longText_isTruncatedNotFailing() {
        float[] v = service.embed("질문 ".repeat(1000));

        assertThat(v).hasSize(EmbeddingService.DIMENSION);
        assertThat(Math.sqrt(cos(v, v))).isCloseTo(1.0, within(1e-4));
    }
}