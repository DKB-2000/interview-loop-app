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

29. **Add-category is a small AlertDialog.** Duplicates are checked on the client against the loaded list (same type, trimmed, exact match) and again on the server (409 → reload list → same UI). On a duplicate the confirm button changes to "기존 카테고리 선택", so the user isn't stuck. A new category is selected automatically. **Rename/delete of user categories (PUT/DELETE) is not designed yet.** It is proposed for 설정 → "카테고리 관리" (open question in 10). It is not offered as a long-press, because that is a hidden gesture.

30. **The weakness-note hints are removed from 09 and 10** ("1~2점 질문은 약점 노트에 모여요" / "…추가돼요"). 13 has no API yet and its rule is unconfirmed, so the UI must not promise it. Restore them when 13 ships.

31. **11 is category-based and follows the API exactly.** One card per category shows the type label, category name, "{companyCount}개 회사" (tertiary badge), "질문 {questionCount}개 · 최근 {date}" and the average rating badge. Filter chips are 전체/인성/직무/기타 (single-select → `type`). **Removed:** company names (not in the list API; they now appear in 12), the tag filter, and the sort sheet. **Sort = server order** (most asked, then lower average). That order already surfaces frequent, weak categories, which was the reason for batch 1's "평가 낮은 순". Client-side sorts are possible but would add a control without a clear need. Rounding: display 1 decimal half-up, and the label/color come from round(raw) half-up, computed separately from the raw value.

32. **Copy never says "비슷한 질문" or "AI".** v1 groups by category, so the intro says "같은 카테고리에서 2번 이상 받은 질문", the empty state says "같은 카테고리의 질문을 2번 이상 기록하면…", and the 09 link card says "‘{category}’ 질문 모아보기 · 다른 회사 {n}곳에서도 이 카테고리 질문을 받았어요". This keeps the copy honest and leaves room for embedding-based grouping later.

33. **12 is a flat list, newest interview first (API order).** Each card shows company · position, "{round}차 면접 · date", the rating badge, the question (3 lines) and an answer preview (2 lines). Comparing answers to the same kind of question at different companies is the point of this screen, so the answer preview is included. The summary (companies / questions / average) renders from 11's arguments, then is recomputed from the list (distinct applicationId). No pager into 09 from here (decision 25).

34. **The 09 → 12 link card is category-based.** Its count is computed from `GET /repeated-questions/{categoryId}` (distinct applications other than the current one). It is hidden when the count is 0, while loading, on error, and when 09 was opened from 12 for the same category. A failure never blocks 09.

35. **07 layout follows 05.** The header has company · position, "{round}차 면접" (headlineSmall), and format · date/time. The review is collapsed to 6 lines with 더 보기/접기. Questions appear in input order (API id asc, which matches the real interview order better than rating order). Each question card shows the category line, the question, the rating badge and "답변 없음". The single primary action is the Extended FAB "질문 추가". Edit and delete live in the app bar, as on 05. Nothing is locked after a final application result (business rule: interviews and questions can be added any time).

36. **13 (weakness note) is unchanged in batch 2.** It never showed tags. Its "one item per repeated group" assumption (decision 17) should be re-decided when its API is defined. With category grouping, "per question" is the likely unit.

37. **Batch 2 sample data:** "today" = 2026-12-17 (Thursday). Companies are reused from decision 20. Numbers are consistent across 07/09/11/12 (e.g. 이직 사유: 5 questions, 4 companies, avg 1.8). The built-in category names are copied from `CategoryInitializer` in the backend. Validation copy is the backend's own messages (`QuestionCreateRequest`, `CategoryCreateRequest`), so client-side and server errors read the same.
