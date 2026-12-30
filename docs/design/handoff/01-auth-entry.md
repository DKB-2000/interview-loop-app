# 01 Splash (스플래시) · 02 Login (로그인) · 03 Sign-up (회원가입)

Mockup: `../screens/01-auth-entry.html` · Tokens: `../tokens.md` · 2026-12-29 (batch 6) · decisions 76–85

> **The auth API is planned, not built.** Paths and fields below come from the contract in project-context ("Auth API contract"). When the backend ships, `/v3/api-docs` overrides this file.
> Not in v1: email verification, password reset, social login. No control for them exists in this design.

## Purpose
- 01: decide where the app starts, from what is stored on the device. It is not a screen the user should notice.
- 02: sign in. The release app needs an account, so this comes before everything else.
- 03: create an account. The user is signed in right away.

## Route & entry
| Screen | Route | Entry | Args |
|---|---|---|---|
| 01 | none (system splash) | cold start | none |
| 02 로그인 | `/login` | no stored session · session ended · logout · account deleted | `reason` (optional, see "Arriving at 02"), `email` (optional prefill) |
| 03 회원가입 | `/signup` | 02 "회원가입" (**push** over 02) | none |

- **Landing place:** after sign-in or sign-up, always `go('/applications')` (04) with the stack replaced. The app does not return to the screen the user was on before the session ended (decision 82).
- **Guards:** signed out and any other route → `/login`. Signed in and `/login` or `/signup` → `/applications`.
- **Back:**
  - 02 is the root. No back arrow; system back leaves the app.
  - 03: the app-bar arrow, system back and the "로그인" link all **pop** to 02. "로그인" must not push a second 02.
  - 02 keeps what was typed when 03 is popped. 03 starts empty each time.
  - No discard dialog on 03: there are only two values to retype.
  - After sign-in, back from 04 leaves the app. It never returns to 02 or 03.

### 01: session check
1. Android shows the system splash: background `surface` (light #F9F9FF, dark #111318), launcher icon in the center. Android 12+ always shows one, so the app adds no second splash of its own. Set the same background color for older versions.
2. Before the first Flutter frame, read the stored refresh token. The system splash stays until that frame is drawn, so there is no spinner and no minimum time.
3. Decide **from local data only**. Make no network call here.

| Stored data | Go to |
|---|---|
| No refresh token | 02, no notice |
| Refresh token present (even if the access token is old) | 04 immediately. The first request refreshes the token behind 04's loading skeleton |
| Reading the secure storage fails | delete the stored values → 02 with reason `storageError` |

### Silent refresh: what ends a session
| Result of `POST /auth/refresh` | Session | What the user sees |
|---|---|---|
| 200 | continues; store the new pair | nothing |
| **401** | **ends**: clear tokens and in-memory data → `go('/login')` with reason `sessionExpired` | 02 with the expired notice (frame 5) |
| No connection, timeout, 5xx, anything else | **continues; keep the tokens** | the current screen's own error state with "다시 시도" (frame 3 for 04) |

- **Offline launch with a stored session never signs the user out.** 04 shows "지원 내역을 불러오지 못했어요". 설정 still opens.
- Only one refresh runs at a time, and other requests wait for it. The token is single use, so two parallel refreshes would end the session.
- Several requests failing together must cause one navigation and one notice.
- A 401 from `/auth/login` is a wrong password, **not** an ended session. Keep `/auth/*` out of the global 401 handling.

### Arriving at 02
| `reason` | Shown on 02 | Email field |
|---|---|---|
| none (first launch, logout) | nothing | empty |
| `sessionExpired` | neutral notice "로그인이 만료되었어요" / "다시 로그인하면 기록을 이어서 볼 수 있어요." | prefilled if the app has the email stored |
| `storageError` | neutral notice "다시 로그인해 주세요" / "저장된 로그인 정보를 읽지 못했어요. 기록은 서버에 그대로 있어요." | empty |
| `deleteNeedsLogin` (15, session ended while deleting) | neutral notice "로그인이 만료되었어요" / "탈퇴하려면 다시 로그인한 뒤 설정에서 진행해 주세요." If an earlier `DELETE /me` got no answer, use the other body text in 14 (API gap 3) | prefilled if stored |
| `accountDeleted` (15 success) | SnackBar "회원 탈퇴가 완료되었어요. 그동안 이용해 주셔서 감사해요." | empty |

The stored email is app-side data (from the login form or `GET /me`). Keep it when a session expires. Delete it on logout and account deletion.

## Layout (top → bottom)

### Shared rules
- `Scaffold` (`surface`) + `SafeArea` + `SingleChildScrollView` (sides `lg`, bottom `xl`; `keyboardDismissBehavior: onDrag`). Nothing is pinned to the bottom.
- Text fields: outlined, radius `extraSmall`, input `bodyLarge`, label inside when empty and floating when filled or focused. No "\*" on labels: every field is required. Set `helperMaxLines` and `errorMaxLines` to 3 (the default truncates to one line).
- Main button: full-width `FilledButton` (40 dp high, 48 dp target), `labelLarge`. It sits in the page under the fields, unlike 06/08/10, because these are not editing dialogs (decision 77).
- The button is always enabled except while a request runs.

### 02 로그인 (frames 4–12)
1. No AppBar.
2. **Wordmark** "interview-loop": `titleMedium`, `primary`, top `xxl`. Text only (open question 4).
3. **Headline** "로그인": `headlineSmall`, top `xl`, `Semantics(header: true)`.
4. **Intro** `bodyMedium` onSurfaceVariant, top `xs`: "실제 면접에서 받은 질문을 기록하고, 여러 회사에서 반복된 질문을 다시 준비해요."
5. **Notice slot** (top `lg`; absent when there is no notice): `Container` `surfaceContainerHighest`, radius `small`, padding `md` / `lg`; icon 20 dp + gap `md`; title `bodyMedium` onSurface; body `bodyMedium` onSurfaceVariant, top `xxs`.
   - Neutral: `info_outline` onSurfaceVariant. Error (401): `error_outline` in `error`.
   - One notice at a time. It stays while the user types and is removed when the next request starts, so the fields don't jump during typing.
6. **이메일** (top `xl`): outlined `TextField`.
7. **비밀번호** (gap `xl`): outlined `TextField`, suffix `IconButton` for visibility.
8. **로그인** button (top `xl`). While running: 18 dp `CircularProgressIndicator` (onPrimary) + "로그인 중…".
9. **Row** (`Wrap`, centered, top `sm`): `bodyMedium` onSurfaceVariant "처음이신가요?" + `TextButton` "회원가입".

### 03 회원가입 (frames 13–20)
1. **AppBar**: back `arrow_back` (tooltip "뒤로"), title "회원가입" `titleLarge`.
2. **이메일** (top `lg`), helper "로그인할 때 쓰는 주소예요. 오타가 없는지 확인해 주세요."
3. **비밀번호** (gap `xl`), helper "8자 이상 64자 이하", visibility toggle.
4. **비밀번호 확인** (gap `xl`), no toggle of its own: the toggle in 비밀번호 shows and hides **both** fields.
5. **Lockout note** (top `sm`; `info_outline` 16 + `bodySmall` onSurfaceVariant): "비밀번호 재설정은 아직 지원하지 않아요. 잊으면 이 계정에 다시 로그인할 수 없으니 꼭 기억해 두세요."
6. **Privacy** (top `xl`): `bodyMedium` onSurfaceVariant "가입하기 전에 개인정보를 어떻게 다루는지 확인해 주세요." + `TextButton.icon` (`open_in_new` 18) "개인정보처리방침 보기". No checkbox (open question 3).
7. **가입하기** button (top `sm`). While running: progress + "가입하는 중…".
8. **Row** (as 02): "이미 계정이 있나요?" + `TextButton` "로그인".

### Field settings
| | 이메일 (02, 03) | 비밀번호 (02) | 비밀번호 (03) | 비밀번호 확인 (03) |
|---|---|---|---|---|
| `autofillHints` | `username`, `email` | `password` | `newPassword` | `newPassword` |
| `keyboardType` | `emailAddress` | `visiblePassword` | `visiblePassword` | `visiblePassword` |
| `textInputAction` | `next` | `done` → submit | `next` | `done` → submit |
| `obscureText` | no | yes, until toggled | yes, until toggled | follows 비밀번호 |
| `autocorrect`, `enableSuggestions` | false | false | false | false |
| `autofocus` | no | no | no | no |

- Focus order: 이메일 → 비밀번호 → (비밀번호 확인). The IME "다음" action skips the visibility toggle. The toggle is still reachable by keyboard and screen reader, right after its field.
- `AutofillGroup` around the fields with `onDisposeAction: AutofillContextAction.cancel`. The default is `commit`, which would offer to save a password that failed or was abandoned. After a **successful** response, call `TextInput.finishAutofillContext()` before navigating.
- `visiblePassword` should give a Latin layout even when the keyboard was last in Hangul mode. Check on a device with Gboard and Samsung Keyboard.

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| 이메일 | request `email` | trim. Send as typed; the server ignores case |
| 비밀번호 | request `password` | **never trim** or change |
| 비밀번호 확인 | none (device only) | must equal 비밀번호 exactly |
| 로그인 | `POST /auth/login {email, password}` → 200 | |
| 가입하기 | `POST /auth/signup {email, password}` → 201 | |
| Session | response `accessToken`, `refreshToken`, `expiresIn` (seconds) | store in secure storage; never log |
| Prefilled email | stored on the device | see "Arriving at 02" |
| 개인정보처리방침 URL | app constant, the same one 14 uses | **not decided** (gap 6) |

## States
| State | 02 | 03 |
|---|---|---|
| Default | frame 4 | frame 13 |
| Session expired | frame 5 | – |
| Field errors | frame 6 | frames 14, 19 |
| 401 | frames 7, 11 | – |
| 409 | – | frame 15 |
| Keyboard open, password visible | frame 8 | frame 16 |
| Submitting | frame 9 | frame 17 |
| Offline / server error | frame 10 | frame 18 |
| Dark | frame 11 | frame 19 |
| 200 % text | frame 12 | frame 20 |

01: frames 1 (light), 2 (dark), 3 (offline with a stored session). There is no empty or loading state on 02 and 03: they load nothing.

**While submitting:** keyboard closed, fields `readOnly` with normal colors, links to the other auth screen disabled, repeated taps and IME "완료" ignored. On 03, back is blocked (`PopScope(canPop: false)`, arrow at 38 %), because the account may already have been created. On 02, back leaves the app as usual.

## Interactions
| Action | Result |
|---|---|
| 로그인 / IME 완료 on 02 | validate → request. 200 → save tokens → finish autofill → `go('/applications')`. No SnackBar |
| 가입하기 / IME 완료 on the last field of 03 | validate → request. 201 → same → 04 with SnackBar "회원가입이 완료되었어요" |
| Visibility toggle | show/hide; keep focus, text and cursor. Starts hidden on every visit and hides again when a request starts |
| 02 "회원가입" | push 03 |
| 03 "로그인" / back | pop to 02 |
| 409 "이 이메일로 로그인" | pop to 02 with this email filled in, password empty, notice removed |
| "개인정보처리방침 보기" | external browser (`LaunchMode.externalApplication`); typed values stay. Failure → SnackBar "링크를 열지 못했어요" |
| SnackBar "다시 시도" | the same submit action, including validation |

No swipe, no long-press.

## Validation & errors
Checked on submit. After a failed submit, each error clears as soon as its field is valid. All invalid fields are marked together, focus goes to the first one, and it scrolls into view. The "확인이 필요한 항목이 {n}개 있어요." SnackBar from 06/10 is **not** used here: all fields fit on one page, and it would cover the form above the keyboard (decision 78).

| Field | Screen | Rule | Message |
|---|---|---|---|
| email | 02, 03 | required after trim | 이메일을 입력하세요. |
| email | 02, 03 | looks like `x@y.z`, no spaces | 올바른 이메일 주소를 입력하세요. |
| email | 02, 03 | ≤ 254 | 이메일은 254자 이하로 입력하세요. |
| password | 02, 03 | not empty | 비밀번호를 입력하세요. |
| password | **03 only** | 8–64 characters | 비밀번호는 8자 이상 64자 이하로 입력하세요. |
| 비밀번호 확인 | 03 | not empty | 비밀번호를 한 번 더 입력하세요. |
| 비밀번호 확인 | 03 | equals 비밀번호; checked again when either field changes | 비밀번호가 서로 달라요. |

- These messages are **proposed copy**: the server strings don't exist yet (gap 1). Once they do, the server's wording wins, as in 06.
- Keep the client email check loose. The server decides the rest and answers 400.
- Don't block typing past a limit, and show no counter.

| Response | 02 | 03 |
|---|---|---|
| 400 with `errors` | by key: `email`, `password` | same |
| 400 without `errors`, or unknown keys | SnackBar "로그인하지 못했어요. 잠시 후 다시 시도해 주세요." | SnackBar "가입하지 못했어요. 잠시 후 다시 시도해 주세요." |
| 401 | error notice "이메일 또는 비밀번호가 맞지 않아요" / "비밀번호 재설정은 아직 지원하지 않아요. 눈 모양 버튼을 누르면 입력한 비밀번호를 확인할 수 있어요." Keep both values, no red borders, close the keyboard, scroll to the notice | – |
| 409 | – | email error "이미 가입된 이메일이에요." + `TextButton` "이 이메일로 로그인"; focus the email |
| No connection, timeout | SnackBar "로그인하지 못했어요. 인터넷 연결을 확인해 주세요." + "다시 시도" | "가입하지 못했어요. 인터넷 연결을 확인해 주세요." + "다시 시도" |
| 5xx, anything else | "로그인하지 못했어요. 잠시 후 다시 시도해 주세요." + "다시 시도" | "가입하지 못했어요. 잠시 후 다시 시도해 주세요." + "다시 시도" |

Never show ProblemDetail `detail`, and never tell the user on 02 that an email isn't registered.

### Forgotten password
v1 can't recover an account, and the screens say so:
- **Before it matters:** the lockout note on 03, next to the password fields, and the confirm field that catches typos.
- **When it happens:** the second line of the 401 notice on 02.
- There is no "비밀번호 찾기" link and no "문의하기", because neither exists. If a support address is chosen (open question 1), it goes into the 401 notice.
- A locked-out user also can't sign up again with the same email (409) or reach 회원 탈퇴 in the app. The web deletion page must work for them.

When password reset ships, remove the lockout note, the second line of the 401 notice and the confirm field.

## Accessibility
- Reading order 02: wordmark → headline → intro → notice → 이메일 → 비밀번호 → toggle → 로그인 → 회원가입. 03: back → title → fields (toggle after 비밀번호) → note → privacy text → link → 가입하기 → 로그인.
- Toggle: label "비밀번호 표시" / "비밀번호 숨기기" (on 03 "비밀번호와 비밀번호 확인 표시" / "… 숨기기"), 48 × 48, tooltip equal to the label. The icon shows the action: `visibility_outlined` = tap to show, `visibility_off_outlined` = tap to hide.
- Password fields stay marked as passwords for TalkBack while hidden.
- Notice: `Semantics(liveRegion: true)`. When arriving with a reason, it is announced after the page title.
- On failed validation, announce the first error. While submitting, announce "로그인 중" / "가입하는 중".
- Privacy link hint: "외부 브라우저에서 열려요".
- Errors carry text, and the 401 notice an icon, never color alone.
- Text scaling: the page scrolls, helpers and notices wrap, `Wrap` rows break, and the button grows with its text.
- Contrast: existing pairs only, listed in tokens.md §10.

## API gaps
1. **Validation messages.** Ask the backend to use the messages in the table above, or tell us its own.
2. **Login should not validate password length.** If the login DTO has the 8–64 rule, a short wrong password returns 400 instead of 401. Only "not empty" is needed there.
3. **Lost refresh answer.** The refresh token is single use. If the server rotates it but the answer never arrives (tunnel, app killed), the app still holds the old token, and the next refresh is a 401. The user is signed out for no visible reason. Suggestion: accept the previous token for a short time (for example 60 seconds), or until the new one is first used.
4. **Is the 14-day limit renewed on every refresh?** The copy assumes it is: a person who opens the app at least every two weeks stays signed in. With a fixed limit, sessions end mid-use, and an open form's unsaved text would be lost.
5. **Password bytes.** Bcrypt uses at most 72 bytes, while 64 Hangul characters are 192 bytes in UTF-8. If the backend uses bcrypt, it must handle this (another algorithm, or a documented byte limit) so a valid 64-character password never causes a 500 or gets cut silently.
6. **Privacy policy URL** is not decided (same as 14 gap 5). Until it exists, debug builds hide item 6 of 03. A release build must not ship without it.
7. **Login attempt limit.** The contract has no 429. Until it does, a 429 is shown like a 5xx ("잠시 후 다시 시도해 주세요").
8. **Password reset** has no API (open question 1).

## Open questions
1. **Forgotten password before public release?** v1 has no recovery, and a locked-out user loses all records. Recommendation: fine for the closed test; add email reset before the public launch. If it can't be ready, publish a support address at least.
2. **Email typos.** Without verification, a mistyped email creates an account under an address the user doesn't expect, and could take someone else's address. Recommendation: accept for v1 (the helper text asks to check, and 설정 shows the email). Add verification together with password reset, because both need email sending.
3. **Consent at sign-up.** The design links the policy and asks for no consent, and doesn't claim that signing up means agreeing. Whether Korean privacy law needs a consent checkbox or an age check (만 14세) must be checked by someone qualified. Recommendation: keep it without a checkbox until that check, and decide it together with the policy text. A checkbox would go between the link and the button.
4. **App name and icon.** The wordmark uses the project name, and the splash has only a placeholder. Recommendation: choose the store name and icon before the closed test; both are easy to swap.
5. **Unsaved text when a session ends inside a form.** The user goes to 02 and the text is lost. Recommendation: accept for v1, provided gaps 3 and 4 are solved, because it is then very rare.
