# AGENTS.md — Emberkeep

Entry point for anyone (human or model) working in this repository. Read this file first, then open the linked document only when you need the detail.

## What this project is

Emberkeep is a private, fully offline Android task and habit tracker (habits, dailies, to-dos, rewards, and a calendar of upcoming tasks). There is no account, server, social feature, or ad network. All user data lives in a Realm database on the device.

The codebase was renamed from Habitica to Emberkeep. The rename intentionally kept the old Java package prefix and the old Firebase project shape so build tooling and existing installs keep working. See `docs/DECISIONS.md` before "fixing" any remaining `habitrpg` string.

## Repository map

| Path | Purpose |
| --- | --- |
| `emberkeep/` | Main Android app module. `namespace = com.habitrpg.android.emberkeep`, `applicationId = com.emberkeep.app`. |
| `common/` | Shared Android/Kotlin library (`com.habitrpg.common.emberkeep`). |
| `shared/` | Shared multiplatform models/helpers (`com.habitrpg.shared.emberkeep`). |
| `wearos/` | Wear OS companion app (`com.habitrpg.android.emberkeep`). |
| `build-logic/` | Gradle convention plugins. Reads `emberkeep-flavor.json` from each app module. |
| `docs/` | Context, decisions, runbook, and per-task records. Start at `docs/CONTEXT.md`. |
| `emberkeep-old/` | Personal export/backup data. **Ignored by git — never commit it.** |

## Commands

```sh
# Build the installable app (ProdDebug maps to applicationId com.emberkeep.app)
./gradlew :emberkeep:assembleProdDebug --offline --no-daemon

# Build the Wear OS app
./gradlew :wearos:assembleProdDebug --offline --no-daemon

# Install over the existing app WITHOUT uninstalling (keeps data)
adb install -r emberkeep/build/outputs/apk/prod/debug/emberkeep-prod-debug.apk

# Unit tests for the app module
./gradlew :emberkeep:testProdDebugUnitTest --offline --no-daemon
```

If Gradle complains about a missing `emberkeep-flavor.json`, a module's flavor file was renamed or moved. Every app module needs one.

## Non-negotiable rules

1. **Never uninstall the app during upgrade testing.** Use `adb install -r` (or `adb install --no-incremental -r`). Uninstalling deletes the user's Realm data.
2. **Back up the Realm file before any install/upgrade test.** The app uses `deleteRealmIfMigrationNeeded()`, so a schema mismatch silently wipes data.
3. **Do not commit personal or generated data:** `emberkeep-old/`, `emberkeep.properties`, `emberkeep.resources`, `emberkeep/google-services.json`, `wearos/google-services.json`, signing keys, or exported user JSON.
4. **Keep `applicationId = com.emberkeep.app`.** Changing it creates a different app and orphans the existing install/data.
5. **Do not rename the `com.habitrpg.*` package prefix.** It is deliberately retained for tooling and Realm compatibility.
6. Verify a build with `:emberkeep:assembleProdDebug` before claiming it works. Do not rely on IDE-only or partial compilation.
7. **Keep the optional local web UI opt-in and offline-only.** It uses a raw `ServerSocket` on port 5100 with PIN auth, no external network calls, and no new HTTP dependencies; follow the mobile palette and filter defaults documented in `docs/DECISIONS.md` D11 and `docs/CONTEXT.md`.

## Where to look next

- Architecture, data flow, and module notes: `docs/CONTEXT.md` (including the optional local web UI)
- Why the rename looks the way it does and web UI constraints: `docs/DECISIONS.md` (see D11 for the local web UI)
- Build/install/backup/recovery procedures: `docs/RUNBOOK.md`
- Current and past work records: `docs/tasks/INDEX.md`

## Task cache workflow

Every non-trivial task gets a short record in `docs/tasks/YYYY-MM-DD-slug.md` based on `docs/tasks/TEMPLATE.md`, and one line in `docs/tasks/INDEX.md`. Keep records factual: what changed, how it was verified, what is still open. Future models should be able to resume from these files without re-scanning the repository.
