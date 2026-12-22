package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.question.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuestionEmbeddingService {

    private final QuestionRepository questionRepository;
    private final QuestionEmbeddingRepository embeddingRepository;
    private final EmbeddingService embeddingService;

    public QuestionEmbeddingService(QuestionRepository questionRepository,
                                    QuestionEmbeddingRepository embeddingRepository,
                                    EmbeddingService embeddingService) {
        this.questionRepository = questionRepository;
        this.embeddingRepository = embeddingRepository;
        this.embeddingService = embeddingService;
    }

    // 질문의 현재 내용으로 벡터를 계산해 저장한다. 이미 있으면 교체, 질문이 그새 지워졌으면 아무것도 안 함
    @Transactional
    public void refresh(Long questionId) {
        questionRepository.findById(questionId).ifPresent(question -> {
            float[] vector = embeddingService.embed(question.getContent());
            embeddingRepository.findById(questionId).ifPresentOrElse(
                    existing -> existing.update(vector, EmbeddingService.MODEL),   // 변경 감지로 UPDATE
                    () -> embeddingRepository.save(new QuestionEmbedding(question, vector, EmbeddingService.MODEL)));
        });
    }
}
