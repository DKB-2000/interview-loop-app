package com.dkb.interview_loop_app.category;

import com.dkb.interview_loop_app.auth.CurrentUserId;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "질문 카테고리", description = "대분류(인성·직무·기타)별 중분류. 기본 제공 + 사용자 추가")
@RestController
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> findAll(@CurrentUserId Long userId, @RequestParam(required = false) QuestionType type) {
        return categoryService.findAll(userId, type).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @PostMapping("/categories")
    public CategoryResponse create(@CurrentUserId Long userId, @Valid @RequestBody CategoryCreateRequest request) {
        return CategoryResponse.from(categoryService.create(userId, request));
    }

    @PutMapping("/categories/{id}")
    public CategoryResponse rename(@CurrentUserId Long userId, @PathVariable Long id, @Valid @RequestBody CategoryUpdateRequest request) {
        return CategoryResponse.from(categoryService.rename(userId, id, request));
    }

    @DeleteMapping("/categories/{id}")
    public void delete(@CurrentUserId Long userId, @PathVariable Long id) {
        categoryService.delete(userId, id);
    }
}