# 16 Similar-question candidates (비슷한 질문 후보) — proposal

Mockup: `../screens/16-similar-questions.html` · Tokens: `../tokens.md` · 2026-12-22 (batch 5) · decisions 70–74
Touches: 09 (new section), 11 (second view), new group detail (12 anatomy).

> **Proposal; backend not built** (embedding steps 1–2 of 7 done, project-context 2026-12-21). Planned API, names not final: `GET /questions/{id}/similar` (ranked) and similar-question groups. **Every response field below is an API gap** and is written as a description, not a field name. Do not implement until the API exists and the owner approves this placement.

## Purpose
- On a question record (09): show other recorded questions whose **wording** is similar, from any company, so the user can compare answers across interviews even when the category differs.
- On 11: offer a second way to see repetition — groups of similarly worded questions across companies — next to the existing category grouping.
- Always as **candidates**: "비슷한 질문 후보", never "같은 질문", never "AI", no score or percentage (decision 70).

## Route & entry
| Part | Route | Entry | Args |
|---|---|---|---|
| 09 section | inside `/questions/:questionId` | — | adds optional `justSaved: bool` (set by 10's save result) |
| Candidate tap | `/questions/:otherId` (09) | 09 section card | `context` from the candidate (company, round, date, applicationId, interviewId), `preloaded` none, no `sequence` |
| 11 view switch | `/repeated-questions` | tab 2 | ViewModel `view: category | similar` (default `category`) |
| Group detail | `/similar-groups/:groupId` | 11 similar-view card | representative text + stats for instant render |

## Layout (top → bottom)

### A. 09 — "비슷한 질문 후보" section (frames 1–4, 8)
Position: after the category link card (or after 내 답변 when the link card is hidden), top padding `xl`, sides `lg`, gap `sm`. Scrolls above the pager.
1. **Header row**: `titleSmall` onSurfaceVariant "비슷한 질문 후보" + `bodySmall` onSurfaceVariant "{n}개" (only when n > 0). `Semantics(header: true)`.
2. **Caption** (only when n > 0): `bodySmall` onSurfaceVariant "문장이 비슷한 다른 질문이에요. 같은 질문이 아닐 수도 있어요."
3. **Candidate cards** (`Column`, gap `sm`; first 3 in server order). `Card.filled` `surfaceContainerLow`, radius `medium`, padding `md` vertical / `lg` horizontal, gap `xs`, whole card `InkWell`:
   - Head `Row` (top-aligned): `Text.rich` 1 line ellipsis — `titleSmall` companyName + `bodySmall` onSurfaceVariant " · {round}차 면접 · yyyy.MM.dd (E)"; trailing rating badge "{n} · {label}" (ratingLow/Mid/High).
   - Question `bodyLarge`, max 2 lines.
   - Category `bodySmall` onSurfaceVariant "{대분류} › {소분류}".
4. **More/less**: when n > 3, `TextButton` with trailing `expand_more` "후보 {n−3}개 더 보기" → shows all returned in place; then "접기" (`expand_less`). No separate screen.
5. **Status box** (replaces 2–4 in these states): `Container` `surfaceContainerHighest`, radius `small`, padding `md`/`lg`, icon 20 + text column:
   | State | Icon | Title `bodyMedium` onSurface | Body `bodySmall` onSurfaceVariant | Action |
   |---|---|---|---|---|
   | Just saved, empty | `hourglass_empty` | 비슷한 질문을 찾고 있어요 | 방금 저장한 질문은 후보가 나오기까지 잠시 걸릴 수 있어요. | `TextButton.icon` `refresh` "다시 확인" |
   | Empty | `info_outline` | 아직 비슷한 질문 후보가 없어요 | 다른 면접에서 문장이 비슷한 질문을 기록하면 여기에 보여요. | none |
   | Error | `error_outline` (error color) | 후보를 불러오지 못했어요 | 질문 기록은 그대로 있어요. | `TextButton.icon` `refresh` "다시 시도" |
6. **Loading**: header + 2 skeleton cards (bars 210×14, 290×16, 120×12; `surfaceContainerHigh`).

### B. 11 — view switch (frames 5–6)
1. **`SegmentedButton<View>`** directly under the AppBar, full width minus `lg` margins, bottom `md`: "카테고리별" · "비슷한 질문" (single select, `showSelectedIcon: true`). Default **카테고리별**; the category view is exactly the batch-3 screen below it.
2. **Similar view**, top → bottom:
   - Intro `bodyMedium` onSurfaceVariant: switch off "회사 2곳 이상에서 받은 비슷한 질문 · {n}개 묶음"; on "기록한 질문의 비슷한 질문 묶음 · {n}개".
   - Info line (always): `info_outline` 16 + `bodySmall` onSurfaceVariant "문장이 비슷한 질문끼리 묶은 후보예요. 다른 질문이 섞여 있을 수 있어요."
   - **No type chips** (a group can span types/categories).
   - **Switch row** "회사 1곳만 나온 것도 보기" — same widget and same ViewModel flag as the category view; subtitle "회사 1곳에서만 나온 묶음 {k}개 숨김". Sections when on, as in 11 ("회사 2곳 이상에서 나온 묶음" / "회사 1곳에서만 나온 묶음").
   - Group cards: 11's card anatomy — caption `bodySmall` onSurfaceVariant category summary ("{대분류} › {소분류}" or "… 외 {m}개"), title `titleMedium` representative question (max 2 lines), stats row (tertiary "{n}개 회사" badge or neutral "1개 회사" badge; "질문 {q}개 · 최근 MM.dd"), rating row.
3. Segment state lives in the ViewModel (survives tab switches, resets on restart, like the switch; decision 46 pattern).

### C. Group detail `/similar-groups/:groupId` (frame 7)
12's layout with these differences:
- AppBar title "비슷한 질문 묶음".
- Summary: representative question `titleMedium`; `Wrap` of company badge · "질문 {q}개" · "내 평가 평균" + badge; info row (`info_outline` 16 + `bodySmall`) with the same candidate notice.
- Section label "묶인 질문 · 최근 면접 순".
- Cards = 12's card + a category line (`bodySmall` onSurfaceVariant) under the question.

## Data binding
| UI element | Needed data (all API gaps) | Format rule |
|---|---|---|
| 09 candidate list | similar-questions response for `questionId`, **ranked** | keep server order; drop an item whose question id equals the current one (defensive) |
| Candidate head | per candidate: company name, interview round, interview date | as 12 ("{round}차 면접 · yyyy.MM.dd (E)") |
| Candidate rating | per candidate: rating | ratingLow/Mid/High + label |
| Candidate question | per candidate: content | 2 lines |
| Candidate category | per candidate: question type + category name | "{type label} › {name}" |
| Candidate tap | per candidate: question id, application id, interview id | builds 09 `context` (format omitted, as from 12) |
| "{n}개" / "더 보기" | response length | n > 3 → button |
| Just-saved state | client flag `justSaved` (from 10's result) — **or** an explicit "not computed yet" signal (gap 3) | see States |
| 11 group list | groups response: group id, representative text, category summary, questionCount, companyCount, averageRating, lastAskedAt | same rounding/labels as 11 |
| 11 switch split | group `companyCount` | ≥ 2 vs 1, local filter (as decision 43) |
| Group detail | members of a group with the same fields as 12 items + category | newest interview first |
| Similarity score | **not displayed** | — |

## States
### 09 section
- **Default** (frame 1): ≤ 3 cards, "더 보기" when more.
- **Loading** (frame 3): loads after the question, in parallel with the link-card call. Never blocks 09; pager navigation resets it.
- **Just saved** (frame 2): 09 opened with `justSaved == true` and the list is empty → "찾고 있어요" box; the client refetches **once automatically after 5 s**; still empty → Empty box.
- **Empty**: not just saved and empty (or after the auto-retry).
- **Error** (frame 4): inline box with retry. (Different from the link card, which hides on error: this section is a destination the user scrolls to.)
- **Dark** (frame 8).
### 11 similar view
- Default (frame 5); empty (frame 6, tonal "카테고리별로 보기" switches the segment); "nothing at 2+ companies" and filtered states reuse 11's patterns with "묶음" wording; loading = 11 skeletons; error = 11 error block. No-questions-at-all → 11's existing state, segments hidden.
### Group detail
12's states with "묶음" copy: empty "이 묶음에 남은 질문이 없어요" / "질문이 삭제되었거나 묶음이 다시 계산되었어요." / "반복 질문 목록으로"; 404 "묶음을 찾을 수 없어요" / "다시 계산되어 바뀌었을 수 있어요." / "반복 질문 목록으로".

## Interactions
| Action | Result |
|---|---|
| Candidate card | push 09 for that question (no pager; link card and section shown normally) |
| 더 보기 / 접기 | expand/collapse in place; announce "후보 {n}개를 모두 보여요" |
| 다시 확인 / 다시 시도 | refetch the section only |
| Return to 09 from 10 after editing the **content** | set `justSaved` (the embedding is recomputed) and refetch the section |
| 11 segment | switch view; first switch to 비슷한 질문 loads groups; afterwards cached, pull-to-refresh refetches the visible view |
| 11 group card | push group detail |
| Group detail item | push 09 (no pager), `fromGroupId` not needed (09 has no group link) |
No swipe, no long-press, no "not similar" feedback control (open question 3).

## Validation & errors
Read-only. Section errors stay inside the section. 404 on the similar call while the question itself loaded → treat as Empty (the question may have just been deleted; the main 09 flow handles the next refresh).

## Accessibility
- Section header `Semantics(header: true)`; caption read after it.
- Candidate card merged label: "비슷한 질문 후보. {companyName}, {round}차 면접, {yyyy년 M월 d일}. {content}. {type label}, {category}. 자기 평가 {n}점, {label}." Badge decorative.
- Status boxes: just-saved/empty boxes are `liveRegion` when they replace loading; error box announces its title.
- The candidate nature is stated in text (caption/info line), not by color or icon.
- SegmentedButton: label "모아보기 기준", options read with 선택됨.
- Text scaling: candidate head row wraps the badge under the company line at textScale > 1.3 (same fallback as 12); question stays 2 lines then ellipsis; the "더 보기" button wraps.
- Contrast: all standard pairs. New uses: status box text onSurface / onSurfaceVariant on surfaceContainerHighest 13.3 / 7.22 : 1 light, 9.52 / 7.21 : 1 dark; error icon `error` on surfaceContainerHighest **5.01 : 1 light / 7.22 : 1 dark** (non-text, ≥ 3, paired with text).

## API gaps
All are gaps: the endpoints are planned, names not final.
1. **`GET /questions/{id}/similar` response shape.** Per candidate the UI needs: question id, content, rating, question type, category name, interview id, round, interview date, application id, company name (position optional). The same "context" fields as `GET /repeated-questions/{categoryId}` items plus type/category would let 09 open candidates without extra calls.
2. **Result size and threshold.** How many candidates are returned and whether a minimum similarity is applied server-side. The UI assumes a short ranked list (≤ ~10) and shows 3 first. The UI never shows the score; if the response includes one, the client ignores it.
3. **"Not computed yet" vs "no matches".** With an empty list the client cannot tell them apart. Suggest a status in the response (e.g. pending vs ready) so the "찾고 있어요" box does not depend on the client's `justSaved` flag. The design works without it.
4. **Similar-question groups endpoint.** Needs: group id, representative question text (and how it is chosen — newest? most central?), category summary (type/category of members, or the members' categories so the client can summarize), questionCount, companyCount (distinct company names, as 11), averageRating, lastAskedAt; optional type filter; order (proposed: companyCount desc, then averageRating asc, as 11).
5. **Group detail endpoint** (members): 12's item fields + question type + category name. Group ids may change when groups are recomputed → 404 handling above.
6. **Scope rules**: should candidates from the **same application** (other rounds at the same company) or the **same interview** be excluded? The UI shows whatever the server returns (open question 2).
7. **Ownership**: after auth, candidates must be limited to the user's own questions (server responsibility; no UI impact).

## Open questions
1. **Placement approval**: 09 section below the category link card + 11 second view (category default). Alternative considered: replacing 11's category grouping entirely — rejected while results are candidates (decision 71).
2. Exclude candidates from the same application / interview? Current: show all returned.
3. Should users be able to mark a candidate "비슷하지 않아요" (feedback to hide it)? Not designed; needs an API.
4. When the similar view proves reliable, should **비슷한 질문** become 11's default segment?
5. Should 12 (category detail) also show a per-question "비슷한 질문 후보 {n}" hint? Not designed (would need counts per question).
