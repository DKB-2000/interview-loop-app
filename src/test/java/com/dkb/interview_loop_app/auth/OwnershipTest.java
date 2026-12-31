package com.dkb.interview_loop_app.auth;

import com.dkb.interview_loop_app.category.Category;
import com.dkb.interview_loop_app.category.QuestionType;
import com.dkb.interview_loop_app.embedding.QuestionEmbedding;
import com.dkb.interview_loop_app.embedding.QuestionEmbeddingRepository;
import org.springframework.transaction.support.TransactionTemplate;
import com.dkb.interview_loop_app.application.Application;
import com.dkb.interview_loop_app.application.ApplicationRepository;
import com.dkb.interview_loop_app.application.ApplicationResult;
import com.dkb.interview_loop_app.application.ApplicationSource;
import com.dkb.interview_loop_app.application.StageType;
import com.dkb.interview_loop_app.category.CategoryRepository;
import com.dkb.interview_loop_app.embedding.EmbeddingService;
import com.dkb.interview_loop_app.interview.Interview;
import com.dkb.interview_loop_app.interview.InterviewFormat;
import com.dkb.interview_loop_app.interview.InterviewRepository;
import com.dkb.interview_loop_app.question.Question;
import com.dkb.interview_loop_app.question.QuestionRepository;
import com.dkb.interview_loop_app.user.User;
import com.dkb.interview_loop_app.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 다른 사용자의 데이터는 읽을 수도 바꿀 수도 없는지, Controller부터 DB까지 확인
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OwnershipTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

    @MockitoBean
    EmbeddingService embeddingService;

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired InterviewRepository interviewRepository;
    @Autowired QuestionRepository questionRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired QuestionEmbeddingRepository embeddingRepository;
    @Autowired TransactionTemplate transaction;

    static final String APPLICATION_BODY = """
            {"companyName": "바뀐회사", "position": "백엔드", "source": "WANTED", "stageType": "OFFER", "result": "PASSED"}
            """;
    static final String INTERVIEW_BODY = """
            {"round": 9, "format": "VIDEO", "interviewedAt": "2026-12-20T10:00:00"}
            """;

    User owner;
    User other;
    Application application;
    Interview interview;
    Question question;
    Long categoryId;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(new User("owner@example.com", "hash"));
        other = userRepository.save(new User("other@example.com", "hash"));
        categoryId = categoryRepository.findAll().getFirst().getId();
        application = applicationRepository.save(new Application(owner, "새벽소프트", "백엔드 개발자",
                ApplicationSource.WANTED, null, null, null, StageType.APPLIED, null, null));
        interview = interviewRepository.save(new Interview(application, 1, InterviewFormat.VIDEO,
                LocalDateTime.of(2026, 12, 18, 14, 0), null));
        question = questionRepository.save(new Question(interview,
                categoryRepository.findById(categoryId).orElseThrow(), "1분 자기소개", null, 2));
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    // {a}, {i}, {q}는 주인의 지원 내역, 면접, 질문 id로 바뀐다
    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({
            "GET,    /applications/{a}",
            "PUT,    /applications/{a}",
            "PATCH,  /applications/{a}/stage",
            "PATCH,  /applications/{a}/result",
            "DELETE, /applications/{a}",
            "GET,    /applications/{a}/interviews",
            "POST,   /applications/{a}/interviews",
            "GET,    /applications/{a}/interviews/{i}",
            "PUT,    /applications/{a}/interviews/{i}",
            "DELETE, /applications/{a}/interviews/{i}",
            "GET,    /interviews/{i}/questions",
            "POST,   /interviews/{i}/questions",
            "GET,    /questions/{q}",
            "PUT,    /questions/{q}",
            "DELETE, /questions/{q}",
            "GET,    /questions/{q}/similar"
    })
    @DisplayName("다른 사용자의 데이터는 404이고 바뀌지 않는다. 주인은 쓸 수 있다")
    void otherUser_getsNotFound(String method, String path) throws Exception {
        send(other, method, path).andExpect(status().isNotFound());

        assertThat(applicationRepository.findById(application.getId()).orElseThrow())
                .extracting(Application::getCompanyName, Application::getStageType, Application::getResult)
                .containsExactly("새벽소프트", StageType.APPLIED, ApplicationResult.IN_PROGRESS);
        assertThat(interviewRepository.findAll()).singleElement().extracting(Interview::getRound).isEqualTo(1);
        assertThat(questionRepository.findAll()).singleElement()
                .extracting(Question::getContent).isEqualTo("1분 자기소개");

        send(owner, method, path).andExpect(status().isOk());   // 주소나 본문이 틀려서 404가 난 것이 아님을 확인
    }

    @Test
    @DisplayName("목록에는 내 지원 내역만 나온다")
    void list_onlyMine() throws Exception {
        send(other, "GET", "/applications").andExpect(jsonPath("$.totalElements").value(0));
        send(owner, "GET", "/applications").andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("새 지원 내역의 주인은 로그인한 사용자다")
    void create_ownedByLoggedInUser() throws Exception {
        mockMvc.perform(post("/applications").with(jwt().jwt(t -> t.subject(other.getId().toString())))
                .contentType(MediaType.APPLICATION_JSON).content(APPLICATION_BODY)).andExpect(status().isOk());
        send(other, "GET", "/applications").andExpect(jsonPath("$.totalElements").value(1));
        send(owner, "GET", "/applications").andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("토큰이 없으면 401")
    void withoutToken_unauthorized() throws Exception {
        mockMvc.perform(get("/applications")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("사용자를 지우면 지원 내역, 면접, 질문도 지워진다")
    void deletingUser_deletesData() {
        userRepository.deleteById(owner.getId());
        assertThat(applicationRepository.count()).isZero();
        assertThat(interviewRepository.count()).isZero();
        assertThat(questionRepository.count()).isZero();
    }

    @Test
    @DisplayName("직접 추가한 카테고리는 만든 사람만 보고 쓸 수 있고, 같은 이름은 사용자마다 만들 수 있다")
    void customCategory_onlyForOwner() throws Exception {
        Long id = categoryRepository.save(Category.custom(owner, QuestionType.JOB, "코딩 테스트")).getId();
        int builtInCount = (int) categoryRepository.count() - 1;

        sendJson(owner, "GET", "/categories", "").andExpect(jsonPath("$.length()").value(builtInCount + 1));
        sendJson(other, "GET", "/categories", "").andExpect(jsonPath("$.length()").value(builtInCount));

        String rename = """
                {"name": "바뀐 이름"}
                """;
        String questionBody = """
                {"categoryId": %d, "content": "질문", "rating": 3}
                """.formatted(id);
        Question othersQuestion = saveQuestion(other, "한낮랩스");
        sendJson(other, "PUT", "/categories/" + id, rename).andExpect(status().isNotFound());
        sendJson(other, "DELETE", "/categories/" + id, "").andExpect(status().isNotFound());
        sendJson(other, "GET", "/repeated-questions/" + id, "").andExpect(status().isNotFound());
        sendJson(other, "PUT", "/questions/" + othersQuestion.getId(), questionBody).andExpect(status().isNotFound());

        String sameName = """
                {"type": "JOB", "name": "코딩 테스트"}
                """;
        sendJson(other, "POST", "/categories", sameName).andExpect(status().isOk());
        sendJson(owner, "POST", "/categories", sameName).andExpect(status().isConflict());

        sendJson(owner, "PUT", "/categories/" + id, rename).andExpect(status().isOk());
        sendJson(owner, "DELETE", "/categories/" + id, "").andExpect(status().isOk());
    }

    @Test
    @DisplayName("반복 질문 집계에 다른 사용자의 질문이 섞이지 않는다")
    void repeatedQuestions_onlyMine() throws Exception {
        saveQuestion(other, "한낮랩스");
        sendJson(owner, "GET", "/repeated-questions?minCount=1", "")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].questionCount").value(1));
        sendJson(owner, "GET", "/repeated-questions?minCount=2", "").andExpect(jsonPath("$.length()").value(0));
        sendJson(owner, "GET", "/repeated-questions/" + categoryId, "").andExpect(jsonPath("$.length()").value(1));

        saveQuestion(owner, "파랑물류테크");   // 내 질문이 늘면 집계된다
        sendJson(owner, "GET", "/repeated-questions?minCount=2", "").andExpect(jsonPath("$[0].questionCount").value(2));
    }

    @Test
    @DisplayName("비슷한 질문과 묶음은 내 질문끼리만 비교한다")
    void similarQuestions_onlyMine() throws Exception {
        saveEmbedding(question);
        saveEmbedding(saveQuestion(other, "한낮랩스"));   // 벡터가 똑같아도 남의 질문
        String similar = "/questions/" + question.getId() + "/similar";
        sendJson(owner, "GET", similar, "")
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.items.length()").value(0));
        sendJson(owner, "GET", "/similar-groups", "").andExpect(jsonPath("$.length()").value(0));

        saveEmbedding(saveQuestion(owner, "파랑물류테크"));
        sendJson(owner, "GET", similar, "")
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].companyName").value("파랑물류테크"));
        sendJson(owner, "GET", "/similar-groups", "").andExpect(jsonPath("$[0].questionCount").value(2));
        sendJson(other, "GET", "/similar-groups", "").andExpect(jsonPath("$.length()").value(0));
        sendJson(owner, "GET", "/similar-groups/" + question.getId(), "").andExpect(status().isOk());
        sendJson(other, "GET", "/similar-groups/" + question.getId(), "").andExpect(status().isNotFound());
    }

    private Question saveQuestion(User user, String companyName) {
        Application saved = applicationRepository.save(new Application(user, companyName, "백엔드 개발자",
                ApplicationSource.WANTED, null, null, null, StageType.APPLIED, null, null));
        Interview savedInterview = interviewRepository.save(new Interview(saved, 1, InterviewFormat.VIDEO,
                LocalDateTime.of(2026, 12, 19, 14, 0), null));
        return questionRepository.save(new Question(savedInterview,
                categoryRepository.findById(categoryId).orElseThrow(), "1분 자기소개", null, 2));
    }

    private void saveEmbedding(Question target) {
        float[] vector = new float[EmbeddingService.DIMENSION];
        vector[0] = 1;
        transaction.executeWithoutResult(tx -> embeddingRepository.save(new QuestionEmbedding(
                questionRepository.findById(target.getId()).orElseThrow(), vector, EmbeddingService.MODEL)));
    }

    private ResultActions send(User user, String method, String path) throws Exception {
        String url = path.replace("{a}", application.getId().toString())
                .replace("{i}", interview.getId().toString())
                .replace("{q}", question.getId().toString());
        String body;
        if (path.contains("questions")) {
            body = """
                    {"categoryId": %d, "content": "바뀐 질문", "rating": 5}
                    """.formatted(categoryId);
        } else if (path.contains("/interviews")) {
            body = INTERVIEW_BODY;
        } else {
            body = APPLICATION_BODY;
        }
        return sendJson(user, method, url, body);
    }

    private ResultActions sendJson(User user, String method, String url, String body) throws Exception {
        return mockMvc.perform(request(HttpMethod.valueOf(method), url)
                .with(jwt().jwt(token -> token.subject(user.getId().toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
