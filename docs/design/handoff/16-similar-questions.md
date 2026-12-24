# 16 Similar-question candidates (비슷한 질문 후보)

Mockup: `../screens/16-similar-questions.html` · Tokens: `../tokens.md` · 2026-12-22 (batch 5) · decisions 70–74, 75 · updated 2026-12-24
Touches: 09 (new section), 11 (second view), new group detail (12 anatomy).

> **Status (2026-12-24): backend built; placement approved by the owner.** Section A (09) is built and shipped in the app. Sections B (11 view) and C (group detail) are being implemented. The three endpoints are listed under "Built API" below with their real field names. Two gaps are still open (6 scope rules, 7 ownership) plus open questions 2–5. Grouping quality is still being tuned on the server, and some groups may mix different questions. The caveat copy covers this (decision 70).

## Purpose
- On a question record (09): show other recorded questions whose **wording** is similar, from any company, so the user can compare answers across interviews even when the category differs.
- On 11: offer a second way to see repetition: groups of similarly worded questions across companies, next to the existing category grouping.
- Always as **candidates**: "비슷한 질문 후보", never "같은 질문", never "AI", no score or percentage (decision 70). The API returns no score.

## Route & entry
| Part | Route | Entry | Args |
|---|---|---|---|
| 09 section | inside `/questions/:questionId` | — | none (the `justSaved` flag is no longer needed: `status: PENDING` drives the pending box, decision 75) |
| Candidate tap | `/questions/:otherId` (09) | 09 section card | `context` from the item (`companyName`, `round`, `interviewedAt`, `applicationId`, `interviewId`), `preloaded` none, no `sequence` |
| 11 view switch | `/repeated-questions` | tab 2 | ViewModel `view: category | similar` (default `category`) |
| Group detail | `/similar-groups/:groupId` | 11 similar-view card | the group summary from the list (`representativeContent` + stats) for instant render |

## Layout (top → bottom)

### A. 09 — "비슷한 질문 후보" section (frames 1–4, 8) · built
Position: after the category link card (or after 내 답변 when the link card is hidden), top padding `xl`, sides `lg`, gap `sm`. Scrolls above the pager.
1. **Header row**: `titleSmall` onSurfaceVariant "비슷한 질문 후보" + `bodySmall` onSurfaceVariant "{n}개" (only when n > 0). `Semantics(header: true)`.
2. **Caption** (only when n > 0): `bodySmall` onSurfaceVariant "문장이 비슷한 다른 질문이에요. 같은 질문이 아닐 수도 있어요."
3. **Candidate cards** (`Column`, gap `sm`; first 3 `items` in server order). `Card.filled` `surfaceContainerLow`, radius `medium`, padding `md` vertical / `lg` horizontal, gap `xs`, whole card `InkWell`:
   - Head `Row` (top-aligned): `Text.rich` 1 line ellipsis, `titleSmall` companyName + `bodySmall` onSurfaceVariant " · {round}차 면접 · yyyy.MM.dd (E)"; trailing rating badge "{n} · {label}" (ratingLow/Mid/High).
   - Question `bodyLarge`, max 2 lines.
   - Category `bodySmall` onSurfaceVariant "{대분류} › {소분류}".
4. **More/less**: when n > 3, `TextButton` with trailing `expand_more` "후보 {n−3}개 더 보기" shows all returned items in place; then "접기" (`expand_less`). No separate screen. (n ≤ 10, see Built API 1.)
5. **Status box** (replaces 2–4 in these states): `Container` `surfaceContainerHighest`, radius `small`, padding `md`/`lg`, icon 20 + text column:
   | State | Icon | Title `bodyMedium` onSurface | Body `bodySmall` onSurfaceVariant | Action |
   |---|---|---|---|---|
   | Pending (`status == PENDING`) | `hourglass_empty` | 비슷한 질문을 찾고 있어요 | 방금 저장한 질문은 후보가 나오기까지 잠시 걸릴 수 있어요. | `TextButton.icon` `refresh` "다시 확인" |
   | Empty (`READY`, no items) | `info_outline` | 아직 비슷한 질문 후보가 없어요 | 다른 면접에서 문장이 비슷한 질문을 기록하면 여기에 보여요. | none |
   | Error | `error_outline` (error color) | 후보를 불러오지 못했어요 | 질문 기록은 그대로 있어요. | `TextButton.icon` `refresh` "다시 시도" |
6. **Loading**: header + 2 skeleton cards (bars 210×14, 290×16, 120×12; `surfaceContainerHigh`).

### B. 11 — view switch (frames 5–6)
1. **`SegmentedButton<View>`** directly under the AppBar, full width minus `lg` margins, bottom `md`: "카테고리별" · "비슷한 질문" (single select, `showSelectedIcon: true`). Default **카테고리별**; the category view is exactly the batch-3 screen below it.
2. **Similar view**, top → bottom:
   - Intro `bodyMedium` onSurfaceVariant: switch off "회사 2곳 이상에서 받은 비슷한 질문 · {n}개 묶음"; on "기록한 질문의 비슷한 질문 묶음 · {n}개".
   - Info line (always): `info_outline` 16 + `bodySmall` onSurfaceVariant "문장이 비슷한 질문끼리 묶은 후보예요. 다른 질문이 섞여 있을 수 있어요."
   - **No type chips** (a group can span types/categories; the API has no type filter).
   - **Switch row** "회사 1곳만 나온 것도 보기": same widget and same ViewModel flag as the category view; subtitle "회사 1곳에서만 나온 묶음 {k}개 숨김". Sections when on, as in 11 ("회사 2곳 이상에서 나온 묶음" / "회사 1곳에서만 나온 묶음").
   - Group cards: 11's card anatomy. Caption `bodySmall` onSurfaceVariant category summary ("{대분류} › {소분류}" or "… 외 {m}개"), title `titleMedium` representative question (max 2 lines), stats row (tertiary "{n}개 회사" badge or neutral "1개 회사" badge; "질문 {q}개 · 최근 MM.dd"), rating row.
3. Segment state lives in the ViewModel (survives tab switches, resets on restart, like the switch; decision 46 pattern).

### C. Group detail `/similar-groups/:groupId` (frame 7)
12's layout with these differences:
- AppBar title "비슷한 질문 묶음".
- Summary: representative question `titleMedium`; `Wrap` of company badge · "질문 {q}개" · "내 평가 평균" + badge; info row (`info_outline` 16 + `bodySmall`) with the same candidate notice.
- Section label "묶인 질문 · 최근 면접 순".
- Cards = 12's card + a category line (`bodySmall` onSurfaceVariant) under the question.

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| 09 section state | `GET /questions/{id}/similar` → `status` | `PENDING` → pending box (items are empty); `READY` → list or Empty |
| 09 candidate list | `items[]` (≤ 10, best first) | keep server order; drop an item whose `questionId` equals the current one (defensive) |
| Candidate head | `companyName`, `round`, `interviewedAt` | as 12 ("{round}차 면접 · yyyy.MM.dd (E)") |
| Candidate rating | `rating` | ratingLow/Mid/High + label |
| Candidate question | `content` | 2 lines |
| Candidate category | `questionType`, `categoryName` | "{type label} › {categoryName}" |
| Candidate tap | `questionId`, `applicationId`, `interviewId` (+ head fields) | builds 09 `context` (format omitted, as from 12) |
| `position` | `position` | not displayed in v1 (available for the 09 context line if needed) |
| "{n}개" / "더 보기" | `items.length` | n > 3 → button |
| 11 group list | `GET /similar-groups` → `[]` in server order | keep server order (companyCount desc → averageRating asc, null last → lastAskedAt desc) |
| Group card caption | `categories[]` (`questionType`, `categoryName`; distinct, most frequent first) | 1 entry: "{type label} › {categoryName}"; more: first entry + " 외 {categories.length − 1}개" |
| Group card title | `representativeContent` | 2 lines |
| Group card stats | `companyCount`, `questionCount`, `lastAskedAt` | "{companyCount}개 회사" badge; "질문 {questionCount}개 · 최근 MM.dd" |
| Group card rating | `averageRating` | same rounding/labels as 11; `null` → hide the rating row (not expected: rating is required) |
| 11 switch split | `companyCount` | ≥ 2 vs 1, local filter (as decision 43) |
| Group detail summary | `GET /similar-groups/{groupId}` → `group` (same fields as the list item) | as the group card |
| Group detail cards | `members[]`: `questionId`, `content`, `answer`, `rating`, `questionType`, `categoryName`, `interviewId`, `round`, `interviewedAt`, `applicationId`, `companyName`, `position` | server order (newest interview first); card fields as 12 + category line |
| Group id | `groupId` (= the representative question's id) | route arg only; may change on recompute → 404 state |
| Similarity score | **not in the API, not displayed** | — |

## States
### 09 section
- **Default** (frame 1): ≤ 3 cards, "더 보기" when more.
- **Loading** (frame 3): loads after the question, in parallel with the link-card call. Never blocks 09; pager navigation resets it.
- **Pending** (frame 2): `status == PENDING` (this question's vector is not computed yet; usually right after create or a content edit) → "찾고 있어요" box. While PENDING the client refetches **once automatically after 5 s**; "다시 확인" refetches on demand. If still PENDING after the auto refetch, keep the pending box (no further automatic polling). `READY` replaces it with the list or Empty. Cancel the timer when the user leaves the question or pages away.
- **Empty**: `status == READY` and `items` empty.
- **Error** (frame 4): inline box with retry. (Different from the link card, which hides on error: this section is a destination the user scrolls to.)
- **Dark** (frame 8).
### 11 similar view
- Default (frame 5); empty (frame 6, tonal "카테고리별로 보기" switches the segment); "nothing at 2+ companies" and filtered states reuse 11's patterns with "묶음" wording; loading = 11 skeletons; error = 11 error block. No-questions-at-all → 11's existing state, segments hidden.
- The list only contains groups of 2+ questions, and questions whose vector is not computed yet are left out, so a just-saved question can be missing for a moment. No extra state for this.
### Group detail
12's states with "묶음" copy: empty "이 묶음에 남은 질문이 없어요" / "질문이 삭제되었거나 묶음이 다시 계산되었어요." / "반복 질문 목록으로"; 404 "묶음을 찾을 수 없어요" / "다시 계산되어 바뀌었을 수 있어요." / "반복 질문 목록으로". The 404 is expected in normal use: groups are recomputed on every request and `groupId` is the representative question id, which can change.

## Interactions
| Action | Result |
|---|---|
| Candidate card | push 09 for that question (no pager; link card and section shown normally) |
| 더 보기 / 접기 | expand/collapse in place; announce "후보 {n}개를 모두 보여요" |
| 다시 확인 / 다시 시도 | refetch the section only |
| Return to 09 from 10 after editing the **content** | refetch the section (the server recomputes the vector and returns `PENDING` until it is ready) |
| 11 segment | switch view; first switch to 비슷한 질문 loads groups; afterwards cached, pull-to-refresh refetches the visible view |
| 11 group card | push group detail |
| Group detail item | push 09 (no pager), `fromGroupId` not needed (09 has no group link) |
No swipe, no long-press, no "not similar" feedback control (open question 3).

## Validation & errors
Read-only. Section errors stay inside the section. 404 on the similar call (unknown question, ProblemDetail) while the question itself loaded → treat as Empty (the question may have just been deleted; the main 09 flow handles the next refresh). 404 on `GET /similar-groups/{groupId}` → the group-detail 404 state.

## Accessibility
- Section header `Semantics(header: true)`; caption read after it.
- Candidate card merged label: "비슷한 질문 후보. {companyName}, {round}차 면접, {yyyy년 M월 d일}. {content}. {type label}, {category}. 자기 평가 {n}점, {label}." Badge decorative.
- Status boxes: pending/empty boxes are `liveRegion` when they replace loading or each other; error box announces its title.
- The candidate nature is stated in text (caption/info line), not by color or icon.
- SegmentedButton: label "모아보기 기준", options read with 선택됨.
- Text scaling: candidate head row wraps the badge under the company line at textScale > 1.3 (same fallback as 12); question stays 2 lines then ellipsis; the "더 보기" button wraps.
- Contrast: all standard pairs. New uses: status box text onSurface / onSurfaceVariant on surfaceContainerHighest 13.3 / 7.22 : 1 light, 9.52 / 7.21 : 1 dark; error icon `error` on surfaceContainerHighest **5.01 : 1 light / 7.22 : 1 dark** (non-text, ≥ 3, paired with text).

## Built API (2026-12-24)
Former gaps 1–5 are closed. Source: project-context "Built 2026-12-24". When the server runs, `/v3/api-docs` overrides this list.
1. **`GET /questions/{id}/similar`** → `{ status: "PENDING" | "READY", items: [{ questionId, content, rating, questionType, categoryName, interviewId, round, interviewedAt, applicationId, companyName, position }] }`. The item fields match 12's context fields plus type/category, so 09 opens candidates without extra calls. Unknown question → 404.
2. **Size and threshold**: up to 10 items, best first, with a server-side minimum score. **No score field.** The UI shows 3 first, the rest in place.
3. **Pending vs no matches**: `PENDING` = this question's vector is not computed yet (items empty). `READY` + empty items = no candidates. This replaces the client `justSaved` flag (decision 75).
4. **`GET /similar-groups`** → `[{ groupId, representativeContent, categories: [{ questionType, categoryName }], questionCount, companyCount, averageRating, lastAskedAt }]`. Only groups of 2+ questions. Order: `companyCount` desc → `averageRating` asc (null last) → `lastAskedAt` desc. The representative is the group's most central question. `companyCount` counts distinct company names (as 11). `categories` are distinct, most frequent first. No type filter.
5. **`GET /similar-groups/{groupId}`** → `{ group: <same summary>, members: [12's item fields + questionType, categoryName] }`, members newest interview first. `groupId` = the representative question's id. It can change when groups are recomputed (on every request) → 404 state above.

## API gaps
6. **Scope rules**: should candidates from the **same application** (other rounds at the same company) or the **same interview** be excluded? Not excluded today. The UI shows whatever the server returns (open question 2).
7. **Ownership**: after auth, candidates and groups must be limited to the user's own questions (server responsibility; no UI impact).

## Open questions
1. ~~Placement approval~~ **Resolved 2026-12-24**: the owner approved the 09 section (A) and the 11 second view with category default (B); the group detail (C) is B's drill-down. Alternative considered: replacing 11's category grouping entirely, rejected while results are candidates (decision 71).
2. Exclude candidates from the same application / interview? Current: show all returned (gap 6).
3. Should users be able to mark a candidate "비슷하지 않아요" (feedback to hide it)? Not designed; needs an API.
4. When the similar view proves reliable, should **비슷한 질문** become 11's default segment?
5. Should 12 (category detail) also show a per-question "비슷한 질문 후보 {n}" hint? Not designed (would need counts per question).
