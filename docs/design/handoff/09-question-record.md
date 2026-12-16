# 09 Question record (질문 기록: detail + create/edit)

Mockup: `../screens/09-question-record.html` · Tokens: `../tokens.md` · 2026-12-15
Covers inventory items **09 Question detail** and **10 Question create/edit form** in one route.

> **The Question API does not exist yet.** Field names below are *descriptive placeholders*, not API facts. Replace them with the real names once the backend/OpenAPI defines them. See "API gaps".

## Purpose
Read and record one interview question: what was asked, what I answered, how well I think I did (1–5), and tags. Low ratings feed the weakness note (13); similar questions across companies feed 11/12.

## Route & entry
- View: `/applications/:applicationId/interviews/:interviewId/questions/:questionId`
- Create: `/applications/:applicationId/interviews/:interviewId/questions/new` (full-screen dialog)
- Edit: same as view + `?edit=1`, or push the form as a full-screen dialog (`MaterialPageRoute(fullscreenDialog: true)`).
- Entry points: 07 interview detail (question list tap / "질문 추가"), 12 repeated question detail, 13 weakness note card.
- Arguments: ids above; optional `sequence` (ordered question ids of the interview) to drive the pager; optional preloaded question object.

## Layout (top → bottom)

### View mode (frames 1, 8)
1. **AppBar**: back; title "질문 기록" `titleLarge`; actions `edit_outlined` (tooltip "질문 수정"), `more_vert` menu with "삭제".
2. **Context line** `bodySmall` onSurfaceVariant, padding `lg` sides, bottom `md`: "{companyName} · {round}차 면접 · {format label} · {yyyy.MM.dd (E)}" (1 line ellipsis).
3. **Question** `titleLarge` (wraps, no clamp), padding `lg` sides.
4. **Tags**: `Wrap` of non-interactive chips (`Chip`, border `outlineVariant`, `labelLarge`), gap `sm`, top `md`. Hidden when none.
5. **자기 평가** block (top `lg`, gap `sm`): label `titleSmall` onSurfaceVariant; rating badge "{n} · {label}" (`ratingLow` 1–2 / `ratingMid` 3 / `ratingHigh` 4–5) + for 1–2 a `bodyMedium` onSurfaceVariant hint "1~2점 질문은 약점 노트에 모여요".
6. **내 답변** block: label `titleSmall` onSurfaceVariant; answer `bodyLarge`, preserves line breaks. Empty: "아직 답변을 적지 않았어요" onSurfaceVariant + `TextButton` "답변 쓰기" (opens edit, focuses the answer field).
7. **Repeated link card** (top `xl`): container `tertiaryContainer`, radius `medium`, padding `md`/`lg`, `repeat` icon, title `titleSmall` "다른 회사 {n}곳에서도 받은 질문", subtitle `bodySmall` company names (max 3 + "외 N곳"), trailing `chevron_right`. Whole card tappable → 12. Hidden when n = 0.
8. **Pager bar** (bottom, height 72, top border `outlineVariant`): `TextButton.icon` "이전 질문" (`chevron_left`) · "{i} / {total}" `bodyMedium` onSurfaceVariant · `TextButton.icon` "다음 질문" (`chevron_right`, trailing). Disabled at ends. Hidden when no `sequence` (opened from 11/12/13) or total = 1.

### Edit / create mode (frames 2, 3)
Full-screen dialog `Scaffold`:
1. **AppBar**: leading `close` (tooltip "닫기"); title "질문 수정" / "질문 추가"; action `TextButton` "저장" (single primary action; replaced by a 24dp `CircularProgressIndicator` while saving).
2. **Context line** (same as view).
3. **Form** (`ListView`, padding `sm` top, `lg` sides, gap `xl` 24 between fields):
   - **질문 \*** — `TextField` outlined, multiline (minLines 1, maxLines 4), label "질문 *", hint "받은 질문을 적어 주세요", `textInputAction: next`.
   - **내 답변** — `TextField` outlined, multiline (minLines 5), label "내 답변", hint "기억나는 만큼 적어 두세요 (나중에 써도 돼요)", helper "면접에서 실제로 한 답변을 적어 두세요".
   - **자기 평가 \*** — header row: `titleSmall` "자기 평가 *" + selected meaning `bodyMedium` w500 right ("2 · 불만족" / "선택 안 함"). `SegmentedButton<int>` 5 segments "1"…"5", single select, `emptySelectionAllowed: true` (for create), check icon on the selected segment. Under it `bodySmall` captions: left "1 매우 불만족", right "5 매우 만족". When 1–2 selected: notice (`surfaceContainerHighest`, `flag_outlined`) "1~2점으로 평가한 질문은 약점 노트에 추가돼요."
   - **태그** — outlined container holding `InputChip`s (`secondaryContainer`, delete icon `close` 18 with its own 48dp target, tooltip "{tag} 태그 삭제") + inline text input (hint "태그 입력 후 Enter"; also commit on comma). Below: "자주 쓴 태그" `bodySmall` + `ActionChip`s with `add` icon (top 2–5 most used, excluding already added).
4. **Discard dialog** (frame 4): `AlertDialog` "수정한 내용을 버릴까요?" / "저장하지 않은 내용은 사라져요." / `TextButton` 계속 수정, `TextButton` 버리기 (error color). Triggered by close or system back (`PopScope`) only when the form is dirty.

### Delete dialog (frame 5)
"이 질문을 삭제할까요?" / "답변과 자기 평가도 함께 삭제되고, 반복 질문과 약점 노트에서도 빠져요. 되돌릴 수 없어요." / 취소 · 삭제 (error).

## Data binding
| UI element | Source | Format rule |
|---|---|---|
| Context: company | Application `companyName` (existing API, via applicationId) | |
| Context: round/format/date | Interview `round`, `format`, `interviewedAt` (existing API) | "{round}차 면접 · {대면/화상/전화} · yyyy.MM.dd (E)". No single-interview GET exists yet: take it from `GET /applications/{id}/interviews` or pass it as an argument |
| Question text | **GAP** question text | required |
| My answer | **GAP** answer text | optional |
| Self-rating | **GAP** rating (integer 1–5 assumed) | label map 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족 |
| Tags | **GAP** tag list (strings) | display as entered; de-duplicate case-insensitively |
| 자주 쓴 태그 | **GAP** user's tag usage list | top N by count |
| Repeated card | **GAP** group membership: other companies asking a similar question + group id | hidden when 0 |
| Pager | **GAP** ordered question ids of the interview | from 07's list |

## States
- **View default**: frame 1 (rating 2, repeated). Variant: rating 4 without repeated card, first item (frame 8, dark).
- **Answer empty**: copy + "답변 쓰기" (described above).
- **Edit**: frame 2. **Create with validation error**: frame 3.
- **Loading**: frame 6 skeleton. If a preloaded object was passed, render it immediately and refresh silently.
- **Error**: frame 7 "질문을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / "다시 시도". 404: "질문을 찾을 수 없어요" / "이미 삭제되었을 수 있어요." / "돌아가기".
- **Saving**: 저장 → progress; fields read-only.
- **Save failed**: stay, SnackBar "저장하지 못했어요" + action "다시 시도".

## Interactions
| Action | Result |
|---|---|
| Edit icon / "답변 쓰기" | open edit form (prefilled) |
| 저장 (create) | create → replace with view mode of the new question; SnackBar "질문을 저장했어요" |
| 저장 (edit) | update → back to view mode; SnackBar "저장했어요"; if rating moved into/out of 1–2, the weakness note changes accordingly (server-side expectation) |
| Close / back with changes | discard dialog |
| 더보기 → 삭제 | dialog → delete → pop; SnackBar "질문을 삭제했어요" |
| Repeated card | push 12 with group id |
| 이전/다음 질문 | replace current view with the neighbor question (no page stack growth) |
| Tag Enter / comma | commit chip; empty input ignored |
| Chip delete icon | remove tag |

## Validation & errors
- Client: 질문 required → "질문을 입력하세요."; 자기 평가 required → "자기 평가를 선택하세요." (segmented border + label turn `error`). On 저장 with errors: SnackBar "입력하지 않은 항목이 있어요." and focus the first invalid field.
- Max lengths: **unknown** (API not defined). Add `maxLength` + counter once the backend sets limits (existing API uses 1000 for memo, 2000 for review as reference only).
- Server 400 `errors{field: message}` → show the message under the matching field; unknown keys → SnackBar with the first message.
- 404 on save → SnackBar "이미 삭제된 질문이에요" and pop.

## Accessibility
- SegmentedButton segments need semantics labels "{n}점, {label}" (the visible text is only the number); group label "자기 평가".
- Pager position: semantics "{total}개 중 {i}번째 질문".
- Repeated card: one merged label "다른 회사 {n}곳에서도 받은 질문, {companies}, 자세히 보기".
- InputChip delete: tooltip/semantics "{tag} 태그 삭제", 48dp target.
- Required fields: label text contains "*" and semantics hint "필수".
- Text scaling: question `titleLarge` wraps freely; the segmented control stays 5 equal segments (numbers only, so it fits at 200 %); captions wrap under it.
- Rating is never color-only: number + label text in badge and header.

## API gaps
The whole Question resource is missing. The design needs (names are placeholders):
1. **Question CRUD under an interview**: create, read one, update, delete; list by interview (ordered) for 07 and the pager.
2. Question fields: **question text** (required), **answer text** (optional), **self-rating** (scale and range to confirm; design assumes integer 1–5, required), **tags** (list of strings), created/updated timestamps.
3. **Interview context** for the header: a single-interview GET (`/applications/{id}/interviews/{interviewId}`) or embedding interview + company info in the question response.
4. **Similar-question group** for the repeated card: group id + other companies (names) that asked a similar question. Depends on how 11's grouping works.
5. **User's tag list with usage counts** for "자주 쓴 태그" and for 11's tag filter.
6. **Max lengths** for question/answer/tag.

## Open questions
1. Is self-rating required? Design: required (otherwise the weakness note misses items). Alternative: optional with "평가 안 함".
2. Rating scale: 1–5 with labels 매우 불만족/불만족/보통/만족/매우 만족 — confirm wording and scale.
3. Should there be a separate "보완 답변" (improved answer after practice) apart from "내 답변"? Not designed; would affect 13.
4. Tag vocabulary: free text vs. a fixed category list (e.g. 인성·이직, 시스템 설계)? Design supports free text + suggestions.
5. Should the user be able to manually link/unlink a question to a repeated group from here?
