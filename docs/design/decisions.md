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

18. **Repeated questions cards lead with the question text,** then "{n}개 회사" (tertiary container, the only tertiary use in the app), then company names, then the average self-rating. Weak and frequent questions should stand out together, so the 평가 낮은 순 sort is offered.

19. **Questions combine detail and create/edit in one route (09 + 10).** Edit opens as a full-screen dialog with "저장" in the app bar. View mode has a prev/next pager so users can review an entire interview in sequence.

20. **Sample data is fictional:** 새벽소프트, 파랑물류테크, 다솜커머스, 온결모빌리티, 모래시계랩스, 솔빛게임즈, 이음헬스케어. Dates are consistent with "today" = 2026-12-15 (Tuesday). Weekdays were checked.

21. **Mockup icons are simplified inline SVGs.** The handoff/tokens icon names (Flutter `Icons.*`, Material Icons, Apache 2.0) are authoritative.

22. **Settings screen (14) and account deletion (15) are not in this batch.** The 설정 tab is reserved so that adding the privacy policy link and 회원 탈퇴 later needs no navigation change.

## 2026-12-16

23. **Self-rating labels changed by the product owner:** 1 매우 불만족 · 2 불만족 · 3 보통 · 4 만족 · 5 매우 만족 (was 전혀 못함/부족/보통/잘함/완벽). Rating stays an integer 1–5, required; the backend stores only the number and the app maps it to the label.

24. **Tags replaced by categories (product owner, 2026-12-16):** each question has exactly one required category. Major type is fixed (인성 질문 / 직무 질문 / 기타 질문); minor categories are a default list plus user-created ones. Free-text tags are dropped. Screens 09/11/13 still show tags and must be revised to a two-level category picker/filter (to do).
