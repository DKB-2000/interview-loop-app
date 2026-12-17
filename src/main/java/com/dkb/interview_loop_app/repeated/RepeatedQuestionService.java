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

    public List<RepeatedCategoryResponse> findRepeatedCategories(QuestionType type, int minCount) {
        return repeatedQuestionRepository.findRepeatedCategories(type, minCount);
    }

    public List<Question> findByCategory(Long categoryId) {
        categoryService.findById(categoryId);   // 없는 카테고리면 404
        return repeatedQuestionRepository.findByCategoryIdOrderByInterviewInterviewedAtDesc(categoryId);
    }
}