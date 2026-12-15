# 04 Application list (지원 내역 목록)

Mockup: `../screens/04-application-list.html` · Tokens: `../tokens.md` · 2026-12-15

## Purpose
See every application at a glance, narrow it by result and stage, and open one or add a new one.

## Route & entry
- Route: `/applications` (start destination after auth; tab 1 of the NavigationBar).
- No arguments. Filter/sort state is kept in the ViewModel while the app is alive (not persisted).
- Returning from 05/06 with a change (create/update/delete/result/stage) → refresh from page 0, keeping filters.

## Layout (top → bottom)
1. **Scaffold** with `NavigationBar` (shared shell, see "Navigation shell" below). Background `surface`.
2. **AppBar** (`AppBar`, not centered): title "지원 내역" `titleLarge`, no actions. `scrolledUnderElevation` tint → `surfaceContainer`.
3. **Filter area** (pinned under the app bar; use `NestedScrollView`/`SliverPersistentHeader` or a `Column` above the list). Bottom padding `md` (12). Rows gap `sm` (8). Horizontal padding `lg` (16).
   - Row A, result filter: horizontal `ListView` of `FilterChip` (single-select behavior): 전체 · 진행 중 · 합격 · 불합격 · 지원 철회. Selected = `secondaryContainer` + check icon. Shape `small` (8). Text `labelLarge`.
   - Row B: two "dropdown" chips (`FilterChip` / `ActionChip` with trailing `Icons.arrow_drop_down`):
     - "단계: {label}" → opens **Stage filter sheet**. Shown selected (secondaryContainer) when ≠ 전체.
     - "{sort label}" with leading `Icons.sort` → opens **Sort sheet**.
4. **Count row**: "총 {totalElements}건" `bodySmall` onSurfaceVariant, left; "필터 초기화" `TextButton` right, only when any filter/sort ≠ default.
5. **List**: `ListView.separated` (gap `md` 12), padding `lg` horizontal, bottom 88 (FAB clearance). Item = `Card.filled` (`surfaceContainerLow`, radius `medium` 12, padding `lg` 16, inner gap `xs` 4), whole card tappable (`InkWell`):
   - Row: company `titleMedium` (1 line, ellipsis) + result **badge** right (see tokens "Extended colors"; icon 16 + `labelMedium`, height 24, radius `small`).
   - Position `bodyMedium` onSurfaceVariant (1 line; 2 lines at large font).
   - Stage line `bodyMedium` onSurface.
   - Meta line `bodySmall` onSurfaceVariant: "{source label} · 지원 {date}" or "마감 D-{n}" (onSurface, w600) first.
6. **Paging footer**: `CircularProgressIndicator` 24 + "더 불러오는 중…" (height 72) while fetching next page; error variant (frame 8).
7. **Extended FAB**: `FloatingActionButton.extended` icon `Icons.add`, label "지원 추가", `primaryContainer`/`onPrimaryContainer`, radius `large` 16. The single highest-emphasis action.

### Sheets
- **Stage filter sheet** (`showModalBottomSheet`, `surfaceContainerLow`, top radius `extraLarge` 28, drag handle): title "단계로 필터" `titleLarge`; `RadioListTile`s (min height 48): 전체 단계, then all StageType labels in enum order. Tap = apply + close.
- **Sort sheet**: same pattern, title "정렬": 최근 등록순 `createdAt,desc` (default) · 최근 수정순 `updatedAt,desc` · 마감 임박순 `deadline,asc` · 회사명순 `companyName,asc`.

### Navigation shell (shared by 04, 11, 13, 14)
`NavigationBar` (`surfaceContainer`, height 80, indicator `secondaryContainer` pill), 4 destinations, labels always shown:
| # | Label | Icon (unselected / selected) | Route |
|---|---|---|---|
| 1 | 지원 내역 | `work_outline` / `work` | `/applications` |
| 2 | 반복 질문 | `repeat` / `repeat` | `/repeated-questions` |
| 3 | 약점 노트 | `flag_outlined` / `flag` | `/weakness-note` |
| 4 | 설정 | `settings_outlined` / `settings` | `/settings` (screen 14, later batch: privacy policy link + 회원 탈퇴) |
Detail screens (05, 07, 09, 12) are pushed **over** the shell (no NavigationBar). Recommended: `go_router` `StatefulShellRoute` so each tab keeps its stack.

## Data binding
| UI element | API field | Format rule |
|---|---|---|
| Result chip selected | query `result` | 전체 → omit param; else `IN_PROGRESS`/`PASSED`/`REJECTED`/`WITHDRAWN` |
| Stage chip label | query `stageType` | 전체 → omit; label from StageType map |
| Sort chip label | query `sort` | see Sort sheet mapping |
| "총 N건" | `totalElements` | thousands separator ("1,024건") |
| Company | `companyName` | 1 line ellipsis |
| Position | `position` | 1 line ellipsis (2 at text scale ≥ 1.3) |
| Result badge | `result` | 진행 중 `schedule` · 합격 `check_circle_outline` · 불합격 `cancel_outlined` · 지원 철회 `remove_circle_outline`; colors `AppStatusColors` |
| Stage line | `stageType`, `stageName` | "{stage label}" + " · {stageName}" when stageName not blank |
| Source | `source` | ApplicationSource label (원티드, 사람인, 잡코리아, 자소설닷컴, 회사 홈페이지, 헤드헌터, 기타) |
| Deadline | `deadline` (LocalDate) | Only when `result == IN_PROGRESS` and deadline ≥ today: today → "오늘 마감", else "마감 D-{days}". Shown first in the meta line, `onSurface` w600 |
| Applied date | `appliedAt` (LocalDate) | When deadline not shown: "지원 yyyy.MM.dd". Hidden when null |
| Paging | `page`, `hasNext` | request `page` starting at 0, `size=20`; load next when within 3 items of the end and `hasNext` |

Labels are app-side maps (ARB strings), not from the API.

## States
- **Default**: frame 1.
- **Loading (first page)**: 4 skeleton cards (`surfaceContainerHigh` bars, radius `extraSmall`), count row skeleton; filters stay interactive; FAB hidden. Semantics: "지원 내역을 불러오는 중".
- **Loading more**: footer spinner (frame 3).
- **Empty, no filters** (frame 5): icon `work_outline` 48 in 80dp circle (`surfaceContainerHigh`), title "아직 지원 내역이 없어요", body "지원한 회사를 추가하면 면접과 질문을 회사별로 기록할 수 있어요." Filter rows hidden; FAB is the action.
- **Empty, filtered** (frame 4): icon `inbox_outlined`, "조건에 맞는 지원 내역이 없어요", body "‘{result}’ · ‘{stage}’ 조건으로 찾은 결과가 없습니다. 다른 조건을 선택해 보세요." (only the active filter names), `OutlinedButton` "필터 초기화".
- **Error (first page)** (frame 7): icon `error_outline` in `errorContainer` circle, "지원 내역을 불러오지 못했어요", "인터넷 연결을 확인한 뒤 다시 시도해 주세요.", `FilledButton.icon` "다시 시도". FAB hidden.
- **Error (next page)** (frame 8): footer "더 불러오지 못했어요" + `TextButton.icon` "다시 시도" (same page number).
- **Pull-to-refresh**: `RefreshIndicator` reloads page 0.
- **Variants**: all four result badges (frame 1), dark theme (frame 9), text scale 1.5 (frame 10).

## Interactions
| Action | Result |
|---|---|
| Tap card | push 05 `/applications/{id}` |
| Tap FAB | push 06 create form; on success return and refresh |
| Tap result chip | set filter, reset to page 0, scroll to top |
| Tap 단계/정렬 chip | open sheet; select row → apply + close |
| 필터 초기화 | result=전체, stage=전체, sort=최근 등록순 |
| Changing a filter during a request | cancel/ignore the stale response |
No swipe actions on this screen.

## Validation & errors
- 400 on list query (invalid param): should not happen from the UI. If it does: show error state with title "필터 조건이 올바르지 않아요" and button "필터 초기화".
- Network / 5xx: error state above. Never show raw `detail` text.

## Accessibility
- Card semantics merged into one label: "{company}, {position}, {result label}, 단계 {stage}, {meta}". Badge icon is decorative (text carries meaning).
- Result chips: `Semantics(selected:)` comes from FilterChip; group label "결과 필터".
- Dropdown chips: label "단계 필터, 현재 {label}" / "정렬, 현재 {label}", hint "두 번 탭하여 변경".
- FAB label "지원 추가" is visible text; no extra tooltip needed.
- Touch: chips are 32dp visual — keep `materialTapTargetSize: padded` (48dp). Cards ≥ 48dp tall.
- Text scaling: no fixed heights on cards/chips; chip rows scroll horizontally; badge wraps under the company name when space runs out (use `Wrap` or a `LayoutBuilder` check); test at 200 %.
- Contrast: all pairs in tokens.md (lowest is outline on surface 4.27 : 1 for chip borders).

## API gaps
1. **Text search** by company/position: no `q` param. Not designed in this batch (no search UI).
2. **Interview count per application** (e.g. "면접 2회"): not in `ApplicationResponse`. Not shown; add if a `interviewCount` (name TBD by backend) is ever provided.
3. **Multi-select filters** (e.g. 진행 중 + 합격): API accepts a single `result` and single `stageType`, so chips are single-select.
4. **Counts per result** for chip badges (e.g. "진행 중 12"): not available; chips show labels only.

## Open questions
1. Should "마감 임박순" place null deadlines last? Depends on backend null ordering for `sort=deadline,asc` (PostgreSQL default puts NULLs **last** for ASC, but confirm in the API).
2. Should the deadline D-day also show for stage 관심 only, or for any 진행 중 stage? Current rule: any 진행 중.
3. Persist filters across app restarts? Current: no.
