package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.interview.InterviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final InterviewService interviewService;

    public QuestionService(QuestionRepository questionRepository, InterviewService interviewService) {
        this.questionRepository = questionRepository;
        this.interviewService = interviewService;
    }

    @Transactional
    public Question create(Long interviewId, QuestionCreateRequest request) {
        Interview interview = interviewService.findById(interviewId);   // 없으면 404
        return questionRepository.save(request.toEntity(interview));
    }

    public List<Question> findByInterview(Long interviewId) {
        interviewService.findById(interviewId);   // 면접이 있는지 먼저 확인 (없으면 404)
        return questionRepository.findByInterviewIdOrderByIdAsc(interviewId);
    }

    public Question findById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new QuestionNotFoundException(id));
    }

    @Transactional
    public Question update(Long id, QuestionUpdateRequest request) {
        Question question = findById(id);
        question.update(request.content(), request.answer(), request.rating());
        return question;
    }

    @Transactional
    public void delete(Long id) {
        questionRepository.delete(findById(id));
    }
}