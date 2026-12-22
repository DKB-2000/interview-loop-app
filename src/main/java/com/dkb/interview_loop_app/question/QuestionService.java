package com.dkb.interview_loop_app.question;

import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.interview.InterviewService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.category.CategoryService;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final InterviewService interviewService;
    private final CategoryService categoryService;
    private final ApplicationEventPublisher events;

    public QuestionService(QuestionRepository questionRepository, InterviewService interviewService,
                           CategoryService categoryService, ApplicationEventPublisher events) {
        this.questionRepository = questionRepository;
        this.interviewService = interviewService;
        this.categoryService = categoryService;
        this.events = events;
    }

    @Transactional
    public Question create(Long interviewId, QuestionCreateRequest request) {
        Interview interview = interviewService.findById(interviewId);           // 없으면 404
        Category category = categoryService.findById(request.categoryId());    // 없으면 404
        Question saved = questionRepository.save(request.toEntity(interview, category));
        events.publishEvent(new QuestionContentChangedEvent(saved.getId()));   // 커밋 후 임베딩 계산
        return saved;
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
        Category category = categoryService.findById(request.categoryId());
        boolean contentChanged = !question.getContent().equals(request.content());   // update 전에 비교
        question.update(category, request.content(), request.answer(), request.rating());
        if (contentChanged) {
            events.publishEvent(new QuestionContentChangedEvent(id));   // 점수·답변만 바뀌면 다시 계산하지 않음
        }
        return question;
    }

    @Transactional
    public void delete(Long id) {
        questionRepository.delete(findById(id));
    }
}