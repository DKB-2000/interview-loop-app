package com.dkb.interview_loop_app.application;

import java.time.LocalDate;

public record ApplicationUpdateRequest(
        String companyName,
        String position,
        ApplicationSource source,
        String jobPostingUrl,
        LocalDate deadline ,
        LocalDate appliedAt,
        String memo
) {

}
