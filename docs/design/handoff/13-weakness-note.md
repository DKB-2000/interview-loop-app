# 13 Weakness note (약점 노트)

Mockup: `../screens/13-weakness-note.html` · Tokens: `../tokens.md` · 2026-12-15

> **No API exists yet** (roadmap: "약점 노트 (API + 화면)"). Data below are requirements, not existing fields.

## Purpose
A prep checklist built from questions I answered poorly (self-rating 1–2). I work through it before the next interview and mark items 준비 완료.

## Route & entry
- Route: `/weakness-note` — NavigationBar tab 3.
- No arguments. Segment + sort kept in the ViewModel.
- Card → 09 question record (view mode, pager hidden).

## Layout (top → bottom)
1. **NavigationBar shell** ("약점 노트" selected, `flag`).
2. **AppBar**: title "약점 노트".
3. **Summary card** (margin `lg` sides + bottom `lg`; `primaryContainer` / `onPrimaryContainer`; radius `medium`; padding `lg`; gap `sm`):
   - "다음 면접 전에 준비할 질문" `titleSmall`
   - "{total}개 중 {done}개 준비 완료" `titleMedium` (all done: "{total}개 모두 준비 완료")
   - `LinearProgressIndicator` value done/total, height 4, rounded; color `onPrimaryContainer`, track `onPrimaryContainer` at 20 %.
   - "자기 평가 1~2점인 질문이 자동으로 모여요." `bodySmall`
4. **Controls** (padding `lg` sides, gap `md`, bottom `md`):
   - `SegmentedButton<PrepFilter>` single select: "준비 전 {n}" (default) · "준비 완료 {n}" · "전체 {n}". Check icon on selected.
   - Sort chip: `sort` + label + `arrow_drop_down` → sheet: 반복 많은 순 (default) · 평가 낮은 순 · 최근 받은 순.
5. **List** (gap `md`, padding `lg` sides). Item = `Card.filled` (`surfaceContainerLow`, radius `medium`, padding `lg`, gap `sm`), body tappable:
   - Question `titleMedium` 2 lines.
   - `Wrap`: rating badge "{n} · {label}" (ratingLow) + repeat badge "{n}개 회사" (`tertiaryContainer`, only when part of a repeated group).
   - "최근: {company} · {round}차 면접 · {MM.dd}" `bodySmall` onSurfaceVariant, 1 line.
   - Action row (right-aligned): not done → `OutlinedButton.icon` (`check`) "준비 완료로 표시"; done → `FilledButton.tonal.icon` (`check`) "준비 완료". Separate tap target from the card body.
6. No FAB.

## Data binding
| UI element | Required data (**not in API**) | Format rule |
|---|---|---|
| Item set | questions whose (latest) self-rating ≤ 2 | threshold is a product decision (see Open questions) |
| total / done / segment counts | counts by prep status | progress = done / total; hide summary when total = 0 |
| Question | question text (or group representative) | 2 lines |
| Rating badge | latest self-rating | "{n} · {label}" |
| Repeat badge | distinct company count of its group | shown when ≥ 2 |
| 최근 line | company name, interview round, interview date of the latest occurrence | "최근: {company} · {round}차 면접 · MM.dd" (yyyy.MM.dd if not this year) |
| Prep status | per-item done flag (+ when it was marked) | toggled by the button |
| Sort | 반복 많은 순 = company count desc, tie → rating asc; 평가 낮은 순 = rating asc, tie → recent; 최근 받은 순 = date desc | |

## States
- **Default (준비 전)**: frame 1.
- **After marking done** (frame 2): optimistic removal from 준비 전, counts/progress update, SnackBar "‘{question 앞 10자}…’를 준비 완료로 옮겼어요" + action "실행 취소" (duration 10 s). On failure: restore + SnackBar "저장하지 못했어요".
- **준비 완료 segment** (frame 3): tonal "준비 완료" buttons; tapping reverts (same SnackBar pattern: "준비 전으로 옮겼어요").
- **전체 segment**: both kinds of cards mixed, sorted by the chosen sort.
- **Empty – nothing low-rated** (frame 4): `flag_outlined` 48 in circle, "약점 노트가 비어 있어요", "질문을 기록할 때 자기 평가를 1~2점으로 남기면 여기에 모여 다음 면접 준비 목록이 돼요.", `FilledButton.tonal` "지원 내역으로 가기". Summary + controls hidden.
- **Empty – all done in 준비 전** (frame 5): "준비할 질문을 모두 끝냈어요" / "새 면접에서 1~2점을 받은 질문이 생기면 다시 여기에 추가돼요." / `OutlinedButton` "준비 완료 목록 보기" (switch segment).
- **Empty – 준비 완료 segment with 0**: "아직 준비 완료한 질문이 없어요" (no button).
- **Loading** (frame 6), **Error** (frame 7): "약점 노트를 불러오지 못했어요" / "인터넷 연결을 확인한 뒤 다시 시도해 주세요." / "다시 시도". **Dark**: frame 8.

## Interactions
| Action | Result |
|---|---|
| Tap card body | push 09 (view mode); on return reload (rating may have changed → item may leave the note) |
| 준비 완료로 표시 / 준비 완료 | toggle prep status (optimistic) + SnackBar with 실행 취소 |
| Segment | filter list |
| Sort chip | sheet → apply |
| Pull to refresh | reload |
No swipe gestures (the toggle is always a visible button).

## Validation & errors
Toggle failure → revert + SnackBar "저장하지 못했어요" (action "다시 시도"). 404 on toggle (question deleted elsewhere) → remove item, SnackBar "이미 삭제된 질문이에요".

## Accessibility
- Summary card: single semantics node "준비 현황: {total}개 중 {done}개 준비 완료"; progress bar has value semantics.
- Toggle button semantics: not done → "준비 완료로 표시"; done → "준비 완료됨. 두 번 탭하면 준비 전으로 되돌립니다". State is conveyed by text + icon, not color.
- Card body semantics: "{question}. 자기 평가 {n}점 {label}. {companies}개 회사. 최근 {company} {round}차 면접 {date}. 질문 기록 열기".
- SnackBar duration 10 s and announced as a live region; "실행 취소" ≥ 48dp.
- Text scaling: segmented labels ("준비 완료 2") may not fit at 200 % — allow the SegmentedButton to scroll horizontally or switch to 3 `ChoiceChip`s in a `Wrap` when `textScaler.scale(14) > 20`.
- Contrast: onPrimaryContainer on primaryContainer 7.21 : 1; progress (non-text) 7.21 : 1 vs container.

## API gaps
1. **Weakness list endpoint**: items with question text, latest rating, interview context (company, round, date), repeated-group company count, prep status. Paging if large.
2. **Prep status** per item: persisted done flag + toggle endpoint (or a field on the question).
3. **Counts** for 준비 전 / 준비 완료 / 전체 (or derive client-side when the full list is returned).
4. **Inclusion rule** (rating threshold, latest vs. any rating) — must be a server rule so 09's hint and 13 agree.
5. **De-duplication**: when the same repeated question was rated low at several companies, is it one item (group) or several (per question record)? Design assumes **one item per group** (with the latest occurrence shown).

## Open questions
1. Threshold: 1–2 auto-included (design). Should the user also be able to add any question manually ("약점 노트에 추가")?
2. When a weak question is re-rated to 3+ (after practice in a new interview), should it leave the note or move to 준비 완료 automatically?
3. Does "준비 완료" reset when the same question is asked again and rated low?
4. Should items show an "improved answer" (보완 답변) field? Ties to 09 open question 3.
