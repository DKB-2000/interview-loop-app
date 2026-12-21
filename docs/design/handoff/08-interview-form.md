# 08 Interview create/edit form (면접 추가·수정)

Mockup: `../screens/08-interview-form.html` · Tokens: `../tokens.md` · 2026-12-21 (batch 4) · decisions 49, 56–63
Form conventions are shared with 10 (`10-question-form.md`) and 06. Where this file says "as in 10", 10's handoff is the reference.

## Purpose
Record an interview of one application (round, format, date and time, my review) or fix one. Typically used right after an interview; the review can be written later.

## Route & entry
- Create: `/applications/:applicationId/interviews/new` — from 05 Extended FAB "면접 추가".
- Edit: `/applications/:applicationId/interviews/:interviewId/edit` — from 07 app bar `edit_outlined` ("면접 수정"), or 07's empty-review `TextButton` "후기 쓰기" with `focus: review`.
- Push as a full-screen dialog (`fullscreenDialog: true`), no NavigationBar.
- Arguments:
  - `applicationId` (both modes); `interview` (edit: the loaded `Interview`, no extra GET for the form);
  - `context { companyName, position }` for the context line (05 and 07 both have them);
  - `existingInterviews` (optional `List<Interview>`): 05 passes its loaded list (create). 07 has no list, so in edit mode 08 fetches it (see Data binding).
  - `focus` (optional, `review`).
- Result:
  - Create success → **`pushReplacement` to 07** for the new interview (07 handoff: "after creating an interview in 08 (replace route, so back returns to 05)"). 07 shows SnackBar "면접을 추가했어요". **07 must pop with `changed: true` when it was opened this way**, so 05 refreshes its interview list even if the user changes nothing on 07 (decision 56).
  - Edit success → pop with the updated `Interview`; 07 updates header/review, SnackBar "저장했어요", and later pops `changed` to 05.
  - 404 → see Validation.

## Layout (top → bottom)
1. **AppBar** (as in 10): leading `close` (tooltip "닫기"); title `titleLarge` "면접 추가" / "면접 수정"; action `TextButton` "저장" (single primary action; 24 dp `CircularProgressIndicator` while saving).
2. **Context line** (as in 10): `bodySmall` onSurfaceVariant, padding `lg` sides / bottom `md`, 1 line ellipsis: "{companyName} · {position}". Hidden if both are unknown. It scrolls with the form.
3. **Form** — `ListView` (padding top `sm`, sides `lg`, bottom `xl`; gap `xl` 24; `keyboardDismissBehavior: onDrag`):
   1. **면접 차수 \*** — header `titleSmall` "면접 차수 *". Row (gap `xs`): `IconButton.outlined` `remove` (tooltip "차수 줄이기"; disabled when value ≤ 1) · outlined `TextField` width 120, centered, `keyboardType: number`, `inputFormatters: [digitsOnly, LengthLimitingTextInputFormatter(2)]`, `suffixText: "차"`, `textInputAction: done` · `IconButton.outlined` `add` (tooltip "차수 늘리기"; disabled at 99). Buttons: 40 dp visual, 48 dp target, border `outline`.
      - Create helper (`bodySmall` onSurfaceVariant): "지난 면접({round}차 · yyyy.MM.dd) 다음 차수로 채웠어요" — only when a suggestion was made (decision 57).
      - **Same-round notice** (frame 3): box `surfaceContainerHighest`, radius `small`, padding `md`, top `sm`; `info_outline` 16 + `bodySmall` onSurfaceVariant: "이미 {n}차 면접 기록이 있어요 (yyyy.MM.dd). 그대로 저장하면 {n}차 기록이 하나 더 생겨요." Informational only; 저장 stays enabled. When several match, use the most recent date. It replaces the create helper while shown.
   2. **면접 형식 \*** — header row `titleSmall` "면접 형식 *" + right `bodyMedium` w500 selected label or "선택 안 함" (as 10's 자기 평가 header). `SegmentedButton<InterviewFormat>` 3 segments "대면" · "화상" · "전화", single select, `emptySelectionAllowed: true`, check icon on the selected one. **No preselection in create** (decision 58).
   3. **면접 일시 \*** — header `titleSmall` "면접 일시 *". Row (gap `md`) of two read-only outlined fields (flex 3 : 2):
      - 날짜: label "날짜", `prefixIcon` `calendar_today_outlined`, value "yyyy.MM.dd (E)". Tap → `showDatePicker`.
      - 시간: label "시간", `prefixIcon` `access_time`, value "HH:mm" (24-hour) or placeholder "선택". Tap → `showTimePicker`.
      - At textScale > 1.3 (`MediaQuery.textScalerOf(context).scale(1) > 1.3`) the two fields stack vertically, full width, gap `xl` (frame 10).
      - Error helper for the row (under it): see Validation.
   4. **면접 후기** — outlined `TextField`, label "면접 후기", hint "분위기, 면접관, 아쉬웠던 점을 적어 두세요 (나중에 써도 돼요)", multiline `minLines: 6`, `maxLines: null`, `maxLength: 2000` (enforcement none), counter "{n} / 2000" right (thousands separator from 1,000), `textInputAction: newline`.
4. **Discard dialog** (frame 8): as in 10. Create: "작성한 내용을 버릴까요?" / "저장하지 않은 내용은 사라져요." / 계속 작성 · 버리기 (`error`). Edit: "수정한 내용을 버릴까요?" / 계속 수정 · 버리기.

### Defaults (create mode; decisions 57, 59)
| Field | Default | Rule |
|---|---|---|
| 면접 차수 | max(`round` of existing interviews) + 1; **1** when the list is empty; **empty** when the list is unavailable (null / failed) | Uses max, not count, so gaps (e.g. a skipped 2차) still suggest the next number |
| 면접 형식 | none | required, one tap |
| 날짜 | today | |
| 시간 | none | required; the picker opens at the current hour, minute 00 |
| 면접 후기 | empty | |

Edit mode: all values from the `Interview`; no suggestion helper.

### Picker settings
- `showDatePicker(locale: ko_KR)`: `helpText` "면접 날짜 선택", `initialDate` current value, `firstDate` 2020-01-01 (or the value if earlier), `lastDate` today + 2 years (or the value if later). **Future dates are allowed** (scheduled interviews); past dates too. Picker range is not a validation rule.
- `showTimePicker`: `helpText` "면접 시간 선택", `initialTime` current value or `TimeOfDay(hour: now.hour, minute: 0)`, `initialEntryMode: dial`. Wrap the picker in `MediaQuery(data: …copyWith(alwaysUse24HourFormat: true))` so the dial matches the 24-hour "HH:mm" used in the field and on 05/07 (decision 59). `cancelText` "취소", `confirmText` "확인".

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| Context line | args `companyName`, `position` | "{companyName} · {position}"; 1 line ellipsis |
| 면접 차수 | `round` (Integer ≥ 1) | int from the text field |
| Suggestion helper | `existingInterviews[].round`, `.interviewedAt` | interview with the max round (ties: latest `interviewedAt`); date "yyyy.MM.dd" |
| Same-round notice | `existingInterviews` where `round == value` and `id != this.id` | most recent match's `interviewedAt` "yyyy.MM.dd" |
| 면접 형식 | `format` | ONSITE 대면 · VIDEO 화상 · PHONE 전화 |
| 날짜 + 시간 | `interviewedAt` (LocalDateTime, no TZ) | send `"yyyy-MM-ddTHH:mm:00"` built from local date + time (no `toUtc()`); prefill by parsing as local time |
| 면접 후기 | `review` | trim; blank → `null`; ≤ 2000; keep inner line breaks |
| existing list (edit) | `GET /applications/{applicationId}/interviews` | background, only for the same-round notice; failure is silent |
| Save (create) | `POST /applications/{applicationId}/interviews {round, format, interviewedAt, review}` → Interview | |
| Save (edit) | `PUT /applications/{applicationId}/interviews/{interviewId} {round, format, interviewedAt, review}` → Interview | all four fields |

## States
- **Create, defaults** (frame 1) · **filled** (frame 2) · **same-round notice** (frame 3) · **validation errors** (frame 4).
- **Edit** (frame 5) · **edit opened from "후기 쓰기"** (frame 6: review autofocused and scrolled above the keyboard).
- **Saving** (frame 7): progress in app bar, fields read-only, close/back ignored (`PopScope(canPop: false)`).
- **Save failed (network/5xx)**: editable again; SnackBar "저장하지 못했어요" + "다시 시도".
- **Discard** (frame 8) · **dark, application result 불합격** (frame 9: nothing locked) · **text scale 1.5** (frame 10).
- No loading state: the form never waits for data. The background list fetch (edit) only affects the notice.

## Interactions
| Action | Result |
|---|---|
| − / + | value −1 / +1 (clamped 1–99); empty field + "+" → 1; triggers the same-round check |
| Type in round field | digits only; same-round check on change |
| 형식 segment | select (single); tapping the selected one keeps it (required) |
| 날짜 / 시간 field | unfocus keyboard → picker → set value |
| 저장 | client validation → POST / PUT → see Route & entry "Result" |
| Close (X) / system back | discard dialog when dirty, else pop |
| Opened with `focus: review` | after the route transition, request focus on 면접 후기 and `Scrollable.ensureVisible` it |

Dirty = any value ≠ its **initial** value (create: the suggested round and today's date are initial values, so an untouched form closes without a dialog). Decision 61.

### Keyboard behavior (same as 10/06)
- `Scaffold(resizeToAvoidBottomInset: true)`; focused field scrolled into view; "저장" stays reachable in the app bar.
- No autofocus in create mode (the round is prefilled and numeric; an open keyboard would hide 형식/일시). Edit mode: autofocus only with `focus: review`.
- Round field `done` closes the keyboard. Review is multiline (`newline`).

## Validation & errors
Messages for API fields are the server's strings (`InterviewCreateRequest` / `InterviewUpdateRequest`):

| Field | Rule | Message | Source |
|---|---|---|---|
| round | required | 면접 차수는 필수입니다. | server |
| round | ≥ 1 | 면접 차수는 1 이상이어야 합니다. | server |
| format | required | 면접 형식은 필수입니다. | server |
| 날짜 | required (only if cleared — it has a default) | 면접 날짜를 선택하세요. | client (splits `interviewedAt`) |
| 시간 | required | 면접 시간을 선택하세요. | client (splits `interviewedAt`) |
| interviewedAt | required (server) | 면접 일시는 필수입니다. | server — shown under the date/time row if it ever comes back in a 400 |
| review | ≤ 2000 | 면접 후기는 2000자 이하로 입력하세요. | server |

- On 저장 with errors: as in 10 — mark all, SnackBar "확인이 필요한 항목이 {n}개 있어요." (date/time count as one item: 면접 일시), focus the first invalid. For 형식 the header label turns `error`, the segment border turns `error`, and the helper shows under it. For 일시 the header turns `error`, the empty field gets the error border.
- The same-round notice is never an error and never blocks saving.
- Server 400 `errors{field}` → slots by key (`round`, `format`, `interviewedAt`, `review`); unknown keys / no `errors` → SnackBar "저장하지 못했어요".
- **404 on create** (`POST`: the application was deleted elsewhere): pop to 05 with "deleted"; 05 shows its 404 state ("지원 내역을 찾을 수 없어요"). SnackBar is not needed (05's full-screen state explains it).
- **404 on edit** (interview deleted, or it no longer belongs to the application): pop with "deleted"; 07 shows its 404 state ("면접 기록을 찾을 수 없어요").
- **Network / 5xx**: stay, values kept, SnackBar "저장하지 못했어요" + "다시 시도".
- **No 409**: interviews can be added and edited after a final application result. No lock UI anywhere in 08.
- Never show ProblemDetail `detail` verbatim.

## Accessibility
- Round: `TextField` semantics label "면접 차수", value "{n}차", hint "필수"; buttons "차수 줄이기" / "차수 늘리기" (tooltips + semantics); disabled "−" announces "사용 중지됨" and the value "1차" next to it explains why.
- The suggestion helper is read after the field. The same-round notice is a live region (`Semantics(liveRegion: true)`), announced once per value change.
- Format segments: group label "면접 형식".
- Date field: button, "면접 날짜, {yyyy년 M월 d일 E요일}"; time: "면접 시간, {H시 m분}" or "면접 시간, 선택 안 함", hint "두 번 탭하여 변경".
- Required: "*" + semantics hint "필수". Errors: text + color; SnackBar text announced on 저장.
- Text scaling: date/time stack at > 1.3; segments (2-character labels) fit at 200 %; stepper buttons never shrink below 48 dp; notice and helper wrap.
- Contrast (calculated): notice onSurfaceVariant on surfaceContainerHighest 7.22 : 1 light / 7.21 : 1 dark; outlined icon button border `outline` on surface 4.27 / 5.84 : 1 (non-text, rule 3.0).

## API gaps
1. **Existing interviews in edit mode**: 07 does not hold the application's interview list, so 08 needs a second request (`GET …/interviews`) just for the same-round notice. Acceptable; a lighter source (e.g. `rounds` on the Application or a `questionCount`-style summary) is not needed for v1.
2. **No upper bound on `round`** on the server (`@Positive` only). The client caps input at 2 digits (1–99); a server `@Max` would make it consistent.
3. **Duplicate rounds are allowed** by the API. The design treats them as valid (notice only). If the product wants one record per round, the server should enforce it (409) and the notice would become an error.
4. **Timezone**: `interviewedAt` is a `LocalDateTime` without zone. Fine for one device/locale; if users travel or the server ever converts times, it becomes ambiguous. No change needed for v1.

## Developer checklist (existing Flutter implementation, built without a mockup)
Check these against the current code; change where it differs:
1. Full-screen dialog, `close` leading, "면접 추가/수정" title, "저장" app-bar `TextButton`; context line "{company} · {position}".
2. Round = stepper (`IconButton.outlined` − / field with "차" suffix / +), digits only, 1–99; **create default = max(round) + 1** from 05's list, with the helper text; empty when the list is unavailable.
3. Same-round **notice** (non-blocking), not a validation error and not a confirm dialog.
4. Format = 3-segment `SegmentedButton`, **no default** in create.
5. Date and time are **two separate pickers**; date defaults to today, **time has no default**; 24-hour display and dial; stacked at large text.
6. `interviewedAt` serialization: local date + time, `"yyyy-MM-ddTHH:mm:00"`, no UTC conversion.
7. `focus: review` from 07's "후기 쓰기" autofocuses and scrolls to the review field.
8. Create success → `pushReplacement` to 07, and 07 pops `changed: true` to 05.
9. Validation messages and the "확인이 필요한 항목이 {n}개 있어요." SnackBar as in 10; date/time split messages.
10. Discard dialog only when dirty relative to the defaults; `PopScope`; blocked while saving.

## Open questions
1. **Time with no default** (one extra tap) vs a guessed default (e.g. the current hour). Current: no default, to avoid silently wrong times on 05/07 (decision 59).
2. Should **format default to the previous interview's format**? Current: no preselection (decision 58).
3. Same-round: notice only (current), or block with a confirm? Depends on API gap 3.
4. Should a future date show a hint such as "예정된 면접" on 05/07? Not designed; there is no "scheduled" concept in the API.
