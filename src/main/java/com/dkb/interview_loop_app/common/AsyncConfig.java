package com.dkb.interview_loop_app.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// @Async 메서드를 별도 스레드에서 실행하게 켠다 (스레드 풀은 Spring Boot 기본값 사용)
@Configuration
@EnableAsync
public class AsyncConfig {
}
