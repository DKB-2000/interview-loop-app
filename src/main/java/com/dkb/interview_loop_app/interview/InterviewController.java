package com.dkb.interview_loop_app.interview;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

@Tag(name = "면접 기록", description = "지원 내역에 속한 면접 기록")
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

    @GetMapping("/applications/{applicationId}/interviews/{interviewId}")
    public InterviewResponse findById(@PathVariable Long applicationId, @PathVariable Long interviewId) {
        return InterviewResponse.from(interviewService.findById(applicationId, interviewId));
    }

    @PutMapping("/applications/{applicationId}/interviews/{interviewId}")
    public InterviewResponse update(@PathVariable Long applicationId, @PathVariable Long interviewId,
                                    @Valid @RequestBody InterviewUpdateRequest request) {
        return InterviewResponse.from(interviewService.update(applicationId, interviewId, request));
    }

    @DeleteMapping("/applications/{applicationId}/interviews/{interviewId}")
    public void delete(@PathVariable Long applicationId, @PathVariable Long interviewId) {
        interviewService.delete(applicationId, interviewId);
    }
}