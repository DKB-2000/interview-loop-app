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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@Testcontainers
class SimilarGroupServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

    @MockitoBean
    EmbeddingService embeddingService;

    @Autowired SimilarGroupService similarGroupService;
    @Autowired QuestionService questionService;
    @Autowired UserRepository userRepository;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired InterviewRepository interviewRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired QuestionEmbeddingRepository embeddingRepository;

    // 연봉 두 질문: 코사인 0.45 + 같은 개념(연봉) 0.20 = 0.65 → 묶임 (서로 다른 회사)
    static final String SALARY_1 = "희망 연봉이 어떻게 되나요?";
    static final String SALARY_2 = "원하시는 처우 수준을 말씀해 주세요.";
    // GC 두 질문: 코사인 0.80 + 0.20 → 묶임 (같은 회사)
    static final String GC_1 = "가비지 컬렉션은 어떻게 동작하나요?";
    static final String GC_2 = "JVM의 GC 원리를 설명해 보세요.";
    // 어디와도 코사인 0 → 혼자 (묶음에 안 나옴)
    static final String THREAD = "프로세스와 스레드의 차이는?";

    Long dawnInterviewId;    // 새벽소프트 12-10
    Long noonInterviewId;    // 한낮랩스 12-18
    Long categoryId;

    User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(new User("me@example.com", "hash"));
        given(embeddingService.embed(SALARY_1)).willReturn(vector(0, 1.0, 1, 0.0));
        given(embeddingService.embed(SALARY_2)).willReturn(vector(0, 0.45, 1, Math.sqrt(1 - 0.45 * 0.45)));
        given(embeddingService.embed(THREAD)).willReturn(vector(2, 1.0, 5, 0.0));
        given(embeddingService.embed(GC_1)).willReturn(vector(3, 1.0, 5, 0.0));
        given(embeddingService.embed(GC_2)).willReturn(vector(3, 0.8, 4, 0.6));

        dawnInterviewId = interview("새벽소프트", LocalDateTime.of(2026, 12, 10, 10, 0));
        noonInterviewId = interview("한낮랩스", LocalDateTime.of(2026, 12, 18, 14, 0));
        categoryId = categoryRepository.findAll().getFirst().getId();
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();   // 면접 → 질문 → 벡터까지 DB가 같이 지움
    }

    @Test
    @DisplayName("2개 이상 묶인 것만, 회사 많은 순으로 요약과 함께 준다")
    void findGroups_summariesInOrder() {
        Question salary1 = create(dawnInterviewId, SALARY_1, 2);
        create(noonInterviewId, SALARY_2, 4);
        create(dawnInterviewId, GC_1, 3);
        create(dawnInterviewId, GC_2, 3);
        create(dawnInterviewId, THREAD, 1);

        List<SimilarGroupResponse> groups = similarGroupService.findGroups(user.getId());

        assertThat(groups).hasSize(2);
        SimilarGroupResponse salary = groups.getFirst();   // 회사 2곳 → 1등
        assertThat(salary.groupId()).isEqualTo(salary1.getId());   // 둘이면 평균이 같아서 id 작은 쪽이 대표
        assertThat(salary.representativeContent()).isEqualTo(SALARY_1);
        assertThat(salary.questionCount()).isEqualTo(2);
        assertThat(salary.companyCount()).isEqualTo(2);
        assertThat(salary.averageRating()).isEqualTo(3.0);
        assertThat(salary.lastAskedAt()).isEqualTo(LocalDateTime.of(2026, 12, 18, 14, 0));
        assertThat(salary.categories()).hasSize(1);
        assertThat(groups.get(1).companyCount()).isEqualTo(1);
        assertThat(groups.get(1).representativeContent()).isIn(GC_1, GC_2);
    }

    @Test
    @DisplayName("묶음 상세는 묶인 질문을 최근 면접 순으로 준다")
    void findGroup_membersNewestFirst() {
        Question salary1 = create(dawnInterviewId, SALARY_1, 2);
        Question salary2 = create(noonInterviewId, SALARY_2, 4);

        SimilarGroupDetailResponse detail = similarGroupService.findGroup(user.getId(), salary1.getId());

        assertThat(detail.group().groupId()).isEqualTo(salary1.getId());
        assertThat(detail.members()).extracting(SimilarGroupMemberResponse::questionId)
                .containsExactly(salary2.getId(), salary1.getId());
        assertThat(detail.members().getFirst().companyName()).isEqualTo("한낮랩스");
    }

    @Test
    @DisplayName("대표가 아닌 질문 id나 없는 묶음이면 SimilarGroupNotFoundException")
    void findGroup_unknown_throws() {
        create(dawnInterviewId, SALARY_1, 2);
        Question salary2 = create(noonInterviewId, SALARY_2, 4);

        assertThatThrownBy(() -> similarGroupService.findGroup(user.getId(), salary2.getId()))
                .isInstanceOf(SimilarGroupNotFoundException.class);
        assertThatThrownBy(() -> similarGroupService.findGroup(user.getId(), 999_999L))
                .isInstanceOf(SimilarGroupNotFoundException.class);
    }

    @Test
    @DisplayName("질문이 없으면 빈 목록")
    void findGroups_empty() {
        assertThat(similarGroupService.findGroups(user.getId())).isEmpty();
    }

    private Long interview(String companyName, LocalDateTime at) {
        Application application = applicationRepository.save(new Application(user, companyName, "백엔드 개발자",
                ApplicationSource.WANTED, null, null, null, StageType.APPLIED, null, null));
        return interviewRepository.save(new Interview(application, 1, InterviewFormat.VIDEO, at, null)).getId();
    }

    private Question create(Long interviewId, String content, int rating) {
        Question question = questionService.create(user.getId(), interviewId, new QuestionCreateRequest(categoryId, content, null, rating));
        await().atMost(Duration.ofSeconds(5))
                .until(() -> embeddingRepository.findById(question.getId()).isPresent());
        return question;
    }

    // 두 축(i, j)에만 값이 있는 단위 벡터
    private static float[] vector(int i, double vi, int j, double vj) {
        float[] v = new float[EmbeddingService.DIMENSION];
        v[i] = (float) vi;
        v[j] = (float) vj;
        return v;
    }
}
