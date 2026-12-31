package com.dkb.interview_loop_app.embedding;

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
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SimilarGroupController.class)
@Import({SecurityConfig.class, LoggedInUserConfig.class})
class SimilarGroupControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SimilarGroupService similarGroupService;

    static final SimilarGroupResponse GROUP = new SimilarGroupResponse(22L, "희망 연봉이 어떻게 되나요?",
            List.of(new SimilarGroupCategory(QuestionType.ETC, "처우·연봉")), 3, 2L, 2.3,
            LocalDateTime.of(2026, 12, 20, 10, 0));

    @Test
    @DisplayName("묶음 목록")
    void findGroups() throws Exception {
        given(similarGroupService.findGroups(USER_ID)).willReturn(List.of(GROUP));

        mockMvc.perform(get("/similar-groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].groupId").value(22))
                .andExpect(jsonPath("$[0].categories[0].categoryName").value("처우·연봉"))
                .andExpect(jsonPath("$[0].companyCount").value(2))
                .andExpect(jsonPath("$[0].lastAskedAt").value("2026-12-20T10:00:00"));
    }

    @Test
    @DisplayName("묶음 상세")
    void findGroup() throws Exception {
        given(similarGroupService.findGroup(USER_ID, 22L)).willReturn(new SimilarGroupDetailResponse(GROUP, List.of(
                new SimilarGroupMemberResponse(22L, "희망 연봉이 어떻게 되나요?", "4천 정도", 2,
                        QuestionType.ETC, "처우·연봉", 7L, 1, LocalDateTime.of(2026, 12, 20, 10, 0),
                        3L, "새벽소프트", "백엔드 개발자"))));

        mockMvc.perform(get("/similar-groups/22"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.group.questionCount").value(3))
                .andExpect(jsonPath("$.members[0].answer").value("4천 정도"))
                .andExpect(jsonPath("$.members[0].companyName").value("새벽소프트"));
    }

    @Test
    @DisplayName("묶음이 없으면 404")
    void findGroup_notFound() throws Exception {
        given(similarGroupService.findGroup(USER_ID, 99L)).willThrow(new SimilarGroupNotFoundException(99L));

        mockMvc.perform(get("/similar-groups/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("비슷한 질문 묶음을 찾을 수 없습니다. id=99"));
    }
}
