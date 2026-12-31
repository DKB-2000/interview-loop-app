package com.dkb.interview_loop_app.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationIdOrderByInterviewedAtAsc(Long applicationId);

    Optional<Interview> findByIdAndApplicationIdAndApplicationUserId(Long id, Long applicationId, Long userId);

    Optional<Interview> findByIdAndApplicationUserId(Long id, Long userId);
}