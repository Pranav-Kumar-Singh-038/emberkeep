# 2026-12-22 — New dailies starting today appear in today's dailies

**Status:** done
**Owner:** opencode
**Related commit(s):** see `git log` for this date

## Goal

A newly created daily with today as its start date should immediately show up in the "Due" view of Dailies. Previously it only appeared after a later app launch recalculated due state.

## Context

- The Dailies "Due" filter queries Realm for `completed == false && isDue == true` (`TasksViewModel.createQuery`).
- `OfflineData.refreshDailyState` recalculated `isDue` from the schedule only when tasks were fetched on a new app process / new day (`ApiClientImpl.getTasks` calls it once per day).
- Creating or editing a daily saved it with `isDue` still `null`, so it was hidden from the Due filter until an app restart triggered `refreshDailyState`.
- Daily due calculations already live in `TaskSchedule.isDue(task, date)`.

## Changes

- `TaskRepositoryImpl` now calls `updateDailyDueState` for daily tasks on create, update, and `saveTask`, setting `isDue` from `TaskSchedule.isDue(task, LocalDate.now())` before saving locally and on the saved task returned by the API.
- Added unit tests covering a new daily starting today (`isDue == true`) and a daily schedule change to a future start date (`isDue == false`).

## Verification

- `./gradlew :emberkeep:testProdDebugUnitTest --offline --no-daemon --tests 'com.habitrpg.android.emberkeep.data.implementation.TaskRepositoryImplTest'` — 31 tests, 31 passed.
- `./gradlew :emberkeep:assembleProdDebug --offline --no-daemon` — success.
- Backed up `files/default.realm` to `/tmp/opencode/emberkeep-device-data/default-before.realm`.
- Installed with `adb install -r` (no uninstall); existing tasks (`Guitar Practice`, `Play Harmonica`, etc.) preserved.
- Device (`61241XEBF9XF2B`): set Dailies filter to "Due", created a new daily with today's start date; it appeared immediately in the Due list without restarting the app. Deleted the temporary test dailies and restored the Dailies filter to "All".

## Follow-ups

- None.

## Files touched

- `emberkeep/src/main/java/com/habitrpg/android/habitica/data/implementation/TaskRepositoryImpl.kt`
- `emberkeep/src/test/java/com/habitrpg/android/habitica/data/implementation/TaskRepositoryImplTest.kt`
