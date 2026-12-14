package com.dkb.interview_loop_app.application;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }
    @PostMapping("/applications")
    public ApplicationResponse create(@Valid @RequestBody ApplicationCreateRequest request){
        return ApplicationResponse.from(applicationService.create(request.toEntity()));
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> findAll() {
        return applicationService.findAll().stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    @GetMapping("/applications/{id}")
    public ApplicationResponse findById(@PathVariable Long id) {
        return ApplicationResponse.from(applicationService.findById(id));
    }

    @DeleteMapping("/applications/{id}")
    public void delete(@PathVariable Long id){
        applicationService.delete(id);
    }

    @PatchMapping("/applications/{id}/stage")
    public ApplicationResponse changeStage(@PathVariable Long id,
                                   @Valid @RequestBody ApplicationStageUpdateRequest request) {
        return ApplicationResponse.from(applicationService.changeStage(id,request));
    }

    @PatchMapping("/applications/{id}/result")
    public ApplicationResponse changeResult(@PathVariable Long id,
                                    @Valid @RequestBody ApplicationResultUpdateRequest request) {
        return ApplicationResponse.from(applicationService.changeResult(id,request));
    }

    @PutMapping("/applications/{id}")
    public ApplicationResponse update(@PathVariable Long id, @Valid @RequestBody ApplicationUpdateRequest request){
        return ApplicationResponse.from(applicationService.update(id,request));
    }
}
