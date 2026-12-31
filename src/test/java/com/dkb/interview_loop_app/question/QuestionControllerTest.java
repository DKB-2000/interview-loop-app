package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.auth.LoggedInUserConfig;
import com.dkb.interview_loop_app.auth.SecurityConfig;
import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.application.ApplicationSource;
import com.dkb.interview_loop_app.application.StageType;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.interview.InterviewFormat;
import com.dkb.interview_loop_app.interview.InterviewNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static com.dkb.interview_loop_app.auth.LoggedInUserConfig.USER_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.category.QuestionType;


@WebMvcTest(QuestionController.class)
@Import({SecurityConfig.class, LoggedInUserConfig.class})
class QuestionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    QuestionService questionService;


    @Test
    @DisplayName("자기 평가가 6점이고 질문이 비어 있으면 400과 필드 에러 2개를 응답하고, Service는 호출하지 않는다")
    void create_invalid() throws Exception {
        // given
        String body = """
                {"content": " ", "rating": 6}
                """;

        // when & then
        mockMvc.perform(post("/interviews/1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.content").value("질문을 입력하세요."))
                .andExpect(jsonPath("$.errors.rating").value("자기 평가는 1~5점입니다."));

        then(questionService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("없는 면접에 질문을 등록하면 404를 응답한다")
    void create_interviewNotFound() throws Exception {
        // given
        given(questionService.create(eq(USER_ID), eq(999L), any()))
                .willThrow(new InterviewNotFoundException(999L));
        String body = """
                {"categoryId": 1, "content": "자기소개 해주세요", "rating": 3}
                """;

        // when & then
        mockMvc.perform(post("/interviews/999/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("면접 기록이 없습니다. id=999"));
    }

    @Test
    @DisplayName("질문 단건 조회에 성공하면 200과 응답 필드를 돌려준다")
    void findById_success() throws Exception {
        // given
        Application application = new Application(new User("me@example.com", "hash"), "테스트회사", "백엔드 개발자", ApplicationSource.WANTED,
                null, null, null, StageType.PRACTICAL_INTERVIEW, null, null);
        Interview interview = new Interview(application, 1, InterviewFormat.VIDEO,
                LocalDateTime.of(2026, 12, 20, 14, 0), null);
        ReflectionTestUtils.setField(interview, "id", 5L);

        Category category = Category.builtIn(QuestionType.PERSONALITY, "자기소개");
        ReflectionTestUtils.setField(category, "id", 1L);

        Question question = new Question(interview, category, "자기소개 해주세요", "저는...", 2);
        ReflectionTestUtils.setField(question, "id", 10L);

        given(questionService.findById(USER_ID, 10L)).willReturn(question);

        // when & then
        mockMvc.perform(get("/questions/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.interviewId").value(5))
                .andExpect(jsonPath("$.content").value("자기소개 해주세요"))
                .andExpect(jsonPath("$.rating").value(2));
    }

}
