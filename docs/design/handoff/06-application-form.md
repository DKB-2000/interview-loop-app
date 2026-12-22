# 06 Application create/edit form (지원 내역 추가·수정)

Mockup: `../screens/06-application-form.html` · Tokens: `../tokens.md` · 2026-12-21 (batch 4) · decisions 49–56, 61–63 · **limits updated 2026-12-22 (batch 5, decision 64): server now enforces companyName/position ≤ 100, jobPostingUrl ≤ 2000 (commit 13c5595)**
Form conventions are shared with 10 (`10-question-form.md`) and 08. Where this file says "as in 10", 10's handoff is the reference.

## Purpose
Add an application (company, position, source, current stage, dates, posting link, memo) or fix its basic info. The result is not part of this form: it starts as 진행 중 and is changed on 05.

## Route & entry
- Create: `/applications/new` — from 04 Extended FAB "지원 추가".
- Edit: `/applications/:applicationId/edit` — from 05 app bar `edit_outlined` ("지원 내역 수정").
- Push as a full-screen dialog (`MaterialPageRoute(fullscreenDialog: true)` / go_router `fullscreenDialog`), no NavigationBar.
- Arguments: none (create) · the loaded `Application` (edit; no extra GET).
- Result:
  - Create success → **`pushReplacement` to 05** `/applications/{newId}` (decision 56). Back from 05 then returns to 04, which refreshes (04 handoff: "returning from 05/06 with a change → refresh"). 05 shows SnackBar "지원 내역을 추가했어요". 05 may use the POST response as preloaded data.
  - Edit success → pop with the updated `Application`; 05 replaces its data and shows SnackBar "저장했어요".
  - Edit 404 → pop with a "deleted" result; 05 shows its 404 state.
  - Close without saving → pop with no result.

## Layout (top → bottom)
1. **AppBar** (as in 10): leading `IconButton` `close` (tooltip "닫기"); title `titleLarge` "지원 내역 추가" / "지원 내역 수정"; action `TextButton` "저장" (single primary action; replaced by a 24 dp `CircularProgressIndicator` while saving).
2. **Form** — `ListView` (padding top `sm`, sides `lg`, bottom `xl`; gap `xl` 24 between fields; `keyboardDismissBehavior: onDrag`). No context line (the form is the application itself).
   1. **회사명 \*** — outlined `TextField`, label "회사명 *", hint "지원한 회사 이름을 적어 주세요", 1 line, `textInputAction: next`, `textCapitalization: none`. **Autofocus in create mode only.** No visible counter (limit 100, see Validation): real company names are far shorter, so a permanent counter is noise. Implement as a validator, not `maxLength` (which would draw a counter).
   2. **포지션 \*** — outlined `TextField`, label "포지션 *", hint "예: 백엔드 개발자", 1 line, `textInputAction: done` (hides the keyboard so the chips below are visible). No visible counter (limit 100, validator only; same reason as 회사명).
   3. **지원 경로 \*** — header row (as 10's 카테고리 header): `titleSmall` "지원 경로 *" left, right `bodyMedium` w500 selected label (onSurface) or "선택 안 함" (onSurfaceVariant). Below (top `sm`): `Wrap` (spacing `sm`, runSpacing `sm`) of 7 single-select `ChoiceChip`s in enum order: 원티드 · 사람인 · 잡코리아 · 자소설닷컴 · 회사 홈페이지 · 헤드헌터 · 기타. Selected = `secondaryContainer` + check (M3 default). **No preselection** (decision 52). Tapping the selected chip keeps it selected (required).
   4. **현재 단계 \*** (create mode only) — read-only outlined field that looks like a dropdown: `TextField(readOnly: true)` or `InkWell` + `InputDecorator`, label "현재 단계 *", value = stage label, suffix `arrow_drop_down` (24, onSurfaceVariant, decorative). Tap → **Stage sheet**. **Default value: 지원 완료 (`APPLIED`)** (decision 50).
      - Info line under it (top `sm`, `info_outline` 16 + `bodySmall` onSurfaceVariant): "결과는 ‘진행 중’으로 시작해요. 합격·불합격은 저장한 뒤 상세 화면에서 바꿀 수 있어요." (decision 51)
   5. **단계 상세 이름 (선택)** (create mode only) — outlined `TextField`, label "단계 상세 이름 (선택)", helper "예: 1차 실무 면접, 라이브 코딩" (same copy as 05's stage sheet), counter "{n} / 100", `maxLength: 100` with `maxLengthEnforcement: none`, `textInputAction: done`.
   4'. **현재 단계** (edit mode, replaces 4 + 5; decision 53) — header `titleSmall` "현재 단계" (no "*"), then a read-only box: `Container` `surfaceContainerHighest`, radius `small` 8, padding `md` vertical / `lg` horizontal:
      - stage label `titleMedium` (onSurface); `stageName` `bodyMedium` onSurfaceVariant on a 2nd line when not blank;
      - note row (top `sm`, icon 16 + `bodySmall` onSurfaceVariant):
        - result = IN_PROGRESS: `info_outline` + "단계는 지원 내역 화면의 ‘단계 변경’에서 바꿀 수 있어요."
        - result final: `lock_outline` + "결과가 ‘{result label}’(으)로 확정되어 단계는 바꿀 수 없어요. 결과를 ‘진행 중’으로 되돌리면 지원 내역 화면에서 다시 바꿀 수 있어요."
      - Not focusable as a control; not tappable; no disabled field look.
   6. **지원일** — read-only outlined field, label "지원일", `prefixIcon` `calendar_today_outlined`; value "yyyy.MM.dd (E)" or placeholder "날짜 선택" (onSurfaceVariant). Tap → `showDatePicker`. When set: `suffixIcon` `IconButton` `close` (48 dp, tooltip "지원일 지우기") → null. Full width.
   7. **마감일** — same as 지원일 (label "마감일", tooltip "마감일 지우기").
   8. **공고 링크** — outlined `TextField`, label "공고 링크", `prefixIcon` `link`, hint "https://", `keyboardType: TextInputType.url`, `autocorrect: false`, `textInputAction: next`, helper "주소만 붙여 넣으면 돼요. https://는 자동으로 붙여요". 1 line (scrolls horizontally). No visible counter (limit 2000, validator only).
   9. **메모** — outlined `TextField`, label "메모", multiline `minLines: 3`, `maxLines: null`, `maxLength: 1000` (enforcement none), counter "{n} / 1000" right (thousands separator when n ≥ 1000, e.g. "1,024 / 1000"), `textInputAction: newline`.
3. **Stage sheet** (frame 3): `showModalBottomSheet(showDragHandle: true, isScrollControlled: true, useSafeArea: true)`, `surfaceContainerLow`, top radius `extraLarge` 28. Header: `titleLarge` "현재 단계" (left `xl`) + `TextButton` "닫기". 10 `RadioListTile`s (min height 48, `bodyLarge`) in StageType order: 관심 · 지원 완료 · 서류 전형 · 필기·코딩 테스트 · 과제 · 실무 면접 · 임원 면접 · 인턴십 · 처우 협의(오퍼) · 기타. **Tap = select + close.** Content scrolls when taller than 90 % of the screen (large text). Unfocus the keyboard before opening.
4. **Discard dialog** (frame 7): as in 10. Create: "작성한 내용을 버릴까요?" / "저장하지 않은 내용은 사라져요." / `TextButton` 계속 작성 · `TextButton` 버리기 (`error`). Edit: "수정한 내용을 버릴까요?" / 계속 수정 · 버리기.

### Date picker settings
- `showDatePicker(locale: ko_KR, initialEntryMode: calendar)`; `helpText` "지원일 선택" / "마감일 선택"; `cancelText` "취소", `confirmText` "확인".
- `initialDate`: current value, else today.
- `firstDate`: 2020-01-01, or the current value if earlier. `lastDate`: today + 2 years, or the current value if later (so an old record never throws). This is a picker range only, not a validation rule (decision 54).
- No rule between 지원일 and 마감일 (the API has none). A deadline in the past is allowed (recording an old application).

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| 회사명 | `companyName` | trim before send; required |
| 포지션 | `position` | trim; required |
| 지원 경로 chips | `source` | WANTED 원티드 · SARAMIN 사람인 · JOBKOREA 잡코리아 · JASOSEOL 자소설닷컴 · COMPANY_SITE 회사 홈페이지 · HEADHUNTER 헤드헌터 · ETC 기타 |
| 현재 단계 (create) | request `stageType` | StageType label map (project-context); default `APPLIED` |
| 단계 상세 이름 (create) | request `stageName` | trim; blank → `null`; ≤ 100 |
| 현재 단계 box (edit) | response `stageType`, `stageName`, `result` | display only; **never sent** (PUT has no stage fields) |
| Lock vs info note (edit) | `result` | IN_PROGRESS → info copy; PASSED/REJECTED/WITHDRAWN → lock copy with result label |
| 지원일 | `appliedAt` (LocalDate) | display "yyyy.MM.dd (E)" Korean weekday; send "yyyy-MM-dd"; cleared → `null` |
| 마감일 | `deadline` (LocalDate) | same |
| 공고 링크 | `jobPostingUrl` | trim; blank → `null`; if no `://` → prepend `https://` on save (decision 55) |
| 메모 | `memo` | trim; blank → `null`; ≤ 1000. Preserve inner line breaks |
| Save (create) | `POST /applications {companyName, position, source, jobPostingUrl, deadline, appliedAt, stageType, stageName, memo}` → Application | |
| Save (edit) | `PUT /applications/{id} {companyName, position, source, jobPostingUrl, deadline, appliedAt, memo}` → Application | all fields every time; nulls clear the value |

## States
- **Create, empty** (frame 1): 지원 경로 unselected, 현재 단계 = 지원 완료, info line visible.
- **Create, filled / scrolled** (frame 2).
- **Stage sheet** (frame 3).
- **Validation errors** (frame 4).
- **Edit, 진행 중** (frame 5): stage box with info note.
- **Edit, final result** (frame 6, dark): stage box with lock note; other fields editable.
- **Discard** (frame 7).
- **Saving / save failed** (frame 8): saving = progress in app bar, fields read-only, close/back ignored (`PopScope(canPop: false)` while saving); failure = SnackBar "저장하지 못했어요" + "다시 시도".
- No loading state: create needs no data, edit uses the Application passed from 05.

## Interactions
| Action | Result |
|---|---|
| 지원 경로 chip | select (single) |
| 현재 단계 field | unfocus keyboard → stage sheet |
| Sheet row | set value, close sheet, announce nothing extra (the field value is read on focus) |
| Sheet "닫기" / drag / scrim / back | close, no change |
| Date field tap | unfocus → date picker → set value |
| Date clear (x) | value → null; focus stays on the field |
| 저장 | client validation → POST / PUT → see Route & entry "Result" |
| Close (X) / system back | discard dialog when dirty, else pop |
| System back while sheet/dialog/picker open | closes that layer only |

Dirty = any field's current value ≠ its initial value (create: initial stage is 지원 완료, everything else empty; edit: the passed Application). Compare trimmed text.

### Keyboard behavior (same as 10)
- `Scaffold(resizeToAvoidBottomInset: true)`; the focused field is scrolled into view (default `scrollPadding`). "저장" in the app bar stays reachable while typing.
- Action chain: 회사명 `next` → 포지션 `done` (keyboard closes; chips/stage are tap controls) · 단계 상세 이름 `done` · 공고 링크 `next` → 메모 (`newline`).
- Opening the stage sheet or a date picker calls `FocusScope.of(context).unfocus()` first.

## Validation & errors
Client rules mirror the API. Messages for API fields are the **server's own strings** (`ApplicationCreateRequest` / `ApplicationUpdateRequest`), so a 400 `errors` map looks identical:

| Field | Rule | Message | Source |
|---|---|---|---|
| companyName | required (non-blank after trim) | 회사명은 필수입니다. | server |
| companyName | ≤ 100 | 회사명은 100자 이하로 입력하세요 | server (`@Size`, commit 13c5595; no final period, keep identical) |
| position | required | 포지션은 필수입니다. | server |
| position | ≤ 100 | 포지션은 100자 이하로 입력하세요 | server (same note) |
| source | required | 지원 경로는 필수입니다. | server |
| stageType | required (create) | 단계는 필수입니다. | server (cannot happen: always has a value) |
| stageName | ≤ 100 (create) | 단계 이름은 100자 이하로 입력하세요 | server (no final period in the server string; keep identical, API gap 4) |
| memo | ≤ 1000 | 메모는 1000자 이하로 입력하세요 | server (same note) |
| jobPostingUrl | no whitespace inside | 링크에 공백이 있어요. 주소를 다시 확인해 주세요. | client only (decision 55) |
| jobPostingUrl | ≤ 2000 **after** normalization (the prepended "https://" counts) | 공고 링크는 2000자 이하로 입력하세요 | server (`@Size`, commit 13c5595); the client checks the normalized value so it never sends something the server rejects |

Length is counted the way the server counts it: Java `String.length()` = UTF-16 code units. Dart `String.length` is also UTF-16 code units, so `value.trim().length` matches (Hangul syllables count 1 each; emoji may count 2 on both sides).

- On 저장 with errors: as in 10 — mark every invalid field, SnackBar "확인이 필요한 항목이 {n}개 있어요.", scroll + focus the first invalid field. For 지원 경로 the header label turns `error`, chip borders turn `error`, and an error helper "지원 경로는 필수입니다." shows under the chips.
- Text fields don't hard-block typing past the limit (`maxLengthEnforcement: none`); the counter (where shown) turns `error`.
- Errors clear per field as soon as the value becomes valid.
- Server 400 `errors{field}` → same slots by key (`companyName`, `position`, `source`, `stageType`, `stageName`, `memo`, `jobPostingUrl`, `deadline`, `appliedAt`); unknown keys or a 400 without `errors` (bad JSON) → SnackBar "저장하지 못했어요".
- **404** (edit only, deleted elsewhere): pop with "deleted"; 05 shows "지원 내역을 찾을 수 없어요".
- **Network / 5xx**: stay; values kept; SnackBar "저장하지 못했어요" + action "다시 시도".
- No 409 is possible here (PUT does not touch the stage).
- Never show ProblemDetail `detail` verbatim.

## Accessibility
- Required fields: "*" in the label + semantics hint "필수".
- Chip group semantics label "지원 경로"; each `ChoiceChip` announces "선택됨".
- Stage field semantics: button, "현재 단계, {label}, 필수", hint "두 번 탭하여 변경".
- Stage box (edit): one merged `Semantics` node: "현재 단계, {label} {stageName}. {note text}". It is not announced as a button.
- Date fields: "지원일, {yyyy년 M월 d일 E요일}" or "지원일, 선택 안 함"; clear buttons "지원일 지우기" / "마감일 지우기" (48 × 48).
- Errors are text + color; on 저장 announce the SnackBar text (`SemanticsService.announce`).
- Text scaling: all fields grow vertically; chips wrap; the stage box and notes wrap; date fields are already full width. At textScale > 1.3 the 지원 경로 header's right-side summary wraps under the label (`Wrap`).
- Contrast (calculated, WCAG 2.x): stage box text onSurface on surfaceContainerHighest 13.3 : 1 light / 9.52 : 1 dark; note onSurfaceVariant on surfaceContainerHighest 7.22 / 7.21 : 1; chip error border `error` on surface is non-text and paired with error text.

## API gaps
1. ~~No length limit on `companyName`, `position`, `jobPostingUrl` in the DTOs (DB `varchar(255)` → 500).~~ **Closed 2026-12-22 (commit 13c5595):** create and update DTOs now have `@Size` — companyName ≤ 100, position ≤ 100, jobPostingUrl ≤ 2000, stageName ≤ 100 (memo ≤ 1000 unchanged), with Korean messages returned in the 400 `errors` map. The client's 255 stopgap is removed; the client mirrors the server limits (Validation table).
2. **`jobPostingUrl` is not validated** (any string is stored). 05 opens it with `url_launcher`; the client normalization (decision 55) reduces broken links, but a server rule (e.g. `@URL` or a pattern) would make it reliable.
3. **No duplicate check** for the same company + position. Not designed; the user may intentionally re-apply.
4. **Copy nit:** all `@Size` messages on Application DTOs ("회사명은 100자 이하로 입력하세요", "포지션은 …", "공고 링크는 2000자 이하로 입력하세요", "단계 이름은 …", "메모는 …") have no final period, unlike the required messages ("회사명은 필수입니다.") and the Interview/Question/Category `@Size` messages ("면접 후기는 2000자 이하로 입력하세요."). Adding "." on the server would make field errors consistent; the client shows the server string as-is.
5. **No company-name suggestions** (autocomplete from past applications) — would need a search/distinct endpoint. Not designed.

## Developer checklist (existing Flutter implementation, built without a mockup)
Check these against the current code; change where it differs:
1. Route is a **full-screen dialog** with `close` (not back arrow), title "지원 내역 추가/수정", and "저장" as an app-bar `TextButton` (no bottom button, no FAB).
2. Field order exactly as Layout 2.1–2.9.
3. 지원 경로 = `Wrap` of `ChoiceChip`s, **no default**; not a dropdown.
4. 현재 단계 (create) = sheet with `RadioListTile`s, **default 지원 완료**, plus the "결과는 ‘진행 중’으로 시작해요…" info line.
5. **Edit mode does not show editable stage controls** and does not send `stageType`/`stageName` in PUT; it shows the read-only box with the info or lock note.
6. Date fields: read-only, picker on tap, clear button when set, Korean format "yyyy.MM.dd (E)", picker range rule above.
7. URL normalization + whitespace check; length limits 회사명 100 · 포지션 100 · 공고 링크 2000 (after normalization) · 단계 상세 이름 100 · 메모 1000, with the server's messages. **Remove any 255 limit** left from the batch-4 version of this handoff.
8. Trim all text; blank optional → `null`.
9. Validation messages = server strings; SnackBar "확인이 필요한 항목이 {n}개 있어요."; focus first invalid.
10. Discard dialog only when dirty; `PopScope` for system back; blocked while saving.
11. Create success → `pushReplacement` to 05 (not pop to 04).

## Open questions
1. **Default stage 지원 완료** in create mode — OK, or should it be 관심 (users who track postings before applying)? Current: 지원 완료 (decision 50).
2. Should 지원일 default to **today** when the stage is 지원 완료? Current: empty (no coupling between fields; one tap on the picker, which opens on today).
3. Should a deadline earlier than the applied date show a soft warning? Current: no rule (the API has none).
4. Should edit mode offer a "단계 변경" shortcut inside the form? Current: no — one place for stage changes (05), and saving PUT + PATCH together would need two requests with partial-failure handling.
