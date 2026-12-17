# 10 Question create/edit form (질문 추가·수정)

Mockup: `../screens/10-question-form.html` · Tokens: `../tokens.md` · 2026-12-17 (batch 2)
Replaces the edit/create frames that were inside 09 in batch 1 (decisions 25).

## Purpose
Record a question received in an interview (or fix one): the question text, exactly one category (major type → minor category), my answer, and a 1–5 self-rating. Users can add their own minor category inline.

## Route & entry
- Create: `/interviews/:interviewId/questions/new` — from 07 FAB "질문 추가".
- Edit: `/questions/:questionId/edit` — from 09 edit icon or "답변 쓰기" (`focus: answer`).
- Push as a full-screen dialog (`MaterialPageRoute(fullscreenDialog: true)`), no NavigationBar.
- Arguments: `interviewId` (create) or the loaded `Question` (edit); `context` `{ companyName, round, format?, interviewedAt }` for the context line; optional `focus` (`answer`).
- Result: pop with the saved `Question` (caller refreshes / replaces its data).

## Layout (top → bottom)
1. **AppBar**: leading `close` (tooltip "닫기"); title "질문 추가" / "질문 수정" `titleLarge`; action `TextButton` "저장" (the single primary action; replaced by a 24dp `CircularProgressIndicator` while saving).
2. **Context line** `bodySmall` onSurfaceVariant, padding `lg` sides / bottom `md`, 1 line ellipsis: "{companyName} · {round}차 면접 · {format label} · yyyy.MM.dd (E)" (format omitted if unknown).
3. **Form** (`ListView`, padding top `sm`, sides `lg`, bottom `xl`; gap `xl` 24 between fields):
   1. **질문 \*** — outlined `TextField`, label "질문 *", hint "받은 질문을 적어 주세요", multiline (minLines 1, maxLines 4), `maxLength: 500` with `maxLengthEnforcement: none` (counter "{n} / 500" in helper row, right), `textInputAction: next`. Autofocus in create mode.
   2. **카테고리 \*** (group):
      - Header row: `titleSmall` "카테고리 *" left; right `bodyMedium` w500 selected summary "{대분류} › {소분류}" (onSurface) or "선택 안 함" (onSurfaceVariant).
      - **대분류**: `SegmentedButton<QuestionType>` 3 segments "인성 질문" · "직무 질문" · "기타 질문", single select, `emptySelectionAllowed: true` (create starts empty), check icon on the selected one. Fixed enum — no API call needed.
      - No type selected: hint box (`surfaceContainerHighest`, radius `small`, padding `md`, `bodySmall` onSurfaceVariant) "대분류를 고르면 세부 카테고리가 나와요."
      - **소분류** (top `md`): `Wrap` (spacing `sm`, runSpacing `sm`) of single-select `ChoiceChip`s for the selected type, in API order:
        - built-in categories (`builtIn: true`) first,
        - then caption `bodySmall` onSurfaceVariant "직접 추가한 카테고리" (full-width line; hidden when none) and user categories (`builtIn: false`) in creation order,
        - last: `ActionChip` "카테고리 추가" (avatar `add`, label color `primary`) → Add-category dialog.
        - Selected chip: `secondaryContainer` / `onSecondaryContainer` with check icon (M3 `ChoiceChip` default `showCheckmark`).
      - Switching 대분류 clears the 소분류 selection if it belongs to the previous type (no dialog; it is one tap to re-select).
   3. **내 답변** — outlined `TextField`, label "내 답변", hint "기억나는 만큼 적어 두세요 (나중에 써도 돼요)", minLines 5, `maxLength: 3000` (enforcement none), helper left "면접에서 실제로 한 답변", counter right "{n} / 3000" (thousands separator when ≥ 1000).
   4. **자기 평가 \*** — header row "자기 평가 *" + selected meaning ("2 · 불만족" / "선택 안 함"); `SegmentedButton<int>` 1–5 (same as batch 1); captions under it: left "1 매우 불만족", right "5 매우 만족".
   - The batch-1 notice "1~2점으로 평가한 질문은 약점 노트에 추가돼요." is **removed** until 13 has an API (decisions 30).
4. **Add-category dialog** (frames 3–4): `AlertDialog` (`surfaceContainerHigh`, radius 28), title "카테고리 추가", body `bodyMedium` onSurfaceVariant "‘{대분류}’ 아래에 새 카테고리를 만들어요.", outlined `TextField` label "카테고리 이름", autofocus, `maxLength: 30`, helper "추가하면 바로 선택돼요"; actions `TextButton` 취소 · `TextButton` 추가 (disabled when trimmed name is empty; progress while saving).
   - Duplicate state: field error "‘{name}’ 카테고리가 이미 있어요." and the confirm button becomes "기존 카테고리 선택".
5. **Discard dialog** (frame 8): create "작성한 내용을 버릴까요?" / "저장하지 않은 내용은 사라져요." / 계속 작성 · 버리기 (`error`); edit: "수정한 내용을 버릴까요?" / 계속 수정 · 버리기. Only when dirty; also on system back (`PopScope`).

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| 질문 | request/response `content` | trim before send; ≤ 500 |
| 대분류 segment | `Category.type` / Question `questionType` | PERSONALITY 인성 질문 · JOB 직무 질문 · ETC 기타 질문 |
| 소분류 chips | `GET /categories` → `[{id, type, name, builtIn}]` | load all types once (no `type` param), group client-side by `type`; keep API order; split by `builtIn` |
| Selected chip | request `categoryId`; edit prefill from Question `categoryId` | |
| Summary text | selected type label + category `name` | "{type label} › {name}" |
| 내 답변 | `answer` | trim; send `null` when blank; ≤ 3000 |
| 자기 평가 | `rating` (1–5) | required |
| Add category | `POST /categories {type, name}` → Category | `type` = selected 대분류; `name` trimmed, ≤ 30 |
| Save (create) | `POST /interviews/{interviewId}/questions {categoryId, content, answer?, rating}` | |
| Save (edit) | `PUT /questions/{id} {categoryId, content, answer?, rating}` | |

## States
- **Create, empty** (frame 1): no type selected, hint box.
- **Filled** (frame 2): type + chip selected, user category group visible.
- **Add category** (frame 3) / **duplicate** (frame 4).
- **Validation errors** (frame 5).
- **Edit** (frame 6): prefilled; answer focused when opened via "답변 쓰기".
- **Categories loading** (frame 7, lower block): chip skeletons (5 pills, `surfaceContainerHigh`, radius `small`). Segments stay enabled.
- **Categories error** (frame 7): inline row (`surfaceContainerHighest`, `error_outline` in `error`, `bodyMedium` "카테고리를 불러오지 못했어요", `TextButton.icon` "다시 시도"). The rest of the form keeps working; 저장 then fails validation on 카테고리 until loaded.
- **Saving**: 저장 → progress; fields read-only; back disabled.
- **Save failed (network/5xx)**: stay; SnackBar "저장하지 못했어요" + action "다시 시도".
- **Dark** (frame 9).

## Interactions
| Action | Result |
|---|---|
| 대분류 segment | show that type's chips; clear 소분류 if it belonged to another type |
| 소분류 chip | select (single); tapping the selected chip keeps it selected (required field) |
| "카테고리 추가" | open dialog (type = current 대분류) |
| Dialog 추가 | client duplicate check (same type, trimmed, exact) → if duplicate: duplicate state; else `POST /categories` → close, insert chip at end of user group, select it, `SemanticsService.announce("‘{name}’ 카테고리를 추가하고 선택했어요")` |
| Dialog "기존 카테고리 선택" | close; select the existing chip |
| 저장 | client validation → POST/PUT → pop with result; caller shows SnackBar "질문을 저장했어요" (create) / "저장했어요" (edit) |
| Close / back | discard dialog when dirty |

## Validation & errors
Client rules mirror the API (messages are the server's own strings so 400 `errors` look identical):
| Field | Rule | Message |
|---|---|---|
| content | required (non-blank) | 질문을 입력하세요. |
| content | ≤ 500 | 질문은 500자 이하로 입력하세요. |
| categoryId | required | 카테고리를 선택하세요. |
| answer | ≤ 3000 | 답변은 3000자 이하로 입력하세요. |
| rating | required, 1–5 | 자기 평가를 선택하세요. |
| category name (dialog) | required, ≤ 30 | 카테고리 이름을 입력하세요. / 카테고리 이름은 30자 이하로 입력하세요. |

- On 저장 with errors: mark every invalid field, SnackBar "확인이 필요한 항목이 {n}개 있어요.", scroll + focus the first invalid field. For 카테고리/자기 평가 errors the header label turns `error` and an error helper shows under the control.
- Server 400 `errors{field}` → same slots by key (`content`, `categoryId`, `answer`, `rating`, `name`); unknown keys → SnackBar with the first message.
- **409 on POST /categories** (duplicate created elsewhere): reload `GET /categories`, then show the duplicate state.
- **404 on save**: either the interview/question or the category was deleted. Reload categories; if the selected id is gone → clear selection + error "선택한 카테고리가 없어졌어요. 다시 선택해 주세요."; otherwise SnackBar "이미 삭제된 면접이에요" (create) / "이미 삭제된 질문이에요" (edit) and pop.
- Never show ProblemDetail `detail` verbatim.

## Accessibility
- Segments: group label "대분류" / "자기 평가"; rating segments semantics "{n}점, {label}".
- Chip group semantics label "{대분류} 카테고리"; each chip is a selectable item ("선택됨" announced by `ChoiceChip`).
- Caption "직접 추가한 카테고리" is read as a header (`Semantics(header: true)`).
- Chip height 32 dp with `materialTapTargetSize.padded` (48 dp targets); runSpacing `sm` is fine because Flutter resolves overlapping padded targets to the nearest chip.
- Required fields: "*" in the label + semantics hint "필수".
- Text scaling: at textScale > 1.3 the 대분류 segments switch to short labels "인성 · 직무 · 기타" (the summary line still shows the full label); chips wrap naturally; counters wrap under helper text.
- Errors are text + color (never color only); errors announced via `role=alert`-equivalent (`SemanticsService.announce`) on 저장.

## API gaps
1. **Duplicate rule details**: is the 409 check case-insensitive / whitespace-normalized beyond trim? The client pre-check uses trimmed exact match; anything stricter on the server is still caught by 409.
2. **404 ambiguity on save**: the 404 ProblemDetail does not say whether the interview/question or the category was missing; the design re-fetches categories to tell. A distinguishable `title` would simplify this.
3. User categories are **shared across users until auth** (stage 5); the "직접 추가한 카테고리" caption assumes they become per-user later.

## Open questions
1. **Category rename/delete UI** (PUT/DELETE /categories) is not designed. Proposal: "카테고리 관리" under 설정 (14) with the 409 rules (built-in locked with a lock icon + explanation; "질문에서 사용 중인 카테고리는 삭제할 수 없어요"). Needs product decision.
2. Should create mode remember the last used 대분류 to save a tap? Current: no preselection (avoids misfiling).
3. Should a long-press on a user chip offer rename/delete? Not designed (hidden gesture; would need a visible alternative).
