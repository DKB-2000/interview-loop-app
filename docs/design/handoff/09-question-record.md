# 09 Question detail (질문 기록 상세)

Mockup: `../screens/09-question-record.html` · Tokens: `../tokens.md` · revised 2026-12-17 (batch 2)
Create/edit is now a separate screen: **10** (`../handoff/10-question-form.md`). Batch-1 frames 2–4 (edit, create, discard) moved there.

## Purpose
Read one recorded interview question: what was asked, its category, how well I think I did (1–5), and what I answered. Jump to other questions of the same category across companies (12).

## Route & entry
- Route: `/questions/:questionId` (pushed full-screen, no NavigationBar).
- Entry points: 07 question list tap; 12 item tap. (13 later.)
- Arguments:
  - `questionId` (Long, required)
  - `context` (required in practice, see API gaps): `{ applicationId, interviewId, companyName, round, interviewedAt, format? }` — 07 passes all of them; 12 passes everything except `format`.
  - `sequence` (optional): ordered question ids of the interview (from 07) → enables the pager.
  - `preloaded` (optional): the Question object already in the caller's list.
  - `fromCategoryId` (optional): set by 12 → hide the link card (the user just came from that list).
- On pop, return a "changed" flag when the question was edited or deleted so 07/12 reload.

## Layout (top → bottom)
1. **AppBar**: back (`arrow_back`, "뒤로"); title "질문 기록" `titleLarge`; actions `edit_outlined` (tooltip "질문 수정" → 10 edit), `more_vert` (`PopupMenuButton`, tooltip "더보기") with one item "삭제" (`delete_outline`, `error` text).
2. **Context line** `bodySmall` onSurfaceVariant, padding `lg` sides, bottom `md`, 1 line ellipsis:
   "{companyName} · {round}차 면접 · {format label} · {yyyy.MM.dd (E)}". Omit the format part when `format` is not available.
3. **Question** `content` — `titleLarge`, wraps (no clamp), padding `lg` sides.
4. **Category** (top `md`): a display-only `Chip` (not tappable; `side: outlineVariant`, `labelLarge`, `onSurface` text, avatar `Icons.category_outlined` 18) with label **"{대분류} › {소분류}"**, e.g. "직무 질문 › 문제 해결 사례". Always present (category is required).
5. **자기 평가** block (top `lg`, gap `sm`): label `titleSmall` onSurfaceVariant; rating badge "{n} · {label}" (ratingLow 1–2 / ratingMid 3 / ratingHigh 4–5).
   - The batch-1 hint "1~2점 질문은 약점 노트에 모여요" is **removed** until 13 has an API (decisions 30).
6. **내 답변** block: label `titleSmall` onSurfaceVariant; `answer` `bodyLarge`, preserves line breaks. Empty/null: `bodyMedium` onSurfaceVariant "아직 답변을 적지 않았어요" + `TextButton` "답변 쓰기" (opens 10 edit, focus on answer).
7. **Category link card** (top `xl`): container `tertiaryContainer`, radius `medium`, min height 64, padding `md` / `lg` left / `sm` right; `repeat` icon 24; title `titleSmall` "‘{categoryName}’ 질문 모아보기"; subtitle `bodySmall` "다른 회사 {n}곳에서도 이 카테고리 질문을 받았어요"; trailing `chevron_right`. Whole card is one tap target → 12. Hidden when n = 0, while loading, on error, or when `fromCategoryId == categoryId`.
7b. **(Proposal, batch 5 — not built)** "비슷한 질문 후보" section after the link card. Specified in `16-similar-questions.md` §A; implement only when `GET /questions/{id}/similar` exists and the owner approves.
8. **Pager bar** (bottom, height 72, top border `outlineVariant`): `TextButton.icon` "이전 질문" · "{i} / {total}" `bodyMedium` onSurfaceVariant · `TextButton.icon` "다음 질문" (icon trailing). Disabled at ends. Hidden without `sequence` or when total = 1.

### Delete dialog (frame 3)
`AlertDialog`: "이 질문을 삭제할까요?" / "답변과 자기 평가도 함께 삭제되고, 반복 질문 집계에서도 빠져요. 되돌릴 수 없어요." / `TextButton` 취소 · `TextButton` 삭제 (`error`).

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| Context: company | route `context.companyName` | from 07 (Application) or 12 item `companyName` |
| Context: round / format / date | route `context.round`, `context.format`, `context.interviewedAt` | "{round}차 면접 · {대면/화상/전화} · yyyy.MM.dd (E)"; format omitted when absent |
| Question | Question `content` | |
| Category chip | Question `questionType` + `categoryName` | "{인성 질문/직무 질문/기타 질문} › {categoryName}" |
| Rating badge | Question `rating` (1–5) | 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족 |
| Answer | Question `answer` | null/blank → empty copy |
| Link card count n | `GET /repeated-questions/{categoryId}` → items | n = count of distinct `applicationId` where `applicationId != context.applicationId`. Fetch after the question loads; failures are silent |
| Link card name | Question `categoryName` | inside ‘ ’ |
| Pager | route `sequence` | index of `questionId` |

QuestionType labels: PERSONALITY 인성 질문 · JOB 직무 질문 · ETC 기타 질문.

## States
- **Default** (frame 1): from 07, rating 2, link card, pager 2 / 5.
- **From 12 / empty answer** (frame 2): no pager, no format, no link card, "답변 쓰기".
- **Loading** (frame 4): skeleton; skip it when `preloaded` exists (render, then refresh silently).
- **Error** (frame 5): "질문을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / `FilledButton.icon` "다시 시도". **404**: "질문을 찾을 수 없어요" / "이미 삭제되었을 수 있어요." / "돌아가기".
- **Dark** (frame 6): rating 4, no link card, first item.

## Interactions
| Action | Result |
|---|---|
| Edit icon / "답변 쓰기" | push 10 (edit, prefilled; "답변 쓰기" focuses answer). On save, 10 returns the updated Question → replace view data, mark changed |
| 더보기 → 삭제 | dialog → `DELETE /questions/{id}` → pop(changed); SnackBar "질문을 삭제했어요" |
| Link card | push 12 with `categoryId`, `categoryName`, `questionType` |
| 이전/다음 질문 | replace current content with the neighbor (no route stack growth); refetch link card for the new category |

No swipe gestures.

## Validation & errors
Read-only screen. Delete 404 → treat as success (already gone). Network failure on delete → SnackBar "삭제하지 못했어요" + action "다시 시도".

## Accessibility
- Category chip semantics: "카테고리: {대분류}, {소분류}" (do not read "›").
- Link card: one merged label "‘{categoryName}’ 질문 모아보기. 다른 회사 {n}곳에서도 이 카테고리 질문을 받았어요. 자세히 보기".
- Pager position: "{total}개 중 {i}번째 질문".
- Rating is never color-only (number + label).
- Text scaling: question wraps freely; chip label wraps to 2 lines if needed (use `Chip` inside `Wrap`, or fall back to plain text at scale > 1.5); pager buttons may shrink to icon-only with tooltips at scale > 1.5.

## API gaps
1. **Question has no applicationId / interview context.** `GET /questions/{id}` returns `interviewId` but not `applicationId`, company, round, format or date, and `GET /applications/{applicationId}/interviews/{interviewId}` needs the applicationId. So 09 cannot be opened from just a questionId (deep link, 13). Today callers pass `context`. Fix options: add `applicationId` (and ideally `companyName`, `round`, `interviewedAt`, `format`) to the Question response, or add `GET /interviews/{id}`.
2. **12 items have no `format`** → context line omits it when coming from 12.
3. **Category link count** is computed from the whole `GET /repeated-questions/{categoryId}` list. Fine for v1 volumes; a count field on the Question or a lightweight endpoint would save a call.

## Open questions
1. Should the pager also work when coming from 12 (step through the category's questions across companies)? Current: no, to keep decision 19's rule (pager = one interview).
2. Should the weakness-note hint come back once 13 exists? Current: hidden until then.
