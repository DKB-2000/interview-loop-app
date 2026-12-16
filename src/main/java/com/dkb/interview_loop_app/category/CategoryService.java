package com.dkb.interview_loop_app.category;

import com.dkb.interview_loop_app.question.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    // 대분류 순서(인성 → 직무 → 기타), 기본 제공 먼저, 그다음 만든 순서
    private static final Comparator<Category> DISPLAY_ORDER =
            Comparator.comparing(Category::getType)
                    .thenComparing(Category::isBuiltIn, Comparator.reverseOrder())
                    .thenComparing(Category::getId);

    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;

    public CategoryService(CategoryRepository categoryRepository, QuestionRepository questionRepository) {
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
    }

    public List<Category> findAll(QuestionType type) {
        return categoryRepository.findAll().stream()
                .filter(category -> type == null || category.getType() == type)
                .sorted(DISPLAY_ORDER)
                .toList();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Transactional
    public Category create(CategoryCreateRequest request) {
        String name = request.name().strip();
        checkDuplicate(request.type(), name);
        return categoryRepository.save(Category.custom(request.type(), name));
    }

    @Transactional
    public Category rename(Long id, CategoryUpdateRequest request) {
        Category category = findById(id);
        String name = request.name().strip();
        if (!category.getName().equals(name)) {
            checkDuplicate(category.getType(), name);
        }
        category.rename(name);   // 기본 카테고리면 409
        return category;
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        if (category.isBuiltIn()) {
            throw new IllegalStateException("기본 카테고리는 삭제할 수 없습니다.");
        }
        if (questionRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("이 카테고리를 쓰는 질문이 있어 삭제할 수 없습니다.");
        }
        categoryRepository.delete(category);
    }

    private void checkDuplicate(QuestionType type, String name) {
        if (categoryRepository.existsByTypeAndName(type, name)) {
            throw new IllegalStateException("같은 대분류에 이미 있는 이름입니다: " + name);
        }
    }
}
