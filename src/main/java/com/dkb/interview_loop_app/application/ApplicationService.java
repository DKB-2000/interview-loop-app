package com.dkb.interview_loop_app.application;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {
    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public Application create(Application application){
        return applicationRepository.save(application);
    }

    public List<Application> findAll(){
        return applicationRepository.findAll();
    }

    public Application findById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("지원 내역이 없습니다. id=" + id));
    }

    public void delete(Long id){
        findById(id);
        applicationRepository.deleteById(id);
    }
}
