package com.dkb.interview_loop_app.embedding;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.*;
import java.util.regex.Pattern;

// 면접 질문 개념 사전 (resources/embedding/concepts.yml). 문장에서 개념을 찾아 점수를 보정한다
@Component
public class ConceptDictionary {

    private final List<Map.Entry<String, String>> koreanTerms = new ArrayList<>();    // (띄어쓰기 없앤 표현, 개념), 긴 표현부터
    private final List<Map.Entry<Pattern, String>> englishTerms = new ArrayList<>();  // (단어 경계 정규식, 개념)
    private final Set<Set<String>> opposites = new HashSet<>();                      // {강점, 약점} 같은 쌍

    public ConceptDictionary() {
        this(new ClassPathResource("embedding/concepts.yml"));
    }

    @SuppressWarnings("unchecked")
    ConceptDictionary(Resource resource) {   // 테스트에서 다른 사전을 넣을 수 있게
        Map<String, Object> yaml;
        try (InputStream in = resource.getInputStream()) {
            yaml = new Yaml().load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("개념 사전을 읽지 못했습니다: " + resource, e);
        }

        Map<String, List<Object>> concepts = (Map<String, List<Object>>) yaml.get("concepts");
        concepts.forEach((concept, terms) -> {
            for (Object term : terms) {
                String lower = String.valueOf(term).toLowerCase();   // YAML이 숫자로 읽는 표현도 문자열로
                if (isAscii(lower)) {
                    // 영어: 단어 단위 ("di"가 "redis" 안에서 걸리지 않게)
                    englishTerms.add(Map.entry(
                            Pattern.compile("(?<![a-z0-9])" + Pattern.quote(lower) + "(?![a-z0-9])"), concept));
                } else {
                    // 한국어: 띄어쓰기를 지우고 부분 문자열로 (조사가 붙어도 걸리게)
                    koreanTerms.add(Map.entry(lower.replace(" ", ""), concept));
                }
            }
        });
        koreanTerms.sort(Comparator.comparingInt((Map.Entry<String, String> e) -> e.getKey().length()).reversed());

        List<List<String>> pairs = (List<List<String>>) yaml.getOrDefault("opposites", List.of());
        for (List<String> pair : pairs) {
            opposites.add(Set.of(pair.get(0), pair.get(1)));   // 순서 상관없이 비교되게
        }
    }

    public Set<String> conceptsOf(String text) {
        Set<String> found = new HashSet<>();
        String lower = text.toLowerCase();
        for (Map.Entry<Pattern, String> term : englishTerms) {
            if (term.getKey().matcher(lower).find()) {
                found.add(term.getValue());
            }
        }
        String s = lower.replace(" ", "");
        for (Map.Entry<String, String> term : koreanTerms) {
            if (s.contains(term.getKey())) {
                found.add(term.getValue());
                s = s.replace(term.getKey(), "\0");   // 찾은 부분은 지워서 그 안의 짧은 표현이 다시 걸리지 않게
            }
        }
        return found;
    }

    // 같은 개념이 하나라도 있으면 +alpha, 반대 쌍이 있으면 -beta
    public double adjust(Set<String> a, Set<String> b, double alpha, double beta) {
        boolean same = !Collections.disjoint(a, b);
        boolean opposite = opposites.stream().anyMatch(pair -> {
            Iterator<String> it = pair.iterator();
            String x = it.next(), y = it.next();
            return (a.contains(x) && b.contains(y)) || (a.contains(y) && b.contains(x));
        });
        return (same ? alpha : 0) - (opposite ? beta : 0);
    }

    private static boolean isAscii(String s) {
        return s.chars().allMatch(c -> c < 128);
    }
}
