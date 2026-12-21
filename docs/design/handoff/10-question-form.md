# 10 Question create/edit form (질문 추가·수정)

Mockup: `../screens/10-question-form.html` · Tokens: `../tokens.md` · 2026-12-17 (batch 2) · **revised 2026-12-21 (batch 3): rename/delete of user categories, frames 2 and 10–15** (decisions 38–42)
Replaces the edit/create frames that were inside 09 in batch 1 (decisions 25).

## Purpose
Record a question received in an interview (or fix one): the question text, exactly one category (major type → minor category), my answer, and a 1–5 self-rating. Users can add their own minor category inline, and rename or delete the ones they added (product decision 2026-12-21: this lives inside the form, not in settings).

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
        - then caption row (full-width line; hidden when none): `bodySmall` onSurfaceVariant "직접 추가한 카테고리" left, and right a `TextButton.icon` "관리" (icon `edit_outlined` 18, `primary`; semantics label "직접 추가한 카테고리 관리") → opens the **Manage sheet** (item 6) for the current 대분류. Then user categories (`builtIn: false`) in creation order,
        - last: `ActionChip` "카테고리 추가" (avatar `add`, label color `primary`) → Add-category dialog.
        - Selected chip: `secondaryContainer` / `onSecondaryContainer` with check icon (M3 `ChoiceChip` default `showCheckmark`).
      - Switching 대분류 clears the 소분류 selection if it belongs to the previous type (no dialog; it is one tap to re-select).
   3. **내 답변** — outlined `TextField`, label "내 답변", hint "기억나는 만큼 적어 두세요 (나중에 써도 돼요)", minLines 5, `maxLength: 3000` (enforcement none), helper left "면접에서 실제로 한 답변", counter right "{n} / 3000" (thousands separator when ≥ 1000).
   4. **자기 평가 \*** — header row "자기 평가 *" + selected meaning ("2 · 불만족" / "선택 안 함"); `SegmentedButton<int>` 1–5 (same as batch 1); captions under it: left "1 매우 불만족", right "5 매우 만족".
   - The batch-1 notice "1~2점으로 평가한 질문은 약점 노트에 추가돼요." is **removed** until 13 has an API (decisions 30).
4. **Add-category dialog** (frames 3–4): `AlertDialog` (`surfaceContainerHigh`, radius 28), title "카테고리 추가", body `bodyMedium` onSurfaceVariant "‘{대분류}’ 아래에 새 카테고리를 만들어요.", outlined `TextField` label "카테고리 이름", autofocus, `maxLength: 30`, helper "추가하면 바로 선택돼요"; actions `TextButton` 취소 · `TextButton` 추가 (disabled when trimmed name is empty; progress while saving).
   - Duplicate state: field error "‘{name}’ 카테고리가 이미 있어요." and the confirm button becomes "기존 카테고리 선택".
5. **Discard dialog** (frame 8): create "작성한 내용을 버릴까요?" / "저장하지 않은 내용은 사라져요." / 계속 작성 · 버리기 (`error`); edit: "수정한 내용을 버릴까요?" / 계속 수정 · 버리기. Only when dirty; also on system back (`PopScope`).
6. **Manage sheet "내 카테고리 관리"** (frames 10, 14, 15; batch 3): `showModalBottomSheet(showDragHandle: true, isScrollControlled: true, useSafeArea: true)`, background `surfaceContainerLow`, top radius `extraLarge` 28, max height 90 % of the screen, content scrolls.
   - Header row: `titleLarge` "내 카테고리 관리" (padding left `xl`) + `TextButton` "닫기" right (visible alternative to drag-down/scrim).
   - Subtitle `bodyMedium` onSurfaceVariant, sides `xl`: "{대분류 label} · 직접 추가한 카테고리 {n}개".
   - Lock note (`bodySmall` onSurfaceVariant, `lock_outline` 16, top `md`, sides `xl`): "기본 카테고리({first two built-in names} 등 {k}개)는 이름을 바꾸거나 삭제할 수 없어요." Built-ins are **not listed** in the sheet: no row, no disabled buttons.
   - List (`Column` of rows, `Divider` outlineVariant between and around): one row per user category of the current type, API order. Row = `ListTile` (min height 56, contentPadding left `xl`, right `xs`): title `bodyLarge` (1 line, ellipsis); subtitle `bodySmall` onSurfaceVariant "지금 선택한 카테고리" only for the chip currently selected in the form; trailing two `IconButton`s 48×48: `edit_outlined` (tooltip "이름 바꾸기"), `delete_outline` (tooltip "삭제"), both onSurfaceVariant. The row itself is not tappable (selection stays in the form's chips).
   - Row busy (rename/delete in flight): trailing icons → 24 dp `CircularProgressIndicator` in a 48 dp box; other rows stay usable.
   - **Row notice slot** (frame 14), directly under a row: `Container` `surfaceContainerHighest`, radius `small`, padding `md`, margin left `xl` right `lg` bottom `md`; leading icon 20 dp; title `bodyMedium` w500 onSurface; body `bodySmall` onSurfaceVariant; optional `TextButton.icon`. Only one notice at a time; it clears when any row action starts or the sheet closes. Variants in "Validation & errors".
   - Empty (frame 15, only reachable by deleting the last one while open): `titleMedium` "직접 추가한 카테고리가 없어요" + `bodyMedium` onSurfaceVariant "질문 폼의 ‘카테고리 추가’로 만든 카테고리만 여기서 이름을 바꾸거나 삭제할 수 있어요.", lock note below.
   - There is no "add" in the sheet (adding stays the `ActionChip` in the form, one place for it).
7. **Rename dialog** (frames 11–12): `AlertDialog` over the sheet, title "이름 바꾸기", body `bodyMedium` onSurfaceVariant "‘{name}’ 카테고리의 새 이름을 입력하세요.", outlined `TextField` label "카테고리 이름", prefilled with the current name and **fully selected**, autofocus, `maxLength: 30` (enforcement none), helper "이 카테고리로 기록한 질문에도 새 이름이 보여요" + counter; actions `TextButton` 취소 · `TextButton` 저장 (disabled when trimmed value is empty, too long, equal to the current name, or a duplicate; progress while saving).
8. **Delete confirm** (frame 13): `AlertDialog` title "‘{name}’ 카테고리를 삭제할까요?", body "삭제하면 되돌릴 수 없어요. 이 카테고리로 기록한 질문이 있으면 삭제되지 않아요.", actions 취소 · 삭제 (`TextButton`, foreground `error`). Always shown (no undo exists).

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
| "관리" button visibility | loaded categories | shown when the current type has ≥ 1 `builtIn: false` category |
| Sheet rows | loaded categories, `builtIn == false && type == current` | no extra request; API order |
| Sheet subtitle count | same filter | "직접 추가한 카테고리 {n}개" |
| Lock note | `builtIn == true && type == current` | first two names (API order) + count k |
| "지금 선택한 카테고리" | form's selected `categoryId` | |
| Rename | `PUT /categories/{id} {name}` → Category | `name` trimmed, ≤ 30; replace the item in the loaded list (chip label, summary, row) |
| Delete | `DELETE /categories/{id}` → 200 empty | remove from the loaded list; clear form selection if it was selected |
| "이 카테고리 질문 보기" | push 12 `/repeated-questions/{categoryId}` with `categoryName`, `questionType` | 12 renders its summary from the list it loads (no stats from here) |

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
- **Manage sheet** (frame 10), **rename** (11), **rename duplicate** (12), **delete confirm** (13), **delete refused – in use** (14), **sheet empty, dark** (15). Row busy state is described in frame 13's note.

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
| "관리" (caption row) | open Manage sheet for current 대분류. Form state (text, selection) is untouched; changes in the sheet apply to the form's loaded list live |
| Sheet "닫기" / drag down / scrim / back | close sheet (no confirmation; every change is already saved on the server) |
| Row edit icon | Rename dialog |
| Rename 저장 | client checks → `PUT /categories/{id}` → close dialog; update row + chip + summary; announce "이름을 ‘{new}’(으)로 바꿨어요" |
| Row delete icon | Delete confirm |
| Confirm 삭제 | close dialog → row busy → `DELETE` → 200: remove row/chip, clear selection if needed, announce "‘{name}’ 카테고리를 삭제했어요"; 409: notice "in use" (frame 14) |
| "이 카테고리 질문 보기" | push 12 over the form (form + sheet keep state; back returns to the open sheet). From 12 the user can open 09 → edit to move questions to another category; after returning, the user retries delete |
| System back while a dialog is open | closes the dialog only |

Dirty state: renaming/deleting categories does **not** make the form dirty (they are saved immediately). Deleting the selected category clears the selection, which does count as a form change only if the user had changed it before (compare with the initial value as usual).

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

**Rename (PUT /categories/{id})** — same field rules as add (`CategoryUpdateRequest`: 카테고리 이름을 입력하세요. / 카테고리 이름은 30자 이하로 입력하세요.).
| Case | Detection | UI |
|---|---|---|
| Unchanged | trimmed == current name | 저장 disabled, no message |
| Duplicate | client: same type (built-in included), trimmed exact, other id | field error "‘{name}’ 카테고리가 이미 있어요. 다른 이름을 입력하세요."; 저장 disabled until the text changes |
| 400 `errors.name` | server | field error with that message |
| 409 | server (duplicate created elsewhere, or stale built-in) | reload `GET /categories`; if a same-type category with that name now exists → duplicate state; else close the dialog and show row notice "이 카테고리는 바꿀 수 없어요" (`info_outline`) |
| 404 | category deleted elsewhere | close dialog, reload list, notice at the top of the sheet list "이미 삭제된 카테고리예요" (`info_outline`); clear form selection if it was selected |
| Network/5xx | | keep dialog open, field helper (error) "저장하지 못했어요. 다시 시도해 주세요."; 저장 re-enabled |

**Delete (DELETE /categories/{id})**
| Case | Detection | UI (row notice slot) |
|---|---|---|
| 409, category is user-added | the client knows `builtIn == false`, so 409 = **in use** (decisions 40) | `info_outline` (onSurfaceVariant); title "이 카테고리로 기록한 질문이 있어서 지금은 삭제할 수 없어요"; body "기록은 그대로 안전해요. 질문들의 카테고리를 다른 것으로 바꾸면 삭제할 수 있어요."; `TextButton.icon` (`category_outlined`) "이 카테고리 질문 보기" → 12 |
| 404 | already deleted | remove the row as if it succeeded; notice-free; announce "이미 삭제된 카테고리예요" |
| Network/5xx | | `error_outline` (`error`); title "삭제하지 못했어요"; body "인터넷 연결을 확인한 뒤 다시 시도해 주세요."; `TextButton.icon` (`refresh`) "다시 시도" (re-runs DELETE without asking again) |

The in-use message is deliberately **not** error-styled: the user did nothing wrong and no data is at risk. No SnackBars inside the sheet (a SnackBar from the form's Scaffold renders behind the modal sheet).

**Edit mode note:** when editing a question whose saved category is X, deleting X always returns 409 (this very question uses it). The in-use notice covers this case; no special copy.

## Accessibility
- Segments: group label "대분류" / "자기 평가"; rating segments semantics "{n}점, {label}".
- Chip group semantics label "{대분류} 카테고리"; each chip is a selectable item ("선택됨" announced by `ChoiceChip`).
- Caption "직접 추가한 카테고리" is read as a header (`Semantics(header: true)`).
- Chip height 32 dp with `materialTapTargetSize.padded` (48 dp targets); runSpacing `sm` is fine because Flutter resolves overlapping padded targets to the nearest chip.
- Required fields: "*" in the label + semantics hint "필수".
- Text scaling: at textScale > 1.3 the 대분류 segments switch to short labels "인성 · 직무 · 기타" (the summary line still shows the full label); chips wrap naturally; counters wrap under helper text.
- Errors are text + color (never color only); errors announced via `role=alert`-equivalent (`SemanticsService.announce`) on 저장.
- Manage sheet: icon buttons have semantics labels with the name, e.g. "‘코드 리뷰’ 이름 바꾸기", "‘코드 리뷰’ 삭제" (tooltips stay short: "이름 바꾸기" / "삭제"). Reading order per row: name → subtitle → rename → delete. The row notice is a live region (`Semantics(liveRegion: true)`) and focus moves to its title when it appears. Sheet title is a header.
- Rename/delete are always visible buttons; there is no long-press or swipe for them (decisions 39).
- Text scaling: rows grow vertically; at textScale > 1.3 the name wraps to 2 lines instead of ellipsis; the two icon buttons never shrink below 48 dp. Notice text wraps; the button wraps under the body.
- Contrast (calculated, WCAG 2.x): onSurface on surfaceContainerHighest (notice title) 13.3 : 1 light / 9.52 : 1 dark; onSurfaceVariant on surfaceContainerHighest 7.22 / 7.21 : 1; text on surfaceContainerLow (sheet) 8.42 : 1+; `error` icon on surfaceContainerHighest is non-text and paired with text.

## API gaps
1. **Duplicate rule details**: is the 409 check case-insensitive / whitespace-normalized beyond trim? The client pre-check uses trimmed exact match; anything stricter on the server is still caught by 409.
2. **404 ambiguity on save**: the 404 ProblemDetail does not say whether the interview/question or the category was missing; the design re-fetches categories to tell. A distinguishable `title` would simplify this.
3. User categories are **shared across users until auth** (stage 5); the "직접 추가한 카테고리" caption assumes they become per-user later. Until then, any user can rename/delete any user-added category.
4. **409 reasons are not machine-readable.** PUT and DELETE return 409 for different reasons (built-in, duplicate, in use) that differ only in the Korean `detail` text. The client infers the reason from context (`builtIn` flag, its own duplicate check). A stable `code` (e.g. `CATEGORY_IN_USE`, `CATEGORY_BUILT_IN`, `CATEGORY_DUPLICATE`) in the ProblemDetail would remove the guessing.
5. **No usage count on Category.** The sheet cannot tell in advance that a category is in use, so delete is always offered and may be refused. A `questionCount` on `GET /categories` items would let the row say "질문 3개에서 사용 중" and explain before the user tries. (The client could derive it from `GET /repeated-questions?minCount=1`, but that couples two features; not recommended.)
6. **No "move questions to another category" API.** Clearing a category before deleting means editing each question one by one (via 12 → 09 → 10). A bulk move (or "delete and move to …") would make this one step.

## Open questions
1. ~~Category rename/delete UI~~ **Decided 2026-12-21:** inside the form (decisions 38). Done in frames 10–15.
2. Should create mode remember the last used 대분류 to save a tap? Current: no preselection (avoids misfiling).
3. ~~Long-press on a user chip~~ **Decided:** no long-press; the visible "관리" button only (decisions 39).
4. ~~Inline picker + separate manage sheet instead of a picker sheet~~ **Approved by the owner 2026-12-21** (decisions 39, 48).
5. ~~Keep the "이 카테고리 질문 보기" link despite the deep stack?~~ **Owner 2026-12-21: keep it** (decisions 48). Developer: still confirm that nested full-screen dialogs of the same route type cause no issue (07 → 10 → 12 → 09 → 10).
