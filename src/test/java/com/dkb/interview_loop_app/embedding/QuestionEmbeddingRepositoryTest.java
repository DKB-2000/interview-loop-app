package com.dkb.interview_loop_app.embedding;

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
import static org.assertj.core.api.Assertions.within;

@DataJpaTest
@Testcontainers
class QuestionEmbeddingRepositoryTest {

    // 테스트용 빈 DB. 로컬과 같은 pgvector 이미지를 쓴다
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

    @Autowired
    QuestionEmbeddingRepository repository;

    @Autowired
    EntityManager em;

    // 실제 모델 대신 방향을 직접 정한 가짜 벡터: 결과를 정확히 예상할 수 있다
    static final float[] BASE = vector(0, 1, 0f);       // 기준
    static final float[] NEAR = vector(0, 1, 0.3f);     // 기준과 가까움 (유사도 1/√1.09 ≈ 0.958)
    static final float[] FAR = vector(5, 6, 0f);        // 기준과 완전히 다른 방향 (유사도 0)

    Question base;
    Question near;
    Question far;

    @BeforeEach
    void setUp() {
        Interview interview = interviewAt("새벽소프트");
        Category category = persist(Category.custom(QuestionType.ETC, "처우 질문"));

        base = persist(new Question(interview, category, "희망 연봉이 어떻게 되나요?", null, 3));
        near = persist(new Question(interview, category, "원하시는 처우 수준을 말씀해 주세요.", null, 3));
        far = persist(new Question(interview, category, "프로세스와 스레드의 차이는?", null, 3));

        repository.save(new QuestionEmbedding(base, BASE, EmbeddingService.MODEL));
        repository.save(new QuestionEmbedding(near, NEAR, EmbeddingService.MODEL));
        repository.save(new QuestionEmbedding(far, FAR, EmbeddingService.MODEL));

        // DB에 쓰고 영속성 컨텍스트를 비워서, 조회가 캐시가 아닌 실제 쿼리를 거치게 한다
        em.flush();
        em.clear();
    }

    @Test
    @DisplayName("저장한 벡터를 질문 id로 다시 읽으면 같은 값이 나온다")
    void save_and_findById_keepsVector() {
        QuestionEmbedding found = repository.findById(base.getId()).orElseThrow();

        assertThat(found.getEmbedding()).hasSize(EmbeddingService.DIMENSION).containsExactly(BASE);
        assertThat(found.getModel()).isEqualTo(EmbeddingService.MODEL);
    }

    @Test
    @DisplayName("비슷한 질문을 유사도 높은 순으로 돌려주고, 자기 자신은 빠진다")
    void findMostSimilar_ordersBySimilarity() {
        List<SimilarQuestion> result = repository.findMostSimilar(base.getId(), 5);

        assertThat(result)
                .extracting(SimilarQuestion::getQuestionId)
                .containsExactly(near.getId(), far.getId());
        assertThat(result.get(0).getSimilarity()).isCloseTo(0.958, within(0.001));
        assertThat(result.get(1).getSimilarity()).isCloseTo(0.0, within(0.001));
    }

    @Test
    @DisplayName("질문을 지우면 DB가 벡터도 함께 지운다 (on delete cascade)")
    void deletingQuestion_deletesEmbedding() {
        em.remove(em.find(Question.class, base.getId()));
        em.flush();
        em.clear();

        assertThat(repository.findById(base.getId())).isEmpty();
        assertThat(repository.findMostSimilar(near.getId(), 5))
                .extracting(SimilarQuestion::getQuestionId)
                .containsExactly(far.getId());
    }

    // 768칸 중 index 칸에 1, near 칸에 weight를 넣고 길이 1로 맞춘 벡터
    static float[] vector(int index, int near, float weight) {
        float[] v = new float[EmbeddingService.DIMENSION];
        v[index] = 1;
        v[near] = weight;
        double norm = Math.sqrt(1 + weight * weight);
        for (int i = 0; i < v.length; i++) {
            v[i] /= (float) norm;
        }
        return v;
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
