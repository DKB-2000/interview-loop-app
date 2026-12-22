# 11 Repeated questions (반복 질문 모아보기 — 카테고리별)

Mockup: `../screens/11-repeated-questions.html` · Tokens: `../tokens.md` · revised 2026-12-17 (batch 2) · **revised 2026-12-21 (batch 3): 2+ companies by default + "회사 1곳만 나온 것도 보기" switch** (decisions 43–46, 48) · 2026-12-22 (batch 5): `minCount` change confirmed shipped; similar-question view proposed in `16-similar-questions.md`

> v1 groups by **category**, not by similar question wording. Similar-text grouping (embeddings) comes later — the UI must not promise it and must not mention "AI". (decisions 31–32)

## Purpose
See which question categories came up at **several companies**, how often, and how well I answered them on average, so I prepare the kinds of questions most likely to come again. Categories seen at only one company are hidden by default and can be shown with a switch (product decision 2026-12-21).

## Route & entry
- Route: `/repeated-questions` — NavigationBar tab 2.
- No arguments. ViewModel state: selected type filter and `showSingleCompany` (bool, default `false`). Both survive tab switches; both reset on app restart (confirmed by the owner, decisions 48).
- Card → 12 `/repeated-questions/:categoryId` with `categoryName`, `questionType` and the card's stats as arguments.

## Layout (top → bottom)
1. **NavigationBar shell** (same as 04; "반복 질문" selected, icon `repeat`).
2. **AppBar**: title "반복 질문" `titleLarge`, no actions.
3. **Intro line** `bodyMedium` onSurfaceVariant, padding `lg` sides, bottom `md`:
   | Filter | Switch off | Switch on |
   |---|---|---|
   | 전체 | "회사 2곳 이상에서 받은 질문 · {n}개 카테고리" | "기록한 질문의 모든 카테고리 · {n}개" |
   | type | "{인성 질문/직무 질문/기타 질문} · 회사 2곳 이상 · {n}개 카테고리" | "{type label} · {n}개 카테고리" |
   `n` = number of cards shown.
4. **Type filter** (bottom `xs`): single-select `FilterChip`s "전체" · "인성" · "직무" · "기타" (unchanged).
5. **Switch row** (new): `SwitchListTile` (contentPadding horizontal `lg`, min height 56; whole row toggles), bottom `xs`.
   - title `bodyLarge` onSurface "회사 1곳만 나온 것도 보기"
   - subtitle `bodySmall` onSurfaceVariant, **only when off and hidden > 0**: "회사 1곳에서만 나온 카테고리 {hidden}개 숨김"
   - `Switch` Flutter M3 default colors (on: `primary` track / `onPrimary` thumb; off: `surfaceContainerHighest` track, `outline` border and thumb).
6. **List** (`ListView`, gap `md`, padding `lg` sides, bottom `lg`). Card = `Card.filled` (`surfaceContainerLow`, radius `medium`, padding `lg`, inner gap `sm`), whole card tappable (`InkWell`):
   - Line 1 `bodySmall` onSurfaceVariant: type label.
   - Line 2 `titleMedium`: `categoryName` (max 2 lines).
   - Stats row (`Wrap`, gap `sm`): **company badge** + `bodySmall` onSurfaceVariant "질문 {questionCount}개 · 최근 {date}".
     - `companyCount ≥ 2`: repeat badge — `tertiaryContainer` / `onTertiaryContainer`, icon `repeat` 16, "{n}개 회사" (unchanged).
     - `companyCount == 1`: **neutral badge** — `surfaceContainerHighest` / `onSurfaceVariant`, icon `business_outlined` 16, "1개 회사". Tertiary stays reserved for "repeated across companies" (decisions 44).
   - Rating row: `bodySmall` onSurfaceVariant "내 평가 평균" (or "내 평가" when `questionCount == 1`) + rating badge "{avg} · {label}".
7. **Sections (switch on only)**: when both groups are non-empty, the list is split with section headers (`Row`: `titleSmall` onSurface + `bodySmall` onSurfaceVariant count, top padding `sm` except the first):
   - "회사 2곳 이상에서 나온 카테고리" · "{a}개"
   - "회사 1곳에서만 나온 카테고리" · "{b}개"
   If one group is empty, no headers are shown. Inside each section keep server order.
8. No FAB. No sort control (server order).

## Data binding
API: `GET /repeated-questions?minCount=1[&type=PERSONALITY|JOB|ETC]` → `[{ categoryId, questionType, categoryName, questionCount, companyCount, averageRating, lastAskedAt }]`

**Why `minCount=1` for both switch states** (decisions 43, 48, 65): `minCount` now counts **distinct companies** (`having count(distinct a.companyName) >= :minCount`; name unchanged, default 2; **shipped 2026-12-21, commit e5a4544**). `minCount=1` therefore still returns every category with at least one question, the same set as before. One `minCount=1` request per type gives both views, the hidden count and an instant switch, so the client derives:
- `multi` = items where `companyCount >= 2`; `single` = items where `companyCount == 1`.
- Switch off → show `multi`; subtitle count = `single.length`.
- Switch on → show `multi` then `single` (sections).
- Toggling the switch never refetches.

Do **not** switch to `minCount=2` for the off state after the backend change. It would return the right list, but it would lose the hidden count and add a refetch on every toggle. The local `companyCount ≥ 2` filter is correct with both the old and the new server semantics.

| UI element | API field | Format rule |
|---|---|---|
| Filter chip | query `type` | 전체 → omit; 인성 → PERSONALITY; 직무 → JOB; 기타 → ETC |
| Intro count | shown list length | see Layout 3 |
| Switch subtitle | count of `companyCount == 1` in loaded list | hidden when 0 or switch on |
| Section counts | `multi.length`, `single.length` | "{n}개" |
| Type label | `questionType` | 인성 질문 · 직무 질문 · 기타 질문 |
| Title | `categoryName` | |
| Company badge | `companyCount` | ≥ 2 → tertiary repeat badge; 1 → neutral badge |
| "질문 {n}개" | `questionCount` | |
| "최근 {date}" | `lastAskedAt` (LocalDateTime) | "MM.dd" if this year, else "yyyy.MM.dd" |
| Rating label text | `questionCount` | 1 → "내 평가"; else "내 평가 평균" |
| Average | `averageRating` (raw double) | 1 decimal half-up; label + color from `round(avg)` half-up, computed separately (unchanged from batch 2) |
| Order | response order | never re-sort; sections are a stable partition |

## States
- **Default, switch off** (frame 1). **Switch on, sections** (frame 2). **Filtered, switch off** (frame 3).
- **Empty – nothing at 2+ companies yet** (frame 4): switch off, loaded list non-empty but `multi` empty. Intro, chips and switch stay. Block: icon `forum_outlined` 48 in 80 dp circle; `titleMedium` "아직 여러 회사에서 나온 카테고리가 없어요"; `bodyMedium` "지금까지 기록한 질문은 모두 회사 1곳에서만 나왔어요. 다른 회사 면접에서도 같은 카테고리의 질문을 받으면 여기에 모여요."; `FilledButton.tonal` "회사 1곳만 나온 것도 보기" (= turn the switch on).
- **Empty – no questions at all** (frame 5): 전체 returns []. Intro, chips and switch hidden. "아직 기록한 질문이 없어요" / "면접에서 받은 질문을 남기면, 여러 회사에서 나온 질문이 카테고리별로 여기에 모여요." / `FilledButton.tonal` "지원 내역으로 가기" (tab 1).
- **Empty – filtered** (frame 6):
  - A: switch off, `multi` empty, `single` non-empty → "{type label}은 아직 여러 회사에서 나오지 않았어요" / "회사 1곳에서만 나온 {type label} 카테고리가 {b}개 있어요." / `FilledButton.tonal` "회사 1곳만 나온 것도 보기" + `TextButton` "전체 보기".
  - B: the type returned [] → "{type label}은 아직 기록하지 않았어요" / per-type body ("자기소개, 이직 사유 같은 인성 질문을 기록하면 여기에 보여요." · "직무 이해, 전문 지식 같은…" · "처우·연봉, 역질문 같은…") / `OutlinedButton` "전체 보기".
  - Josa: all three labels end in "질문", so "은" is always correct.
- **Loading** (frame 7): chips and switch real and interactive; switch subtitle omitted until loaded; intro + 3 card skeletons. Filter change with data present: keep cards + `LinearProgressIndicator` under the switch row.
- **Error** (frame 8): unchanged copy; switch row hidden (value kept); chips kept when a filter is active.
- **Dark** (frame 9).
- No paging.

## Interactions
| Action | Result |
|---|---|
| Tap card | push 12 with categoryId (+ name, type, stats); works the same for 1-company cards |
| Filter chip | refetch `minCount=1&type=…`; switch value kept; scroll to top |
| Switch / switch row | flip `showSingleCompany`; re-filter locally (no request); keep scroll position when turning on (new items appear below), scroll to top when turning off if the current position is gone; announce "회사 1곳에서만 나온 카테고리 {b}개를 함께 보여요" / "회사 2곳 이상에서 나온 카테고리만 보여요" |
| Empty-state "회사 1곳만 나온 것도 보기" | same as switching on; focus first card |
| Pull to refresh | refetch |
| Tab re-selected / return from 12 with "changed" | refetch |
No swipe actions, no long-press.

## Validation & errors
Read-only. 400 (bad `type`/`minCount`) should not happen; treat like the error state and reset the filter to 전체 on retry.

## Accessibility
- Card merged semantics: "{type label}, {categoryName}. {companyCount}개 회사에서 질문 {questionCount}개. 내 평가 평균 {avg}점, {label}. 최근 {M월 d일}." For `questionCount == 1`: "…내 평가 {avg}점…". Badge icons decorative.
- Switch row: one merged control, label "회사 1곳만 나온 것도 보기", value 켬/끔, hint = subtitle when present.
- Section headers `Semantics(header: true)`, read with their count.
- The 1-company vs repeat difference is carried by the **text** ("1개 회사") and the section header, not by badge color alone.
- Text scaling: switch title wraps to 2 lines (the switch stays vertically centered); stats `Wrap` stacks badge and text.
- Contrast: onTertiaryContainer on tertiaryContainer 7.25 : 1; neutral badge onSurfaceVariant on surfaceContainerHighest 7.22 / 7.21 : 1; switch off border `outline` on surface 4.27 : 1 (non-text ≥ 3); rating badges ≥ 7.21 : 1.

## API gaps
1. ~~`minCount` counts questions, not companies.~~ **Closed 2026-12-21 (commit e5a4544, decisions 48, 65):** `minCount` counts distinct company names (param name stays, default 2, ≥ 1 else 400). No client change: the app keeps loading `minCount=1` and filtering `companyCount ≥ 2` locally.
2. **Company names per category** are not in the list response. Still shown only in 12. (Unchanged.)
3. **Sort options** dropped (server order). (Unchanged.)
4. `companyCount` uses distinct `companyName` strings, so "새벽소프트" and "새벽 소프트" count as two companies. Not a design issue, but it affects which section a category lands in.

## Open questions
1. ~~Persist `showSingleCompany` across restarts?~~ **Owner 2026-12-21: no.** It resets to off on every launch (decisions 46, 48).
2. ~~Should categories asked at only one company be listed?~~ **Decided 2026-12-21:** hidden by default, switch to show (decisions 43).
3. Should the screen explain that grouping is by category (info line or help sheet)? Current: intro line only.
4. When embedding-based grouping ships, does it replace this list or become a second view? **Proposed in batch 5 (2026-12-22): a second view** — a `SegmentedButton` "카테고리별 · 비슷한 질문" at the top of this screen, 카테고리별 stays the default. See `16-similar-questions.md` and decisions 70–72. Awaiting owner approval.
5. ~~Change `minCount` to count companies?~~ **Done 2026-12-21 (commit e5a4544)** (API gap 1, decisions 48, 65).
