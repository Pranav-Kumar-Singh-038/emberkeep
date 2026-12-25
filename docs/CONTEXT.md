# Emberkeep Context

Technical orientation for working on this repository. Keep this file current when architecture or build layout changes.

## Product scope

Emberkeep exposes a focused subset of the original Habitica client:

- Tasks: habits, dailies, to-dos, rewards
- Calendar: upcoming repeating tasks, filterable by cadence
- Settings/preferences, themes, language, notifications
- Local-only persistence; no login, party, challenge, shop, or social flows in the normal user path

Legacy screens and code still exist. Removing them is optional and documented in `OPTIONAL_CLEANUP.md`; do not assume dead code is safe to delete without checking references.

## Modules and identifiers

| Module | Android namespace | Application ID | Notes |
| --- | --- | --- | --- |
| `:emberkeep` | `com.habitrpg.android.emberkeep` | `com.emberkeep.app` | Main app. |
| `:wearos` | `com.habitrpg.android.emberkeep` | `com.habitrpg.android.emberkeep` | Wear OS app. |
| `:common` | `com.habitrpg.common.emberkeep` | library | Shared Android views/helpers. |
| `:shared` | `com.habitrpg.shared.emberkeep` | library | Shared models/extensions. |

- Root project name is `emberkeep-root`. The app module is `:emberkeep`. These **must differ**; Gradle type-safe accessors collide when the root project and a subproject share the name `emberkeep`.
- Kotlin/Java source directories still contain `com/habitrpg/android/habitica/...` and declare `package com.habitrpg.android.emberkeep...`. This mismatch is intentional (see `DECISIONS.md`); package segments follow the directory structure only loosely because the rename targeted identifiers, not every folder.
- Each app module has an `emberkeep-flavor.json` read by `build-logic/.../ApplicationPlugin.kt`. Product flavors are `dev`, `staff`, `setup`, `partners`, `alpha`, `beta`, `prod`.
- `ProdDebug` builds `applicationId = com.emberkeep.app` (no `.debug` suffix). This is the variant used for install-over-data testing.
- Version metadata lives in `version.properties` (`NAME`, `CODE`).

## Build-time config

- `emberkeep.properties` and `emberkeep.resources` are local, ignored files loaded by the Gradle convention plugin. Examples are tracked.
- Firebase config: `emberkeep/google-services.json` (app) and `wearos/google-services.json` are ignored. Tracked examples are `emberkeep/google-services.json.example` (package `com.emberkeep.app[.debug]`) and `wearos/google-services.json.example` (package `com.habitrpg.android.emberkeep[.debug]`).
- The app module declares two resource roots: `emberkeep/res` (most resources) and the standard `emberkeep/src/main/res` (four Compose/login layouts). Check both before declaring a resource missing.

## Data and persistence

- Realm is the single local store. Configuration is created in `emberkeep/.../modules/RepositoryModule.kt`.
- **Important:** the configuration uses `.deleteRealmIfMigrationNeeded()`. Any incompatible schema change deletes user data on next open. Always test upgrades with a backup and never uninstall.
- Realm model classes use simple class names for tables (e.g. `class_Task`, `class_User`), and the schema strings observed on device are package-independent. The Habitica→Emberkeep package rename has been verified to preserve data on install-over.
- `files/default.realm` is the database on device. `compactOnLaunch` may shrink the file; a smaller file after launch is not proof of data loss. Verify by checking task titles/records, not file size.
- `isSaving`, `isCreating`, and `hasErrored` are persisted on `Task` and used for offline UX/retry. `isSaving` should only be a transient spinner flag.

## Offline task flow and the sync spinner

Relevant files:

- `emberkeep/.../data/implementation/TaskRepositoryImpl.kt` — create/update/delete orchestration.
- `emberkeep/.../data/implementation/ApiClientImpl.kt` — offline implementation; `createTask`/`updateTask` return the same in-memory task.
- `emberkeep/.../data/local/implementation/RealmBaseLocalRepository.kt` — queued Realm saves.
- `emberkeep/.../ui/viewHolders/tasks/BaseTaskViewHolder.kt` — shows `syncing_view` when `task.isSaving == true`.

The purple spinner beside a task is `syncing_view` in the task card layouts (`daily_item_card.xml`, `habit_item_card.xml`, `todo_item_card.xml`, `reward_item_card.xml`).

Failure mode fixed on 2026-12-06: `updateTask`/`createTask` set `isSaving = true`, but the offline API returned the same object and the repository saved it back without clearing the flag. Because the flag is persisted, the spinner survived restarts. The repository now clears `isSaving` (and `isCreating`) after a successful save, and stale `isSaving` flags are reset when the task repository is created.

## UI structure

- `TasksFragment` hosts a `ViewPager2` with five pages. The calendar is page index 4 (`CalendarFragment`).
- Bottom navigation is `emberkeep/.../ui/views/navigation/HabiticaBottomNavigationView.kt` (class name retained from the rename).
- Theme/colors live under `emberkeep/res/values`, with additional resource overlays per flavor/source set.

## Optional local web UI

- Files: `emberkeep/.../web/WebDtos.kt`, `WebTaskStore.kt`, `EmberkeepWebServer.kt`, `EmberkeepWebService.kt`, `WebUiPreferences.kt`; single-page asset `emberkeep/src/main/assets/web/index.html`; Settings toggle/summary/copy-PIN in `PreferencesFragment.kt` and `res/xml/preferences_fragment.xml`; manifest permissions/service; autostart in `MainActivity.kt`.
- Disabled by default (`web_ui_enabled`), enabled from Settings with a generated six-digit PIN. Serves on port `5100` over `0.0.0.0` via a raw `ServerSocket`; reachable from laptop via `adb forward tcp:5100 tcp:5100` and, with `ACCESS_LOCAL_NETWORK` on API 37+, the USB-tethering address shown in Settings. Notification shows reachable URL and has a Stop action.
- API auth: `/api/*` requires `X-Emberkeep-Token: <pin>` or `Authorization: Bearer <pin>`. Routes: `GET /`, `GET /api/state`, `POST /api/tasks`, `POST /api/tasks/{id}/score`, `POST /api/tasks/{id}/checklist/{itemId}`.
- Data flow: `WebTaskStore` uses short-lived Realm instances per operation against the same local DB as Android; scoring shares offline logic and intentionally keeps existing quirks. Checklist toggle only updates the item's `completed` flag. Web DTOs carry schedule fields so the Calendar tab can mirror `TaskSchedule.isDue`.
- UI: PIN login + 5 mobile-style tabs (Habits, Dailies, To-do's, Rewards, Calendar), Create Task sheet, default Dailies **Due today** filter, default To-do's **Active** filter (hides completed), checklist subtasks visible under cards (expanded by default, collapsible, interactive), and mobile palette/task tones from the Android colour resources. Polls `/api/state` every 3 s while visible.
- See `DECISIONS.md` D11 for the non-negotiable constraints (opt-in/offline-only, no external network calls or new HTTP dependencies, default filters, palette alignment, verification expectations).

## CI and releases

- `.github/workflows/android.yml` is the existing CI workflow (debug assemble + unit-test coverage jobs). The `:emberkeep:testProdDebugUnitTest` failures documented in `RUNBOOK.md` are pre-existing, so treat that workflow as informational until those tests are fixed.
- `.github/workflows/android-release.yml` builds a release-signed `ProdRelease` APK on every branch push (and manual dispatch). Every push uploads the `emberkeep-prod-release` workflow artifact; only `main` updates the rolling GitHub Release tagged `latest` (title `Latest Build`, asset `emberkeep.apk`). Branch builds do not publish.
- Signing comes from four repository secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`); the workflow writes the ignored `signingrelease.properties` at runtime. Setup and caveats live in `RUNBOOK.md`.
- The README download link is `https://github.com/Pranav-Kumar-Singh-038/emberkeep/releases/latest/download/emberkeep.apk`; it relies on the rolling release being marked Latest and the asset keeping the exact name `emberkeep.apk`.

## Testing conventions

- Prefer a clean build: `./gradlew :emberkeep:assembleProdDebug --offline --no-daemon`.
- Device testing uses serial `61241XEBF9XF2B` in the current environment; confirm with `adb devices` before assuming.
- Realm backups and extracted files for verification go under `/tmp/opencode/emberkeep-device-data/`, never in the repo.
- After installing, launch with the resolved launcher component (`adb shell cmd package resolve-activity --brief com.emberkeep.app`) rather than guessing the activity class.
