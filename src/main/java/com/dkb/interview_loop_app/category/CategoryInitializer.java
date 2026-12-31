package com.dkb.interview_loop_app.category;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

// 서버가 시작될 때 한 번 실행: 기본 카테고리 중 DB에 없는 것만 넣는다
@Component
public class CategoryInitializer implements ApplicationRunner {
    private static final Map<QuestionType, List<String>> DEFAULTS = Map.of(
            QuestionType.PERSONALITY, List.of("자기소개", "지원 동기", "성격·장단점", "협업·갈등",
                    "실패·극복 경험", "가치관·커리어 목표", "이직 사유"),
            QuestionType.JOB, List.of("직무 이해", "경력·프로젝트 경험", "전문 지식",
                    "문제 해결 사례", "성과·기여", "업무 방식"),
            QuestionType.ETC, List.of("처우·연봉", "근무 조건·입사 가능일", "회사·산업 관심", "역질문")
    );

    private final CategoryRepository categoryRepository;

    public CategoryInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (QuestionType type : QuestionType.values()) {
            for (String name : DEFAULTS.get(type)) {
                if (!categoryRepository.existsByTypeAndNameAndUserIsNull(type, name)) {
                    categoryRepository.save(Category.builtIn(type, name));
                }
            }
        }
    }
}