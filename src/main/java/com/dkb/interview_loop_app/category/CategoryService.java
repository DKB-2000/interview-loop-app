package com.dkb.interview_loop_app.category;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, QuestionRepository questionRepository,
                           UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    public List<Category> findAll(Long userId, QuestionType type) {
        return categoryRepository.findVisible(userId).stream()
                .filter(category -> type == null || category.getType() == type)
                .sorted(DISPLAY_ORDER)
                .toList();
    }

    public Category findById(Long userId, Long id) {
        return categoryRepository.findVisibleById(userId, id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Transactional
    public Category create(Long userId, CategoryCreateRequest request) {
        String name = request.name().strip();
        checkDuplicate(userId, request.type(), name);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));   // 탈퇴한 사용자
        return categoryRepository.save(Category.custom(user, request.type(), name));
    }

    @Transactional
    public Category rename(Long userId, Long id, CategoryUpdateRequest request) {
        Category category = findById(userId, id);
        String name = request.name().strip();
        if (!category.getName().equals(name)) {
            checkDuplicate(userId, category.getType(), name);
        }
        category.rename(name);   // 기본 카테고리면 409
        return category;
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Category category = findById(userId, id);
        if (category.isBuiltIn()) {
            throw new IllegalStateException("기본 카테고리는 삭제할 수 없습니다.");
        }
        if (questionRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("이 카테고리를 쓰는 질문이 있어 삭제할 수 없습니다.");
        }
        categoryRepository.delete(category);
    }

    private void checkDuplicate(Long userId, QuestionType type, String name) {
        if (categoryRepository.existsVisible(userId, type, name)) {
            throw new IllegalStateException("같은 대분류에 이미 있는 이름입니다: " + name);
        }
    }
}
