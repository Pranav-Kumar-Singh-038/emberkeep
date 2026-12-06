# Decisions

Short records of choices that are easy to accidentally undo. Newest context at the bottom.

## D1. Keep the `com.habitrpg.*` package prefix

The bulk Habitica→Emberkeep rename changed visible names, but the Java/Kotlin package prefix remains `com.habitrpg`.

Why: Firebase tooling, Realm schema/table naming, deep links, tests, and the existing installed app were built around it. Renaming the prefix adds risk with no user-visible benefit. The rename was applied to the rest of each package path (for example `com.habitrpg.android.emberkeep`).

## D2. `applicationId` stays `com.emberkeep.app`

The main app remains `com.emberkeep.app`; the Wear app remains `com.habitrpg.android.emberkeep`.

Why: changing the application ID installs a separate app and orphans existing user data. `ProdDebug` intentionally has no `.debug` suffix so upgrade tests replace the real install.

## D3. Root project is `emberkeep-root`, app module is `:emberkeep`

`settings.gradle.kts` uses `rootProject.name = "emberkeep-root"` and `include(":emberkeep", ...)`.

Why: with `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")`, a root project named `emberkeep` and a subproject `:emberkeep` both generate `getEmberkeep()`, producing `GeneratedClassCompilationException`.

## D4. Module directory and flavor files use Emberkeep names

- `Habitica/` → `emberkeep/`
- `Habitica/habitica-flavor.json` → `emberkeep/emberkeep-flavor.json`
- `wearos/habitica-flavor.json` → `wearos/emberkeep-flavor.json`

Why: the Gradle convention plugin reads `<module>/emberkeep-flavor.json` by name. A renamed module without the matching flavor file fails during configuration.

## D5. Keep `deleteRealmIfMigrationNeeded()`, but verify every upgrade

Realm configuration still deletes the database when it considers a migration necessary.

Why: the app is offline and has no server-side source of truth, so a half-migrated schema is worse than a reset. The Habitica→Emberkeep rename was verified not to trigger it: Realm tables use simple names (`class_Task`, `class_User`), and install-over preserved tasks. **This is not a guarantee for future schema changes** — always back up and test.

## D6. Never track personal exports or local config

Ignored and never committed:

- `emberkeep-old/` (personal export data)
- `emberkeep.properties`, `emberkeep.resources`
- `emberkeep/google-services.json`, `wearos/google-services.json`
- signing configs and exported user JSON

Tracked examples exist for each.

## D7. Separate Firebase config examples per app package

`emberkeep/google-services.json.example` uses `com.emberkeep.app[.debug]`; `wearos/google-services.json.example` uses `com.habitrpg.android.emberkeep[.debug]`.

Why: both modules apply the Google Services plugin. Sharing one example gives the Wear module a package mismatch and breaks its build. `.github/prepare-workflow` copies the correct example into each module.

## D8. Fix bulk-rename fallout without reverting the rename

The blanket rename was case-insensitive, which produced artifacts such as:

- `emberkeepBaseApplication`, `emberkeepIcons`, `emberkeepAccountDialog` (lowercase class names)
- `DialogemberkeepAccountBinding` instead of view-binding's `DialogEmberkeepAccountBinding`
- `usingemberkeepWrapper` instead of `usingEmberkeepWrapper`
- layout files still named `dialog_habitica_base.xml` while code referenced `R.layout.dialog_emberkeep_base`

Policy:

- Keep the user's renamed identifiers to avoid churn; fix only what breaks compilation or behavior.
- Public Java classes must live in a file with the same name (`emberkeepIcons.java`, `emberkeepApplication.java`).
- View-binding class/field names must match generated camelCase exactly; rename the layout file when code references the new resource name.
- Avoid introducing new lowercase class names in future work; prefer normal PascalCase for new types.

## D9. `isSaving` is transient state, not durable task state

`Task.isSaving` drives the purple `syncing_view` spinner. It must be cleared on both success and failure.

- Success paths in `TaskRepositoryImpl.createTask`/`updateTask` clear `isSaving` (and `isCreating` for creation).
- `RealmTaskLocalRepository.clearStaleSavingFlags()` runs when the task repository is created to heal flags persisted by older builds.
- Do not use `isSaving` to decide whether a task needs retry; `hasErrored`/`isCreating` serve that purpose.

## D10. Context lives in the repo, not only in chat history

`AGENTS.md` is the auto-loaded entry point; deeper notes are in `docs/`. Each task gets a dated record and an index entry.

Why: future models and contributors should be able to resume from files alone, without re-searching the repo or relying on a previous conversation.
