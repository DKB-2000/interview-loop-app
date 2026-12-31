package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.auth.CurrentUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "비슷한 질문", description = "문장이 비슷한 다른 질문 후보 (같은 질문이 아닐 수도 있음)")
@RestController
public class SimilarGroupController {

    private final SimilarGroupService similarGroupService;

    public SimilarGroupController(SimilarGroupService similarGroupService) {
        this.similarGroupService = similarGroupService;
    }

    @Operation(summary = "비슷한 질문 묶음 목록",
            description = "문장이 비슷한 질문끼리 묶은 후보(2개 이상). 회사 많은 순 → 평균 점수 낮은 순 → 최근 순. "
                    + "groupId는 대표 질문 id이고, 질문이 바뀌어 다시 계산되면 바뀔 수 있음")
    @GetMapping("/similar-groups")
    public List<SimilarGroupResponse> findGroups(@CurrentUserId Long userId) {
        return similarGroupService.findGroups(userId);
    }

    @Operation(summary = "비슷한 질문 묶음 상세", description = "묶인 질문, 최근 면접 순. 묶음이 바뀌었으면 404")
    @GetMapping("/similar-groups/{groupId}")
    public SimilarGroupDetailResponse findGroup(@CurrentUserId Long userId, @PathVariable Long groupId) {
        return similarGroupService.findGroup(userId, groupId);
    }
}
