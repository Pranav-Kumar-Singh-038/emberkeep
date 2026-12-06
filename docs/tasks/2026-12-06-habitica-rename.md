# 2026-12-06 — Habitica → Emberkeep rename

**Status:** done
**Related commit(s):** (this commit)

## Goal

Rename remaining Habitica naming to Emberkeep across the repository without breaking the build, app behavior, or existing on-device data, then commit the result.

## Context

The working tree contained a large uncommitted, case-insensitive rename (~1,300 tracked files). Content had been renamed, but file/directory names, Gradle wiring, and some generated-name references had not been reconciled. See `DECISIONS.md` D1–D8.

Constraints:

- Preserve the installed `com.emberkeep.app` data; never uninstall.
- Do not commit `emberkeep-old/`, local config, Firebase files, or exports.
- Keep the `com.habitrpg.*` package prefix and `applicationId` stable.

## Changes

### Filesystem / Gradle

- `Habitica/` → `emberkeep/`
- `habitica-old/` → `emberkeep-old/` (ignored)
- `habitica.properties[.example]` → `emberkeep.properties[.example]`
- `habitica.resources[.example]` → `emberkeep.resources[.example]`
- `settings.gradle.kts`: `rootProject.name = "emberkeep-root"` to avoid the `getEmberkeep()` type-safe accessor collision with `include(":emberkeep")`.
- `emberkeep/habitica-flavor.json` → `emberkeep/emberkeep-flavor.json`
- `wearos/habitica-flavor.json` → `wearos/emberkeep-flavor.json`
- `.gitignore`: ignore `emberkeep-old/`, local configs, and both modules' `google-services.json`.
- `.github/prepare-workflow`: copy the app example into `emberkeep/` and the Wear-specific example into `wearos/`.

### Java/Kotlin fallout fixes

- Renamed public Java files to match the renamed classes:
  - `HabiticaIcons.java` → `emberkeepIcons.java`
  - `HabiticaIconsHelper.java` → `emberkeepIconsHelper.java`
  - `debug|release/HabiticaApplication.java` → `emberkeepApplication.java`
- Fixed view-binding capitalization: `DialogEmberkeepAccountBinding`, `DialogEmberkeepBaseBinding`, `usingEmberkeepWrapper`.
- Renamed mismatched layouts: `dialog_habitica_account.xml` → `dialog_emberkeep_account.xml`, plus `dialog_habitica_base.xml` and the three `dialog_habitica_*_button.xml` files.
- Fixed the `emberkeepProduct` property/class collision in `SubscriptionPlan.kt` by renaming the property to `emberkeepProductPlan` and updating its three call sites.
- Fixed local-variable shadowing of `emberkeepAccountDialog.TAG` in `AccountPreferenceFragment`.

### Firebase examples

- `emberkeep/google-services.json.example`: packages `com.emberkeep.app` and `com.emberkeep.app.debug`.
- New `wearos/google-services.json.example`: packages `com.habitrpg.android.emberkeep` and `com.habitrpg.android.emberkeep.debug`.

### Sync spinner

The same session fixed a stuck purple loader; see `2026-12-06-sync-spinner.md` for the root cause and code change.

### Documentation

- Added `AGENTS.md`, `docs/CONTEXT.md`, `docs/DECISIONS.md`, `docs/RUNBOOK.md`, and this task index/template.

## Verification

- `./gradlew :emberkeep:assembleProdDebug --offline --no-daemon` → **BUILD SUCCESSFUL**.
- APK: `emberkeep/build/outputs/apk/prod/debug/emberkeep-prod-debug.apk`.
- Backed up device Realm to `/tmp/opencode/emberkeep-device-data/default-before-rename.realm`.
- `adb install -r` over `com.emberkeep.app` (version 4.11.3 / 29910) → **Success** (same signing key).
- Launched the app and pulled the Realm again; task titles preserved: `Check mum indian bank`, `Mummy Full Body Checkup`, `Book Reading`, `Play Harmonica`.
- File size dropped from ~8.2 MB to ~4.9 MB after launch; this is `compactOnLaunch`, not data loss.
- `:wearos:assembleProdDebug` builds successfully.
- Full unit suite: 920 tests, 880 passed, 38 failed, 2 skipped. After the fixes below, the rename-related classes (`MarkdownProcessingTest`, `TaskRepositoryImplTest`, `SubscriptionPlanTest`) pass 62/62.
- The remaining 37 failures are **pre-existing** from the earlier fully-offline conversion, not this rename: `ApiClientImplTest` (34) expects `getStatus()`/other calls to hit MockWebServer, but the offline client returns locally; `MainActivityViewModelTest` (3) expects push notification registration, which the offline flow intentionally skips. See `RUNBOOK.md` → Known test state.

## Follow-ups

- Some identifiers remain visually awkward because of the case-insensitive bulk rename (`emberkeepBaseApplication`, `emberkeepIcons`, `emberkeepAccountDialog`, `FallExtraGemsemberkeepPromotion`). They compile and were intentionally left to avoid churn; use PascalCase for new types.
- Source *file* names and package *directory* names under `com/habitrpg/.../habitica/` were intentionally not bulk-renamed. File names do not affect Kotlin compilation, and moving package directories would add hundreds of pure-rename diffs without changing behavior. Java public classes were the exception and were renamed to satisfy the compiler.
- Legacy Habitatica-era code and resource names may still appear; optional cleanup is documented in `OPTIONAL_CLEANUP.md`.
- Build the Wear module when changing shared code: `./gradlew :wearos:assembleProdDebug`.

## Files touched

Too many to list exhaustively; the important anchors are:

- `settings.gradle.kts`, `.gitignore`, `.github/prepare-workflow`
- `emberkeep/build.gradle.kts`, `emberkeep/emberkeep-flavor.json`, `wearos/emberkeep-flavor.json`
- `emberkeep/src/main/java/.../data/implementation/TaskRepositoryImpl.kt`
- `emberkeep/src/main/java/.../data/local/implementation/RealmTaskLocalRepository.kt`
- `emberkeep/src/main/java/.../ui/views/dialogs/HabiticaAlertDialog.kt`
- `emberkeep/src/main/java/.../ui/fragments/preferences/{HabiticaAccountDialog,AccountPreferenceFragment}.kt`
- `emberkeep/src/main/java/.../models/user/SubscriptionPlan.kt`
- `emberkeep/res/layout/dialog_emberkeep_*.xml`
- `AGENTS.md`, `docs/**`
