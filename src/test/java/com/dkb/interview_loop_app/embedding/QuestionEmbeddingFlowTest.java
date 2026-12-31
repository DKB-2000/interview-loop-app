package com.dkb.interview_loop_app.embedding;

import org.junit.jupiter.api.AfterEach;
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
import com.dkb.interview_loop_app.question.QuestionService;
import com.dkb.interview_loop_app.question.QuestionUpdateRequest;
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
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

// 이벤트 → 커밋 → 비동기 계산이 맞물리는지 보려면 서버 전체를 띄워야 한다
@SpringBootTest
@Testcontainers
class QuestionEmbeddingFlowTest {

    // 이 클래스 전용 빈 DB (로컬 DB에는 데이터가 남지 않음)
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

    // 실제 모델 대신 가짜: 모델 파일 없이도 돌고, 몇 번 어떤 내용으로 불렸는지 확인할 수 있다
    @MockitoBean
    EmbeddingService embeddingService;

    @Autowired QuestionService questionService;
    @Autowired UserRepository userRepository;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired InterviewRepository interviewRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired QuestionEmbeddingRepository embeddingRepository;

    static final float[] VECTOR = unitVector();

    Long interviewId;
    Long categoryId;

    User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(new User("me@example.com", "hash"));
        given(embeddingService.embed(anyString())).willReturn(VECTOR);

        Application application = applicationRepository.save(new Application(user, "새벽소프트", "백엔드 개발자",
                ApplicationSource.WANTED, null, null, null, StageType.APPLIED, null, null));
        interviewId = interviewRepository.save(new Interview(application, 1, InterviewFormat.VIDEO,
                LocalDateTime.of(2026, 12, 18, 14, 0), null)).getId();
        categoryId = categoryRepository.findAll().getFirst().getId();   // 서버 시작 때 들어간 기본 카테고리
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();   // 지원 내역 → 면접 → 질문 → 벡터까지 DB가 같이 지움
    }

    @Test
    @DisplayName("질문을 등록하면 커밋 뒤에 벡터가 저장된다")
    void create_savesEmbeddingAfterCommit() {
        Question question = createQuestion("1분 자기소개 부탁드립니다.");

        await().atMost(Duration.ofSeconds(5))
                .until(() -> embeddingRepository.findById(question.getId()).isPresent());

        QuestionEmbedding saved = embeddingRepository.findById(question.getId()).orElseThrow();
        assertThat(saved.getEmbedding()).containsExactly(VECTOR);
        assertThat(saved.getModel()).isEqualTo(EmbeddingService.MODEL);
        verify(embeddingService).embed("1분 자기소개 부탁드립니다.");
    }

    @Test
    @DisplayName("질문 내용을 바꾸면 새 내용으로 벡터를 다시 계산한다")
    void update_contentChanged_reembeds() {
        Question question = createQuestionAndWaitForEmbedding("이직 사유가 무엇인가요?");

        questionService.update(user.getId(), question.getId(),
                new QuestionUpdateRequest(categoryId, "현재 회사를 떠나려는 이유는?", null, 3));

        verify(embeddingService, timeout(5000)).embed("현재 회사를 떠나려는 이유는?");
    }

    @Test
    @DisplayName("점수만 바꾸면 벡터를 다시 계산하지 않는다")
    void update_ratingOnly_doesNotReembed() {
        Question question = createQuestionAndWaitForEmbedding("지원 동기를 말씀해 주세요.");
        clearInvocations(embeddingService);   // 등록 때의 호출은 지우고 수정 이후만 센다

        questionService.update(user.getId(), question.getId(),
                new QuestionUpdateRequest(categoryId, "지원 동기를 말씀해 주세요.", "답변 추가", 5));

        verify(embeddingService, after(1000).never()).embed(anyString());
    }

    private Question createQuestion(String content) {
        return questionService.create(user.getId(), interviewId, new QuestionCreateRequest(categoryId, content, null, 3));
    }

    private Question createQuestionAndWaitForEmbedding(String content) {
        Question question = createQuestion(content);
        await().atMost(Duration.ofSeconds(5))
                .until(() -> embeddingRepository.findById(question.getId()).isPresent());
        return question;
    }

    private static float[] unitVector() {
        float[] v = new float[EmbeddingService.DIMENSION];
        v[0] = 1;
        return v;
    }
}
