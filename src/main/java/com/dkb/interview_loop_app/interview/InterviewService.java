package com.dkb.interview_loop_app.interview;

import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.application.ApplicationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final ApplicationService applicationService;

    public InterviewService(InterviewRepository interviewRepository, ApplicationService applicationService) {
        this.interviewRepository = interviewRepository;
        this.applicationService = applicationService;
    }


    @Transactional
    public Interview create(Long applicationId, InterviewCreateRequest request) {
        Application application = applicationService.findById(applicationId);   // 없으면 404
        return interviewRepository.save(request.toEntity(application));
    }

    public List<Interview> findByApplication(Long applicationId) {
        applicationService.findById(applicationId);   // 지원 내역이 있는지 먼저 확인 (없으면 404)
        return interviewRepository.findByApplicationIdOrderByInterviewedAtAsc(applicationId);
    }

    public Interview findById(Long applicationId, Long interviewId) {
        return interviewRepository.findByIdAndApplicationId(interviewId, applicationId)
                .orElseThrow(() -> new InterviewNotFoundException(applicationId, interviewId));
    }

    public Interview findById(Long interviewId) {
        return interviewRepository.findById(interviewId)
                .orElseThrow(() -> new InterviewNotFoundException(interviewId));
    }

    @Transactional
    public Interview update(Long applicationId, Long interviewId, InterviewUpdateRequest request) {
        Interview interview = findById(applicationId, interviewId);
        interview.update(request.round(), request.format(), request.interviewedAt(), request.review());
        return interview;   // save() 없이 변경 감지로 UPDATE
    }

    @Transactional
    public void delete(Long applicationId, Long interviewId) {
        Interview interview = findById(applicationId, interviewId);
        interviewRepository.delete(interview);
    }
}