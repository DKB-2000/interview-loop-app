package com.dkb.interview_loop_app.embedding;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

// Spring 없이 사전만: 실제 concepts.yml을 읽는다
class ConceptDictionaryTest {

    ConceptDictionary dictionary = new ConceptDictionary();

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
    @DisplayName("같은 개념이면 +alpha, 반대 개념 쌍이면 -beta, 둘 다 아니면 0")
    void adjust() {
        Set<String> salary = dictionary.conceptsOf("희망 연봉은?");
        Set<String> strength = dictionary.conceptsOf("본인의 강점은?");
        Set<String> weakness = dictionary.conceptsOf("본인의 단점은?");

        assertThat(dictionary.adjust(salary, dictionary.conceptsOf("처우 수준은?"), 0.20, 0.15)).isEqualTo(0.20);
        assertThat(dictionary.adjust(strength, weakness, 0.20, 0.15)).isEqualTo(-0.15);
        assertThat(dictionary.adjust(weakness, strength, 0.20, 0.15)).isEqualTo(-0.15);   // 순서 상관없음
        assertThat(dictionary.adjust(salary, strength, 0.20, 0.15)).isEqualTo(0.0);
    }
}
