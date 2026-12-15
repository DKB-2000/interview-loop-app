package com.dkb.interview_loop_app.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ApplicationService {
    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public Application create(Application application){
        return applicationRepository.save(application);
    }

    public List<Application> findAll(){
        return applicationRepository.findAll();
    }

    public Application findById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(id));
    }
    @Transactional
    public void delete(Long id){
        findById(id);
        applicationRepository.deleteById(id);
    }
    @Transactional
    public Application changeStage(Long id, ApplicationStageUpdateRequest request){
        Application application = findById(id);
        application.changeStage(request.stageType(), request.stageName());
        return application;
    }
    @Transactional
    public Application changeResult(Long id, ApplicationResultUpdateRequest request){
        Application application = findById(id);
        application.changeResult(request.result());
        return application;
    }
    @Transactional
    public Application update(Long id, ApplicationUpdateRequest request){
        Application application = findById(id);
        application.updateBasicInfo(request.companyName(),request.position(),request.source(),request.jobPostingUrl(),request.deadline(),request.appliedAt(),request.memo());
        return application;
    }
}
