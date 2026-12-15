package com.dkb.interview_loop_app.interview;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class InterviewController {
    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/applications/{applicationId}/interviews")
    public InterviewResponse create(@PathVariable Long applicationId,
                                    @Valid @RequestBody InterviewCreateRequest request) {
        return InterviewResponse.from(interviewService.create(applicationId, request));
    }

    @GetMapping("/applications/{applicationId}/interviews")
    public List<InterviewResponse> findByApplication(@PathVariable Long applicationId) {
        return interviewService.findByApplication(applicationId).stream()
                .map(InterviewResponse::from)
                .toList();
    }
}