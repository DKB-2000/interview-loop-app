package com.dkb.interview_loop_app.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationIdOrderByInterviewedAtAsc(Long applicationId);

    Optional<Interview> findByIdAndApplicationId(Long id, Long applicationId);
}