package com.dkb.interview_loop_app.interview;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.auth.LoggedInUserConfig;
import com.dkb.interview_loop_app.auth.SecurityConfig;
import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.application.ApplicationSource;
import com.dkb.interview_loop_app.application.StageType;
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

@WebMvcTest(InterviewController.class)
@Import({SecurityConfig.class, LoggedInUserConfig.class})
class InterviewControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    InterviewService interviewService;

    @Test
    @DisplayName("다른 지원 내역의 면접을 조회하면 404를 응답한다")
    void findById_notFound() throws Exception {
        // given
        given(interviewService.findById(USER_ID, 999L, 1L))
                .willThrow(new InterviewNotFoundException(999L, 1L));

        // when & then
        mockMvc.perform(get("/applications/999/interviews/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("면접 기록이 없습니다. applicationId=999, interviewId=1"));
    }

    @Test
    @DisplayName("차수가 0이면 400과 필드 에러를 응답하고, Service는 호출하지 않는다")
    void update_invalidRound() throws Exception {
        // given
        String body = """
                {"round": 0, "format": "ONSITE", "interviewedAt": "2026-12-21T10:00:00"}
                """;

        // when & then
        mockMvc.perform(put("/applications/1/interviews/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.round").value("면접 차수는 1 이상이어야 합니다."));

        then(interviewService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("수정에 성공하면 200과 바뀐 값을 응답한다")
    void update_success() throws Exception {
        // given
        Application application = new Application(new User("me@example.com", "hash"), "테스트회사", "백엔드 개발자", ApplicationSource.WANTED,
                null, null, null, StageType.PRACTICAL_INTERVIEW, null, null);
        ReflectionTestUtils.setField(application, "id", 1L);

        Interview interview = new Interview(application, 2, InterviewFormat.ONSITE,
                LocalDateTime.of(2026, 12, 21, 10, 0), "수정한 후기");
        ReflectionTestUtils.setField(interview, "id", 10L);

        given(interviewService.update(eq(USER_ID), eq(1L), eq(10L), any())).willReturn(interview);

        String body = """
                {"round": 2, "format": "ONSITE", "interviewedAt": "2026-12-21T10:00:00", "review": "수정한 후기"}
                """;

        // when & then
        mockMvc.perform(put("/applications/1/interviews/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.applicationId").value(1))
                .andExpect(jsonPath("$.round").value(2))
                .andExpect(jsonPath("$.format").value("ONSITE"))
                .andExpect(jsonPath("$.review").value("수정한 후기"));
    }
}
