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
}