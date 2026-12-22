package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.question.QuestionContentChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
public class QuestionEmbeddingListener {

    private static final Logger log = LoggerFactory.getLogger(QuestionEmbeddingListener.class);

    private final QuestionEmbeddingService questionEmbeddingService;
    private final QuestionEmbeddingRepository embeddingRepository;

    public QuestionEmbeddingListener(QuestionEmbeddingService questionEmbeddingService,
                                     QuestionEmbeddingRepository embeddingRepository) {
        this.questionEmbeddingService = questionEmbeddingService;
        this.embeddingRepository = embeddingRepository;
    }

    // 질문 저장 트랜잭션이 "커밋된 뒤에" 다른 스레드에서 실행 (롤백되면 실행되지 않음)
    @Async
    @TransactionalEventListener   // 기본 phase = AFTER_COMMIT
    public void onContentChanged(QuestionContentChangedEvent event) {
        try {
            questionEmbeddingService.refresh(event.questionId());
        } catch (RuntimeException e) {
            // 실패해도 질문은 이미 저장됨. 다음 서버 시작 때 backfill이 채운다
            log.warn("임베딩 계산 실패: questionId={}", event.questionId(), e);
        }
    }

    // 서버가 요청을 받을 준비가 끝난 뒤 한 번: 빠진 벡터 채우기 (기동을 막지 않게 비동기)
    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void backfill() {
        List<Long> questionIds = embeddingRepository.findQuestionIdsNeedingEmbedding(EmbeddingService.MODEL);
        int failed = 0;
        for (Long questionId : questionIds) {
            try {
                questionEmbeddingService.refresh(questionId);
            } catch (RuntimeException e) {
                failed++;
                log.warn("임베딩 보충 실패: questionId={}", questionId, e);
            }
        }
        log.info("임베딩 보충: {}건 (실패 {}건)", questionIds.size(), failed);
    }
}
