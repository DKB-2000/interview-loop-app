# 05 Application detail (지원 내역 상세)

Mockup: `../screens/05-application-detail.html` · Tokens: `../tokens.md` · 2026-12-15

## Purpose
Check one application, change its result and stage, and open or add its interviews.

## Route & entry
- Route: `/applications/:applicationId` (pushed over the shell, no NavigationBar).
- Entry: card tap on 04; after creating in 06 (replace route); deep links later.
- Argument: `applicationId` (Long).
- On pop, return a "changed" flag so 04 refreshes.

## Layout (top → bottom)
1. **AppBar**: leading back (`Icons.arrow_back`, tooltip "뒤로"); no title (the header shows the company); actions: `IconButton` `edit_outlined` (tooltip "지원 내역 수정" → 06 edit), `PopupMenuButton` `more_vert` (tooltip "더보기") with one item "삭제" (`delete_outline`, `error` color text).
   - Optional: when the header scrolls out, show the company name as AppBar title (`titleLarge`).
2. **Header** (padding `lg` 16 sides, bottom `lg`): company `headlineSmall` (w600); position `bodyLarge` onSurfaceVariant; row: source label `bodyMedium` onSurfaceVariant + `TextButton.icon` "공고 보기" (`open_in_new`), right-aligned.
3. **Status card** (`Card.outlined`, `outlineVariant` border, radius `medium` 12, margin `lg` sides):
   - (final results only) **Summary strip** `surfaceContainerLow`, padding `md`/`lg`, `titleSmall`: "{stage label}에서 {result label}".
   - **Result row** (min height 64, padding `md` vertical, `lg` left, `sm` right): label "결과" `titleSmall` onSurfaceVariant (fixed 36dp column) · result badge · `TextButton` "결과 변경".
   - `Divider` (`outlineVariant`).
   - **Stage row**: label "단계" · stage label `titleMedium` + stageName `bodyMedium` onSurfaceVariant (2nd line, if not blank) · `TextButton` "단계 변경".
   - **Locked notice** (final results only): container `surfaceContainerHighest`, radius `small` 8, padding `md`, `lock_outline` 18 + `bodySmall` onSurfaceVariant: "결과가 확정되어 단계를 바꿀 수 없어요. 결과를 ‘진행 중’으로 되돌리면 다시 바꿀 수 있어요." "단계 변경" is **disabled** (not hidden).
4. **Info rows** (padding `sm` vertical, `lg` sides; key column 64dp `bodyMedium` onSurfaceVariant; value `bodyMedium`): 지원일, 마감일, 메모 (max 3 lines; tap row to expand — optional). Rows with null values are hidden.
5. **Section header** "면접 기록 {count}" `titleMedium` (count in onSurfaceVariant w500). Padding top `xl` 24.
6. **Interview list** (gap `sm` 8): `Card.filled` rows, tap → 07. Content: "{round}차 면접 · {format label}" `titleMedium`; "{yyyy.MM.dd (E) HH:mm}" `bodySmall` onSurfaceVariant (+ " · 질문 N개" when available, see API gaps); review preview `bodyMedium` onSurfaceVariant max 2 lines; trailing `chevron_right`.
7. **Extended FAB** "면접 추가" (`add`), bottom-right 16dp, `primaryContainer`. Always enabled (interviews allowed after a final result). Bottom list padding 88.

### Result change sheet (frame 3)
`showModalBottomSheet`: title "결과 변경"; four `RadioListTile`s (min height 56) whose titles are the result badges (icon + text); notice (info icon) shown only while current result is 진행 중: "합격 · 불합격 · 지원 철회로 바꾸면 단계는 더 이상 바꿀 수 없어요. 현재 단계 ‘{stage}’(으)로 기록돼요."; actions right-aligned: `TextButton` 취소, `FilledButton` 저장 (disabled until a different value is chosen; shows progress while saving).

### Stage change sheet (frame 4)
`showModalBottomSheet(isScrollControlled: true)`: title "단계 변경"; 10 `RadioListTile`s (min height 48) in StageType order; `TextField` outlined label "단계 상세 이름 (선택)", helper "예: 1차 실무 면접, 라이브 코딩", prefilled with current stageName; actions 취소 / 저장 (FilledButton). Respect keyboard insets (`MediaQuery.viewInsets`).

### Delete dialog (frame 6)
`AlertDialog` (`surfaceContainerHigh`, radius 28): title "지원 내역을 삭제할까요?"; body "‘{company}’ 지원 내역과 면접 기록 {n}개가 함께 삭제되며, 되돌릴 수 없어요." (omit "과 면접 기록 {n}개" when n = 0 or unknown); actions `TextButton` 취소, `TextButton` 삭제 (foreground `error`).

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| Company | `companyName` | `headlineSmall`, wraps (no ellipsis) |
| Position | `position` | wraps |
| Source | `source` | ApplicationSource label |
| 공고 보기 | `jobPostingUrl` | hidden when null/blank; open with `url_launcher` (external app) |
| Result badge | `result` | badge map (tokens Extended colors) |
| Summary strip | `stageType`, `result` | only when result ∈ {PASSED, REJECTED, WITHDRAWN}: "{stage label}에서 {result label}" |
| Stage | `stageType`, `stageName` | label; stageName 2nd line if not blank |
| Stage lock | `result` | locked when result ≠ IN_PROGRESS (client mirror of the 409 rule) |
| 지원일 | `appliedAt` | yyyy.MM.dd; hidden when null |
| 마감일 | `deadline` | yyyy.MM.dd + " (D-n)" when result = IN_PROGRESS and ≥ today ("(오늘)" when today); hidden when null |
| 메모 | `memo` | max 3 lines; hidden when null/blank |
| Interview count | `GET …/interviews` length | |
| Interview title | `round`, `format` | "{round}차 면접 · {대면/화상/전화}" |
| Interview date | `interviewedAt` (LocalDateTime, no TZ) | "yyyy.MM.dd (E) HH:mm" with Korean weekday (월…일); treat as local time |
| Review preview | `review` | 2 lines ellipsis; hidden when null/blank |
| Interview order | — | API returns `interviewedAt` asc; **display newest first** (reverse) |

## States
- **Default (진행 중)**: frame 1.
- **Final result / locked**: frame 2 (불합격), frame 11 (지원 철회, dark), frame 5 (합격).
- **Empty interviews** (frame 7): inline `Card.filled` centered: `forum_outlined` 24, "아직 면접 기록이 없어요" `titleSmall`, "면접을 본 뒤 차수·형식·일시와 후기를 남겨 두면 질문을 모아 볼 수 있어요." `bodyMedium`. No extra button (FAB).
- **Loading** (frame 8): run both GETs in parallel; skeletons for header/status card and interview section independently. Edit/more/FAB appear after the application loads.
- **Interview section error** (frame 9): inline card with `error_outline` (error color), "면접 기록을 불러오지 못했어요", `TextButton.icon` "다시 시도".
- **Full error**: 404 (frame 10) "지원 내역을 찾을 수 없어요" / "이미 삭제되었을 수 있어요." / `FilledButton` "목록으로 돌아가기" (pop + refresh 04). Network/5xx: "지원 내역을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / "다시 시도".

## Interactions
| Action | Result |
|---|---|
| 결과 변경 → 저장 | `PATCH /applications/{id}/result {result}` → update UI from the response; SnackBar "결과를 ‘{label}’(으)로 바꿨어요" |
| 단계 변경 → 저장 | `PATCH /applications/{id}/stage {stageType, stageName}`; blank stageName → `null`; SnackBar "단계를 ‘{label}’(으)로 바꿨어요" |
| Disabled 단계 변경 tap | nothing (disabled); the notice explains why |
| Edit icon | push 06 in edit mode with current values |
| 더보기 → 삭제 | dialog → `DELETE /applications/{id}` → pop to 04, SnackBar "지원 내역을 삭제했어요" |
| Interview card | push 07 `/applications/{id}/interviews/{interviewId}` |
| FAB 면접 추가 | push 08 interview form; on success refresh interview list |
| Pull to refresh | re-fetch both calls |

## Validation & errors
- **409 on PATCH /stage** (result became final elsewhere / stale screen): close the sheet, re-fetch the application, show SnackBar (no action) "이미 결과가 확정되어 단계를 바꾸지 못했어요. 최신 정보로 새로고침했어요." The screen then shows the locked state (frame 5).
- 400 on PATCH /stage: map `errors.stageType` to a message under the radio list (should not occur since a value is always selected).
- 404 on any PATCH/DELETE: show the 404 full-screen state.
- Network failure on save: keep the sheet open, SnackBar "저장하지 못했어요" with action "다시 시도".
- Never show ProblemDetail `detail` verbatim; use the copy above.

## Accessibility
- Reading order: header → status card (summary, result, stage, notice) → info → interviews → FAB.
- Result row semantics: "결과, {label}, 결과 변경 버튼". Stage row: "단계, {label} {stageName}". Disabled button announces "사용 중지됨"; the notice text is read right after it (keep it in the same `Semantics` container or directly following).
- Lock is communicated by text + icon, not color.
- Icon-only buttons: tooltips "뒤로", "지원 내역 수정", "더보기".
- Radio sheets: each RadioListTile ≥ 48dp; badge icon inside the result options is decorative.
- Text scaling: header wraps; status row label column grows (use `IntrinsicWidth` or a min width instead of fixed 36dp when scale > 1.3); TextButtons may move below the value — use `Wrap` / `OverflowBar`.
- Contrast: notice text onSurfaceVariant on surfaceContainerHighest 7.22 : 1 (light) / 7.21 : 1 (dark).

## API gaps
1. **Questions per interview** ("질문 N개"): needs the planned Question API (e.g. a count on each interview, or the question list). Hide this text until available.
2. **Interview detail/update/delete endpoints** (`GET/PUT/DELETE /applications/{id}/interviews/{interviewId}`) do not exist yet; needed by 07/08 which this screen navigates to.
3. **Stage history** (when each stage changed) is not stored; the design shows only the current stage on purpose.

## Open questions
1. Should changing result back to 진행 중 require confirmation? Current: no (result can change anytime per business rules).
2. Is "stageName" meant to be cleared when the stage changes? Current: the field is prefilled with the old value and the user edits it.
3. Should the status-card summary also appear for 진행 중 (e.g. "실무 면접 진행 중")? Current: final results only.
