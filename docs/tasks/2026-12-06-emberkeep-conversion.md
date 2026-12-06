# 2026-12-06 — Emberkeep product conversion

**Status:** done
**Related commit(s):** `96c9d66fe` (pushed to `origin/main`)

## Goal

Turn the renamed Habitica client into a focused, private, offline Emberkeep app: tasks + calendar, simpler navigation, sanitized offline seed data.

## Context

This landed before the global identifier rename. It established the current product scope and the calendar tab that the later rename had to preserve.

## Changes

- Added a calendar view of upcoming repeating tasks, filterable by daily/weekly/monthly/yearly cadence.
- Added the calendar as page index 4 of the `ViewPager2` in `TasksFragment`.
- Simplified the bottom navigation to five tabs and removed/limited legacy entry points in the normal path.
- Removed social/party/challenge/shop surfaces from the primary UI (legacy code may remain).
- Sanitized the bundled offline seed data (`emberkeep/src/main/assets/offline/`) so first-run content contains no upstream account/social artifacts.
- Added `OPTIONAL_CLEANUP.md` describing how to delete remaining dead legacy code safely.
- Verified install-over-data on device: existing tasks survived (`Check mum indian bank`, `Mummy Full Body Checkup`, `Book Reading`, `Play Harmonica`).

## Verification

- `./gradlew :emberkeep:assembleProdDebug` succeeded.
- Installed over the existing `com.emberkeep.app` with `adb install -r`; no uninstall.
- Confirmed task titles still present after launch.

## Follow-ups

- Optional dead-code removal per `OPTIONAL_CLEANUP.md`.
- The later global rename (see `2026-12-06-habitica-rename.md`) superseded path and identifier names referenced here.

## Files touched

- `emberkeep/src/main/java/.../ui/fragments/tasks/TasksFragment.kt`
- `emberkeep/src/main/java/.../ui/fragments/tasks/CalendarFragment.kt`
- `emberkeep/src/main/java/.../ui/views/navigation/HabiticaBottomNavigationView.kt`
- `emberkeep/src/main/assets/offline/`
- `OPTIONAL_CLEANUP.md`
