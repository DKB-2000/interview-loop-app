package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.auth.CurrentUserId;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "질문 기록", description = "면접에서 받은 질문, 내 답변, 자기 평가(1~5점)")
@RestController
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/interviews/{interviewId}/questions")
    public QuestionResponse create(@CurrentUserId Long userId, @PathVariable Long interviewId,
                                   @Valid @RequestBody QuestionCreateRequest request) {
        return QuestionResponse.from(questionService.create(userId, interviewId, request));
    }

    @GetMapping("/interviews/{interviewId}/questions")
    public List<QuestionResponse> findByInterview(@CurrentUserId Long userId, @PathVariable Long interviewId) {
        return questionService.findByInterview(userId, interviewId).stream()
                .map(QuestionResponse::from)
                .toList();
    }

    @GetMapping("/questions/{id}")
    public QuestionResponse findById(@CurrentUserId Long userId, @PathVariable Long id) {
        return QuestionResponse.from(questionService.findById(userId, id));
    }

    @PutMapping("/questions/{id}")
    public QuestionResponse update(@CurrentUserId Long userId, @PathVariable Long id,
                                   @Valid @RequestBody QuestionUpdateRequest request) {
        return QuestionResponse.from(questionService.update(userId, id, request));
    }

    @DeleteMapping("/questions/{id}")
    public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
        questionService.delete(userId, id);
    }
}