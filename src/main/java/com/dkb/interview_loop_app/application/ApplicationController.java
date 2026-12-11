package com.dkb.interview_loop_app.application;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }
    @PostMapping("/applications")
    public Application create(@RequestBody ApplicationCreateRequest request){
        return applicationService.create(request.toEntity());
    }

    @GetMapping("/applications")
    public List<Application> findAll(){
        return applicationService.findAll();
    }

    @GetMapping("/applications/{id}")
    public Application findById(@PathVariable Long id){
        return applicationService.findById(id);
    }

    @DeleteMapping("/applications/{id}")
    public void delete(@PathVariable Long id){
        applicationService.delete(id);
    }

    @PatchMapping("/applications/{id}/stage")
    public Application changeStage(@PathVariable Long id,
                                   @RequestBody ApplicationStageUpdateRequest request) {
        return applicationService.changeStage(id, request);
    }

    @PatchMapping("/applications/{id}/result")
    public Application changeResult(@PathVariable Long id,
                                   @RequestBody ApplicationResultUpdateRequest request) {
        return applicationService.changeResult(id, request);
    }

    @PutMapping("/applications/{id}")
    public Application update(@PathVariable Long id, @RequestBody ApplicationUpdateRequest request){
        return applicationService.update(id, request);
    }
}
