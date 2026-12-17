# 11 Repeated questions (반복 질문 모아보기 — 카테고리별)

Mockup: `../screens/11-repeated-questions.html` · Tokens: `../tokens.md` · revised 2026-12-17 (batch 2)

> v1 groups by **category**, not by similar question wording. Similar-text grouping (embeddings) comes later — the UI must not promise it and must not mention "AI". (decisions 31–32)

## Purpose
See which question categories came up repeatedly, at how many companies, and how well I answered them on average, so I prepare the kinds of questions most likely to come again.

## Route & entry
- Route: `/repeated-questions` — NavigationBar tab 2.
- No arguments. Selected type filter kept in the ViewModel (survives tab switches).
- Card → 12 `/repeated-questions/:categoryId` with `categoryName`, `questionType` and the card's stats as arguments.

## Layout (top → bottom)
1. **NavigationBar shell** (same as 04; "반복 질문" selected, icon `repeat`).
2. **AppBar**: title "반복 질문" `titleLarge`, no actions.
3. **Intro line** `bodyMedium` onSurfaceVariant, padding `lg` sides, bottom `md`:
   - 전체: "같은 카테고리에서 2번 이상 받은 질문 · {n}개 카테고리"
   - filtered: "{인성 질문/직무 질문/기타 질문} · {n}개 카테고리"
4. **Type filter** (bottom `md`): row of single-select `FilterChip`s "전체" · "인성" · "직무" · "기타" (fixed enum; fits in one row, no scrolling). Selected = `secondaryContainer` + check.
5. **List** (`ListView.separated`, gap `md`, padding `lg` sides, bottom `lg`). Item = `Card.filled` (`surfaceContainerLow`, radius `medium`, padding `lg`, inner gap `sm`), whole card tappable (`InkWell`):
   - Line 1 `bodySmall` onSurfaceVariant: type label "인성 질문" / "직무 질문" / "기타 질문".
   - Line 2 `titleMedium`: `categoryName` (max 2 lines).
   - Stats row (`Wrap`, gap `sm`): repeat badge (`tertiaryContainer` / `onTertiaryContainer`, icon `repeat` 16, "{companyCount}개 회사") + `bodySmall` onSurfaceVariant "질문 {questionCount}개 · 최근 {date}".
   - Rating row: `bodySmall` onSurfaceVariant "내 평가 평균" + rating badge "{avg} · {label}".
6. No FAB (questions are created inside interviews). No sort control (server order).

## Data binding
API: `GET /repeated-questions?minCount=2[&type=PERSONALITY|JOB|ETC]` → `[{ categoryId, questionType, categoryName, questionCount, companyCount, averageRating, lastAskedAt }]`

| UI element | API field | Format rule |
|---|---|---|
| Filter chip | query `type` | 전체 → omit; 인성 → PERSONALITY; 직무 → JOB; 기타 → ETC |
| Intro count | list length | "{n}개 카테고리" |
| Type label | `questionType` | 인성 질문 · 직무 질문 · 기타 질문 |
| Title | `categoryName` | |
| "{n}개 회사" | `companyCount` | always shown (may be 1) |
| "질문 {n}개" | `questionCount` | |
| "최근 {date}" | `lastAskedAt` (LocalDateTime) | "MM.dd" if this year, else "yyyy.MM.dd" |
| Average | `averageRating` (raw double) | display 1 decimal, half-up ("1.75" → "1.8"); label + badge color from `round(avg)` half-up: ≤2 ratingLow, 3 ratingMid, ≥4 ratingHigh; labels 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족 |
| Order | response order | do not re-sort (most asked first; ties lower average first) |

Round the display value and the label from the **raw** double separately (e.g. 2.46 → "2.5 · 불만족", because round(2.46) = 2). Do not round twice.

## States
- **Default** (frame 1), **filtered** (frame 2).
- **Empty – nothing repeated** (frame 3, 전체 returns []): icon `forum_outlined` 48 in 80dp circle; "아직 반복된 질문이 없어요"; "같은 카테고리의 질문을 2번 이상 기록하면 여기에 모여요. 면접을 볼 때마다 받은 질문을 남겨 보세요."; `FilledButton.tonal` "지원 내역으로 가기" (switch to tab 1). Intro + chips hidden.
- **Empty – filtered** (frame 4): "{type} 중 반복된 카테고리가 없어요" + per-type body (see mockup note) + `OutlinedButton` "전체 보기".
- **Loading** (frame 5): chips real and interactive; intro + 3 card skeletons. Filter change with data present: keep cards + `LinearProgressIndicator` under the chips.
- **Error** (frame 6): "반복 질문을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / `FilledButton.icon` "다시 시도". Keep chips visible when a filter is active.
- **Dark** (frame 7).
- No paging (the API returns a plain array; category count is small).

## Interactions
| Action | Result |
|---|---|
| Tap card | push 12 with categoryId (+ name, type, stats) |
| Filter chip | refetch with `type`; scroll to top |
| Pull to refresh | refetch |
| Tab re-selected / return from 12 with "changed" | refetch |
No swipe actions, no long-press.

## Validation & errors
Read-only. 400 (bad `type`/`minCount`) should not happen; treat like the error state and reset the filter to 전체 on retry.

## Accessibility
- Card merged semantics: "{type label}, {categoryName}. {companyCount}개 회사에서 질문 {questionCount}개. 내 평가 평균 {avg}점, {label}. 최근 {M월 d일}." Repeat icon decorative.
- Filter chips: group label "대분류 필터"; chips announce selected state.
- Rating and counts are text, not color only.
- Text scaling: title wraps to 2 lines; stats row is a `Wrap` (badge and text stack at large scale).
- Contrast: onTertiaryContainer on tertiaryContainer 7.25 : 1; rating badges ≥ 7.21 : 1; onSurfaceVariant on surfaceContainerLow 8.42 : 1.

## API gaps
1. **Company names per category** are not in the list response (batch 1 showed "새벽소프트, 다솜커머스 외 2곳"). Removed from the card; visible in 12. If wanted on the card later: add e.g. `recentCompanyNames` (max 3) to the list item.
2. **Sort options** (평가 낮은 순, 최근 받은 순) from batch 1 are dropped. They could be done client-side on this small array (`averageRating`, `lastAskedAt` are present), but I kept server order for v1 (decisions 31).
3. `minCount` counts **questions**, not companies, so a category asked twice at one company appears with "1개 회사". If the product means "across companies", the server would need a `minCompanyCount` param (or the client filters `companyCount ≥ 2`). Open question 1.

## Open questions
1. Should categories asked at only **one** company (companyCount = 1) be listed? Current: yes, as the API returns them.
2. Should the screen explain that grouping is by category (e.g. an info line or help sheet)? Current: the intro line says "같은 카테고리에서".
3. When the embedding-based grouping ships, does it replace this list or become a second view (e.g. a toggle "카테고리별 / 비슷한 질문")? Not designed.
