# Learning Log

매주 "무엇을 했고, 왜 그렇게 했나"를 기록한다.

---

## 0주차 (2026-12-09) — 주제 선정, 프로젝트 생성, 첫 API

### 왜 이 주제인가

처음 주제는 구독·고정지출 관리 앱이었는데, 두 가지 이유로 바꿨다.

- **자동 추적이 불가능**: 구독을 자동으로 추적하려면 결제 내역(마이데이터·오픈뱅킹)이 필요하다. 이건 금융위원회 허가를 받은 사업자만 쓸 수 있다. 결국 직접 입력하는 앱이 되고, 시중 앱과 다를 게 없다.
- **차별점을 말할 수 없음**: "니즈가 있고, 시중 앱과는 이 부분이 다르다"라고 근거를 들어 말할 수 있는 주제를 원했다.

그래서 직접 겪고 있는 문제인 **이직 준비**로 바꿨다.

- 잡플래닛 2025 이직 난이도 설문(이직 시도 직장인 654명): **31곳 이상 지원 22.6%**, 이직자가 가장 힘든 단계로 꼽은 것은 **면접(29.8%)**
- 지원 현황 관리 도구는 이미 있다(사람인·원티드는 자기 플랫폼만, Huntr·Teal은 해외용, 국내 개인 개발 앱도 있음). AI 모의면접 앱도 많다.
- 그런데 **실제로 본 면접을 기록하고, 여러 회사에서 반복된 질문·약점을 모아 다음 면접 준비로 잇는 도구**는 찾기 어려웠다. 이걸 차별점으로 삼는다.

### 기술 결정

| 결정 | 이유 |
|---|---|
| Spring Boot 4.2.0 | start.spring.io의 현재 안정 버전. 강의·블로그는 3.x가 많아 starter 이름 등이 다를 수 있음 |
| Gradle - Groovy, Java 21, Jar | 내장 Tomcat으로 jar 하나를 실행하는 방식. 나중에 Docker 이미지로 만들기 쉬움 |
| 의존성은 Web·Validation·Lombok·DevTools만 | JPA·PostgreSQL을 지금 넣으면 DB 설정이 없어 기동 실패. Security를 지금 넣으면 모든 API가 401로 막힘. 필요한 주차에 하나씩 추가한다 |

### 트러블슈팅

**1. Spring Boot 프로젝트 대신 빈 프로젝트가 생성됨**
- 증상: 폴더에 `.idea`만 있고 `build.gradle`, `src`가 없음. `.idea/misc.xml`의 출력 폴더가 `out/`(IntelliJ 일반 Java 프로젝트 형태)
- 원인: New Project에서 Spring Boot 생성기가 아닌 일반 Java 프로젝트로 만들어짐
- 해결: start.spring.io에서 zip을 받아 기존 폴더(`.git` 유지)에 풀고, `build.gradle`을 IntelliJ에서 "Open as Project"로 열었다. 이미 push한 커밋 위에 새 커밋을 쌓으면 되므로 force push는 필요 없었다.

**2. 의존성이 빠져 서버가 뜨지 않음**
- 증상: `dependencies`에 `spring-boot-starter`만 있음. 실행하면 `Tomcat started` 로그 없이 바로 종료
- 원인: start.spring.io에서 Dependencies를 고르지 않고 생성함. Tomcat을 포함하는 `spring-boot-starter-webmvc`가 없으니 웹 서버를 만들지 않고, 할 일이 끝난 `main`이 그대로 종료됐다.
- 해결: 의존성을 골라 EXPLORE로 `build.gradle`을 다시 받아 교체. Boot 4에서는 `starter-web` 대신 `starter-webmvc`라는 이름을 쓰고, 테스트 starter도 기능별로 나뉘었다(`starter-webmvc-test` 등).

**3. `/hello`가 404**
- 증상: `GET /hello`는 404(`No static resource hello`), `GET /`는 200 `HELLO`
- 원인: `@GetMapping`에 경로를 안 적으면 빈 경로, 즉 `/`에 매핑된다. `/hello`를 맡은 컨트롤러가 없으니 Spring이 마지막으로 정적 파일 `static/hello`를 찾다가 404를 냈다.
- 해결: `@GetMapping("/hello")`
- 같이 고친 것:
  - 메서드 이름 `Hello` → `hello`. 대문자로 시작하는 이름은 클래스용이다.
  - `private` → `public`. 지금은 리플렉션 덕분에 동작하지만, AOP 프록시는 private 메서드를 가로채지 못해서 나중에 `@Transactional` 같은 애너테이션이 조용히 무시된다.

### 면접 대비: 내가 설명할 수 있어야 하는 것

**Q1. `@SpringBootApplication`은 무엇을 하나?**
- 내 첫 답: "컨트롤러에 따라 앱을 켜는 일"
- 정리: 앱을 실제로 켜는 건 `main`의 `SpringApplication.run()`이다. 이 애너테이션은 세 가지를 하나로 묶은 것이다.
  - `@SpringBootConfiguration`: 이 클래스가 설정 클래스라는 표시
  - `@ComponentScan`: **이 클래스가 있는 패키지와 그 하위 패키지**에서 `@RestController`, `@Service` 등을 찾아 빈으로 등록한다. 컨트롤러를 같은 패키지 아래에 둬야 하는 이유다.
  - `@EnableAutoConfiguration`: 클래스패스에 있는 라이브러리를 보고 필요한 설정을 자동으로 만든다. 예: Tomcat이 있으면 웹 서버를 띄운다.

**Q2. 외부 Tomcat + WAR와 내장 Tomcat + Jar의 차이는?**
- 내 첫 답: 모르겠음
- 정리:

| | 외부 Tomcat + WAR (회사 BRMiner.Manager 방식) | 내장 Tomcat + Jar (이 프로젝트) |
|---|---|---|
| 구조 | 서버에 Tomcat을 따로 설치하고, 앱(WAR)을 그 안에 배포 | Tomcat이 앱 안에 라이브러리로 들어 있음. `java -jar app.jar`로 바로 실행 |
| 장점 | 한 Tomcat에 여러 앱을 올릴 수 있고, 서버 설정을 운영팀이 따로 관리 | 실행 환경이 jar에 함께 고정돼 어디서든 같게 동작. Docker 이미지로 만들기 쉽고 CI/CD에 잘 맞음 |
| 단점 | 서버마다 Tomcat 버전과 설정이 달라 "로컬에선 되는데 서버에선 안 되는" 문제가 생기기 쉬움 | 앱마다 Tomcat이 하나씩 떠서 서버 하나에 앱 여러 개를 올리면 메모리를 더 씀. 서버 설정이 앱 설정 안으로 들어옴 |

**Q3. starter와 `implementation` / `compileOnly` / `developmentOnly`의 역할은?**
- 내 첫 답: "(의존성이 없으면) 서버가 안 떠요"
- 정리: 맞는 관찰이다. 서버가 뜨지 않은 이유가 곧 starter의 역할이다.
  - **starter**는 기능 하나에 필요한 라이브러리 묶음이다. 호환되는 버전 조합까지 함께 맞춰 준다. `starter-webmvc`에는 Spring MVC, 내장 Tomcat, Jackson이 들어 있다. 이 라이브러리들이 클래스패스에 있어야 자동 설정(`@EnableAutoConfiguration`)이 웹 서버를 만든다. 그래서 starter가 없으면 서버가 뜨지 않았다.
  - `implementation`: 컴파일과 실행에 모두 필요하다. 배포 jar에 포함된다.
  - `compileOnly` + `annotationProcessor`: 컴파일할 때만 필요하다(Lombok이 getter 같은 코드를 생성). 배포 jar에는 들어가지 않는다.
  - `developmentOnly`: 개발 중 실행할 때만 쓴다(DevTools 자동 재시작). 배포 jar에는 들어가지 않는다.

---

## 1주차 (2026-12-10 ~ 12-17) — 지원 내역 API, DB 연결, 면접·질문 기록, 반복 질문 v1

### 한 일

| 날짜 | 한 일 | 커밋 |
|---|---|---|
| 12-10 | `Application` 도메인, enum, 메모리 저장소 | 49553f9 |
| 12-11 | CRUD API, 단계·결과 변경(도메인 규칙), 기본 정보 수정(PUT) | dec31cc, 7db1d8b, 675eafe |
| 12-14 | 예외 처리(`ProblemDetail`), 입력값 검증, 응답 DTO, 단위 테스트, `@WebMvcTest` → **1단계 완료** | d028d17 ~ cf65d75 |
| 12-15 | JPA + PostgreSQL(Docker), 필터·페이징, 잘못된 조회 조건 400 → **2단계 완료** | 86bb71d ~ e20eab5 |
| 12-15 | 면접 기록(지원 내역 1 : 면접 N), Flutter·Play Store 목표로 로드맵 재구성, 디자인 1차 시안 | c2f1e3a ~ f59c602 |
| 12-16 | Swagger(springdoc), 질문 기록, 카테고리(대분류 고정 + 중분류 기본/사용자 추가) | 6072a25 ~ 5de534d |
| 12-17 | 반복 질문 v1(카테고리별 집계), 디자인 2차 시안 | a6e95eb, 92c72cb |

일하는 방식: 내가 코드를 직접 쓰고, Claude가 확인하고 테스트를 돌린다. 기능 하나가 끝날 때마다 Postman 컬렉션에 요청을 추가해 회귀 확인용으로 쓴다(12-17 기준 49개).

### 기술 결정

| 결정 | 이유 |
|---|---|
| 처음에는 메모리 저장소(`HashMap`), 2단계에서 JPA로 교체 | API·검증·예외 처리를 DB 없이 먼저 익히고, 저장소만 갈아 끼울 수 있다는 것을 직접 확인 |
| 단계 변경은 `PATCH /stage`, 기본 정보 수정은 `PUT`으로 분리 | 단계 변경에는 "결과 확정 후에는 바꿀 수 없음"이라는 규칙이 있음. PUT에 섞으면 규칙을 우회할 수 있다 |
| 에러 응답은 `ProblemDetail`(RFC 9457)로 통일 | Spring 표준 형식. 400은 `errors.<필드>`에 한국어 메시지를 담아 앱이 필드 옆에 그대로 표시 |
| 응답은 Entity가 아니라 `record` DTO | API 모양을 Entity 내부 구조와 분리. 필드를 추가·숨기기 쉬움 |
| 로컬 DB는 Docker Compose의 PostgreSQL 18 | 설치 없이 같은 환경. `ddl-auto=update`는 개발용이고 운영에서는 끈다 |
| `spring.jpa.open-in-view=false` | DB 연결을 응답이 끝날 때까지 잡지 않게. 지연 로딩은 Service 안에서 끝낸다 |
| 페이징 기본 20, 최대 100, 정렬 필드는 허용 목록만 | 없는 필드로 정렬하면 500이 났음 → 400으로. 큰 `size`로 전체를 긁어 가는 것도 막음 |
| 면접은 `@OnDelete(CASCADE)`로 DB가 같이 지움 | 지원 내역 삭제 코드를 바꾸지 않고 DB 외래 키가 처리 |
| 결과가 확정된 지원에도 면접 추가 허용 | 불합격 뒤에 기록을 정리하는 경우가 많음 |
| Swagger(springdoc 3.3.0) | Flutter에서 API 명세를 보고 Dart 모델을 만들기 위해 |
| 자기 평가는 1~5 정수, 필수 / 태그 대신 카테고리 하나 | 태그는 자유 입력이라 집계가 안 됨. 카테고리로 묶어야 "반복 질문"을 셀 수 있다 |
| 반복 질문 v1은 카테고리별 `GROUP BY` 집계 | 문장 유사도(임베딩) 전에 쓸 수 있는 버전부터. 계산은 DB에서 한 번에 |
| 앱은 Flutter, **별도 저장소**, 최종 목표는 Play Store 출시 | 백엔드와 배포 주기가 다름. 출시하려면 인증·회원 탈퇴·HTTPS 배포가 필요해 로드맵에 단계 추가 |
| AI는 외부 API 없이 서버에서 오픈소스 임베딩 모델 실행 | 호출 비용이 없고 사용자 데이터가 서버 밖으로 나가지 않음. MCP 연동은 출시 후 검토 |
| 디자인·Flutter는 Claude 서브에이전트에게 맡김 | 이미지 생성 대신 HTML 시안 → 구현 명세(handoff) → Flutter 구현. 공식 문서를 모은 참고 자료(`~/.claude/agent-knowledge/`)를 함께 읽게 함 |

### 트러블슈팅

**1. `@ExceptionHandler`에서 컴파일 에러**
- 증상: `Class<? extends Throwable>`로 변환할 수 없다는 에러
- 원인: `ApplicationNotFoundException`이 `RuntimeException`을 상속하지 않아서 예외 클래스가 아니었다. `GlobalExceptionHandler`에는 `@RestControllerAdvice`도 빠져 있었다. 고친 뒤에도 그대로였던 건 파일을 저장하지 않았기 때문.
- 해결: `extends RuntimeException`, `@RestControllerAdvice` 추가. IntelliJ 탭의 `*`(저장 안 됨) 표시를 확인하는 습관.

**2. enum에 `@NotBlank`를 붙임 → 고치다가 반대로 틀림**
- 증상: 컴파일은 되지만 `@Valid`를 붙이면 모든 등록 요청이 500(`UnexpectedTypeException: No validator could be found for constraint NotBlank`)
- 원인: `@NotBlank`는 문자열 전용. 그런데 전부 `@NotNull`로 바꾸자 이번에는 `"companyName": ""`이 통과했다.
- 해결: 문자열은 `@NotBlank`, enum·날짜·숫자는 `@NotNull`.

**3. `@Valid`를 빼먹으면 에러 없이 검증을 건너뜀**
- DTO의 규칙은 메모일 뿐이고, Controller 파라미터의 `@Valid`가 있어야 검사가 실행된다. 빠뜨려도 아무 경고가 없어서 테스트로 확인해야 한다.

**4. 컴파일러가 못 잡는 실수: Controller 일부가 아직 Entity를 반환**
- 6개 중 2개만 `ApplicationResponse`로 바꿨는데 문법상 문제가 없어 그대로 동작했다.
- 해결: `public Application `(끝에 공백)으로 검색해 남은 곳을 찾음.

**5. 단위 테스트 실패: when 줄을 덮어씀**
- `expected: PRACTICAL_INTERVIEW / but was: APPLIED`. assert 두 줄을 넣으면서 `changeStage(...)` 호출을 지워 버렸다.
- 배운 것: given / when / then 주석으로 칸을 나누면 한 칸이 빠진 게 보인다. 실패 메시지는 기대값 → 실제값 → 줄 번호 순으로 읽는다.

**6. 없는 정렬 필드로 조회하면 500**
- `?sort=nope` → `PropertyReferenceException` → 500. `?result=wrong`은 400이지만 stack trace가 노출됐다.
- 해결: Service에서 정렬 필드 허용 목록 검사, `MethodArgumentTypeMismatchException` 처리, `max-page-size=100`.

**7. 테스트 파일을 `src/main`에 만듦**
- 증상: `package org.junit.jupiter.api does not exist`, 앱 본체 컴파일까지 실패해 서버도 안 뜸
- 원인: JUnit·Mockito는 `testImplementation`이라 `src/main`에서는 보이지 않는다(테스트 도구가 배포 jar에 섞이지 않게 일부러 나눈 구조).
- 해결: `src/test/java/...` 같은 패키지로 이동.

**8. 조회 메서드에 `@Transactional`을 붙임**
- 클래스의 `@Transactional(readOnly = true)`보다 메서드 설정이 우선이라, 조회인데 쓰기 트랜잭션이 됐다. 쓰기 메서드(create/update/delete)에만 붙인다.

**9. 반복 질문의 "회사 수"가 지원 횟수로 세어짐**
- 같은 회사에 상반기·하반기 두 번 지원하면 `count(distinct a.id)`가 2개 회사로 셌다.
- 해결: `count(distinct a.companyName)`. 표기 차이("카카오"/"(주)카카오")는 앱의 회사명 자동완성으로 줄인다.

### 면접 대비: 내가 설명할 수 있어야 하는 것

**Q1. Bean과 Spring 컨테이너는 무엇인가?**
- 컨테이너는 객체를 만들고 보관하고 서로 연결해 주는 관리자, Bean은 그 관리자가 관리하는 객체.
- `new`로 각자 만들면 Service마다 다른 저장소를 갖게 된다(메모리 저장소 시절 실제 문제). 컨테이너가 하나만 만들어 생성자로 넣어 주는 것이 의존성 주입(DI).

**Q2. `@Valid`의 역할과 `@Validated`와의 차이는?**
- `@NotBlank` 같은 규칙은 기준표, `@Valid`는 "검사 실행" 스위치, 실제 검사는 Hibernate Validator(Bean).
- 위반하면 Controller 메서드가 실행되기 전에 `MethodArgumentNotValidException` → 400. Service에서 같은 검사를 반복하지 않아도 된다.
- `@Valid`는 Java 표준, `@Validated`는 Spring 전용으로 검증 그룹과 메서드 파라미터(`@RequestParam`에 `@Min`) 검증에 쓴다.

**Q3. Entity를 그대로 응답하면 안 되는 이유는?**
- API 모양이 Entity 구조에 묶인다(필드 이름을 바꾸면 앱이 깨짐). 지연 로딩 필드 직렬화 문제, 내부 필드 노출. DTO로 바꾸자 JSON 키 순서도 record 선언 순서대로 바뀌었다 = "밖으로 나가는 모양은 DTO가 정한다".

**Q4. 메서드를 하나도 안 쓴 `JpaRepository` 인터페이스가 어떻게 동작하나?**
- `JpaRepository`에 `save`, `findById` 등이 선언돼 있고, Spring Data가 시작할 때 구현 객체(프록시)를 만들어 Bean으로 등록한다. `findByApplicationIdOrderByInterviewedAtAsc`처럼 이름으로 쿼리를 만들기도 한다.
- 조회만 필요하면 빈 `Repository<Question, Long>`를 상속해 필요한 메서드만 선언(반복 질문).

**Q5. `@Transactional(readOnly = true)`와 변경 감지(dirty checking)는?**
- 트랜잭션 안에서 조회한 Entity의 값을 바꾸면 커밋할 때 JPA가 UPDATE를 만든다. 그래서 update 메서드에 `save()`가 없어도 된다.
- 클래스에 `readOnly = true`를 두고 쓰기 메서드에만 `@Transactional`. 같은 클래스 안 호출은 바깥 트랜잭션을 그대로 쓴다.

**Q6. OSIV(Open Session In View)를 끈 이유는?**
- 켜져 있으면 DB 연결을 HTTP 응답이 끝날 때까지 잡아서, 요청이 많으면 연결이 부족해진다. 끄면 지연 로딩은 트랜잭션(Service) 안에서 끝내야 한다.

**Q7. `where`와 `having`의 차이, N+1은 어떻게 피했나?**
- `where`는 묶기 전, `having`은 `GROUP BY`로 묶은 뒤 거른다(`having count(...) >= :minCount`).
- 질문 → 면접 → 지원 내역 두 단계를 `@EntityGraph({"interview", "interview.application"})`로 join 한 번에 가져와 N+1을 피했다. 실제 SQL로 확인.

**Q8. 삭제 연쇄: DB `ON DELETE CASCADE`와 JPA `cascade`의 차이는?**
- `@OnDelete(CASCADE)`는 외래 키에 규칙을 걸어 DB가 지운다(쿼리 한 번). JPA `cascade = REMOVE`는 자식을 메모리로 불러와 하나씩 DELETE한다. 여기서는 자식(면접) 쪽에서만 부모를 참조하므로 DB 쪽이 단순하다.

---

## 2주차 (2026-12-21 ~ 12-22) — 길이 검증, pgvector, 임베딩 모델 선정, 디자인 3~5차, Flutter 첫 커밋

### 한 일

| 한 일 | 커밋 |
|---|---|
| `stageName` 길이 검증(100자). DB `varchar(255)`를 넘으면 500이 나던 버그 | 52ef5ab |
| 로컬 DB 이미지를 `pgvector/pgvector:pg18`로, `schema.sql`에서 `CREATE EXTENSION vector` (임베딩 1단계) | 783d9b0 |
| 회사명·포지션 100자, 공고 링크 2000자 검증 | 13c5595 |
| 반복 질문 `minCount`를 질문 수가 아니라 **회사 수** 기준으로 + Testcontainers 저장소 테스트 | e5a4544 |
| 임베딩 모델 비교 실험 → `jhgan/ko-sroberta-multitask` 공식 int8 ONNX로 결정, 의존성 추가(2단계) | (실험은 저장소 밖, 의존성은 3단계와 함께 커밋 예정) |
| 디자인 3차(카테고리 관리 시트, 반복 질문 스위치), 4차(06 지원 폼, 08 면접 폼), 5차(14 설정·15 회원 탈퇴, 16 비슷한 질문 후보) | 407312f, 31f2fdb, 047a9f9 |
| Flutter 저장소 첫 커밋(화면 04~12, 146개 파일)과 GitHub 공개 저장소 push | interview-loop-flutter 360e4d8 |

테스트는 21개, 모두 통과(12-21 기준).

### 기술 결정

| 결정 | 이유 |
|---|---|
| 임베딩은 Spring AI 대신 ONNX Runtime Java 1.32.0 + DJL HuggingFace tokenizers 0.41.0 | Spring AI는 오래된 onnxruntime(1.21)과 PyTorch 엔진까지 끌고 온다. 필요한 건 "토큰화 → 모델 실행 → 평균"뿐 |
| 모델: `jhgan/ko-sroberta-multitask` (768차원) | 검색용(e5 계열)이 아니라 문장 유사도(STS)로 학습된 한국어 모델이 "같은 뜻 다른 표현"을 더 잘 잡음(아래 실험) |
| 직접 압축한 int8이 아니라 **공식 int8 파일** | 원본(fp32)과의 유사도 0.991 vs 0.967로 더 가깝고, 평가 결과도 같거나 좋음. AVX-512 없는 CPU에서도 동작 |
| 모델 저장소 커밋(revision) 고정 `8fca7c9c…`, 모델 파일은 git에 넣지 않음 | 나중에 저장소가 바뀌어도 같은 파일. 106MB를 git에 넣지 않고 내려받는 명령으로 관리 |
| 점수 = 코사인 유사도 + 한국어 개념 사전 가중치 | 모델만으로는 "강점/약점"처럼 주제가 같은 다른 질문을 헷갈림. 같은 개념이면 +α, 반대 개념이면 −β |
| 임베딩은 질문 저장(커밋) 후 비동기로 계산 + 빠진 것은 시작할 때 보충 | 저장 응답을 모델 계산(약 10ms~)에 묶지 않음. 실패해도 질문 저장은 성공 |
| 한 번에 한 문장씩 임베딩 | int8 동적 양자화는 여러 문장을 묶어 패딩하면 결과가 조금 달라짐(실험으로 확인) |
| 저장소 테스트는 H2가 아니라 Testcontainers + 실제 PostgreSQL(pgvector 이미지) | pgvector와 PostgreSQL 전용 문법은 H2에서 재현이 안 됨. 운영과 같은 DB로 테스트 |
| 반복 질문 화면은 회사 1곳에서만 받은 카테고리를 기본으로 숨김(스위치로 보기) | "여러 회사에서 반복된 질문"이 이 기능의 뜻 |
| Flutter 저장소는 공개(public) | 포트폴리오로 공개. 비밀값(키, 비밀번호)은 저장소에 넣지 않는다 |

### 임베딩 모델 실험 (요약)

직접 만든 질문 쌍(개발용 32쌍 + 처음 보는 평가용 33쌍)으로 "같은 뜻인지 맞히기"와 "비슷한 질문을 몇 등에 찾는지"를 비교했다.

| 모델 | 결과 |
|---|---|
| e5-small-ko-v2, KoEn-E5-Tiny (검색용) | 판정 정확도 약 69%, 1등 적중 53~60%. "말씀해 주세요" 같은 겉 표현에 끌려감 |
| KR-SBERT | 약함 |
| KoSimCSE | 판정 정확도 81%로 좋지만 라이선스 표기가 없음 |
| **ko-sroberta-multitask** | 개발용 1등 적중 70%, 3등 안 100%. 라이선스 CC BY-SA 4.0(앱에 출처 표기 필요) |

평가용 33쌍에 사전 가중치를 더한 결과: 판정 정확도 61% → 73%, 3등 안 적중 71% → 88%, 평균 순위 5.09 → 1.85 (공식 int8 기준). 데이터가 작아서 가중치(α=0.20, β=0.15)와 기준값(0.685)은 실제 질문이 쌓이면 다시 정한다. 메모리는 약 +134MB, 한 문장에 약 10ms.

### 트러블슈팅

**1. 255자를 넘는 입력이 500**
- 증상: `stageName`, `companyName` 등에 300자를 넣으면 500
- 원인: DTO에 길이 검증이 없어 DB(`varchar(255)`)까지 가서 `DataIntegrityViolationException`
- 해결: `@Size(max = ...)` + 메시지, Entity에도 `@Column(length = ...)`. `@Size`는 `null`을 통과시키므로 필수값은 `@NotBlank`와 함께 쓴다.

**2. `ddl-auto=update`가 기존 컬럼 길이를 안 바꾼다고 잘못 판단함**
- Claude가 "update는 기존 컬럼을 바꾸지 않는다"고 했지만, 실제로 `stage_name`이 ALTER 없이 `varchar(100)`이 됐고 `company_name`, `position`도 자동으로 바뀌었다. 이 버전에서는 길이 변경을 반영한다.
- 배운 것: 문서나 기억보다 실제 DB(`\d application`)로 확인. 운영에서는 이런 자동 변경에 기대지 않고 마이그레이션 도구(Flyway 등)를 쓴다.

**3. `minCount`가 회사 수가 아니라 질문 수를 셈**
- 1주차에 `companyCount`는 고쳤지만 `having count(q) >= :minCount`는 그대로였다. 한 회사에서 같은 카테고리 질문을 2번 받으면 "반복 질문"에 나왔다. 디자이너 에이전트가 화면 명세를 쓰다가 발견.
- 해결: `having count(distinct a.companyName) >= :minCount` + Testcontainers 테스트. 쿼리를 `count(q)`로 되돌리면 테스트가 실패하는 것까지 확인했다.

**4. `compose.yaml`의 `image:` 키 누락, `docker exec -it` 실패**
- 이미지 이름만 쓰고 `image:` 키를 빠뜨림 → 키 추가.
- Claude Code의 `!` 명령에는 터미널(TTY)이 없어 `-it`가 실패 → `docker exec <컨테이너> psql ... -c "SQL"`처럼 `-it` 없이 실행.

**5. 테스트를 다른 클래스 파일에 붙여 넣음**
- Controller 테스트를 도메인 단위 테스트(`ApplicationTest`)에 붙여 `cannot find symbol` → `ApplicationControllerTest`로 이동. `@WebMvcTest` 설정(MockMvc, `@MockitoBean`)이 있는 클래스에 있어야 한다.

**6. 에뮬레이터에서 앱 첫 실행이 계속 실패 (12-22)**
- ① NDK 28.2가 없어 빌드 실패: Gradle이 자동 설치를 시도했지만 새 Android CLI의 패키지 이름 형식(`ndk/버전`)과 맞지 않아 실패. `android sdk install ndk/28.2.13676358`으로 직접 설치.
- ② Android Studio가 Windows 데스크톱(`--device-id=windows`)으로 실행: 에뮬레이터가 꺼져 있어 기본 대상이 Windows가 됨. 상단 기기 목록에서 에뮬레이터를 골라야 한다.
- ③ `url_launcher_android:compileDebugKotlin`에서 "Could not close incremental caches": 플러그인 소스(C: Pub 캐시)와 빌드 폴더(D:)가 다른 드라이브라 Kotlin 증분 캐시가 깨짐. `android/gradle.properties`에 `kotlin.incremental=false` (Flutter 959532a).
- ④ 앱이 검은 화면 뒤 종료: 디버그 실행은 디버거 연결까지 일시정지(`--start-paused`)인데, 그사이 터치 입력에 5초간 응답하지 못해 ANR로 종료. 설치된 앱을 직접 실행하니 정상.
- 배운 것: "안 된다"일 때는 로그(`idea.log`의 실행 명령, `adb logcat`의 ANR/FATAL)부터 본다. 이번 네 가지는 원인이 모두 달랐다.

### 면접 대비: 내가 설명할 수 있어야 하는 것

**Q1. 임베딩과 "768차원"은 무엇인가?**
- 문장을 숫자 768개짜리 벡터로 바꾼 것. 비슷한 뜻의 문장이 가까운 위치에 오도록 학습된 모델이 만든다.
- 두 벡터의 방향이 얼마나 같은지(코사인 유사도)로 비교한다. 길이를 1로 정규화하면 내적이 곧 코사인이다. 예: "희망 연봉/처우 수준" 0.680, "희망 연봉/프로세스와 스레드" 0.310.

**Q2. 왜 외부 AI API가 아니라 서버에서 모델을 직접 돌리나?**
- 호출 비용이 없고, 사용자의 면접 기록이 외부로 나가지 않는다. 대신 서버 메모리(+134MB)와 CPU를 쓰므로 배포 사양에 반영한다.

**Q3. 검색용 모델(e5)과 문장 유사도 모델(STS)은 왜 결과가 달랐나?**
- 검색용은 "질문 → 관련 문서"를 찾도록 학습돼 주제가 같으면 점수를 높게 준다. 이 앱은 "같은 뜻을 다르게 말한 질문"을 찾아야 해서 STS로 학습된 모델이 맞았다. 모델은 이름이 아니라 학습 목적과 직접 만든 평가 데이터로 고른다.

**Q4. int8 양자화란? 왜 한 문장씩 넣나?**
- 가중치를 32비트 실수 대신 8비트 정수로 저장해 파일과 연산을 줄이는 것(정확도는 약간 손해). 동적 양자화는 입력 범위를 실행할 때 계산해서, 여러 문장을 패딩해 묶으면 결과가 달라진다. 그래서 한 문장씩 처리한다.

**Q5. `@DataJpaTest`, `@WebMvcTest`, `@SpringBootTest`는 언제 쓰나?**
- `@WebMvcTest`: Controller 계층만. Service는 `@MockitoBean`. 빠름.
- `@DataJpaTest`: JPA·Repository만. 쿼리 검증용. 여기서는 Testcontainers로 실제 PostgreSQL을 띄우고 `@ServiceConnection`으로 접속 정보를 자동 연결.
- `@SpringBootTest`: 앱 전체를 띄움. 느리지만 설정이 맞물리는지 확인(`contextLoads`).

**Q6. 검증을 DTO(`@Size`)와 DB(`length`) 양쪽에 두는 이유는?**
- DTO는 사용자에게 400과 필드별 메시지를 주기 위해, DB는 다른 경로로 들어오는 데이터까지 막는 마지막 안전장치. 둘이 어긋나면 이번처럼 500이 난다.

### 에이전트 작업 기록

| 날짜 | 에이전트 | 결과 | 자세한 내용 |
|---|---|---|---|
| 12-15 | ui-designer | 디자인 토큰 + 시안 5장 (04, 05, 09, 11, 13) | `docs/design/decisions.md` 1~24 |
| 12-16~17 | flutter-developer | 프로젝트 생성, MVVM 구조, 화면 04~05 → 06/08 폼 → 07, 09~12 | Flutter 저장소 360e4d8 |
| 12-17 | ui-designer | 2차: 07, 10, 12 새로 / 09, 11 수정 | 결정 25~37 |
| 12-21 | ui-designer | 3차: 10 카테고리 관리 시트, 11 스위치. minCount 버그 발견 | 결정 38~48 |
| 12-21 | ui-designer | 4차: 06 지원 폼, 08 면접 폼. 길이 검증 누락 발견 | 결정 49~63 |
| 12-22 | ui-designer | 5차: 14 설정, 15 회원 탈퇴, 오픈소스 라이선스, 16 비슷한 질문 후보 | 결정 64~74 |
| 12-22 | flutter-developer | 디자인 3·4차 반영: 10 카테고리 관리 시트, 11 스위치, 06/08 폼 개편, 길이 제한 100/2000. 테스트 223 → 274개, `flutter analyze` 문제 없음 | Flutter 저장소 `79527de` |

배운 것: 디자이너 에이전트가 화면 명세를 쓰면서 "API에 없는 것(API gaps)"을 적게 했더니, 백엔드 버그(길이 검증 누락, minCount 기준)를 두 번 찾아냈다. 화면을 먼저 그려 보는 것이 API 검토 역할도 한다.

---

## 2주차 후반 (2026-12-22 ~ 12-24) — 임베딩 3~7단계: 모델 실행, 벡터 저장, 비동기 계산, 비슷한 질문 API·묶음, 점수 조정

### 한 일

| 한 일 | 커밋 |
|---|---|
| 3단계: `EmbeddingService` (ONNX Runtime + DJL 토크나이저, 평균 풀링 + L2 정규화) | 0a17816 |
| 4단계: `question_embedding` 테이블(pgvector `vector(768)`)과 가장 비슷한 질문 조회 | b6a05b4 |
| 5단계: 질문 저장이 커밋된 뒤 비동기로 벡터 계산 + 서버 시작 시 빠진 벡터 보충 | 66596c5 |
| 6단계: `GET /questions/{id}/similar` (PENDING/READY, 개념 사전 보정) | bd07494 |
| 6단계: `GET /similar-groups`, `GET /similar-groups/{groupId}` (average linkage 묶음) | 41a57e4 |
| 7단계: 주제 불일치 감점(γ), 사전 인성/직무 분리, 정답 묶음 평가 세트 | 192f423 |
| Flutter: 09 화면 "비슷한 질문 후보" 영역 (flutter-developer 에이전트) | interview-loop-flutter f04e108 |

테스트는 60개, 모두 통과(12-24 기준). Flutter는 311개.

### 기술 결정

| 결정 | 이유 |
|---|---|
| 토큰 최대 128개, 패딩 없이 한 문장씩, 평균 풀링(attention mask 기준) 후 L2 정규화 | 모델 학습 설정(`sentence_bert_config.json`)과 같게. 정규화하면 내적 = 코사인. Java 결과가 Python과 같음(0.680 / 0.310) |
| `hibernate-vector`로 `float[]` ↔ `vector(768)`, PK = `question_id`(`@MapsId` 1:1), `ON DELETE CASCADE` | 질문 하나에 벡터 하나. 질문·면접·지원 내역을 지우면 DB가 벡터까지 지운다 |
| 벡터와 함께 모델 이름 저장, 모델이 다르면 PENDING + 시작 시 다시 계산 | 모델을 바꿨을 때 옛 벡터와 새 벡터를 섞어 비교하면 점수가 의미 없음 |
| HNSW 인덱스 없이 정확 검색 | 사용자별 질문은 수백 개라 전체 비교도 충분히 빠름. HNSW는 근사 검색이라 나중에 사용자 필터를 걸면 결과가 빠질 수 있음 |
| `@Async @TransactionalEventListener`(AFTER_COMMIT) + `@EnableAsync` | 커밋된 뒤에만 계산(롤백되면 안 함), 요청 스레드를 막지 않음. 질문 등록 응답 25~49ms 유지 |
| 계산 로직(`refresh`)은 리스너와 다른 빈(`QuestionEmbeddingService`)에 `@Transactional`로 | 같은 클래스 안에서 부르면 프록시를 거치지 않아 `@Transactional`이 적용되지 않음 |
| 수정 시 **내용이 바뀐 경우에만** 다시 계산 | 점수·답변만 바꿨는데 모델을 돌릴 필요 없음 |
| 응답에 `status`(PENDING/READY), 점수는 응답에 넣지 않음 | "아직 계산 전"과 "후보 없음"을 앱이 구분해야 함(디자이너 API gap). 점수는 화면에 표시하지 않기로 함 |
| 후보 기준값 0.55 (같은 질문 판정 기준 0.685와 별도) | 0.685는 "같은 질문인가" 판정용이라 같은 질문의 절반을 놓침(재현율 53%). 후보는 0.55에서 정밀도 86%, 재현율 71% |
| β(반대 개념 감점) 0.15 → 0.25 | 실제 모델에서 강점↔약점 코사인 0.743 − 0.15 = 0.593이 기준값을 넘음. 0.25면 0.493 |
| 사전·가중치는 코드가 아니라 `concepts.yml`과 `application.properties`에 | 조정할 때 코드를 고치지 않음 |
| 묶음은 average linkage, 저장하지 않고 요청마다 계산, `groupId` = 대표 질문 id | 아래 실험. 87개 질문 73ms. 다시 계산되면 id가 바뀔 수 있어 404 처리(디자이너가 화면 설계) |
| γ(주제 불일치 감점) 0.15: 두 질문 모두 개념이 있는데 겹치는 개념이 없거나, 한쪽만 직무 개념이면 | "Spring DI의 **장점**"이 "본인의 **강점**" 묶음에 들어가는 등 주제가 다른 질문이 섞임. 한쪽이라도 개념이 없으면 적용 안 함(사전에 없는 표현일 수 있음) |
| 정답 묶음 파일(`eval-groups.yml`) + 실제 모델 평가 테스트, 기준보다 떨어지면 실패 | 사전을 고칠 때마다 다른 곳이 깨졌는지 바로 확인. 모델 파일이 없으면 건너뜀 |

### 묶는 방법 실험 (6단계)

시험 질문 약 90개, 기준값 0.55.

| 방법 | 2개 이상 묶음 | 가장 큰 묶음 | 같은 질문 쌍을 묶음 | 다른 질문을 잘못 묶음 |
|---|---|---|---|---|
| single (하나라도 비슷하면 연결) | 5 | **69** | 29/32 | 22 |
| **average (묶음끼리 평균)** | 24 | 8 | 27/32 | 6 |
| complete (모두 서로 비슷해야) | 28 | 5 | 25/32 | 5 |

single은 A~B, B~C, C~D로 줄줄이 이어져 쓸 수 없다. average는 합친 묶음과의 평균을 `(|A|·sim(A,k) + |B|·sim(B,k)) / (|A|+|B|)`로 갱신하면 쌍을 처음부터 다시 볼 필요가 없다.

### 점수 조정 결과 (7단계)

정답 묶음(질문 87개, 묶음 26개 + 혼자여야 하는 질문 16개) 기준, 모든 질문 쌍으로 계산.

| | 묶음 정밀도 (잘못 묶은 쌍) | 묶음 재현율 (놓친 쌍) | 1등 후보 정답률 |
|---|---|---|---|
| 6단계 사전 | 0.57 (46) | 0.84 (12) | – |
| 7단계 사전 + γ | **0.86 (11)** | **0.90 (7)** | **0.94** |

주의: 같은 시험 질문을 보면서 조정했으므로 실제보다 좋게 나왔을 수 있다. 실제로 받은 면접 질문을 정답 파일에 추가해 다시 잰다. 남은 섞임: 자기소개 + "한 단어로 표현", 인덱스 원리 + 인덱스 단점("단점"이 약점 개념으로 잡힘), JVM 메모리 + GC, @Transactional + ACID 등.

### 트러블슈팅

**7. 테스트 파일 이름, TODO 주석, 빠진 설정 (3단계)**
- 테스트 클래스를 `EmbeddingService.java`라는 이름으로 만들어 본 코드와 겹침 → `EmbeddingServiceTest`로 변경.
- 안내의 TODO 주석을 그대로 붙여 넣음 → 주석은 할 일 표시일 뿐, 실제 코드(`meanPool`, `normalize`)로 바꿔야 한다.
- `@ConfigurationPropertiesScan` 누락, 모델 미다운로드, `.gitignore`에 `/models/` 누락을 함께 정리. IntelliJ의 import 정리가 `@Test` import를 지워 컴파일 실패 → 다시 추가.

**8. YAML에서 `?`로 끝나는 질문이 파싱 실패 (7단계)**
- 증상: `- [본인의 강점은 무엇인가요?, 장점을 말씀해 주세요.]`에서 `expected ',' or ']', but got '?'`
- 원인: `[...]` 안(flow 문법)에서는 `?`가 특별한 기호로 해석될 수 있음
- 해결: 질문마다 따옴표를 붙인 블록 목록(`- "..."`)으로. 사람이 쓴 문장을 YAML에 넣을 때는 따옴표가 안전하다.

**9. 같은 길이의 사전 표현이 겹치면 먼저 적힌 쪽이 이김 (7단계)**
- 증상: "이 직무를 선택한 이유"가 직무동기가 아니라 지원동기로 잡힘
- 원인: 긴 표현부터 찾는데 "직무를 선택"과 "선택한 이유"가 둘 다 5글자(띄어쓰기 제외). 정렬이 안정적이라 YAML에 먼저 적힌 지원동기가 이기고, 찾은 부분을 지워서 직무동기는 다시 걸리지 않음
- 해결: 이겨야 할 쪽을 한 글자 길게 추가("직무를 선택한"). 규칙을 `concepts.yml` 주석에 적어 둠.

**10. 실제 모델로 돌려 봐야 보이는 문제**
- 가짜 벡터(Mock) 테스트는 모두 통과했지만, 실제 서버에서 강점↔약점이 후보로 나오고(β 조정), 묶음에 다른 질문이 섞임(γ 규칙)을 발견.
- 배운 것: 흐름은 Mock으로, 품질은 실제 모델과 정답 데이터로 따로 확인한다.

### 면접 대비: 내가 설명할 수 있어야 하는 것

**Q7. 왜 `@TransactionalEventListener`인가? 그냥 `@Async` 메서드를 서비스에서 부르면?**
- 트랜잭션 안에서 바로 부르면 커밋 전에 다른 스레드가 질문을 조회해 못 찾거나, 롤백된 질문의 벡터를 만들 수 있다. AFTER_COMMIT은 커밋이 확정된 뒤에만 실행된다.

**Q8. 같은 클래스 안에서 `@Transactional` 메서드를 부르면 왜 안 되나?**
- Spring은 프록시 객체로 트랜잭션을 건다. `this.method()`는 프록시를 거치지 않아 적용되지 않는다. 그래서 `refresh`를 다른 빈으로 분리했다.

**Q9. HNSW 인덱스를 왜 안 썼나?**
- HNSW는 근사(빠르지만 일부를 놓칠 수 있는) 검색이다. 사용자별 데이터가 작으면 전체 비교가 충분히 빠르고 정확하다. 로그인 후 "내 질문만" 필터를 걸면 근사 검색이 결과를 놓칠 수 있다.

**Q10. 후보 기준값과 "같은 질문" 기준값을 왜 다르게 두나?**
- 목적이 다르다. 후보는 "같은 질문이 아닐 수도 있어요"라고 보여 주므로 놓치지 않는 것(재현율)이 중요하고, 판정은 틀리지 않는 것(정밀도)이 중요하다.

**Q11. 묶음을 왜 저장하지 않고 매번 계산하나?**
- 질문 수백 개면 수 ms. 저장하면 질문을 고치거나 지울 때마다 묶음을 다시 맞춰야 한다. 질문이 수천 개로 늘면 그때 캐시를 둔다.

### 에이전트 작업 기록 (후반)

| 날짜 | 에이전트 | 결과 | 자세한 내용 |
|---|---|---|---|
| 12-24 | flutter-developer | 09 화면 "비슷한 질문 후보" 영역: PENDING이면 "찾고 있어요" + 5초 뒤 한 번 자동 재조회, 3개 + 더 보기, 404는 후보 없음, 내용 수정 후 다시 조회. 테스트 274 → 311개, `flutter analyze` 문제 없음 | Flutter 저장소 f04e108 |

배운 것: API 응답에 상태(PENDING/READY)를 넣으니, 앱이 "방금 저장했는지" 같은 추측 없이 화면 상태를 정할 수 있었다. 디자이너가 화면 명세에 적은 API gap을 그대로 응답 설계에 반영했다.
