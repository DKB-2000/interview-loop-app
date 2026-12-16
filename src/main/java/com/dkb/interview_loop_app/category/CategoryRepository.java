package com.dkb.interview_loop_app.category;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByTypeAndName(QuestionType type, String name);
}