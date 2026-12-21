# Design decisions

Dated log. Newest batch at the bottom. Format: decision → reason → alternatives considered.

## 2026-12-15 · Batch 1 (04, 05, 09, 11, 13)

1. **Output folder is `docs/design/` in the backend repo** because the Flutter repo does not exist yet (caller instruction). Move it to the Flutter repo's `design/` when that repo is created, keeping the same internal layout.

2. **Fixed brand color scheme, no dynamic color.** Status colors (result badges, rating badges) must stay recognizable across devices, and a wallpaper-derived scheme could weaken the primary/tertiary distinction the screens rely on (진행 중 vs 반복). Key color #415F91 (calm blue: suits a work/career tool and is not tied to any job-platform brand). Alternative: `dynamic_color` on Android 12+. Rejected for v1.

3. **Explicit hex values instead of `ColorScheme.fromSeed`.** The table in tokens.md follows Material Theme Builder-style tones, but I could not verify that `fromSeed` produces identical values. Hard-coding keeps the app identical to the mockups. Contrast ratios were calculated from these exact hex values.

4. **Pretendard (SIL OFL 1.1) as the app font. Letter spacing is 0 for all styles. titleMedium/headlineSmall use w600.** Roboto has no Hangul, and system Korean fonts differ by OEM. Pretendard has Korean and Latin glyphs whose metrics match each other, and the license allows bundling (license checked 2026-12-15). M3's Latin tracking values were not verified and look too loose in Hangul. Card titles at w500 looked too weak against the w500 badges, so they use w600. Alternative: Noto Sans KR (also OFL), which is a larger download.

5. **Shape radii 4/8/12/16/28, plus full for buttons.** M3's official values were not readable (the m3 site is JS-rendered). These match the developer.android.com sample values, and they are recorded here as our choice, not as the spec.

6. **No shadows except the FAB. Elevation is shown through surface container tones.** This follows M3's tonal-elevation guidance and keeps dark mode clean.

7. **NavigationBar with 4 destinations: 지원 내역 · 반복 질문 · 약점 노트 · 설정.** These are the three core jobs plus settings, which Play policy needs for privacy policy and account deletion. Detail screens (05, 07, 09, 12) are pushed over the shell without the bar, so editing contexts stay focused and the back behavior is predictable. Alternatives: (a) a 5th "면접 일정" tab, which has no API and is not a goal; (b) keeping the bar on detail screens, rejected because it conflicts with full-screen forms and the FAB.

8. **Result and stage are separate controls.** This mirrors the domain: stage is how far it got, result is how it ended. Final results show a summary sentence "{단계}에서 {결과}" (e.g. "임원 면접에서 불합격").

9. **The stage lock is shown, not hidden.** When the result is final, "단계 변경" stays visible but disabled, with a lock notice in readable text that explains how to unlock it (set the result back to 진행 중). This is the UI mirror of the API's 409 rule. A 409 can still happen because of stale data, so the screen handles it with a re-fetch and a SnackBar. Alternative: hiding the button, rejected because users would not know why it disappeared.

10. **The result change sheet uses an explicit 저장 button.** The stage sheet also uses explicit 저장 because of the extra stageName field. Filter and sort sheets apply on tap. Changing the result can lock the stage, so the user gets a confirm step and a warning notice. Filters are cheap and easy to reverse.

11. **Result filter chips are single-select**, because `GET /applications` accepts one `result` and one `stageType`. Stage filter uses a dropdown chip plus a sheet, because 10 stages don't fit in a chip row.

12. **Deadline display rule:** "마감 D-n" shows only while the result is 진행 중 and the deadline is today or later. Otherwise the list shows "지원 yyyy.MM.dd". A passed deadline on a closed application is noise.

13. **Interviews are shown newest first** in 05. The API returns them oldest first, and the most recent interview is what users want after coming back from one.

14. **Enum label refinements:** none in this batch. The labels from project-context.md are used verbatim (지원 철회, 처우 협의(오퍼), 필기·코딩 테스트 …).

15. **Self-rating is a 1–5 SegmentedButton with labels 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족.** Five discrete steps are fast to tap after an interview, and the numbers stay legible at 200 % text scale. The scale itself is **not defined by the API**, so it is an open question in 09. Alternative: stars, rejected because they read as "review/quality" and are color-heavy.

16. **Rating badges reuse the result color pairs:** low (1–2) uses the error container, mid (3) the neutral container, high (4–5) the success container. Fewer semantic colors to maintain, and every badge also carries the number and the label.

17. **Weakness note rule (design default): self-rating 1–2 enters the note automatically.** Items have a visible "준비 완료로 표시" toggle button with undo, not a checkbox or swipe. That makes the state explicit in text, gives a large target, and needs no gesture. Items are assumed to be **one per repeated group**, not one per question record. This needs product/backend confirmation (13 API gaps 4–5).

18. **Repeated questions cards lead with the question text,** then "{n}개 회사" (tertiary container, the only tertiary use in the app), then company names, then the average self-rating. Weak and frequent questions should stand out together, so the 평가 낮은 순 sort is offered. *(Superseded by 31 in batch 2.)*

19. **Questions combine detail and create/edit in one route (09 + 10).** Edit opens as a full-screen dialog with "저장" in the app bar. View mode has a prev/next pager so users can review an entire interview in sequence. *(Split in batch 2, see 25; the pager rule is kept.)*

20. **Sample data is fictional:** 새벽소프트, 파랑물류테크, 다솜커머스, 온결모빌리티, 모래시계랩스, 솔빛게임즈, 이음헬스케어. Dates are consistent with "today" = 2026-12-15 (Tuesday). Weekdays were checked.

21. **Mockup icons are simplified inline SVGs.** The handoff/tokens icon names (Flutter `Icons.*`, Material Icons, Apache 2.0) are authoritative.

22. **Settings screen (14) and account deletion (15) are not in this batch.** The 설정 tab is reserved so that adding the privacy policy link and 회원 탈퇴 later needs no navigation change.

## 2026-12-16

23. **Self-rating labels changed by the product owner:** 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족 (was 전혀 못함/부족/보통/잘함/완벽). Rating stays an integer 1–5, required; the backend stores only the number and the app maps it to the label.

24. **Tags replaced by categories (product owner, 2026-12-16):** each question has exactly one required category. Major type is fixed (인성 질문 / 직무 질문 / 기타 질문); minor categories are a default list plus user-created ones. Free-text tags are dropped. ~~Screens 09/11/13 still show tags and must be revised (to do).~~ **Done in batch 2 (2026-12-17):** 09 shows the category, 10 has the two-level picker, 11 filters by major type (decisions 25–31). 13 never showed tags (checked); it still assumes "repeated groups" and is left for when its API is defined (decision 36).

## 2026-12-17 · Batch 2 (07, 09 rev, 10, 11 rev, 12)

25. **09 and 10 are now separate screens.** 09 = read-only detail (`/questions/:id`); 10 = create/edit form as a full-screen dialog. The form grew (category picker + add-category dialog + counters), and the developer can build and test it on its own. The 09 prev/next pager from decision 19 is kept and still only appears when opened from 07 (one interview's sequence).

26. **Category display format: "{대분류} › {소분류}"** (e.g. "직무 질문 › 문제 해결 사례"), in neutral styling: a display-only outlined chip with `category_outlined` on 09, and a `bodySmall` onSurfaceVariant line in lists (07). There is **no color per major type**. Color would add a meaning users must learn, and tertiary stays reserved for "repeated". Screen readers get "카테고리: 직무 질문, 문제 해결 사례" instead of reading "›".

27. **The category picker is inline in the form, not a bottom sheet.** It uses a 3-segment `SegmentedButton` for the major type, then a `Wrap` of `ChoiceChip`s for the minor categories (built-in first, then "직접 추가한 카테고리", then an "카테고리 추가" `ActionChip`). Each major type has only 4–7 built-in categories, so every option is visible and choosing takes 2 taps right after an interview. Alternatives: (a) a dropdown field plus a sheet, which takes 3+ taps and hides the options; (b) one flat list of all 17, which is too long and loses the hierarchy.

28. **Create mode preselects no major type.** Switching the major type clears the minor selection if it belonged to the old type. A preselected default would quietly misfile questions, and misfiled questions corrupt 11/12. Remembering the last used type is an open question in 10.

29. **Add-category is a small AlertDialog.** Duplicates are checked on the client against the loaded list (same type, trimmed, exact match) and again on the server (409 → reload list → same UI). On a duplicate the confirm button changes to "기존 카테고리 선택", so the user isn't stuck. A new category is selected automatically. **Rename/delete of user categories (PUT/DELETE) is not designed yet.** It is proposed for 설정 → "카테고리 관리" (open question in 10). It is not offered as a long-press, because that is a hidden gesture. *(Rename/delete placement superseded by 38–39 in batch 3: inside the form.)*

30. **The weakness-note hints are removed from 09 and 10** ("1~2점 질문은 약점 노트에 모여요" / "…추가돼요"). 13 has no API yet and its rule is unconfirmed, so the UI must not promise it. Restore them when 13 ships.

31. **11 is category-based and follows the API exactly.** One card per category shows the type label, category name, "{companyCount}개 회사" (tertiary badge), "질문 {questionCount}개 · 최근 {date}" and the average rating badge. Filter chips are 전체/인성/직무/기타 (single-select → `type`). **Removed:** company names (not in the list API; they now appear in 12), the tag filter, and the sort sheet. **Sort = server order** (most asked, then lower average). That order already surfaces frequent, weak categories, which was the reason for batch 1's "평가 낮은 순". Client-side sorts are possible but would add a control without a clear need. Rounding: display 1 decimal half-up, and the label/color come from round(raw) half-up, computed separately from the raw value.

32. **Copy never says "비슷한 질문" or "AI".** v1 groups by category, so the intro says "같은 카테고리에서 2번 이상 받은 질문", the empty state says "같은 카테고리의 질문을 2번 이상 기록하면…", and the 09 link card says "‘{category}’ 질문 모아보기 · 다른 회사 {n}곳에서도 이 카테고리 질문을 받았어요". This keeps the copy honest and leaves room for embedding-based grouping later. *(11 intro/empty copy updated in batch 3, see 45; the "no 비슷한 질문 / AI" rule stays.)*

33. **12 is a flat list, newest interview first (API order).** Each card shows company · position, "{round}차 면접 · date", the rating badge, the question (3 lines) and an answer preview (2 lines). Comparing answers to the same kind of question at different companies is the point of this screen, so the answer preview is included. The summary (companies / questions / average) renders from 11's arguments, then is recomputed from the list (distinct applicationId). No pager into 09 from here (decision 25).

34. **The 09 → 12 link card is category-based.** Its count is computed from `GET /repeated-questions/{categoryId}` (distinct applications other than the current one). It is hidden when the count is 0, while loading, on error, and when 09 was opened from 12 for the same category. A failure never blocks 09.

35. **07 layout follows 05.** The header has company · position, "{round}차 면접" (headlineSmall), and format · date/time. The review is collapsed to 6 lines with 더 보기/접기. Questions appear in input order (API id asc, which matches the real interview order better than rating order). Each question card shows the category line, the question, the rating badge and "답변 없음". The single primary action is the Extended FAB "질문 추가". Edit and delete live in the app bar, as on 05. Nothing is locked after a final application result (business rule: interviews and questions can be added any time).

36. **13 (weakness note) is unchanged in batch 2.** It never showed tags. Its "one item per repeated group" assumption (decision 17) should be re-decided when its API is defined. With category grouping, "per question" is the likely unit.

37. **Batch 2 sample data:** "today" = 2026-12-17 (Thursday). Companies are reused from decision 20. Numbers are consistent across 07/09/11/12 (e.g. 이직 사유: 5 questions, 4 companies, avg 1.8). The built-in category names are copied from `CategoryInitializer` in the backend. Validation copy is the backend's own messages (`QuestionCreateRequest`, `CategoryCreateRequest`), so client-side and server errors read the same.

## 2026-12-21 · Batch 3 (10 rev, 11 rev)

38. **Product decision (owner, 2026-12-21): renaming and deleting user-added categories happens inside the question form (10), not in a settings screen.** This replaces the batch-2 proposal "설정 → 카테고리 관리" (decision 29, 10 open question 1). Users notice a badly named or unwanted category while picking one, so the fix belongs where the problem is seen. Built-in categories get no rename or delete control. The API refuses those with 409 as well.

39. **Management is a "관리" button that opens a separate "내 카테고리 관리" bottom sheet. The inline chip picker stays as it is.** The request mentioned "the category picker bottom sheet", but the picker is inline (decision 27). Turning the picker into a sheet would bring back the extra taps that decision 27 removed. Chips also can't hold two actions (select plus rename/delete) without hidden gestures. So the caption row "직접 추가한 카테고리" gets a trailing `TextButton.icon` "관리". The sheet is scoped to the current 대분류 and lists only user categories, each with visible 48 dp rename and delete icon buttons. A lock note explains that the built-in ones can't be changed. Rejected alternatives: (a) long-press on a chip, a hidden gesture with no visible alternative; (b) `InputChip` with a delete "x", which is easy to hit by accident and has no place for rename; (c) listing built-ins as disabled rows, which adds noise when one note explains it. Adding a category stays in the form (`ActionChip`), so there is one place for it.

40. **"Delete refused because the category is in use" is shown as a calm inline notice, not an error.** It appears under the row in the sheet with a `surfaceContainerHighest` box, `info_outline` and no error color. Copy: "이 카테고리로 기록한 질문이 있어서 지금은 삭제할 수 없어요" / "기록은 그대로 안전해요. 질문들의 카테고리를 다른 것으로 바꾸면 삭제할 수 있어요." It offers "이 카테고리 질문 보기" → 12, which lists every question in that category. The user did nothing wrong and no data is at risk, so alarm styling would mislead. It is inline because a SnackBar would render behind the modal sheet and a second dialog would stack on top of the confirm dialog. The server's 409 `detail` is not shown verbatim. The client tells "in use" apart from other 409s by context: the category is `builtIn: false`, so a 409 on DELETE can only mean "in use" (API gap: no error code).

41. **Delete always asks for confirmation, and there is no undo.** Re-creating a deleted category would give it a new id, so a true undo isn't possible. The confirm button is the only red element. The row icons stay onSurfaceVariant. If the deleted category was selected in the form, the selection is cleared and announced.

42. **The rename dialog mirrors the add dialog** (prefilled, fully selected, ≤ 30, server copy for validation). It has one addition: the helper "이 카테고리로 기록한 질문에도 새 이름이 보여요", because questions reference the category by id and past records change too. A duplicate name disables 저장. There is no "기존 카테고리 선택" here, because merging categories is not supported. Rename and delete don't make the form dirty, because they are saved immediately.

43. **Product decision (owner, 2026-12-21): 11 shows only categories asked at 2 or more companies by default. A switch "회사 1곳만 나온 것도 보기" shows all of them.** This answers 11 open question 1 from batch 2. Implementation choice: the client always loads `GET /repeated-questions?minCount=1[&type=]` and filters `companyCount ≥ 2` itself. The request suggested default `minCount=2`, switch on → `minCount=1`. But the backend's `minCount` counts **questions** (`having count(q)`), so `minCount=2` still returns one-company categories and gives no hidden count. One request per type gives an instant switch (no refetch) and the "{n}개 숨김" subtitle. A backend change to count companies is listed as an API gap, and the design works either way.

44. **One-company categories use a neutral badge** (surfaceContainerHighest / onSurfaceVariant, `business_outlined`, "1개 회사") instead of the tertiary repeat badge. Tertiary has meant "repeated across companies" since batch 1, and using it for a single company would weaken that signal. The difference is also carried in text ("1개 회사") and in section headers, never by color alone. With the switch on, the list is split into "회사 2곳 이상에서 나온 카테고리" and "회사 1곳에서만 나온 카테고리" sections, each in server order. A merged list in server order would mix them: a one-company category with 3 questions would rank above a 2-company one. When only one group exists, no headers are shown. With `questionCount == 1`, the rating label says "내 평가" instead of "내 평가 평균".

45. **11 copy updates** (this partly supersedes decision 32 for 11). The intro is now "회사 2곳 이상에서 받은 질문 · {n}개 카테고리" with the switch off and "기록한 질문의 모든 카테고리 · {n}개" with it on. There are now two empty states. "Nothing at 2+ companies yet" keeps the chips and switch and offers a tonal "회사 1곳만 나온 것도 보기". "No questions at all" is the old full-screen empty state, retitled "아직 기록한 질문이 없어요", because with `minCount=1` an empty response means exactly that. The filtered empty state suggests the switch when that type has hidden items. The rule from decision 32 still holds: no "비슷한 질문", no "AI".

46. **Switch state lives in the ViewModel** (survives tab switches and type changes) and resets to off on app restart. That matches "by default 2+ companies". *(Not persisting it was confirmed by the owner, see 48.)* The switch row stays visible and interactive while loading, and it is hidden in the error state and the no-questions state.

47. **Batch 3 sample data:** "today" = 2026-12-21 (Monday). The 10 sheet frames use 파랑물류테크 · 1차 면접 · 화상 · 2026.12.18 (금). The user categories under 직무 are 시스템 설계, 코드 리뷰 and 테스트 전략. 시스템 설계 is the one in use: 1 question at 1 company, which matches the 11 sample. The 11 numbers extend batch 2: 6 categories at 2+ companies, plus 3 one-company categories (경력·프로젝트 경험, 시스템 설계, 지원 동기).

48. **Owner answers to the batch-3 open questions (2026-12-21):**
    1. The separate "관리" sheet opened from the inline picker is **approved** (confirms 39).
    2. The 11 switch value **resets on app restart**. This confirms 46; nothing is persisted.
    3. **Keep** the "이 카테고리 질문 보기" link to 12 in the delete-refused notice (confirms 40). The deep stack (07 → 10 → 12 → 09 → 10) is accepted for v1.
    4. **The backend will change `minCount` to count companies:** `having count(distinct a.companyName) >= :minCount`. The param name stays `minCount`, default 2. The client approach from 43 is kept: load `minCount=1` once per type and filter `companyCount ≥ 2` locally, for the hidden count and the instant switch. With the new meaning, `minCount=1` still returns every category with at least one question, the same set as before, so the client needs no change.

## 2026-12-21 · Batch 4 (06, 08)

49. **06 and 08 follow 10's form conventions exactly.** They are full-screen dialogs with `close` (not back), and "저장" is a `TextButton` in the app bar, the single primary action (progress indicator while saving). Validation messages are the server's own strings. On 저장, every invalid field is marked, a SnackBar says "확인이 필요한 항목이 {n}개 있어요." and focus goes to the first error. `maxLengthEnforcement: none` with counters. The discard dialog appears only when the form is dirty, also on system back (`PopScope`), and closing is blocked while saving. A failed network save shows "저장하지 못했어요" + "다시 시도". There is no bottom button and no FAB. Three forms that behave the same are learned once and can share one form scaffold in Flutter. The Flutter screens that were built without mockups must be aligned (developer checklists in both handoffs).

50. **06 create: 현재 단계 is a dropdown-look field that opens a radio sheet, preselected 지원 완료 (`APPLIED`).** The sheet is the same pattern as 04's stage filter: tap = select + close, plus a visible "닫기". Ten options with long labels (필기·코딩 테스트, 처우 협의(오퍼)) are too many for chips and cramped in a `DropdownMenu` at 200 % text. The default differs from 지원 경로 (no default, 52) for two reasons. Most new records are applications just sent, and a wrong stage is visible and one tap to fix on 05. A wrong source is never shown prominently again, so nobody would notice it. 단계 상세 이름 is optional and ≤ 100 (server `@Size`, 2026-12-21), with the same helper copy as 05's stage sheet. Alternative: default 관심. Open question 06-1.

51. **The result is not in 06; an info line explains it.** The API always creates with `IN_PROGRESS`. Under 현재 단계: "결과는 ‘진행 중’으로 시작해요. 합격·불합격은 저장한 뒤 상세 화면에서 바꿀 수 있어요." Users who record an application that has already ended (common in a catch-up session) would otherwise look for a result field. Alternative: a result field that triggers a second PATCH after POST. Rejected, because two requests need partial-failure handling, and the result sheet on 05 already has the stage-lock warning (decision 10).

52. **지원 경로 is a `Wrap` of 7 `ChoiceChip`s with no preselection.** This matches 10's category chips: every option is visible and it takes one tap. There is no meaningful default, and a silent default (e.g. 기타) would corrupt the source data. Header row "지원 경로 *" + selected label, as 10's "카테고리 *". A dropdown was rejected because it hides the options and needs two taps.

53. **06 edit shows the stage as a read-only box, not a disabled field and not hidden.** `PUT /applications/{id}` has no stage fields, so stage changes stay on 05 (`PATCH …/stage`, with its 409 lock). The box (surfaceContainerHighest) shows the stage label + stageName and a note: "단계는 지원 내역 화면의 ‘단계 변경’에서 바꿀 수 있어요." When the result is final, it shows `lock_outline` and "결과가 ‘{result}’(으)로 확정되어 단계는 바꿀 수 없어요. 결과를 ‘진행 중’으로 되돌리면 지원 내역 화면에서 다시 바꿀 수 있어요." This is the same lock rule as decision 9, and the text tells the user how to unlock it. A disabled text field would look broken. Hiding the stage would make users think the form is incomplete. An editable stage inside the form would need PUT + PATCH and could hit 409 halfway (open question 06-4). All other fields stay editable after a final result, because no rule locks basic info.

54. **Dates (06 지원일/마감일, 08 날짜) are read-only outlined fields that open `showDatePicker`.** 06's optional dates have a clear button (48 dp `close`) once set. They are full width in 06, because "2026.12.31 (목)" plus a clear button does not fit at half width. There is **no cross-field rule** (deadline before the applied date is allowed) and no past/future restriction, because the API has none. The picker range (2020-01-01 … today + 2 years, widened to include an existing value) only keeps `showDatePicker` from throwing on old records. It is not a validation rule. 06 dates have no default (open question 06-2).

55. **Client-side safeguards in 06 where the API has none.** (a) `companyName`, `position` and `jobPostingUrl` are blocked at > 255 characters, because the DTOs have no `@Size` and the `varchar(255)` columns would turn a long value into a 500. (b) `jobPostingUrl` without `://` gets `https://` prepended on save, and a URL containing whitespace is rejected ("링크에 공백이 있어요. 주소를 다시 확인해 주세요."), so 05's "공고 보기" (`url_launcher`) gets a usable link. These are listed as API gaps 1–2 in the 06 handoff. When the server adds rules, its messages replace these.

56. **A successful create replaces the form with the new detail screen. Edit pops back.** 06 create → `pushReplacement` to 05 (SnackBar "지원 내역을 추가했어요"), and back goes to 04, which refreshes. 08 create → `pushReplacement` to 07 (SnackBar "면접을 추가했어요"). 07 then must pop `changed: true` so 05 refreshes. This was already stated in the 05/07 handoffs ("after creating in 06/08 (replace route)"); batch 4 makes it explicit. The new record's next step (add interviews / add questions) is on that detail screen. Edit → pop with the updated object and SnackBar "저장했어요" on the caller. On 404 the form pops with "deleted" and the caller shows its existing 404 state instead of a new message.

57. **08 round: a stepper field, prefilled in create with max(round) + 1. A duplicate round gets a neutral notice, not an error.** `IconButton.outlined` − / outlined number field with suffix "차" / +. It accepts digits only, 1–99 (2 digits; client cap, API gap 2). The suggestion uses **max**, not count, so a missing 2차 record still suggests the right next number. The helper says where it came from: "지난 면접(2차 · 2026.12.14) 다음 차수로 채웠어요". The list comes from 05 (already loaded). If it is unavailable the field stays empty rather than guessing 1. The API allows duplicate rounds, and real processes have them (2차 기술 + 2차 컬처핏), so a match shows "이미 2차 면접 기록이 있어요 (…). 그대로 저장하면 2차 기록이 하나 더 생겨요." in the neutral notice style of decision 40, and 저장 stays enabled. Alternatives: `ChoiceChip`s 1차–5차, which can't go higher and need a "직접 입력" escape; or a confirm dialog on duplicates, which adds friction for a valid case.

58. **08 format: a 3-segment `SegmentedButton` (대면 · 화상 · 전화) with no preselection,** matching the 대분류/자기 평가 segment pattern in 10. It is one tap, and a default would silently mislabel interviews shown on 05/07. Defaulting to the previous interview's format is open question 08-2.

59. **08 date/time: date defaults to today, time has no default. The time is shown and picked in 24-hour format.** The form is mostly used on the day of the interview, so today saves a picker. A guessed time (now, or a fixed 10:00) would often be wrong and saved without notice, and 05/07 show the time prominently. The time picker therefore opens at the current hour with minute 00. The server has one field (`interviewedAt`, "면접 일시는 필수입니다."); the client splits the errors into "면접 날짜를 선택하세요." / "면접 시간을 선택하세요.". The fields sit side by side (3 : 2) and stack at textScale > 1.3. Future dates are allowed (scheduled interviews) with no extra copy. There is no "scheduled" concept in the API (open question 08-4). The value is serialized as a local `"yyyy-MM-ddTHH:mm:00"` with no UTC conversion. Icon `access_time`, because `schedule` already means 진행 중.

60. **08 has a context line "{companyName} · {position}"** (as 10's context line), because the same form is used for every company. There is no autofocus in create: the first field is a prefilled number, and an open keyboard would hide 형식/일시. With `focus: review` (07's empty-review "후기 쓰기"), the review field is focused and scrolled into view above the keyboard after the transition.

61. **Dirty means "differs from the initial values", and defaults count as initial values.** Defaults include 06's 지원 완료 and 08's suggested round and today's date. An untouched create form closes without the discard dialog, even though it shows values. Text is compared after trimming.

62. **Batch 4 sample data:** "today" = 2026-12-21 (Mon). 06 create: 이음헬스케어 · 서버 개발자 (의료 데이터 플랫폼) · 잡코리아 · 지원 완료 · 지원 2026.12.21 (월) · 마감 2026.12.31 (목). 06 edit reuses 05's records: 새벽소프트 (원티드, 실무 면접 / 2차 실무 면접, 2026.12.02–12.10) and 다솜커머스 (잡코리아, 임원 면접, 불합격, 지원 2026.11.18). 08 uses 새벽소프트's interviews (1차 화상 2026.12.09 14:00, 2차 대면 2026.12.14 10:30), so the create suggestion is 3차. It also uses 파랑물류테크 1차 화상 2026.12.18 (금) 16:00 (batch 3) and 다솜커머스 2차 대면 2026.12.03 (목) 16:00. Weekdays were checked.

63. **No new color/type/spacing/shape tokens.** Icons added to tokens.md: `calendar_today_outlined`, `access_time`, `link`, `remove`. The contrast pairs for the new uses are listed in tokens.md §8. Enum labels are unchanged (decision 14 still holds).
