# 07 Interview detail (면접 상세)

Mockup: `../screens/07-interview-detail.html` · Tokens: `../tokens.md` · 2026-12-17 (batch 2)

## Purpose
Review one interview (round, format, date/time, my review) and record the questions I received in it. Main action: add a question.

## Route & entry
- Route: `/applications/:applicationId/interviews/:interviewId` (pushed over the shell, no NavigationBar).
- Entry: interview card on 05; after creating an interview in 08 (replace route, so back returns to 05).
- Arguments: `applicationId`, `interviewId` (Long); optional `companyName`, `position` (from 05's Application) and optional preloaded `Interview`.
- On pop, return "changed" when the interview was edited/deleted or questions changed, so 05 refreshes.

## Layout (top → bottom)
1. **AppBar**: back (`arrow_back`, "뒤로"); no title (header carries it; optionally show "{round}차 면접" when the header scrolls out); actions `IconButton` `edit_outlined` (tooltip "면접 수정" → 08 edit), `PopupMenuButton` `more_vert` (tooltip "더보기") with one item "삭제" (`delete_outline`, `error` text).
2. **Header** (padding `lg` sides, gap `xs`):
   - `bodyMedium` onSurfaceVariant, 1 line ellipsis: "{companyName} · {position}".
   - `headlineSmall` (w600): "{round}차 면접".
   - `bodyMedium` onSurfaceVariant: "{format label} · yyyy.MM.dd (E) HH:mm".
3. **Section "면접 후기"** — header `titleMedium` (padding top `xl`, sides `lg`, bottom `sm`). Body `bodyLarge`, preserves line breaks, collapsed to **6 lines** with `TextButton` "더 보기" / "접기" (only shown when the text actually overflows).
   - Empty (null/blank): `bodyMedium` onSurfaceVariant "아직 후기를 적지 않았어요" + `TextButton` "후기 쓰기" → 08 edit (review focused).
4. **Section "받은 질문 {n}"** — `titleMedium`, count in onSurfaceVariant w500 (count hidden while loading/error/0).
5. **Question list** (gap `sm`, padding `lg` sides, bottom 88 for the FAB). Item = `Card.filled` (`surfaceContainerLow`, radius `medium`, padding `lg`, right `sm`), whole card tappable, trailing `chevron_right` (onSurfaceVariant):
   - `bodySmall` onSurfaceVariant, 1 line: "{대분류} › {categoryName}".
   - `titleMedium` question `content`, max 2 lines.
   - Row: rating badge "{n} · {label}" + (answer null/blank) `bodySmall` onSurfaceVariant "답변 없음".
6. **Extended FAB** "질문 추가" (`add`), bottom-right 16 dp, `primaryContainer`. Always enabled.

### Delete dialog (frame 3)
`AlertDialog`: "면접 기록을 삭제할까요?" / "‘{companyName}’ {round}차 면접 기록과 받은 질문 {n}개가 함께 삭제되며, 되돌릴 수 없어요." (omit "과 받은 질문 {n}개" when n = 0 or unknown) / `TextButton` 취소 · `TextButton` 삭제 (`error`).

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| Company · position | arg `companyName`, `position` (else `GET /applications/{applicationId}`) | 1 line ellipsis |
| Round title | Interview `round` | "{round}차 면접" |
| Format | Interview `format` | ONSITE 대면 · VIDEO 화상 · PHONE 전화 |
| Date/time | Interview `interviewedAt` (LocalDateTime, no TZ) | "yyyy.MM.dd (E) HH:mm", Korean weekday |
| Review | Interview `review` (≤ 2000) | 6-line collapse; empty copy when null/blank |
| Question count | `GET /interviews/{interviewId}/questions` length | |
| Category line | Question `questionType` + `categoryName` | "{인성 질문/직무 질문/기타 질문} › {name}" |
| Question | Question `content` | 2 lines |
| Rating badge | Question `rating` | ratingLow (1–2) / Mid (3) / High (4–5) + label |
| "답변 없음" | Question `answer` | shown when null/blank |
| Order | API order (id asc = input order) | do not re-sort |

## States
- **Default** (frame 1).
- **Empty review + no questions** (frame 2): review empty copy + "후기 쓰기"; inline `Card.filled` centered: `forum_outlined` 24, "아직 기록한 질문이 없어요" `titleSmall`, body `bodyMedium` "기억이 생생할 때 받은 질문과 내 답변을 남겨 두면, 다른 회사에서 같은 종류의 질문이 나왔을 때 모아 볼 수 있어요." No extra button (FAB).
- **Loading** (frame 4): both GETs in parallel; header/review and question list skeletons independent. Preloaded Interview → render header immediately.
- **Questions-only error** (frame 5): inline card, `error_outline` (error), "질문을 불러오지 못했어요", `TextButton.icon` "다시 시도". FAB stays.
- **Interview 404** (frame 6): "면접 기록을 찾을 수 없어요" / "이미 삭제되었을 수 있어요." / `FilledButton` "돌아가기" (pop changed). Network/5xx: "면접 기록을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / "다시 시도".
- **Long review expanded** (frame 7, dark).

## Interactions
| Action | Result |
|---|---|
| Question card | push 09 with `questionId`, `context { applicationId, interviewId, companyName, round, format, interviewedAt }`, `sequence` = ordered question ids, `preloaded` question |
| FAB 질문 추가 | push 10 create (`interviewId`, context). On result: append to the list (or refetch); SnackBar "질문을 저장했어요" |
| Edit icon / "후기 쓰기" | push 08 edit with the Interview (and `focus: review`). On result: update header/review |
| 더보기 → 삭제 | dialog → `DELETE /applications/{applicationId}/interviews/{interviewId}` → pop(changed); SnackBar on 05 "면접 기록을 삭제했어요" |
| 더 보기 / 접기 | expand / collapse review |
| Return from 09 with changed | refetch questions |
| Pull to refresh | refetch both |
No swipe actions.

## Validation & errors
- Delete 404 → treat as success (already gone): pop + SnackBar.
- Delete network failure → SnackBar "삭제하지 못했어요" + action "다시 시도".
- Never show ProblemDetail `detail` verbatim.
- Business rule: interviews and questions can be added **even after the application's result is final** — nothing here is locked, so no lock UI is needed.

## Accessibility
- Reading order: header → 면접 후기 → 받은 질문 → FAB.
- Header merged semantics: "{companyName} {position}, {round}차 면접, {format}, {yyyy년 M월 d일 E요일 HH시 mm분}".
- Question card merged label: "{대분류} {categoryName}. {content}. 자기 평가 {n}점, {label}.{ 답변 없음.}" chevron decorative.
- Icon-only buttons: tooltips "뒤로", "면접 수정", "더보기".
- "더 보기" button semantics: "면접 후기 더 보기" / "면접 후기 접기".
- Text scaling: header wraps; category line ellipsis (full label in semantics); badge row is a `Wrap`.

## API gaps
1. **Question count on the Interview** — 05's interview cards ("질문 N개") still have no count; 07 gets it from the questions list, but 05 would need N extra calls. Suggest `questionCount` on the Interview response.
2. **Company/position** are not in the Interview response; passed from 05 (fallback: `GET /applications/{applicationId}`, a third call).

## Open questions
1. Should 07 show the application result (e.g. 불합격) as context? Current: no — it lives on 05, and the 07 header is about the interview.
2. Reorder questions (drag) to match the real interview order? Not designed; the API has no order field (id order only).
