# 2026-12-25 — Optional local web UI on port 5100

**Status:** done
**Owner:** OpenCode
**Related commit(s):** uncommitted working tree

## Goal

Add an opt-in, offline local web UI served by the Android app on port 5100 so tasks can be viewed, ticked/unticked, and created from the laptop browser while staying in sync with the phone UI through the same Realm database. The web UI uses a mobile-style 5-tab layout (Habits, Dailies, To-do's, Rewards, Calendar) plus a Create Task button, styled with the mobile app's own colour palette.

## Context

- Emberkeep is fully offline and keeps its data in Realm (`default.realm`). The web UI must not add a backend, account, or new Gradle dependency.
- The embedded server uses `ServerSocket`/`Socket` directly and serves a single HTML/CSS/JS asset from `emberkeep/src/main/assets/web/index.html`.
- Both the Android UI and web API write to Realm; `WebTaskStore` opens a short-lived Realm instance per operation and mirrors `OfflineData.scoreTask` / `RealmTaskLocalRepository.handleTaskResponse` (value, streak, counters, completed state, user stats, sibling tasks).
- Android 17 (API 37) requires the runtime `ACCESS_LOCAL_NETWORK` permission for non-loopback local traffic. Without it, `adb forward` loopback works but the USB tethering IP times out.
- `INTERNET` is restored in the manifest only to allow opening a listening socket; no external network calls were added.

## Changes

- Added `web/WebUiPreferences.kt`: PIN generation/persistence, enable pref, port 5100, reachable-address enumeration (filters cellular/tunnel interfaces and prioritizes USB tethering/Wi-Fi), and `hasLocalNetworkPermission`.
- Added `web/WebDtos.kt`, `web/WebTaskStore.kt`, `web/EmberkeepWebServer.kt`:
  - Routes: `GET /` (HTML), `GET /api/state`, `POST /api/tasks` (create task), `POST /api/tasks/{id}/score` with `{"direction":"up"|"down"}`, and `POST /api/tasks/{id}/checklist/{itemId}` with `{"completed":true|false}`.
  - Auth: 6-digit PIN via `X-Emberkeep-Token` or `Authorization: Bearer`; constant-time compare; `401` otherwise.
  - Same scoring semantics as the offline app. Dailies/todos use `up` to complete and `down` to undo; habits use up/down per configured flags; rewards are purchased with `down`.
  - Task creation validates type/title/priority/schedule/cost and writes the same `Task` fields as `TaskFormActivity` (`type`, `text`, `notes`, `priority`, habit `up`/`down`/reset frequency, daily frequency/`everyX`/`startDate`/repeat days/month days, todo `dueDate`, reward `value`).
  - `WebTask` now includes schedule fields (`frequency`, `everyX`, `startDate`, `repeat`, `daysOfMonth`, `weeksOfMonth`) so the web calendar mirrors `TaskSchedule.isDue`.
- Added `web/EmberkeepWebService.kt`: foreground service (specialUse type) with a silent ongoing notification showing the reachable URL, a Stop action that disables the pref, and `startIfEnabled` for relaunch.
- Added `assets/web/index.html`: PIN login (PIN stored in `localStorage`), mobile-style shell with sticky stats header, bottom tabs for Habits / Dailies / To-do's / Rewards / Calendar, and a floating Create Task button opening a create-task sheet (type, title, notes, difficulty, habit scoring/reset, daily schedule, todo due date, reward GP cost).
  - Colour scheme mirrors the Android app: dark `gray_1`/`gray_5`/`gray_10` surfaces, `brand_400` purple accent, per-task value colour tones (yellow/orange/red/green/teal/blue/maroon), and mobile task-card/checklist/bottom-navigation/calendar styling.
  - Checklist/subtasks are rendered under each task card and expanded by default; the `done/total checklist` indicator collapses/expands the list, and tapping a subtask checkbox toggles it through the API (matching the phone's checklist toggle without changing task value or stats).
  - Dailies tab mirrors the phone app's Dailies filter: defaults to **Due today** (`isDue = true` and not completed), with **All** and **Gray** (`completed = true` or `isDue = false`) chips.
  - Calendar tab mirrors the phone calendar: month grid, weekday header, previous/today/next navigation, frequency filter chips, daily due-date bars, and selected-day daily list.
  - To-do's tab mirrors the phone's default Active filter (hides completed todos), with **All / Active / Completed** chips and a count that reflects the filtered list.
  - Polls `/api/state` every 3 s for live phone sync; task scoring and creation update state immediately.
- Updated `AndroidManifest.xml`: `INTERNET`, `ACCESS_LOCAL_NETWORK`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, and the unexported service declaration.
- Updated `res/xml/preferences_fragment.xml`, `res/values/strings.xml`, `PreferencesFragment.kt`: Web UI category with enable toggle, access summary/PIN (tap to copy), notification + local-network permission requests, and permission-result refresh.
- Updated `MainActivity.kt` to auto-start the service when the pref is enabled.

## Verification

- `./gradlew :emberkeep:assembleProdDebug --offline --no-daemon` — BUILD SUCCESSFUL (note: Kotlin deprecation warnings for `requestPermissions`/`onRequestPermissionsResult`, no new dependencies).
- Installed over existing data with `adb install -r` (never uninstalled); pre-test Realm backup at `/tmp/opencode/emberkeep-device-data/default-before-tabui.realm` for the multi-tab/create-task pass (earlier backup path was cleaned from `/tmp`).
- Device: Pixel 9a `61241XEBF9XF2B`, Android 17 / SDK 37.
- Service auto-starts from pref and runs foreground (`foregroundId=5120`); notification Stop action stops service, closes port 5100, clears notification, and sets `web_ui_enabled=false`.
- Reachability: `adb forward tcp:5100 tcp:5100` serves `http://127.0.0.1:5100/` (200); `http://10.15.184.103:5100/` over USB tethering also returns 200 only after granting `ACCESS_LOCAL_NETWORK`.
- Auth: `/api/state` returns 401 without/with wrong PIN, 200 with correct PIN.
- Scoring API tested for habit up/duplicate/down validation, daily complete/undo, todo complete/undo, and reward purchase; phone UI reflected web habit changes live, and tapping a phone habit updated `/api/state` live.
- Multi-tab/create-task pass: `POST /api/tasks` returns 401 without PIN and 200 for habit, weekly daily, monthly daily, todo with due date, and reward; invalid title/type/habit directions/reward cost/JSON returned 400 with clear errors. State responses included the new schedule fields needed by the calendar, and a newly created habit appeared in the phone UI list live (`adb shell uiautomator dump`).
- Served HTML verified to contain all five tabs, Create Task button/modal, no duplicate/missing element IDs, and parseable JS (`node --check`).
- To-do filter pass: added All / Active / Completed chips on the To-do's tab, defaulting to Active so completed todos are hidden (matching the phone's `filter_todo=active`). Fixture counts: 104 todos total, 101 active, 3 completed. Rebuilt and reinstalled with `adb install -r` after backup at `/tmp/opencode/emberkeep-device-data/default-before-todo-filter.realm`; served page contains the filter markup/JS and `/api/state` remained unchanged (201 tasks).
- Checklist/subtask + mobile-theme pass: checklist items render beneath each task card (expanded by default, collapsible via the `done/total checklist` toggle) and can be ticked/unticked through `POST /api/tasks/{id}/checklist/{itemId}`. Endpoint checks: no auth `401`, non-boolean body `400`, unknown item `404`, valid toggle `200`; only the target item's `completed` flag changed (task value/completed and user stats unchanged). Rebuilt and reinstalled with `adb install -r` after pre-install backup at `/tmp/opencode/emberkeep-device-data/default-before-subtasks-theme.realm`; served page contains the new mobile palette/checklist markup, and the backup was restored afterward (`Sleepy_Sage`, 201 tasks, 76 with checklists, pre-test state identical).
- Daily filter pass: web Dailies tab defaults to the app's active filter behavior (due today and incomplete); with the existing fixture data this shows 11 of 86 dailies, with All/Gray chips for the rest (75 in Gray). Rebuilt and reinstalled with `adb install -r` after pre-install backup at `/tmp/opencode/emberkeep-device-data/default-before-daily-filter.realm`; served HTML on port 5100 contains the new filter UI and JS, and state remains 201 tasks with no data mutation.
- Settings summary after permission grant shows the tethering URL and PIN; notification URL updates to the tethering address.
- Restored the pre-test Realm backup after mutation tests; restored user state verified (`Sleepy_Sage`, 212 exp, 147.395 gp, 201 tasks, no test tasks left) with service running.

## Follow-ups

- Existing offline scoring quirk intentionally mirrored: daily/todo undo clears completion but does not roll back value/streak/stats; reward purchase uses the existing offline score path.
- `PreferencesFragment` permission request uses the deprecated fragment `requestPermissions` API; functional on API 37 but could migrate to Activity Result API later.
- Web UI is view + tick/untick + subtask toggle + create (no edit/delete yet; those remain phone-only).
- Calendar tab follows the Android calendar and shows repeating dailies (month/week/year schedules) computed client-side with the same rules as `TaskSchedule.isDue`; todos are not shown on the calendar.
- Create-task reward cost is stored as a positive `value` matching the Android task form/fixture data; scoring still uses the existing offline reward path.

## Files touched

- `emberkeep/AndroidManifest.xml`
- `emberkeep/res/values/strings.xml`
- `emberkeep/res/xml/preferences_fragment.xml`
- `emberkeep/src/main/assets/web/index.html`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/web/WebDtos.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/web/WebUiPreferences.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/web/WebTaskStore.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/web/EmberkeepWebServer.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/web/EmberkeepWebService.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/ui/activities/MainActivity.kt`
- `emberkeep/src/main/java/com/habitrpg/android/habitica/ui/fragments/preferences/PreferencesFragment.kt`
- `AGENTS.md`
- `docs/CONTEXT.md`
- `docs/DECISIONS.md`
- `docs/tasks/2026-12-25-local-web-ui.md`
- `docs/tasks/INDEX.md`
