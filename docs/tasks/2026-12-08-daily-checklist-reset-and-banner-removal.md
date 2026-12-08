# 2026-12-08 — Reset daily checklists on a new day, remove onboarding banner

**Status:** done
**Related commit(s):** see `git log` for this date

## Goal

A daily's checklist items stayed ticked across days even though the daily itself reset. On the first open of a new day, checklist items should be unchecked too. The "Starting Objectives" banner at the top of the task lists should no longer appear.

## Context

- Offline daily refresh lives in `emberkeep/src/main/java/.../data/offline/OfflineData.kt` (`refreshDailyState`). It already recomputed `isDue` and reset `Task.completed` when the daily was last updated before today.
- `ChecklistItem` only stores `completed`; it has no timestamp. Resetting it based on `Task.updatedAt` would miss partially checked dailies and could clear items the user checked earlier the same day after an app restart.
- The banner was the adventure-guide header row injected as position 0 by `RealmBaseTasksRecyclerViewAdapter`, driven by `User.hasCompletedOnboarding`.

## Changes

- Persist the last daily-reset day in the `emberkeep.offline` preferences (`lastDailyResetDay`, epoch day).
- `refreshDailyState` now treats the first refresh of a new day as a reset: it clears `completed` on every checklist item of every daily, then stores the new epoch day. Later refreshes/restarts on the same day leave checked items alone.
- Removed the onboarding/adventure-guide banner from the task list: deleted the banner item type, view holder, `showAdventureGuide`/`adventureGuideOpenEvents`, the adapter header handling, and the reorder offset that compensated for it.
- Deleted the now-unused banner layout and drawables. The `AdventureGuideActivity` itself was left in place.
- Task list still receives `user` from `viewModel.userViewModel.user`, so group-task completion rendering is unaffected.

## Verification

- `./gradlew :emberkeep:assembleProdDebug --offline --no-daemon` — success.
- Backed up `files/default.realm` with `adb exec-out run-as ... cat` before installing.
- Installed with `adb install -r` (no uninstall); task data preserved (`Hair Care`, `Morning`, `Maya Internship Work`, `Play Harmonica` still present after launch).
- Device (Pixel 9a, `61241XEBF9XF2B`):
  - Dailies list shows no "Starting Objectives" banner.
  - Checked "Hair Care" → 1 / 2 subtasks.
  - Set `lastDailyResetDay` to the previous epoch day, force-stopped and relaunched: "Hair Care" showed 0 / 2.
  - Checked one subtask again, force-stopped and relaunched on the same day: stayed 1 / 2 (no same-day reset).
- `./gradlew :emberkeep:testProdDebugUnitTest --offline --no-daemon` — 920 tests, 881 passed, 37 failed, 2 skipped. The 37 failures are the pre-existing offline-conversion failures documented in `docs/RUNBOOK.md` (ApiClientImpl/MainActivityViewModel network expectations).

## Follow-ups

- `AdventureGuideActivity` is now unreachable from the UI. Either wire it to a new entry point or remove it and its manifest/navigation entries in a later cleanup.
- The day comparator uses the device default time zone, consistent with the existing daily refresh. Custom day-start time is not applied here.

## Files touched

- `emberkeep/src/main/java/.../data/offline/OfflineData.kt`
- `emberkeep/src/main/java/.../ui/adapter/tasks/RealmBaseTasksRecyclerViewAdapter.kt`
- `emberkeep/src/main/java/.../ui/adapter/tasks/TaskRecyclerViewAdapter.kt`
- `emberkeep/src/main/java/.../ui/adapter/tasks/{DailiesRecyclerViewHolder,HabitsRecyclerViewAdapter,TodosRecyclerViewAdapter,RewardsRecyclerViewAdapter}.kt`
- `emberkeep/src/main/java/.../ui/fragments/tasks/TaskRecyclerViewFragment.kt`
- removed `emberkeep/res/layout/adventure_guide_menu_banner.xml` and the menu banner drawables
