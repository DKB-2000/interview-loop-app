package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.auth.LoggedInUserConfig;
import com.dkb.interview_loop_app.auth.SecurityConfig;
import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.question.QuestionNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static com.dkb.interview_loop_app.auth.LoggedInUserConfig.USER_ID;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SimilarQuestionController.class)
@Import({SecurityConfig.class, LoggedInUserConfig.class})
class SimilarQuestionControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SimilarQuestionService similarQuestionService;

    @Test
    @DisplayName("후보를 status와 함께 응답한다 (점수는 응답에 없음)")
    void findSimilar_ready() throws Exception {
        given(similarQuestionService.findSimilar(USER_ID, 1L)).willReturn(new SimilarQuestionsResponse(SimilarityStatus.READY,
                List.of(new SimilarQuestionItemResponse(22L, "원하시는 처우 수준을 말씀해 주세요.", 3,
                        QuestionType.ETC, "처우·연봉", 7L, 1, LocalDateTime.of(2026, 12, 16, 14, 0),
                        27L, "샘플페이", "서버 개발자"))));

        mockMvc.perform(get("/questions/1/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.items[0].questionId").value(22))
                .andExpect(jsonPath("$.items[0].companyName").value("샘플페이"))
                .andExpect(jsonPath("$.items[0].interviewedAt").value("2026-12-16T14:00:00"))
                .andExpect(jsonPath("$.items[0].score").doesNotExist());
    }

    @Test
    @DisplayName("벡터 계산 전이면 PENDING과 빈 목록")
    void findSimilar_pending() throws Exception {
        given(similarQuestionService.findSimilar(USER_ID, 1L)).willReturn(SimilarQuestionsResponse.pending());

        mockMvc.perform(get("/questions/1/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    @DisplayName("없는 질문이면 404")
    void findSimilar_notFound() throws Exception {
        given(similarQuestionService.findSimilar(USER_ID, 99L)).willThrow(new QuestionNotFoundException(99L));

        mockMvc.perform(get("/questions/99/similar"))
                .andExpect(status().isNotFound());
    }
}
