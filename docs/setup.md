# 개발 환경 설정 (새 PC에서 처음부터)

백엔드(`interview-loop-app`)와 Flutter 앱(`interview-loop-flutter`)을 새 Windows PC에서 빌드하고 실행하는 데 필요한 것을 정리했다. 괄호 안의 버전은 2026-12-22에 이 프로젝트가 실제로 동작한 버전이다.

> 라이브러리(Gradle·pub 의존성)는 **직접 설치하지 않는다.** 빌드할 때 `build.gradle`과 `pubspec.yaml`(+ `pubspec.lock`)을 보고 자동으로 내려받는다. 직접 설치하는 것은 아래 "프로그램"뿐이다.

---

## 1. 설치할 프로그램

| 프로그램 | 버전 | 용도 | 필수 |
|---|---|---|---|
| Git | 2.49 이상 | 저장소 받기 | ✅ |
| JDK 21 (Oracle JDK 또는 Temurin) | 21.0.11 | 백엔드 빌드·실행 (`build.gradle`의 Java toolchain 21) | ✅ 백엔드 |
| Docker Desktop | 29.7 | 로컬 PostgreSQL(pgvector) 실행, Testcontainers 테스트 | ✅ 백엔드 |
| Flutter SDK (stable) | 3.50.3 (Dart 3.14.3) | 앱 빌드 | ✅ 앱 |
| Android Studio | 2026.2.3 | Android SDK·에뮬레이터 관리, 앱 실행 | ✅ 앱 |
| Android Studio 플러그인: **Flutter** (Dart 함께 설치) | 최신 | Android Studio에서 Flutter 실행 | ✅ 앱 |
| IntelliJ IDEA | 최신 | 백엔드 코드 작성 (Android Studio로도 가능) | 선택 |
| Postman | 최신 | `docs/postman/` 컬렉션으로 API 수동 확인 | 선택 |

따로 설치하지 않아도 되는 것:
- **Gradle**: 두 저장소 모두 Gradle Wrapper(`gradlew`)를 쓴다. 처음 실행할 때 알맞은 버전을 자동으로 받는다 (백엔드 9.9.3, Android 9.5.0).
- **PostgreSQL**: Docker 컨테이너로 실행한다. PC에 직접 설치하지 않는다.
- **Gradle 실행용 Java 25 (Android 빌드)**: `android/gradle/gradle-daemon-jvm.properties`에 적혀 있어 필요하면 Gradle이 받는다.

---

## 2. Android SDK 구성 (Android Studio → Settings → Languages & Frameworks → Android SDK)

| 탭 | 항목 | 버전 |
|---|---|---|
| SDK Platforms | Android 16 (API 36) | `android-36` (compileSdk·targetSdk 36) |
| SDK Platforms | Android API 37 (에뮬레이터용) | `android-37.0` |
| SDK Tools | Android SDK Build-Tools | 36.0.0 |
| SDK Tools | Android SDK Platform-Tools (adb) | 37.0.3 |
| SDK Tools | Android Emulator | 37.3 |
| SDK Tools | Android SDK Command-line Tools (latest) | — |
| SDK Tools | **NDK (Side by side)** | **28.2.13676358** (Flutter 3.50.3 기본값) |

- 앱 설정: minSdk 24, compileSdk·targetSdk 36 (Flutter 기본값). 패키지 이름 `com.dkb.interview_loop`.
- **NDK는 꼭 미리 설치한다.** Gradle이 자동 설치를 시도하지만 새 Android CLI와 이름 형식이 맞지 않아 실패한다. Android Studio의 SDK Tools 탭에서 "Show Package Details"를 켜고 28.2.13676358을 고르거나, 명령으로 설치한다.
  ```powershell
  & "$env:LOCALAPPDATA\Android\Sdk\cmdline-tools\latest\bin\android.exe" sdk install ndk/28.2.13676358
  ```
- 에뮬레이터: Device Manager → Create Virtual Device → **Medium Phone**, 시스템 이미지 **API 37 (Google Play, x86_64)**.

---

## 3. 저장소 받기

```powershell
git clone https://github.com/DKB-2000/interview-loop-app.git
git clone https://github.com/DKB-2000/interview-loop-flutter.git
```

---

## 4. 백엔드 실행

```powershell
cd interview-loop-app
docker compose up -d          # PostgreSQL 18 + pgvector (localhost:5432, DB/계정/비밀번호는 compose.yaml)
./gradlew bootRun             # http://localhost:8080, Swagger: /swagger-ui.html
./gradlew test                # Docker가 켜져 있어야 함 (Testcontainers, contextLoads)
```

- 테이블은 `ddl-auto=update`가 Entity를 보고 만든다. `vector` 확장은 `schema.sql`이 켠다. 기본 카테고리 17개는 서버 시작 때 들어간다.
- 백엔드 의존성(자동으로 받음): Spring Boot 4.2.0 (webmvc, validation, data-jpa, devtools), springdoc-openapi 3.3.0, PostgreSQL JDBC, Lombok, ONNX Runtime 1.32.0, DJL HuggingFace tokenizers 0.41.0. 테스트: 각 starter의 `-test`, Testcontainers(PostgreSQL, JUnit Jupiter).

### 임베딩 모델 파일 (임베딩 3단계부터 필요)

모델 파일(약 106MB)은 git에 넣지 않는다(`/models/`). 같은 파일을 받도록 Hugging Face 저장소 커밋을 고정한다.

```powershell
$rev  = "8fca7c9c98c26599be0e14b9916b11a756a26f19"
$base = "https://huggingface.co/jhgan/ko-sroberta-multitask/resolve/$rev"
New-Item -ItemType Directory -Force models/ko-sroberta-multitask
curl.exe -L -o models/ko-sroberta-multitask/model.onnx "$base/onnx/model_qint8_avx512_vnni.onnx"
curl.exe -L -o models/ko-sroberta-multitask/tokenizer.json "$base/tokenizer.json"
Get-FileHash models/ko-sroberta-multitask/*
```

| 파일 | SHA-256 |
|---|---|
| `model.onnx` | `DDD6107A06385BAF8A76A1CCBFD8718C684A1A751708DB116061069A1224FFD6` |
| `tokenizer.json` | `70F194D3BD8FC273EE0BCA77B49404C6230EBACA2CFE0AF04D6B82964E054660` |

---

## 5. Flutter 앱 실행

```powershell
cd interview-loop-flutter
flutter doctor                # Android toolchain에 ✓가 나와야 함 (Visual Studio 경고는 무시: Windows 앱용)
flutter pub get
flutter test
```

Android Studio에서:
1. Settings → Languages & Frameworks → Flutter → **SDK path**에 Flutter 설치 폴더 지정
2. File → Open → `interview-loop-flutter` **폴더 자체**(안의 `android` 폴더 아님)
3. 에뮬레이터를 먼저 켜고, 상단 기기 목록에서 `sdk gphone64 x86 64`를 고른 뒤 ▶ (`Windows (desktop)`이 골라져 있으면 실패한다)

- 앱은 에뮬레이터에서 `http://10.0.2.2:8080`(PC의 localhost)으로 백엔드에 접속한다. 백엔드를 먼저 켠다.
- 앱 의존성(자동으로 받음): `material_ui`, `http`, `intl`, `json_annotation`, `url_launcher`. 개발용: `flutter_lints`, `build_runner`, `json_serializable`, `analyzer`(14.8 미만으로 고정 — build_runner 호환 문제).
- 코드 생성이 필요할 때: `dart run build_runner build --delete-conflicting-outputs`, 문구 파일: `flutter gen-l10n`.

---

## 6. 자주 막히는 곳

| 증상 | 원인 | 해결 |
|---|---|---|
| `Android sdkmanager did not install NDK 28.2...` | NDK 자동 설치 실패 | 2번의 NDK 설치 |
| Run에 `--device-id=windows`, 바로 실패 | 실행 대상이 Windows 데스크톱 | 기기 목록에서 에뮬레이터 선택 |
| `compileDebugKotlin` "Could not close incremental caches" | Pub 캐시(C:)와 프로젝트(D:)가 다른 드라이브 | 이미 `android/gradle.properties`에 `kotlin.incremental=false` 적용됨. 그래도 나면 `build/` 폴더 삭제 후 다시 빌드 |
| 앱이 검은 화면 뒤 꺼짐 (logcat에 ANR) | 디버거 연결 전에 터치 | 에뮬레이터 부팅이 끝난 뒤 실행하고, 앱이 뜰 때까지 기다림 |
| `flutter` 명령을 못 찾음 | PATH 미등록 | 시스템 환경 변수 Path에 `<Flutter 폴더>\bin` 추가 후 터미널 재시작 |
| 서버가 `Connection refused`로 안 뜸 / 테스트 실패 | Docker 꺼짐 | Docker Desktop 실행 후 `docker compose up -d` |
| 첫 빌드가 10분 이상 | Gradle·의존성 첫 다운로드 | 정상. 두 번째부터 빠름. 빌드 중에 PC가 절전에 들어가지 않게 한다 |
