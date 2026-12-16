package com.dkb.interview_loop_app.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI interviewLoopOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Interview Loop API")
                        .description("지원 내역과 면접 기록을 관리하는 API")
                        .version("v1"));
    }
}
