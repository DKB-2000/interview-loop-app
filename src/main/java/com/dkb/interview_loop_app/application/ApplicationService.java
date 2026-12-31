package com.dkb.interview_loop_app.application;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("createdAt", "updatedAt", "appliedAt", "deadline", "companyName");

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public ApplicationService(ApplicationRepository applicationRepository, UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Application create(Long userId, ApplicationCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));   // 탈퇴한 사용자
        return applicationRepository.save(request.toEntity(user));
    }

    public Page<Application> search(Long userId, ApplicationResult result, StageType stageType, Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                throw new InvalidSortPropertyException(order.getProperty());
            }
        });
        return applicationRepository.search(userId, result, stageType, pageable);
    }

    public Application findById(Long userId, Long id) {
        return applicationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApplicationNotFoundException(id));
    }
    @Transactional
    public void delete(Long userId, Long id) {
        applicationRepository.delete(findById(userId, id));
    }
    @Transactional
    public Application changeStage(Long userId, Long id, ApplicationStageUpdateRequest request){
        Application application = findById(userId, id);
        application.changeStage(request.stageType(), request.stageName());
        return application;
    }
    @Transactional
    public Application changeResult(Long userId, Long id, ApplicationResultUpdateRequest request){
        Application application = findById(userId, id);
        application.changeResult(request.result());
        return application;
    }
    @Transactional
    public Application update(Long userId, Long id, ApplicationUpdateRequest request){
        Application application = findById(userId, id);
        application.updateBasicInfo(request.companyName(),request.position(),request.source(),request.jobPostingUrl(),request.deadline(),request.appliedAt(),request.memo());
        return application;
    }
}
