package com.dkb.interview_loop_app.embedding;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

// Spring 없이 사전만: 실제 concepts.yml을 읽는다
class ConceptDictionaryTest {

    ConceptDictionary dictionary = new ConceptDictionary(new SimilarityProperties(0.20, 0.25, 0.55, 10, 50, 0.15));

    @Test
    @DisplayName("다른 표현이라도 같은 개념으로 잡는다 (띄어쓰기·조사 무시)")
    void synonyms_mapToSameConcept() {
        assertThat(dictionary.conceptsOf("희망 연봉이 어떻게 되나요?")).contains("연봉");
        assertThat(dictionary.conceptsOf("원하시는 처우 수준을 말씀해 주세요.")).contains("연봉");
        assertThat(dictionary.conceptsOf("본인소개를 해 주세요")).contains("자기소개");
    }

    @Test
    @DisplayName("영어 표현은 단어 단위로만 잡는다 (Redis 안의 di는 DI가 아님)")
    void englishTerms_matchWholeWordsOnly() {
        assertThat(dictionary.conceptsOf("Redis를 써 본 적 있나요?")).contains("캐시").doesNotContain("DI");
        assertThat(dictionary.conceptsOf("Spring의 DI가 주는 장점은?")).contains("DI");
    }

    @Test
    @DisplayName("긴 표현을 먼저 찾고, 그 안의 짧은 표현은 다시 잡지 않는다")
    void longerTermWins() {
        // "싱글톤 패턴"(디자인패턴)을 먼저 찾아 지우므로, 그 안의 "싱글톤"(스프링빈)은 다시 걸리지 않는다
        assertThat(dictionary.conceptsOf("싱글톤 패턴을 설명해 주세요.")).containsExactly("디자인패턴");
        assertThat(dictionary.conceptsOf("스프링에서 싱글톤으로 관리되는 이유는?")).containsExactly("스프링빈");
    }

    @Test
    @DisplayName("같은 개념이면 +alpha, 반대 개념 쌍이면 -beta (반대 쌍은 주제도 달라 -gamma까지)")
    void adjust_sameAndOpposite() {
        assertThat(adjust("희망 연봉은?", "처우 수준은?")).isEqualTo(0.20);
        assertThat(adjust("본인의 강점은?", "본인의 단점은?")).isEqualTo(-0.25 - 0.15);
        assertThat(adjust("본인의 단점은?", "본인의 강점은?")).isEqualTo(-0.25 - 0.15);   // 순서 상관없음
    }

    @Test
    @DisplayName("두 질문 모두 개념이 있는데 겹치는 개념이 없으면 -gamma")
    void adjust_differentTopics() {
        assertThat(adjust("Spring AOP의 동작 원리는?", "Spring Bean의 생명주기는?")).isEqualTo(-0.15);
        assertThat(adjust("희망 연봉은?", "본인의 강점은?")).isEqualTo(-0.15);
    }

    @Test
    @DisplayName("같은 개념이 있어도 한쪽만 직무 개념이면 -gamma (DI의 장점 ≠ 본인의 강점)")
    void adjust_technicalVsPersonality() {
        assertThat(adjust("Spring의 DI가 주는 장점은?", "본인의 강점은?")).isCloseTo(0.20 - 0.15, within(1e-9));
    }

    @Test
    @DisplayName("한쪽이라도 개념이 없으면 주제 규칙을 적용하지 않음 (사전에 없는 표현일 수 있음)")
    void adjust_noConcepts() {
        assertThat(adjust("본인을 한 단어로 표현한다면?", "본인의 강점은?")).isEqualTo(0.0);
        assertThat(adjust("브라우저의 교차 출처 정책 문제는?", "CORS 에러는 왜 발생하나요?")).isEqualTo(0.0);
    }

    @Test
    @DisplayName("같은 길이 표현이 겹치면 한 글자 긴 표현이 이긴다 (직무를 선택한 > 선택한 이유)")
    void jobMotive_beatsApplicationMotive() {
        assertThat(dictionary.conceptsOf("이 직무를 선택한 이유가 뭔가요?")).containsExactly("직무동기");
    }

    private double adjust(String a, String b) {
        return dictionary.adjust(dictionary.conceptsOf(a), dictionary.conceptsOf(b));
    }
}
