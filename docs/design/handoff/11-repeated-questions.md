# 11 Repeated questions (반복 질문 모아보기)

Mockup: `../screens/11-repeated-questions.html` · Tokens: `../tokens.md` · 2026-12-15

> **No API exists yet** for questions or grouping. Everything in "Data binding" is a requirement, not an existing field. See "API gaps".

## Purpose
See which questions came up at several companies, how often, and how well I answered them, so I prepare the questions most likely to come again. Core differentiator of the product.

## Route & entry
- Route: `/repeated-questions` — NavigationBar tab 2.
- No arguments. Tag and sort state kept in the ViewModel.
- Card → 12 repeated question detail `/repeated-questions/:groupId` (later batch).

## Layout (top → bottom)
1. **NavigationBar shell** (same as 04; "반복 질문" selected, icon `repeat`).
2. **AppBar**: title "반복 질문" `titleLarge`, no actions.
3. **Intro line** `bodyMedium` onSurfaceVariant, padding `lg` sides, bottom `md`: "여러 회사에서 비슷하게 받은 질문 {n}개" (filtered: "‘{tag}’ 태그의 반복 질문 {n}개").
4. **Filters** (gap `sm`, bottom `md`):
   - Tag row: horizontal `ListView` of single-select `FilterChip`s: "전체" + the user's tags (most used first).
   - Sort chip: leading `sort`, label = current sort, trailing `arrow_drop_down` → Sort sheet.
5. **List** (`ListView.separated`, gap `md`, padding `lg` sides, bottom `lg`). Item = `Card.filled` (`surfaceContainerLow`, radius `medium`, padding `lg`, inner gap `sm`), tappable:
   - Question `titleMedium`, max 2 lines ellipsis.
   - Row: **repeat badge** (`tertiaryContainer`/`onTertiaryContainer`, icon `repeat` 16, "{n}개 회사") + company names `bodySmall` onSurfaceVariant, 1 line ellipsis.
   - Footer row: "내 평가 평균" `bodySmall` onSurfaceVariant + rating badge "{avg} · {label}" + spacer + "최근 {MM.dd}" `bodySmall` onSurfaceVariant.
6. No FAB (questions are created inside interviews).

### Sort sheet (frame 2)
Modal bottom sheet "정렬", `RadioListTile`s (56dp): 많이 나온 순 (회사 수) — default · 평가 낮은 순 · 최근 받은 순. Tap = apply + close.

## Data binding
| UI element | Required data (**not in API**) | Format rule |
|---|---|---|
| Intro count | number of groups for current filter | "{n}개" |
| Tag chips | user's tags, ordered by usage | single select; "전체" = no filter |
| Question | representative question text of the group | 2 lines |
| "{n}개 회사" | count of distinct applications/companies in the group | group shown only when n ≥ 2 |
| Company names | company names, most recent first | first 3 joined by ", " then " 외 {n-3}곳" |
| 내 평가 평균 | average self-rating of questions in the group | 1 decimal ("3.4"); label from `round(avg)` (half up): 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족; badge ratingLow (≤2) / ratingMid (3) / ratingHigh (≥4) using the rounded value |
| 최근 | most recent `interviewedAt` among the group | "MM.dd" this year, else "yyyy.MM.dd" |
| Sort | server or client sort | 많이 나온 순 = company count desc, tie → 최근 desc; 평가 낮은 순 = avg asc; 최근 받은 순 = latest desc |

## States
- **Default**: frame 1. **Tag filtered**: frame 3.
- **Empty – no groups** (frame 4): icon `forum_outlined` 48 in 80dp circle, "아직 반복된 질문이 없어요", "2개 이상 회사에서 비슷한 질문을 받으면 여기에 모여요. 면접을 볼 때마다 받은 질문을 기록해 보세요.", `FilledButton.tonal` "지원 내역으로 가기" (switch to tab 1). Intro + filters hidden.
- **Empty – filtered** (frame 5): "‘{tag}’ 태그로 반복된 질문이 없어요" / "이 태그의 질문은 한 회사에서만 나왔어요." / `OutlinedButton` "전체 보기".
- **Loading** (frame 6): intro, tag chips and 3 cards as skeletons.
- **Error** (frame 7): "반복 질문을 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / `FilledButton.icon` "다시 시도".
- **Dark**: frame 8.
- Paging: if the API pages, reuse 04's footer loader/error components.

## Interactions
| Action | Result |
|---|---|
| Tap card | push 12 with group id |
| Tag chip | filter, scroll to top |
| Sort chip | sheet → apply |
| Pull to refresh | reload |
| Return from 09/12 after edits | reload (ratings/groups may change) |
No swipe actions.

## Validation & errors
Read-only screen. Network/5xx → error state. 400 on filter params → treat like error with button "전체 보기".

## Accessibility
- Card merged semantics: "{question}. {n}개 회사에서 받음: {companies}. 내 평가 평균 {avg}점, {label}. 최근 {date}." Repeat icon decorative.
- Rating is text + color; repeat count is text.
- Tag chips: group label "태그 필터".
- Text scaling: question wraps to 2 lines then ellipsis (full text in 12); company line ellipsis; footer row wraps (`Wrap`) at large scale.
- Contrast: onTertiaryContainer on tertiaryContainer 7.25 : 1; rating badges ≥ 7.2 : 1.

## API gaps
1. **Repeated-question groups endpoint** (e.g. list of groups): per group → id, representative question text, distinct company count, company names (ordered by recency), total times asked, average self-rating, latest interview date, tags.
2. **Grouping rule** — how "similar" is decided (exact text, normalized text, user-confirmed grouping, server-side similarity). Not specified in the roadmap; the UI only needs the result.
3. **Tag filter + sort params** (or the whole list so the client filters/sorts).
4. **User's tag list** ordered by usage (shared with 09).
5. **Minimum company count** for a group to appear (design assumes ≥ 2 distinct applications).

## Open questions
1. Grouping: automatic (server) vs. manual (user links questions)? If automatic, does the user need a way to fix wrong groupings (in 12)?
2. Count companies or applications? Two applications to the same company (re-apply) would count as 1 company in this design — confirm.
3. Should rejected applications' questions weigh more (e.g. "불합격한 회사에서 나온 질문")? Not designed.
4. Is "총 N번 받음" (times asked, including multiple rounds at one company) worth showing on the card? Currently only in 12.
