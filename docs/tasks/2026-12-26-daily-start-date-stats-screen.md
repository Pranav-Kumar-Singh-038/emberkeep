# 2026-12-26 — New daily start date today + stats overview screen

**Status:** done
**Owner:** OpenCode
**Related commit(s):** uncommitted working tree

## Goal

Make newly created daily tasks default to today's local date as their start date, add a reachable Android screen showing Level, EXP and Gold, and allow editing the display name from that screen.

## Context

- New daily forms already initialised the scheduling control with `Date()`, but the value was not explicitly normalised to the start of the local day.
- `StatsFragment` is the attribute-allocation screen and is still opened by the notification handler (`NotificationsViewModel.kt`), so it was left unchanged.
- The app is fully offline; Realm is the source of truth. The offline `ApiClientImpl.updateUser(...)` previously returned the current user without applying the update dictionary, so profile edits would not persist.
- No Android/device/emulator testing was performed for this task, per request.

## Changes

- Added `DateUtils.startOfDay(date = Date())` in `DateExtensions.kt` and used it for the default daily start date in `TaskSchedulingControls`, new daily creation in `TaskFormActivity`, and the date picker's "Today" action.
- Added `StatsOverviewFragment` and `fragment_stats_overview.xml`, showing the display name with a Change Display Name button, Level, EXP toward next level with a progress bar, and Gold. Added a drawer entry (`Stats`) and navigation destination.
- Display-name editing uses the existing `dialog_edittext` / `ValidatingEditText` pattern, validates 1–30 characters, and persists via `userRepository.updateUser("profile.name", ...)`.
- Updated `OfflineData.updateUser(...)` and `ApiClientImpl.updateUser(...)` so profile field updates (`profile.name`, `profile.blurb`, `profile.imageUrl`) are applied to the stored Realm user and survive restarts.
- Added `stats_overview_experience_value` string.
- Intentionally not changed: bundled seed task dates, `StatsFragment` / attribute allocation, Realm schema, web UI, and `applicationId`.

## Verification

- `./gradlew :emberkeep:assembleProdDebug --offline --no-daemon` — BUILD SUCCESSFUL.
- `./gradlew :emberkeep:testProdDebugUnitTest --tests "com.habitrpg.android.emberkeep.extensions.DateExtensionsTest" --offline --no-daemon` — 23 tests passed, including the new `DateUtils.startOfDay` local-day test.
- No device/emulator testing or ADB install was performed.

## Follow-ups

- Verify the stats screen layout and display-name edit flow visually on a device when available.
- Offline `updateUser` intentionally supports only profile fields for now; other user paths still rely on existing offline behaviour.

## Files touched

- `emberkeep/src/main/java/com/habitrpg/android/habitica/extensions/DateExtensions.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/ui/views/tasks/form/TaskSchedulingControls.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/ui/activities/TaskFormActivity.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/ui/fragments/StatsOverviewFragment.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/ui/fragments/NavigationDrawerFragment.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/data/offline/OfflineData.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/data/implementation/ApiClientImpl.kt`
- `emberkeep/res/layout/fragment_stats_overview.xml`
- `emberkeep/res/navigation/navigation.xml`
- `emberkeep/res/values/strings.xml`
- `emberkeep/src/test/java/com/habitrpg/android/habitica/extensions/DateExtensionsTest.kt`
- `docs/tasks/INDEX.md`
