package com.dkb.interview_loop_app.embedding;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.nio.file.Path;

@ConfigurationProperties("embedding")
public record EmbeddingProperties(
        Path modelDir,
        @DefaultValue("128") int maxLength   // 모델이 학습한 최대 토큰 수 (sentence_bert_config.json)
) {}