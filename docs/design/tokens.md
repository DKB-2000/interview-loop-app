# Design tokens: interview-loop

Version 1 · 2026-12-15 (icons/notes appended 2026-12-17, 2026-12-21 batches 3 and 4, 2026-12-22 batch 5, 2026-12-29 batch 6; values unchanged) · Single source of truth for color, type, spacing, shape, elevation, icons.
Screens under `screens/` use these as CSS custom properties (`--color-primary`, `--type-title-large-size`, `--space-lg` ...).
Flutter: map 1:1 to `ColorScheme`, `TextTheme`, and `ThemeExtension`s. **Change this file first, then screens.**

---

## 1. Color

### Approach
- **Fixed brand scheme, no dynamic color** (see decisions.md 2026-12-15 #2).
- Key color (seed) **#415F91** (blue). The values below are a hand-picked M3 tonal scheme in the style of Material Theme Builder output for this key color. They are **not** guaranteed to equal `ColorScheme.fromSeed(seedColor: Color(0xFF415F91))` output.
  **Developer: build `ColorScheme(...)` with these explicit hex values**, not `fromSeed`, so the app matches the mockups.
- Contrast ratios below were calculated with the WCAG 2.x relative-luminance formula (rounded to 2 decimals).

### Light scheme

| Role | Hex | Used for |
|---|---|---|
| primary | #415F91 | filled buttons, selected radio/checkbox, links/TextButton, progress indicators, focused text field outline |
| onPrimary | #FFFFFF | text/icons on primary |
| primaryContainer | #D6E3FF | FAB container, "진행 중" result badge, selected NavigationBar indicator, selected segment in rating |
| onPrimaryContainer | #284777 | text/icons on primaryContainer |
| secondary | #565F71 | less prominent controls (radio/checkbox unselected tint not used; secondary info icons) |
| onSecondary | #FFFFFF | text on secondary |
| secondaryContainer | #DAE2F9 | selected FilterChip container, stage chip, NavigationBar active indicator |
| onSecondaryContainer | #3E4759 | text/icons on secondaryContainer |
| tertiary | #705575 | accent for "repeated" information (count emphasis) |
| onTertiary | #FFFFFF | text on tertiary |
| tertiaryContainer | #FAD8FD | "N개 회사" repeated-count badge, "반복" badge |
| onTertiaryContainer | #573E5C | text on tertiaryContainer |
| error | #BA1A1A | error text, field error outline, destructive TextButton (삭제) |
| onError | #FFFFFF | text on error |
| errorContainer | #FFDAD6 | "불합격" badge, low self-rating badge, error state illustration circle |
| onErrorContainer | #93000A | text/icons on errorContainer |
| surface | #F9F9FF | Scaffold background, AppBar |
| onSurface | #191C20 | primary text |
| onSurfaceVariant | #44474E | secondary text, meta lines, unselected nav labels, icons |
| surfaceContainerLowest | #FFFFFF | text field fill (outlined fields use surface) |
| surfaceContainerLow | #F3F3FA | list cards (Card.filled), bottom sheet |
| surfaceContainer | #EDEDF4 | NavigationBar background, skeleton base |
| surfaceContainerHigh | #E7E8EE | dialog background, skeleton bars |
| surfaceContainerHighest | #E2E2E9 | "지원 철회" badge, mid self-rating badge, disabled container |
| outline | #74777F | outlined button / chip / text field borders, unselected checkbox |
| outlineVariant | #C4C6D0 | dividers, card outlines |
| inverseSurface | #2E3036 | SnackBar background |
| inverseOnSurface | #F0F0F7 | SnackBar text |
| inversePrimary | #AAC7FF | SnackBar action text |

### Dark scheme

| Role | Hex | Used for |
|---|---|---|
| primary | #AAC7FF | same as light |
| onPrimary | #0A305F | |
| primaryContainer | #284777 | |
| onPrimaryContainer | #D6E3FF | |
| secondary | #BEC6DC | |
| onSecondary | #283141 | |
| secondaryContainer | #3E4759 | |
| onSecondaryContainer | #DAE2F9 | |
| tertiary | #DDBCE0 | |
| onTertiary | #3F2844 | |
| tertiaryContainer | #573E5C | |
| onTertiaryContainer | #FAD8FD | |
| error | #FFB4AB | |
| onError | #690005 | |
| errorContainer | #93000A | |
| onErrorContainer | #FFDAD6 | |
| surface | #111318 | |
| onSurface | #E2E2E9 | |
| onSurfaceVariant | #C4C6D0 | |
| surfaceContainerLowest | #0C0E13 | |
| surfaceContainerLow | #191C20 | |
| surfaceContainer | #1D2024 | |
| surfaceContainerHigh | #282A2F | |
| surfaceContainerHighest | #33353A | |
| outline | #8E9099 | |
| outlineVariant | #44474E | |
| inverseSurface | #E2E2E9 | |
| inverseOnSurface | #2E3036 | |
| inversePrimary | #415F91 | |

### Key contrast checks (calculated)

| Pair (fg on bg) | Light | Dark | Rule |
|---|---|---|---|
| onSurface on surface | 16.3 : 1 | 14.4 : 1 | 4.5 |
| onSurfaceVariant on surface | 8.87 : 1 | 10.9 : 1 | 4.5 |
| primary on surface (links, TextButton) | 6.12 : 1 | 10.9 : 1 | 4.5 |
| onPrimary on primary | 6.42 : 1 | 7.70 : 1 | 4.5 |
| onPrimaryContainer on primaryContainer | 7.21 : 1 | 7.21 : 1 | 4.5 |
| onErrorContainer on errorContainer | 7.24 : 1 | 7.24 : 1 | 4.5 |
| onTertiaryContainer on tertiaryContainer | 7.25 : 1 | 7.25 : 1 | 4.5 |
| onSurfaceVariant on surfaceContainerHighest | 7.22 : 1 | 7.21 : 1 | 4.5 |
| onSurfaceVariant on surfaceContainerLow (card meta text) | 8.42 : 1 | 10.0 : 1 | 4.5 |
| outline on surface (borders, non-text) | 4.27 : 1 | 5.84 : 1 | 3.0 |
| outline on surfaceContainerLow (chip border inside card) | 4.05 : 1 | 5.37 : 1 | 3.0 |

Disabled controls: onSurface at 38 % opacity (Flutter M3 default). Disabled text is exempt from contrast rules, but **every disabled control in this app is accompanied by a readable (full-contrast) explanation text**.

### Extended colors (ThemeExtension `AppStatusColors`)

Semantic pairs not covered by the M3 roles. Each status is **always shown with icon + text**, never color alone.

| Token | Light container / on | Dark container / on | Contrast | Used for |
|---|---|---|---|---|
| resultInProgress | #D6E3FF / #284777 (= primaryContainer pair) | #284777 / #D6E3FF | 7.21 | 진행 중 badge (icon `schedule`) |
| resultPassed | #CDEDA3 / #354E16 | #354E16 / #CDEDA3 | 7.21 | 합격 badge (icon `check_circle`) |
| resultRejected | #FFDAD6 / #93000A (= errorContainer pair) | #93000A / #FFDAD6 | 7.24 | 불합격 badge (icon `cancel`) |
| resultWithdrawn | #E2E2E9 / #44474E (= surfaceContainerHighest / onSurfaceVariant) | #33353A / #C4C6D0 | 7.22 / 7.21 | 지원 철회 badge (icon `remove_circle_outline`) |
| ratingLow (1–2) | = resultRejected pair | = resultRejected pair | 7.24 | self-rating badge "1 · 매우 불만족", "2 · 불만족" |
| ratingMid (3) | = resultWithdrawn pair | = resultWithdrawn pair | 7.22 | "3 · 보통" |
| ratingHigh (4–5) | = resultPassed pair | = resultPassed pair | 7.21 | "4 · 만족", "5 · 매우 만족" |
| success | #4C662B / on #FFFFFF | #B1D18A / on #1F3701 | not used for text on surface in v1 | reserved; unused in batch 1 |

Success green values were chosen in the same tonal style; calculated 7.21 for the container pair. `success` on surface is **not verified** — do not use it for small text until checked.

---

## 2. Typography

- **Font family: Pretendard** (Korean + Latin), weights 400 Regular, 500 Medium, 600 SemiBold.
  - License: **SIL Open Font License 1.1**, "Copyright (c) 2021, Kil Hyung-jin". Bundling in apps permitted; ship the license text (OFL.txt) with the app and add it to `LicenseRegistry`. Source: https://github.com/orioncactus/pretendard/blob/main/LICENSE (checked 2026-12-15).
  - Fallback (mockups only): `"Pretendard", "Noto Sans KR", "Malgun Gothic", "Apple SD Gothic Neo", sans-serif`.
- Sizes/line heights = M3 type scale (from developer.android.com, see knowledge base). Weights follow M3 except where noted.
- **Letter spacing: 0 for all tokens** (design choice; official M3 letter-spacing values were not verified and Latin tracking does not suit Hangul). Developer: set `letterSpacing: 0` explicitly, because Flutter's default M3 TextTheme has non-zero tracking.

| Token | Size (sp) | Line height (sp) | Weight | Used for |
|---|---|---|---|---|
| displayLarge | 57 | 64 | 400 | not used |
| displayMedium | 45 | 52 | 400 | not used |
| displaySmall | 36 | 44 | 400 | not used |
| headlineLarge | 32 | 40 | 400 | not used |
| headlineMedium | 28 | 36 | 400 | not used |
| headlineSmall | 24 | 32 | 600 | detail page header (company name) |
| titleLarge | 22 | 28 | 500 | top app bar title, dialog title |
| titleMedium | 16 | 24 | 600 | card title (company, question text in lists), section headers |
| titleSmall | 14 | 20 | 500 | sub-section labels ("내 답변") |
| bodyLarge | 16 | 24 | 400 | long text (answer, memo, review), text field input |
| bodyMedium | 14 | 20 | 400 | card secondary line (position), empty/error descriptions |
| bodySmall | 12 | 16 | 400 | meta (dates, source), helper text — **minimum text size in the app** |
| labelLarge | 14 | 20 | 500 | buttons, chips, tabs |
| labelMedium | 12 | 16 | 500 | badges, nav bar labels |
| labelSmall | 11 | 16 | 500 | **not used for content** (only counters inside Badge if ever needed) |

Weight change vs M3: titleMedium and headlineSmall use 600 for Hangul legibility in card titles (decisions.md #4).

---

## 3. Spacing (dp, 4 dp grid)

| Name | dp | Typical use |
|---|---|---|
| xxs | 2 | badge icon–text gap |
| xs | 4 | chip internal gap, line gaps in a card |
| sm | 8 | between chips, between card rows |
| md | 12 | card-to-card gap, list item inner vertical padding |
| lg | 16 | **screen horizontal margin (compact)**, card inner padding |
| xl | 24 | section gap, dialog padding |
| xxl | 32 | empty/error state block padding |

- Compact screen margin: **16 dp** left/right. Content max width on ≥ 600 dp windows: **640 dp**, centered (not in this batch's mockups).
- Bottom padding of scroll content when an Extended FAB is present: **88 dp** (56 FAB + 16 + 16) so the last item is not hidden.
- Component-internal values that follow Flutter M3 defaults and are not spacing tokens: badge leading padding 6 dp when it has an icon, Extended FAB padding 16/20 dp, button height 40 dp (touch target 48 dp via `materialTapTargetSize.padded`), chip height 32 dp (touch target 48 dp), NavigationBar height 80 dp, AppBar height 64 dp, pager bar 72 dp.

---

## 4. Shape (corner radius, dp)

| M3 size | Radius | Components |
|---|---|---|
| none | 0 | AppBar, NavigationBar |
| extraSmall | 4 | text field (outlined) corners, skeleton bars, snackbar |
| small | 8 | chips (FilterChip, InputChip, AssistChip), status badges |
| medium | 12 | cards (list items, summary card) |
| large | 16 | FAB / Extended FAB |
| extraLarge | 28 | dialog, bottom sheet top corners |
| full | 9999 | buttons (filled, tonal, outlined, text), SegmentedButton, NavigationBar indicator (pill 64×32), progress bar |

Values are a design choice (M3 page shows these as sample values only; decisions.md #5).

---

## 5. Elevation

M3 expresses elevation mostly via tonal surface containers. This app uses **no shadows on content**; level numbers below are design choices (official levels = GAP).

| Level | Shadow | Surface role | Components |
|---|---|---|---|
| 0 | none | surface / surfaceContainerLow | Scaffold, AppBar (scrolled: surfaceContainer), list Cards (`Card.filled`) |
| 1 | none | surfaceContainerLow | ModalBottomSheet |
| 2 | none | surfaceContainer | NavigationBar |
| 3 | `0 2px 6px rgba(0,0,0,.15)` (mockup approximation of Flutter default) | primaryContainer | FloatingActionButton.extended (use Flutter default elevation) |
| 3 | none | surfaceContainerHigh | AlertDialog |

Scrim behind sheet/dialog: black at 32 % (Flutter default barrier). Mockups approximate it.

---

## 6. Icons

- Set: **Material Icons, outlined style**, via Flutter's built-in `Icons.*_outlined` (no extra package). License **Apache License 2.0** (https://github.com/google/material-design-icons/blob/master/LICENSE, checked 2026-12-15). Mockups draw simplified inline SVGs; **the handoff's icon name is authoritative**.
- Sizes: **24 dp** default (app bar, nav bar, list trailing); **18 dp** inside buttons and chips; **16 dp** inside badges; **48 dp** in empty/error illustrations.
- Every icon-only button has a 48 × 48 dp target and a tooltip / semantics label.

| Meaning | Flutter icon |
|---|---|
| Nav: 지원 내역 | `Icons.work_outline` / selected `Icons.work` |
| Nav: 반복 질문 | `Icons.repeat` (same both) |
| Nav: 약점 노트 | `Icons.flag_outlined` / selected `Icons.flag` |
| Nav: 설정 | `Icons.settings_outlined` / selected `Icons.settings` |
| 진행 중 | `Icons.schedule` |
| 합격 | `Icons.check_circle_outline` |
| 불합격 | `Icons.cancel_outlined` |
| 지원 철회 | `Icons.remove_circle_outline` |
| back | `Icons.arrow_back` |
| add | `Icons.add` |
| edit | `Icons.edit_outlined` |
| more | `Icons.more_vert` |
| delete | `Icons.delete_outline` |
| dropdown chip | `Icons.arrow_drop_down` |
| sort | `Icons.sort` |
| lock (stage locked) | `Icons.lock_outline` |
| external link | `Icons.open_in_new` |
| error state | `Icons.error_outline` |
| retry | `Icons.refresh` |
| prev / next question | `Icons.chevron_left` / `Icons.chevron_right` |
| empty list | `Icons.inbox_outlined` (04), `Icons.forum_outlined` (05/07 inline, 11, 12), `Icons.flag_outlined` (13) |
| question category (display chip in 09) | `Icons.category_outlined` (added 2026-12-17, batch 2; also "이 카테고리 질문 보기" in 10, batch 3) |
| close (full-screen dialog) | `Icons.close` |
| neutral info notice (e.g. category in use, 10) | `Icons.info_outline` (added 2026-12-21, batch 3) |
| single-company badge "1개 회사" (11) | `Icons.business_outlined` (added 2026-12-21, batch 3) |
| built-in category note (10 manage sheet) | `Icons.lock_outline` (existing) |
| date field prefix (06 지원일/마감일, 08 날짜) | `Icons.calendar_today_outlined` (added 2026-12-21, batch 4) |
| time field prefix (08 시간) | `Icons.access_time` (batch 4; **not** `schedule`, which means 진행 중) |
| posting link field prefix (06) | `Icons.link` (batch 4) |
| round stepper (08) | `Icons.remove` / `Icons.add` in `IconButton.outlined` (batch 4) |
| clear date (06) / dropdown-look field (06 현재 단계) | `Icons.close` / `Icons.arrow_drop_down` (existing) |
| 14 account row | `Icons.account_circle_outlined` (batch 5) |
| 14 로그아웃 | `Icons.logout` (batch 5) |
| 14 회원 탈퇴 | `Icons.person_remove_outlined` (batch 5) |
| 14 개인정보처리방침 | `Icons.privacy_tip_outlined` + trailing `Icons.open_in_new` (batch 5) |
| 14 오픈소스 라이선스 | `Icons.description_outlined` (batch 5) |
| 14 앱 버전 | `Icons.info_outline` (existing) |
| 15 "what gets deleted" bullets | `Icons.delete_outline` 20 (existing; **not** `remove_circle_outline` = 지원 철회) |
| 16 "찾고 있어요" status | `Icons.hourglass_empty` (batch 5) |
| 16 더 보기 / 접기 | `Icons.expand_more` / `Icons.expand_less` (batch 5) |
| 16 section/box error | `Icons.error_outline` (existing) |
| show / hide password (02, 03) | `Icons.visibility_outlined` (tap to show) / `Icons.visibility_off_outlined` (tap to hide) (batch 6) |
| 02 notice: neutral / 401 | `Icons.info_outline` / `Icons.error_outline` (existing) |
| 03 개인정보처리방침 보기 | `Icons.open_in_new` (existing) |

## 7. Batch 3 component notes (2026-12-21)

No new color, type, spacing or shape tokens. New uses of existing pairs:

| Element | Pair | Contrast (light / dark) |
|---|---|---|
| "1개 회사" badge (11) | surfaceContainerHighest / onSurfaceVariant (= ratingMid / resultWithdrawn pair) | 7.22 / 7.21 : 1 |
| Row notice title (10 manage sheet) | onSurface on surfaceContainerHighest | 13.3 / 9.52 : 1 (calculated) |
| Row notice body | onSurfaceVariant on surfaceContainerHighest | 7.22 / 7.21 : 1 |
| Switch (11), off | outline border/thumb on surface | 4.27 / 5.84 : 1 (non-text, rule 3.0) |
| Switch (11), on | primary track on surface; onPrimary thumb on primary | 6.12 / 10.9 : 1; 6.42 / 7.70 : 1 |

- `Switch` / `SwitchListTile`: Flutter M3 defaults, no theme override.
- Manage sheet (`showModalBottomSheet`): surfaceContainerLow, `extraLarge` top corners, `showDragHandle: true` (Flutter default handle 32×4, onSurfaceVariant at 40 %; decorative).
- tertiaryContainer remains reserved for "repeated across companies" (companyCount ≥ 2); a category seen at one company uses the neutral badge.

## 8. Batch 4 component notes (2026-12-21: 06, 08)

No new color, type, spacing or shape tokens. New uses of existing pairs and Flutter defaults:

| Element | Pair | Contrast (light / dark) |
|---|---|---|
| 06 edit read-only stage box: title / note | onSurface / onSurfaceVariant on surfaceContainerHighest | 13.3 / 9.52 : 1; 7.22 / 7.21 : 1 |
| 06 info line under 현재 단계 | onSurfaceVariant on surface | 8.87 / 10.9 : 1 |
| 08 same-round notice | onSurfaceVariant on surfaceContainerHighest | 7.22 / 7.21 : 1 |
| 08 stepper `IconButton.outlined` border | outline on surface | 4.27 / 5.84 : 1 (non-text, rule 3.0) |
| Stage sheet radio (06) | primary (selected) / onSurfaceVariant (unselected ring) on surfaceContainerLow | ≥ 4.05 : 1 (non-text) |

- `showDatePicker` / `showTimePicker`: Flutter M3 defaults (dialog surface `surfaceContainerHigh`, radius `extraLarge`), `locale: ko_KR`; time picker forced to 24-hour via `MediaQuery.alwaysUse24HourFormat`.
- Read-only picker fields are outlined `TextField`s (extraSmall radius, `outline` border, focus `primary` 2 dp) with a 24 dp `prefixIcon` in onSurfaceVariant.

## 9. Batch 5 component notes (2026-12-22: 14, 15, 16)

No new color, type, spacing or shape tokens. New uses of existing roles:

| Element | Pair | Contrast (light / dark) |
|---|---|---|
| 15 destructive `FilledButton` "회원 탈퇴" | onError on error | 6.46 / 7.71 : 1 (calculated) |
| 14 account-error icon | error on surface | 6.16 / 10.9 : 1 (non-text, paired with text) |
| 16 status box error icon | error on surfaceContainerHighest | 5.01 / 7.22 : 1 (non-text, paired with text) |
| 15 notice / 16 status box text | onSurface / onSurfaceVariant on surfaceContainerHighest | 13.3 / 7.22 : 1; 9.52 / 7.21 : 1 |
| 15 checkbox (unchecked border) | onSurfaceVariant on surface | 8.87 / 10.9 : 1 (non-text) |

- The error-filled button is the **only** filled use of `error`; it appears once (15) as that screen's single primary action. Disabled = Flutter default (onSurface 12 % container / 38 % label) with the explanation in the checkbox label above it.
- `SegmentedButton` (16, 11 similar view): Flutter M3 defaults (selected `secondaryContainer` + check, `outline` border), as in 10.
- `ListTile` (14): Flutter M3 defaults (min height 56; 72 for two-line), leading icon onSurfaceVariant.

## 10. Batch 6 component notes (2026-12-29: 01, 02, 03)

No new color, type, spacing or shape tokens. New uses of existing roles:

| Element | Pair | Contrast (light / dark) |
|---|---|---|
| 01 system splash background | surface (same color as the first Flutter frame) | – |
| 02 wordmark, links (02, 03) | primary on surface | 6.12 / 10.9 : 1 |
| 02 notice title / body | onSurface / onSurfaceVariant on surfaceContainerHighest | 13.3 / 9.52 : 1; 7.22 / 7.21 : 1 |
| 02 notice icon, error (401) | error on surfaceContainerHighest | 5.01 / 7.22 : 1 (non-text, paired with text) |
| Field error text (02, 03) | error on surface | 6.16 / 10.9 : 1 |
| Visibility toggle icon | onSurfaceVariant on surface | 8.87 / 10.9 : 1 (non-text) |

- The main button is a full-width `FilledButton` in the page (primary / onPrimary), 40 dp high with a 48 dp target. Its progress indicator is 18 dp in onPrimary.
- The 02 notice reuses the notice box of 10 and 15: surfaceContainerHighest, radius `small`, padding `md` / `lg`, 20 dp icon.
