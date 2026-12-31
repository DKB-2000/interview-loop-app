package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.auth.LoggedInUserConfig;
import com.dkb.interview_loop_app.auth.SecurityConfig;
import com.dkb.interview_loop_app.category.QuestionType;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RepeatedQuestionController.class)
@Import({SecurityConfig.class, LoggedInUserConfig.class})
class RepeatedQuestionControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RepeatedQuestionService repeatedQuestionService;

    @Test
    @DisplayName("minCount를 주지 않으면 2로 조회한다")
    void findRepeated_defaultMinCount() throws Exception {
        given(repeatedQuestionService.findRepeatedCategories(USER_ID, null, 2)).willReturn(List.of(
                new RepeatedCategoryResponse(1L, QuestionType.PERSONALITY, "자기소개", 4L, 3L, 2.5,
                        LocalDateTime.of(2026, 12, 19, 10, 0))));

        mockMvc.perform(get("/repeated-questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryName").value("자기소개"))
                .andExpect(jsonPath("$[0].questionCount").value(4))
                .andExpect(jsonPath("$[0].companyCount").value(3))
                .andExpect(jsonPath("$[0].lastAskedAt").value("2026-12-19T10:00:00"));
    }

    @Test
    @DisplayName("minCount가 0이면 400과 minCount 에러를 응답하고, Service는 호출하지 않는다")
    void findRepeated_invalidMinCount() throws Exception {
        mockMvc.perform(get("/repeated-questions").param("minCount", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.minCount").value("minCount는 1 이상입니다."));

        then(repeatedQuestionService).should(never()).findRepeatedCategories(any(), any(), anyInt());
    }
}