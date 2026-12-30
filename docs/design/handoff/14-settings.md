# 14 Settings (설정) · 15 Account deletion (회원 탈퇴) · Open-source licenses

Mockup: `../screens/14-settings.html` · Tokens: `../tokens.md` · 2026-12-22 (batch 5) · decisions 66–69 · **updated 2026-12-29 (batch 6, decisions 79, 85): planned auth contract filled in**

> **Auth is planned, not built.** The endpoints below come from the contract in project-context ("Auth API contract") and may still change until `/v3/api-docs` shows them. The pre-auth build ships frame 2 only. Login, sign-up and session rules: `01-auth-entry.md`.

## Purpose
- 14: the one place for account actions (logout, delete account) and the legally required information (privacy policy, open-source licenses, app version). Nothing else: the app has no preferences worth a setting (decision 66).
- 15: delete the account and all its data from inside the app, with one clear confirmation step (Play policy, `play-store/requirements.md`).
- Licenses: credit the open-source parts, including the server-side embedding model (CC BY-SA 4.0 attribution).

## Route & entry
| Screen | Route | Entry | Args |
|---|---|---|---|
| 14 설정 | `/settings` | NavigationBar tab 4 (`settings_outlined` / `settings`) | none |
| 15 회원 탈퇴 | `/settings/delete-account` | 14 "회원 탈퇴" row | none |
| 오픈소스 라이선스 | `/settings/licenses` | 14 "오픈소스 라이선스" row | none |
| Flutter license list | `showLicensePage(...)` | licenses page "앱에 포함된 오픈소스" | — |

15 and the licenses page are pushed over the shell without the NavigationBar (decision 7).

## Layout (top → bottom)

### 14 설정
1. **NavigationBar shell** (same as 04; "설정" selected).
2. **AppBar**: title "설정" `titleLarge`, no actions.
3. **`ListView`**:
   1. **Section header "계정"** (auth builds only) — `titleSmall` onSurfaceVariant, padding `lg` sides, `lg` top, `sm` bottom; `Semantics(header: true)`.
   2. **Account row** — `ListTile` (display only, `enabled: true` but no `onTap`), leading `Icons.account_circle_outlined` 24 onSurfaceVariant, title `bodyLarge` = login identifier (wraps; break anywhere for long emails), subtitle `bodyMedium` onSurfaceVariant "로그인한 계정". Min height 72.
   3. **로그아웃** — `ListTile`, leading `Icons.logout`, title "로그아웃". Tap → logout dialog.
   4. **회원 탈퇴** — `ListTile`, leading `Icons.person_remove_outlined`, title "회원 탈퇴", trailing `chevron_right`. Tap → push 15. Normal onSurface text (red is reserved for the final confirm button; decision 41 pattern).
   5. `Divider` (`outlineVariant`, vertical margin `sm`).
   6. **Section header "정보"**.
   7. **개인정보처리방침** — leading `Icons.privacy_tip_outlined`, trailing `Icons.open_in_new`. Tap → `launchUrl(privacyPolicyUrl, mode: LaunchMode.externalApplication)`.
   8. **오픈소스 라이선스** — leading `Icons.description_outlined`, trailing `chevron_right`. Tap → push licenses page.
   9. **앱 버전** — leading `Icons.info_outline`, title "앱 버전", trailing `bodyMedium` onSurfaceVariant "{version} ({buildNumber})" from `package_info_plus`. Not tappable.
   - `ListTile` defaults: min height 56, content padding `lg` left / `xl` right, gap leading→title `lg` 16.
   - Pre-auth build: items 1–5 omitted entirely (frame 2).

### Logout dialog (frame 5)
`AlertDialog`: title "로그아웃할까요?" · content "기록은 서버에 그대로 남아 있어요. 다시 로그인하면 이어서 볼 수 있어요." · actions `TextButton` "취소" · `TextButton` "로그아웃" (primary color, **not** error: nothing is destroyed).

### 15 회원 탈퇴 (frames 6–8)
1. **AppBar**: back `arrow_back` (tooltip "뒤로"), title "회원 탈퇴".
2. **Body** (`ListView`, padding `lg` sides):
   - `headlineSmall` "탈퇴하면 모든 기록이 삭제돼요" (top `sm`).
   - `bodyMedium` onSurfaceVariant "{login identifier} 계정과 함께 아래 기록이 모두 지워져요." (identifier omitted if unavailable: "계정과 함께 아래 기록이 모두 지워져요.") — top `sm`, bottom `lg`.
   - 4 bullet rows (`Row`, icon `Icons.delete_outline` 20 onSurfaceVariant decorative (not `remove_circle_outline`, which means 지원 철회) + `bodyLarge`, vertical padding `xs`): "지원 내역과 면접 기록" · "질문, 내 답변, 자기 평가" · "직접 추가한 카테고리" · "로그인 정보".
   - Notice box (top `lg`): `surfaceContainerHighest`, radius `small`, padding `md` / `lg`, `info_outline` 20 + `bodyMedium` onSurfaceVariant "삭제한 기록은 되돌릴 수 없어요. 다시 가입해도 이전 기록은 돌아오지 않아요."
   - **Confirm checkbox** (top `sm`): `CheckboxListTile(controlAffinity: leading, contentPadding: EdgeInsets.zero)`, title `bodyLarge` "위 내용을 확인했고, 모든 기록을 삭제하는 데 동의해요". Unchecked by default; not remembered.
3. **Bottom bar** (fixed, outside the scroll; padding `md` top, `lg` sides/bottom, `SafeArea`): full-width `FilledButton` "회원 탈퇴", styled `backgroundColor: error`, `foregroundColor: onError`. Disabled (Flutter default: onSurface 12 % / 38 %) until the checkbox is checked. While deleting: 18 dp `CircularProgressIndicator` (onError) + "탈퇴 처리 중…".

### Open-source licenses page (frame 9)
1. **AppBar**: back, title "오픈소스 라이선스".
2. **Section "서버에서 사용하는 모델"** — `titleSmall` onSurfaceVariant + `bodySmall` onSurfaceVariant "비슷한 질문 후보를 찾을 때 서버에서 사용해요. 앱에는 포함되어 있지 않아요."
3. **Model cards** (`Card.filled`, `surfaceContainerLow`, radius `medium`, padding `lg`, gap `xs`; list gap `md`):
   - Title `titleMedium` model id.
   - Key/value grid (`bodySmall`; key onSurfaceVariant, 72 dp column; value onSurface).
   - `TextButton.icon` (`open_in_new` 18) "모델 페이지 보기" → external browser. Min height 48.
   | Card | 만든 이 | 라이선스 | 3rd row | Link |
   |---|---|---|---|---|
   | ko-sroberta-multitask | jhgan | CC BY-SA 4.0 | 변경 사항: "제작자가 배포한 int8 ONNX 버전을 수정 없이 사용" | https://huggingface.co/jhgan/ko-sroberta-multitask |
   | klue/roberta-base | KLUE Benchmark (Park 외, 2021) | CC BY-SA 4.0 (**confirm**, open question 3) | 관계: "ko-sroberta-multitask의 기반 모델" | https://huggingface.co/klue/roberta-base |
4. `TextButton.icon` "CC BY-SA 4.0 라이선스 전문" → https://creativecommons.org/licenses/by-sa/4.0/deed.ko
5. `Divider`, then `ListTile` (two-line) "앱에 포함된 오픈소스" / "Flutter 패키지, Pretendard 글꼴, Material Icons", trailing `chevron_right` → `showLicensePage(context: context, applicationName: 'interview-loop', applicationVersion: '{version} ({buildNumber})')`.
6. **`LicenseRegistry.addLicense`** at app start: Pretendard (OFL 1.1 text, tokens.md §2) and both model notices (same text as the cards + license URL), so the Flutter list is complete on its own.

Sources checked 2026-12-22: the ko-sentence-transformers GitHub README states "CC-BY-SA-4.0 license" and that `klue/roberta-base` was the pretrained base; the KLUE GitHub repo states "This work is licensed under a Creative Commons Attribution-ShareAlike 4.0 International License". **Neither Hugging Face model card shows a license tag** (checked page + API). The backend owner should confirm both before release.

## Data binding
| UI element | Source | Format rule |
|---|---|---|
| Account row title, 15 identifier | `GET /me` → `email` (planned) | as returned; wrap; never truncate |
| Section 계정 visible | auth state in the app (token present) | omit section when the build has no auth |
| 로그아웃 | `POST /auth/logout {refreshToken}` → 204 (planned) + local token removal | local removal always happens |
| 회원 탈퇴 request | `DELETE /me` → 204 (planned) | no body; the account and all its data are deleted immediately |
| 개인정보처리방침 URL | app constant / remote config (**gap 5**, URL not decided) | must be public https, no login |
| 앱 버전 | `package_info_plus` `version`, `buildNumber` | "{version} ({buildNumber})" |
| Model cards | static app strings (not API) | as in the table above |

## States
### 14
- **Default, signed in** (frame 1).
- **Pre-auth build** (frame 2): only 정보 section.
- **Account loading** (frame 3): only the account row shows two skeleton bars (200×16, 96×12, `surfaceContainerHigh`, radius `extraSmall`); everything else renders and works. Skip if the identifier is cached locally.
- **Account error** (frame 4): row shows `error_outline` (error color) + "계정 정보를 불러오지 못했어요" / "로그아웃과 탈퇴는 그대로 할 수 있어요" + `TextButton.icon` `refresh` "다시 시도" under it. Never a full-screen error: deletion and the privacy link must stay reachable.
- **Dark** (frame 10).
- No empty state (static list).

### 15
- **Unchecked** (frame 6): button disabled.
- **Checked** → button enabled (error filled).
- **Deleting** (frame 7): progress in button, checkbox locked, back blocked (`PopScope(canPop: false)`; app-bar back visually disabled at 38 %).
- **Failed** (frame 8): SnackBar "탈퇴하지 못했어요. 잠시 후 다시 시도해 주세요." + "다시 시도"; checkbox stays checked.
- **Success**: no screen of its own → see Interactions.

### Licenses page
Static; no loading/error. External link failure → SnackBar "링크를 열지 못했어요".

## Interactions
| Action | Result |
|---|---|
| 로그아웃 row | logout dialog |
| Dialog 로그아웃 | `POST /auth/logout` without waiting for the answer → delete stored tokens and the stored email → reset repositories/ViewModels → `go('/login')` clearing the stack. Server failure is ignored; local logout always succeeds |
| 회원 탈퇴 row | push 15 |
| 15 checkbox / its label | toggle; enables/disables the button |
| 15 회원 탈퇴 button | `DELETE /me`. **204** → clear tokens, stored email and caches → `go('/login')` (stack cleared) → SnackBar on 02 "회원 탈퇴가 완료되었어요. 그동안 이용해 주셔서 감사해요." **401** → silent refresh and one retry; if the refresh is also rejected → `go('/login')` with reason `deleteNeedsLogin` (inline notice on 02, see `01-auth-entry.md`; replaces the earlier SnackBar). **Network/5xx** → frame 8 |
| 개인정보처리방침 | external browser; failure → SnackBar "링크를 열지 못했어요" |
| 오픈소스 라이선스 | push licenses page |
| Model "모델 페이지 보기" / license link | external browser |
| 앱에 포함된 오픈소스 | `showLicensePage` |
| 14 tab re-selected | refetch account data (if loaded from server) |
No swipe, no long-press.

## Validation & errors
- 15 has no text input: no password re-entry (decided 2026-12-29).
- Never show ProblemDetail `detail` verbatim.
- A second tap on 회원 탈퇴 while deleting is impossible (button replaced by progress).

## Accessibility
- Section headers: `Semantics(header: true)`.
- Account row: merged "로그인한 계정, {identifier}"; not announced as a button.
- 앱 버전: merged "앱 버전 {version}, 빌드 {buildNumber}".
- 개인정보처리방침: semantics hint "외부 브라우저에서 열려요" (the `open_in_new` icon is decorative).
- 15: reading order headline → body → bullets → notice → checkbox → button. Disabled button keeps its label; the checkbox label right above explains what enables it (readable full-contrast text, tokens.md rule). While deleting, announce "탈퇴 처리 중" (`SemanticsService.announce`); on failure, the SnackBar text is announced.
- Destructive meaning is carried by the words ("회원 탈퇴", "삭제돼요", "되돌릴 수 없어요"), not only by the red button.
- Targets: all rows ≥ 56 dp, checkbox row ≥ 56, link buttons ≥ 48.
- Text scaling: tiles grow vertically; the version text moves under the title if it can't fit (`ListTile` handles trailing text; at textScale > 1.5 put it in `subtitle`). 15's bottom bar stays fixed; the body scrolls. Long emails wrap.
- Contrast (calculated, WCAG 2.x): error-filled button text `onError` on `error` **6.46 : 1 light / 7.71 : 1 dark**; error icon `error` on surface 6.16 / 10.9 : 1 (non-text, paired with text); notice onSurfaceVariant on surfaceContainerHighest 7.22 / 7.21 : 1; checkbox border onSurfaceVariant on surface 8.87 / 10.9 : 1 (non-text). Everything else is a standard role pair.

## API gaps
Gaps 1–3 are answered by the planned contract (2026-12-29); the endpoints still have to be built.
1. ~~**Current-user read**~~ **Answered:** `GET /me` → `{id, email}`; 401 without a valid token.
2. ~~**Logout**~~ **Answered:** `POST /auth/logout {refreshToken}` → 204, also for an unknown token.
3. ~~**Account deletion endpoint**~~ **Answered:** `DELETE /me` → 204; the user and all owned data are deleted immediately; 401 for an expired session.
   - Remaining case: if the deletion succeeds but the answer is lost, "다시 시도" gets a 401, the refresh is rejected, and 02 asks the user to log in to an account that no longer exists. Suggestion for the backend: none needed for v1. The app should remember that a `DELETE /me` ended without an answer; if the session is then rejected, it sends `deleteNeedsLogin` with the body "탈퇴가 이미 완료되었을 수 있어요. 다시 로그인되지 않으면 탈퇴된 거예요." instead of the usual one.
4. **Data ownership**: today categories created by users are shared (no owner, project-context). Deletion of "직접 추가한 카테고리" requires the owner column planned for stage 5. The contract says "all owned data", so the owner column has to ship with it.
5. **Privacy policy URL** and a **web account-deletion page URL** (Play requires the latter on the store listing, not in the app). Neither exists yet. 03 회원가입 links the same privacy policy URL. The web deletion page must also work for a user who forgot the password, because v1 has no password reset.
6. ~~**Re-authentication**~~ **Decided 2026-12-29:** none. 15 keeps the checkbox only.
7. (Optional) per-type data counts for 15 ("지원 내역 32개가 삭제돼요"). Not designed; the plain list is enough.

## Open questions
1. ~~Is the app **login-required**?~~ **Decided 2026-12-29:** yes, the release app requires login (02 before everything).
2. ~~Should 15 require **password re-entry**?~~ **Decided 2026-12-29:** no, checkbox only.
3. **Confirm the licenses** of jhgan/ko-sroberta-multitask and klue/roberta-base (Hugging Face shows no license tag; the GitHub repos state CC BY-SA 4.0). Also: should the training datasets (KorNLI/KorSTS, used by the model) be credited too?
4. Retention after deletion (backups, legal retention): must be stated in the privacy policy; does 15 need a line about it? The contract deletes the data immediately, so only database backups are left to describe.
5. Should 14 offer a **문의하기** (contact) row? Not required by policy; omitted for minimalism. If a support address is chosen for forgotten passwords (`01-auth-entry.md` open question 1), add it here too.
