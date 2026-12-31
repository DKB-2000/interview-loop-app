package com.dkb.interview_loop_app.application;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.auth.LoggedInUserConfig;
import com.dkb.interview_loop_app.auth.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;
import static com.dkb.interview_loop_app.auth.LoggedInUserConfig.USER_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(ApplicationController.class)
@Import({SecurityConfig.class, LoggedInUserConfig.class})
class ApplicationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ApplicationService applicationService;

    @Test
    @DisplayName("없는 id를 조회하면 404를 응답한다")
    void findById_notFound() throws Exception {
        // given
        given(applicationService.findById(USER_ID, 999L))
                .willThrow(new ApplicationNotFoundException(999L));

        // when & then
        mockMvc.perform(get("/applications/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("지원 내역이 없습니다. id=999"));
    }

    @Test
    @DisplayName("회사명이 비어 있으면 400과 필드별 에러를 응답하고, Service는 호출하지 않는다")
    void create_blankCompanyName() throws Exception {
        // given
        String body = """
                {"companyName": "", "position": "백엔드 개발자", "stageType": "APPLIED"}
                """;

        // when & then
        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.companyName").value("회사명은 필수입니다."))
                .andExpect(jsonPath("$.errors.source").exists());

        then(applicationService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("단건 조회에 성공하면 200과 응답 필드를 돌려준다")
    void findById_success() throws Exception {
        // given
        Application application = new Application(new User("me@example.com", "hash"), "테스트회사", "백엔드 개발자", ApplicationSource.WANTED,
                null, null, null, StageType.APPLIED, "서류 제출", null);
        given(applicationService.findById(USER_ID, 1L)).willReturn(application);
        ReflectionTestUtils.setField(application, "id", 1L);
        // when & then
        mockMvc.perform(get("/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.companyName").value("테스트회사"))
                .andExpect(jsonPath("$.position").value("백엔드 개발자"))
                .andExpect(jsonPath("$.result").value("IN_PROGRESS"));
    }

    @Test
    @DisplayName("합격한 지원 내역의 단계를 바꾸면 409를 응답한다")
    void changeStage_afterFinalized_conflict() throws Exception {
        // given
        given(applicationService.changeStage(eq(USER_ID), eq(1L), any()))
                .willThrow(new IllegalStateException("현재 결과=PASSED"));
        String body = """
                {"stageType": "OFFER", "stageName": "처우 협의"}
                """;

        // when & then
        mockMvc.perform(patch("/applications/1/stage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("단계 이름이 100자를 넘으면 400을 응답한다")
    void changeStage_stageNameTooLong_badRequest() throws Exception {
        // given
        String body = """
                {"stageType": "OFFER", "stageName": "%s"}
                """.formatted("가".repeat(101));

        // when & then
        mockMvc.perform(patch("/applications/1/stage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("enum 값이 틀리면 400을 응답한다")
    void create_invalidEnum() throws Exception {
        // given
        String body = """
                {"companyName": "테스트회사", "position": "백엔드 개발자", "source": "wanted", "stageType": "APPLIED"}
                """;

        // when & then
        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("회사명이 100자를 넘으면 400과 회사명 에러를 응답하고, Service는 호출하지 않는다")
    void create_companyNameTooLong() throws Exception {
        // given
        String body = """
            {"companyName": "%s", "position": "백엔드 개발자", "source": "WANTED", "stageType": "APPLIED"}
            """.formatted("가".repeat(101));

        // when & then
        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.companyName").value("회사명은 100자 이하로 입력하세요"));

        then(applicationService).shouldHaveNoInteractions();
    }
}