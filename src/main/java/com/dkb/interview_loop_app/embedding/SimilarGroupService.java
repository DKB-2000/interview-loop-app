package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.question.Question;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// 비슷한 질문 묶음. 저장하지 않고 요청 때마다 계산한다 (한 사람의 질문은 수백 개 수준이라 수 ms)
@Service
@Transactional(readOnly = true)
public class SimilarGroupService {

    private final QuestionEmbeddingRepository embeddingRepository;
    private final ConceptDictionary dictionary;
    private final SimilarityProperties props;

    public SimilarGroupService(QuestionEmbeddingRepository embeddingRepository, ConceptDictionary dictionary,
                               SimilarityProperties props) {
        this.embeddingRepository = embeddingRepository;
        this.dictionary = dictionary;
        this.props = props;
    }

    public List<SimilarGroupResponse> findGroups(Long userId) {
        return computeGroups(userId).stream().map(Group::summary).toList();
    }

    public SimilarGroupDetailResponse findGroup(Long userId, Long groupId) {
        Group group = computeGroups(userId).stream()
                .filter(g -> g.representative().getId().equals(groupId))
                .findFirst()
                .orElseThrow(() -> new SimilarGroupNotFoundException(groupId));
        List<SimilarGroupMemberResponse> members = group.questions().stream()
                .sorted(Comparator.comparing((Question q) -> q.getInterview().getInterviewedAt()).reversed()
                        .thenComparing(Question::getId))
                .map(SimilarGroupMemberResponse::from)
                .toList();
        return new SimilarGroupDetailResponse(group.summary(), members);
    }

    private record Group(Question representative, List<Question> questions) {

        SimilarGroupResponse summary() {
            // 카테고리: 많이 나온 순 (같으면 먼저 나온 순)
            Map<SimilarGroupCategory, Long> counts = questions.stream()
                    .map(q -> new SimilarGroupCategory(q.getCategory().getType(), q.getCategory().getName()))
                    .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
            List<SimilarGroupCategory> categories = counts.entrySet().stream()
                    .sorted(Map.Entry.<SimilarGroupCategory, Long>comparingByValue().reversed())
                    .map(Map.Entry::getKey)
                    .toList();

            long companyCount = questions.stream()
                    .map(q -> q.getInterview().getApplication().getCompanyName())
                    .distinct().count();
            OptionalDouble average = questions.stream()
                    .map(Question::getRating).filter(Objects::nonNull)
                    .mapToInt(Integer::intValue).average();
            LocalDateTime lastAskedAt = questions.stream()
                    .map(q -> q.getInterview().getInterviewedAt())
                    .max(Comparator.naturalOrder()).orElse(null);

            return new SimilarGroupResponse(representative.getId(), representative.getContent(), categories,
                    questions.size(), companyCount, average.isPresent() ? average.getAsDouble() : null, lastAskedAt);
        }
    }

    private List<Group> computeGroups(Long userId) {
        List<QuestionEmbedding> all = embeddingRepository.findAllByModelAndQuestionInterviewApplicationUserId(EmbeddingService.MODEL, userId);
        int n = all.size();
        List<Set<String>> concepts = all.stream()
                .map(e -> dictionary.conceptsOf(e.getQuestion().getContent())).toList();

        // ① 모든 쌍의 점수 = 내적(벡터가 정규화돼 있어 코사인과 같음) + 사전 보정
        double[][] score = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double s = dot(all.get(i).getEmbedding(), all.get(j).getEmbedding())
                        + dictionary.adjust(concepts.get(i), concepts.get(j));
                score[i][j] = s;
                score[j][i] = s;
            }
        }

        List<Group> groups = new ArrayList<>();
        for (List<Integer> indexes : SimilarGroupCalculator.group(score, props.threshold())) {
            // ② 대표 = 묶음 안 다른 질문들과의 평균 점수가 가장 큰 질문 (같으면 id 작은 쪽)
            Comparator<Integer> centrality = Comparator.comparingDouble((Integer i) -> indexes.stream()
                            .filter(j -> !j.equals(i)).mapToDouble(j -> score[i][j]).average().orElse(0))
                    .reversed()
                    .thenComparing(i -> all.get(i).getQuestionId());
            int representative = indexes.stream().min(centrality).orElseThrow();
            groups.add(new Group(all.get(representative).getQuestion(),
                    indexes.stream().map(i -> all.get(i).getQuestion()).toList()));
        }

        // ③ 회사 많은 순 → 평균 점수 낮은 순(점수 없으면 뒤) → 최근 순 (반복 질문 카테고리와 같은 규칙)
        Comparator<SimilarGroupResponse> bySummary = Comparator
                .comparingLong(SimilarGroupResponse::companyCount).reversed()
                .thenComparing(SimilarGroupResponse::averageRating, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(SimilarGroupResponse::lastAskedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        Comparator<Group> order = Comparator.comparing(Group::summary, bySummary);
        return groups.stream().sorted(order).toList();
    }

    private static double dot(float[] a, float[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) sum += a[i] * b[i];
        return sum;
    }
}
