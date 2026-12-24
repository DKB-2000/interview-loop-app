package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.question.Question;
import com.dkb.interview_loop_app.question.QuestionRepository;
import com.dkb.interview_loop_app.question.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SimilarQuestionService {

    private final QuestionService questionService;
    private final QuestionRepository questionRepository;
    private final QuestionEmbeddingRepository embeddingRepository;
    private final ConceptDictionary dictionary;
    private final SimilarityProperties props;

    public SimilarQuestionService(QuestionService questionService, QuestionRepository questionRepository,
                                  QuestionEmbeddingRepository embeddingRepository, ConceptDictionary dictionary,
                                  SimilarityProperties props) {
        this.questionService = questionService;
        this.questionRepository = questionRepository;
        this.embeddingRepository = embeddingRepository;
        this.dictionary = dictionary;
        this.props = props;
    }

    public SimilarQuestionsResponse findSimilar(Long questionId) {
        Question target = questionService.findById(questionId);   // 1. 없으면 404

        // 2. 벡터가 없거나 다른 모델로 만든 벡터면 아직 비교할 수 없음 (옛 벡터와 섞으면 점수가 의미 없음)
        boolean ready = embeddingRepository.findById(questionId)
                .map(e -> e.getModel().equals(EmbeddingService.MODEL))
                .orElse(false);
        if (!ready) {
            return SimilarQuestionsResponse.pending();
        }

        // 3. 코사인 유사도 상위 후보를 넉넉히
        List<SimilarQuestion> candidates = embeddingRepository.findMostSimilar(questionId, props.candidatePool());
        // 4. 후보 질문을 회사·면접·카테고리와 함께 쿼리 1번으로
        Map<Long, Question> byId = questionRepository.findByIdIn(
                        candidates.stream().map(SimilarQuestion::getQuestionId).toList())
                .stream().collect(Collectors.toMap(Question::getId, Function.identity()));

        // 5~6. 사전으로 보정한 점수 → 기준값 이상 → 점수순 → 최대 limit개
        Set<String> targetConcepts = dictionary.conceptsOf(target.getContent());
        record Scored(Question question, double score) {}
        List<SimilarQuestionItemResponse> items = candidates.stream()
                .map(c -> {
                    Question question = byId.get(c.getQuestionId());
                    if (question == null) {
                        return null;   // 그새 지워진 질문
                    }
                    double score = c.getSimilarity() + dictionary.adjust(
                            targetConcepts, dictionary.conceptsOf(question.getContent()), props.alpha(), props.beta());
                    return new Scored(question, score);
                })
                .filter(Objects::nonNull)
                .filter(s -> s.score() >= props.threshold())
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(props.limit())
                .map(s -> SimilarQuestionItemResponse.from(s.question()))
                .toList();

        return new SimilarQuestionsResponse(SimilarityStatus.READY, items);
    }
}
