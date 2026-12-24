package com.dkb.interview_loop_app.embedding;

import java.util.List;

public record SimilarGroupDetailResponse(SimilarGroupResponse group, List<SimilarGroupMemberResponse> members) {}
