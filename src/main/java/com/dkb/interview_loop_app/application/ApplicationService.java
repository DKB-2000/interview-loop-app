package com.dkb.interview_loop_app.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("createdAt", "updatedAt", "appliedAt", "deadline", "companyName");

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public Application create(Application application){
        return applicationRepository.save(application);
    }

    public Page<Application> search(ApplicationResult result, StageType stageType, Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                throw new InvalidSortPropertyException(order.getProperty());
            }
        });
        return applicationRepository.search(result, stageType, pageable);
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
