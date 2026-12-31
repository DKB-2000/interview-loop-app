package com.dkb.interview_loop_app.embedding;

import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.user.UserRepository;
import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.application.ApplicationRepository;
import com.dkb.interview_loop_app.application.ApplicationSource;
import com.dkb.interview_loop_app.application.StageType;
import com.dkb.interview_loop_app.category.CategoryRepository;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.interview.InterviewFormat;
import com.dkb.interview_loop_app.interview.InterviewRepository;
import com.dkb.interview_loop_app.question.Question;
import com.dkb.interview_loop_app.question.QuestionCreateRequest;
import com.dkb.interview_loop_app.question.QuestionNotFoundException;
import com.dkb.interview_loop_app.question.QuestionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@Testcontainers
class SimilarQuestionServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

    // 가짜 모델: 질문 내용마다 기준 질문과의 코사인 값을 정해 둔 벡터를 돌려준다
    @MockitoBean
    EmbeddingService embeddingService;

    @Autowired SimilarQuestionService similarQuestionService;
    @Autowired QuestionService questionService;
    @Autowired UserRepository userRepository;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired InterviewRepository interviewRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired QuestionEmbeddingRepository embeddingRepository;

    static final String TARGET = "희망 연봉이 어떻게 되나요?";
    static final String SALARY = "원하시는 처우 수준을 말씀해 주세요.";   // 코사인 0.45 + 같은 개념(연봉) 0.20 = 0.65
    static final String PLAIN = "본인을 한 단어로 표현한다면?";          // 코사인 0.60, 개념 없음 → 보정 없음 = 0.60
    static final String GC = "가비지 컬렉션은 어떻게 동작하나요?";       // 코사인 0.30 → 기준값 0.55 미만

    Long interviewId;
    Long categoryId;

    User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(new User("me@example.com", "hash"));
        given(embeddingService.embed(TARGET)).willReturn(vectorWithCosine(1.0));
        given(embeddingService.embed(SALARY)).willReturn(vectorWithCosine(0.45));
        given(embeddingService.embed(PLAIN)).willReturn(vectorWithCosine(0.60));
        given(embeddingService.embed(GC)).willReturn(vectorWithCosine(0.30));

        Application application = applicationRepository.save(new Application(user, "새벽소프트", "백엔드 개발자",
                ApplicationSource.WANTED, null, null, null, StageType.APPLIED, null, null));
        interviewId = interviewRepository.save(new Interview(application, 1, InterviewFormat.VIDEO,
                LocalDateTime.of(2026, 12, 18, 14, 0), null)).getId();
        categoryId = categoryRepository.findAll().getFirst().getId();
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();   // DB가 면접 → 질문 → 벡터까지 같이 지움 (ON DELETE CASCADE)
    }

    @Test
    @DisplayName("사전으로 보정한 점수 순으로, 기준값 이상인 후보만 회사·면접 정보와 함께 준다")
    void findSimilar_ranksByAdjustedScore() {
        Question target = createAndWaitForEmbedding(TARGET);
        Question salary = createAndWaitForEmbedding(SALARY);
        Question plain = createAndWaitForEmbedding(PLAIN);
        createAndWaitForEmbedding(GC);

        SimilarQuestionsResponse response = similarQuestionService.findSimilar(user.getId(), target.getId());

        assertThat(response.status()).isEqualTo(SimilarityStatus.READY);
        // 코사인만 보면 개념 없는 질문(0.60)가 처우(0.45)보다 앞이지만, 같은 개념 보정으로 처우가 1등
        assertThat(response.items()).extracting(SimilarQuestionItemResponse::questionId)
                .containsExactly(salary.getId(), plain.getId());
        SimilarQuestionItemResponse first = response.items().getFirst();
        assertThat(first.companyName()).isEqualTo("새벽소프트");
        assertThat(first.round()).isEqualTo(1);
        assertThat(first.categoryName()).isNotBlank();
        assertThat(first.questionType()).isNotNull();
    }

    @Test
    @DisplayName("다른 질문이 없으면 READY와 빈 목록")
    void findSimilar_noOtherQuestions_readyAndEmpty() {
        Question target = createAndWaitForEmbedding(TARGET);

        SimilarQuestionsResponse response = similarQuestionService.findSimilar(user.getId(), target.getId());

        assertThat(response.status()).isEqualTo(SimilarityStatus.READY);
        assertThat(response.items()).isEmpty();
    }

    @Test
    @DisplayName("벡터 계산이 아직 안 됐으면 PENDING")
    void findSimilar_noEmbedding_pending() {
        String content = "계산이 실패하는 질문";
        given(embeddingService.embed(content)).willThrow(new IllegalStateException("모델 오류"));
        Question question = questionService.create(user.getId(), interviewId, new QuestionCreateRequest(categoryId, content, null, 3));

        SimilarQuestionsResponse response = similarQuestionService.findSimilar(user.getId(), question.getId());

        assertThat(response.status()).isEqualTo(SimilarityStatus.PENDING);
        assertThat(response.items()).isEmpty();
    }

    @Test
    @DisplayName("다른 모델로 만든 벡터만 있으면 PENDING (옛 벡터와 섞어 비교하지 않음)")
    void findSimilar_oldModelEmbedding_pending() {
        Question target = createAndWaitForEmbedding(TARGET);
        QuestionEmbedding embedding = embeddingRepository.findById(target.getId()).orElseThrow();
        embedding.update(embedding.getEmbedding(), "old-model");
        embeddingRepository.save(embedding);

        assertThat(similarQuestionService.findSimilar(user.getId(), target.getId()).status()).isEqualTo(SimilarityStatus.PENDING);
    }

    @Test
    @DisplayName("없는 질문이면 QuestionNotFoundException (컨트롤러에서 404)")
    void findSimilar_unknownQuestion_throws() {
        assertThatThrownBy(() -> similarQuestionService.findSimilar(user.getId(), 999_999L))
                .isInstanceOf(QuestionNotFoundException.class);
    }

    private Question createAndWaitForEmbedding(String content) {
        Question question = questionService.create(user.getId(), interviewId, new QuestionCreateRequest(categoryId, content, null, 3));
        await().atMost(Duration.ofSeconds(5))
                .until(() -> embeddingRepository.findById(question.getId()).isPresent());
        return question;
    }

    // 기준 질문 벡터 (1, 0, 0, ...)과의 코사인이 cos가 되는 단위 벡터 (cos, sin, 0, ...)
    private static float[] vectorWithCosine(double cos) {
        float[] v = new float[EmbeddingService.DIMENSION];
        v[0] = (float) cos;
        v[1] = (float) Math.sqrt(1 - cos * cos);
        return v;
    }
}
