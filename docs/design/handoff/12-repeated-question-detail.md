# 12 Repeated question detail (반복 질문 상세 — 카테고리)

Mockup: `../screens/12-repeated-question-detail.html` · Tokens: `../tokens.md` · 2026-12-17 (batch 2)

## Purpose
Read every question recorded under one category across companies, newest interview first, and compare how I answered and rated them. Tap one to open its full record (09).

## Route & entry
- Route: `/repeated-questions/:categoryId` (pushed full-screen, no NavigationBar).
- Entry: 11 card; 09 category link card.
- Arguments: `categoryId` (required); `categoryName`, `questionType` (required in practice — see API gaps); optional `stats` `{ companyCount, questionCount, averageRating }` from 11 for instant render.
- On pop, return "changed" if a question was edited/deleted in 09 so 11 refetches.

## Layout (top → bottom)
1. **AppBar**: back (`arrow_back`, "뒤로"); title = `categoryName` `titleLarge` (1 line ellipsis). Scrolled-under color `surfaceContainer` (M3 default).
2. **Summary** (padding `lg` sides, bottom `lg`, gap `sm`):
   - `bodyMedium` onSurfaceVariant "{인성 질문/직무 질문/기타 질문} 카테고리".
   - `Wrap` (spacing `sm`): repeat badge (`tertiaryContainer`, `repeat` 16, "{companyCount}개 회사") · `bodySmall` onSurfaceVariant "질문 {questionCount}개" · `bodySmall` onSurfaceVariant "내 평가 평균" + rating badge "{avg} · {label}".
3. `Divider` (`outlineVariant`).
4. **Section label** `titleSmall` onSurfaceVariant "받은 질문 · 최근 면접 순" (padding `lg` top/sides, `sm` bottom).
5. **List** (`ListView.separated`, gap `sm`, padding `lg` sides/bottom). Item = `Card.filled` (`surfaceContainerLow`, radius `medium`, padding `lg`, gap `xs`), whole card tappable:
   - Head row (top-aligned): left column → line 1 `titleSmall` companyName + `bodySmall` onSurfaceVariant " · {position}" (one line, ellipsis); line 2 `bodySmall` onSurfaceVariant "{round}차 면접 · yyyy.MM.dd (E)". Right: rating badge "{rating} · {label}".
   - Question `content` `titleMedium`, max 3 lines (top margin `xs`).
   - Answer preview `bodyMedium` onSurfaceVariant, max 2 lines; null/blank → "답변을 적지 않았어요" (1 line).
6. No FAB, no filters.

## Data binding
API: `GET /repeated-questions/{categoryId}` → `[{ questionId, content, answer, rating, interviewId, round, interviewedAt, applicationId, companyName, position }]` (newest interview first).

| UI element | Source | Format rule |
|---|---|---|
| AppBar title | arg `categoryName` | |
| Type line | arg `questionType` | "{label} 카테고리" |
| "{n}개 회사" | recomputed: distinct `companyName` (initially arg `stats.companyCount`) | see API gaps 2 |
| "질문 {n}개" | list length (initially arg) | |
| Average | mean of `rating` (initially arg `averageRating`) | same rounding rule as 11 (1 decimal half-up; label from round(raw)) |
| Company | `companyName` | |
| Position | `position` | " · {position}", ellipsis |
| Round / date | `round`, `interviewedAt` | "{round}차 면접 · yyyy.MM.dd (E)" |
| Rating badge | `rating` | ratingLow/Mid/High + label |
| Question | `content` | 3 lines |
| Answer preview | `answer` | 2 lines; empty copy when null/blank |
| Order | response order | do not re-sort |

## States
- **Default** (frame 1); **scrolled** with empty-answer item (frame 2).
- **Empty** (frame 3, API returns []): `forum_outlined` 48 in 80dp circle; "이 카테고리에 남은 질문이 없어요"; "질문이 삭제되었거나 다른 카테고리로 옮겨졌어요."; `FilledButton.tonal` "반복 질문 목록으로" (pop with changed).
- **Loading** (frame 4): title + summary from args; 3 card skeletons. Opened from 09 without stats → summary row skeleton too.
- **Error** (frame 5): "질문을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / `FilledButton.icon` "다시 시도". **404**: "카테고리를 찾을 수 없어요" / "이미 삭제되었을 수 있어요." / "반복 질문 목록으로".
- **Dark** (frame 6).

## Interactions
| Action | Result |
|---|---|
| Tap item | push 09 `questionId` with `context { applicationId, interviewId, companyName, round, interviewedAt }` (no `format`, no `sequence`), `fromCategoryId = categoryId` |
| Back from 09 with "changed" | refetch; recompute summary |
| Pull to refresh | refetch |
No swipe actions.

## Validation & errors
Read-only. 404 → 404 state. Network/5xx → error state.

## Accessibility
- Item merged semantics: "{companyName}, {position}, {round}차 면접, {yyyy년 M월 d일}. 질문: {content}. 자기 평가 {rating}점, {label}. 답변: {answer preview | 답변 없음}."
- Summary merged: "{type} 카테고리, {n}개 회사, 질문 {m}개, 내 평가 평균 {avg}점 {label}".
- Text scaling: head row wraps the badge below the company lines when width is short (`Wrap` or `LayoutBuilder` fallback at scale > 1.3); question 3 lines then ellipsis.
- Contrast: all pairs are standard tokens (badges ≥ 7.21 : 1).

## API gaps
1. **No category header in the detail response.** The response is only the question array; `categoryName` and `questionType` must be passed from 11/09. A deep link or app restore with only `categoryId` cannot show the title. Options: wrap the response as `{ categoryId, categoryName, questionType, questions: [...] }`, or let the client call `GET /categories` and look up the id (works today, one extra call — recommended fallback).
2. ~~Company-count definition~~ **Resolved 2026-12-17:** the server's `companyCount` counts distinct company names (re-applying to the same company counts once). The client recompute uses distinct `companyName` so 11 and 12 agree.
3. **Interview `format`** is not in the items, so 09's context line omits it when opened from here.

## Open questions
1. Group by company (section per company) instead of a flat timeline? Current: flat, newest first (API order) — easier to see recency.
2. Should 12 offer "이 카테고리 질문 추가" or practice actions? Not designed (questions belong to interviews).
