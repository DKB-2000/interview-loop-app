package com.dkb.interview_loop_app.repeated;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.application.ApplicationSource;
import com.dkb.interview_loop_app.application.StageType;
import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.interview.InterviewFormat;
import com.dkb.interview_loop_app.question.Question;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
class RepeatedQuestionRepositoryTest {

    // 테스트용 빈 DB. 로컬과 같은 pgvector 이미지를 쓴다
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

    @Autowired
    RepeatedQuestionRepository repeatedQuestionRepository;

    @Autowired
    EntityManager em;

    @BeforeEach
    void setUp() {
        Category sameCompanyOnly = persist(Category.custom(QuestionType.PERSONALITY, "협업 경험"));   // 한 회사에서만 2번
        Category twoCompanies = persist(Category.custom(QuestionType.JOB, "전문 지식"));             // 두 회사에서 1번씩

        Interview companyA = interviewAt("새벽소프트");
        Interview companyB = interviewAt("파랑물류테크");

        persist(new Question(companyA, sameCompanyOnly, "갈등을 해결한 경험은?", null, 3));
        persist(new Question(companyA, sameCompanyOnly, "협업에서 맡은 역할은?", null, 4));
        persist(new Question(companyA, twoCompanies, "인덱스 동작 원리는?", null, 2));
        persist(new Question(companyB, twoCompanies, "트랜잭션 격리 수준은?", null, 3));

        // DB에 쓰고 영속성 컨텍스트를 비워서, 조회가 캐시가 아닌 실제 쿼리를 거치게 한다
        em.flush();
        em.clear();
    }

    @Test
    @DisplayName("minCount=2면 회사 2곳 이상에서 받은 카테고리만 나온다 (한 회사에서 2번은 제외)")
    void minCount2_countsCompaniesNotQuestions() {
        List<RepeatedCategoryResponse> result = repeatedQuestionRepository.findRepeatedCategories(null, 2);

        assertThat(result)
                .extracting(RepeatedCategoryResponse::categoryName)
                .containsExactly("전문 지식");
    }

    @Test
    @DisplayName("minCount=1이면 모든 카테고리가 나오고, 회사 수와 질문 수를 따로 센다")
    void minCount1_returnsAllWithCounts() {
        List<RepeatedCategoryResponse> result = repeatedQuestionRepository.findRepeatedCategories(null, 1);

        RepeatedCategoryResponse collaboration = result.stream()
                .filter(r -> r.categoryName().equals("협업 경험"))
                .findFirst().orElseThrow();
        assertThat(collaboration.questionCount()).isEqualTo(2L);
        assertThat(collaboration.companyCount()).isEqualTo(1L);
    }

    private User user;

    private Interview interviewAt(String companyName) {
        if (user == null) {
            user = persist(new User("me@example.com", "hash"));
        }
        Application application = persist(new Application(user, companyName, "백엔드 개발자", ApplicationSource.WANTED,
                null, null, null, StageType.APPLIED, null, null));
        return persist(new Interview(application, 1, InterviewFormat.VIDEO,
                LocalDateTime.of(2026, 12, 18, 14, 0), null));
    }

    private <T> T persist(T entity) {
        em.persist(entity);
        return entity;
    }
}
