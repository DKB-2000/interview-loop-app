package com.dkb.interview_loop_app.category;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // 기본 제공 + 내가 만든 것
    @Query("select c from Category c where c.user is null or c.user.id = :userId")
    List<Category> findVisible(@Param("userId") Long userId);

    @Query("select c from Category c where c.id = :id and (c.user is null or c.user.id = :userId)")
    Optional<Category> findVisibleById(@Param("userId") Long userId, @Param("id") Long id);

    @Query("""
            select count(c) > 0 from Category c
            where c.type = :type and c.name = :name and (c.user is null or c.user.id = :userId)
            """)
    boolean existsVisible(@Param("userId") Long userId, @Param("type") QuestionType type, @Param("name") String name);

    // 서버 시작 때 기본 카테고리가 있는지 확인
    boolean existsByTypeAndNameAndUserIsNull(QuestionType type, String name);
}