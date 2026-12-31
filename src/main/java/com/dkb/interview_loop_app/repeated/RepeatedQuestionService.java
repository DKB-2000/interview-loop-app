package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.category.CategoryService;
import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.question.Question;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RepeatedQuestionService {
    private final RepeatedQuestionRepository repeatedQuestionRepository;
    private final CategoryService categoryService;

    public RepeatedQuestionService(RepeatedQuestionRepository repeatedQuestionRepository,
                                   CategoryService categoryService) {
        this.repeatedQuestionRepository = repeatedQuestionRepository;
        this.categoryService = categoryService;
    }

    public List<RepeatedCategoryResponse> findRepeatedCategories(Long userId, QuestionType type, int minCount) {
        return repeatedQuestionRepository.findRepeatedCategories(userId, type, minCount);
    }

    public List<Question> findByCategory(Long userId, Long categoryId) {
        categoryService.findById(userId, categoryId);   // 없는 카테고리면 404
        return repeatedQuestionRepository.findByCategoryIdAndInterviewApplicationUserIdOrderByInterviewInterviewedAtDesc(categoryId, userId);
    }
}