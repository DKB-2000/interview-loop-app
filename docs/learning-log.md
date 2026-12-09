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
