# Runbook

Operational steps for building, testing, and upgrading Emberkeep safely.

## Environment assumptions

- Linux/macOS shell, Android SDK + `adb` on `PATH`
- JDK 21 (matches CI)
- Device: `61241XEBF9XF2B` in the current dev setup; always confirm with `adb devices`
- Local config exists: `emberkeep.properties`, `emberkeep.resources`, `emberkeep/google-services.json`, `wearos/google-services.json`
- Temporary artifacts go under `/tmp/opencode/`, never in the repo

## Build the app

```sh
./gradlew :emberkeep:assembleProdDebug --offline --no-daemon
```

APK: `emberkeep/build/outputs/apk/prod/debug/emberkeep-prod-debug.apk`

Build the Wear app:

```sh
./gradlew :wearos:assembleProdDebug --offline --no-daemon
```

Unit tests:

```sh
./gradlew :emberkeep:testProdDebugUnitTest --offline --no-daemon
```

## Upgrade test without data loss

1. Confirm the installed package and version:

   ```sh
   adb shell dumpsys package com.emberkeep.app | grep -E "versionName|versionCode"
   ```

2. Back up the Realm database:

   ```sh
   mkdir -p /tmp/opencode/emberkeep-device-data
   adb exec-out run-as com.emberkeep.app cat files/default.realm \
     > /tmp/opencode/emberkeep-device-data/default-before.realm
   ```

3. Record a few known task titles for comparison:

   ```sh
   strings -n 4 /tmp/opencode/emberkeep-device-data/default-before.realm \
     | grep -E "Check mum indian bank|Mummy Full Body Checkup|Book Reading|Play Harmonica"
   ```

4. Install over the existing app (**never uninstall**):

   ```sh
   adb install -r emberkeep/build/outputs/apk/prod/debug/emberkeep-prod-debug.apk
   ```

5. Launch via the resolved launcher component:

   ```sh
   adb shell cmd package resolve-activity --brief com.emberkeep.app | tail -2
   adb shell monkey -p com.emberkeep.app -c android.intent.category.LAUNCHER 1
   ```

6. Pull the database again and confirm the same task titles are present:

   ```sh
   adb exec-out run-as com.emberkeep.app cat files/default.realm \
     > /tmp/opencode/emberkeep-device-data/default-after.realm
   strings -n 4 /tmp/opencode/emberkeep-device-data/default-after.realm \
     | grep -E "Check mum indian bank|Mummy Full Body Checkup|Book Reading|Play Harmonica"
   ```

A smaller Realm file after launch is normal (`compactOnLaunch`). Judge success by records, not file size.

## If data is wiped

The app may have opened with an incompatible schema and `deleteRealmIfMigrationNeeded()` removed the database. To restore from a pre-upgrade backup:

1. Force-stop the app.
2. Push the backup back into the app sandbox:

   ```sh
   adb push /tmp/opencode/emberkeep-device-data/default-before.realm /data/local/tmp/default.realm
   adb shell run-as com.emberkeep.app cp /data/local/tmp/default.realm files/default.realm
   ```

3. Remove stale lock/management files if Realm refuses to open:

   ```sh
   adb shell run-as com.emberkeep.app rm -rf files/default.realm.lock files/default.realm.management files/default.realm.note
   ```

4. Relaunch and verify task titles.

Backups only help if they were taken **before** the data was lost; do not rely on this path instead of step 2 above.

## Verify the sync spinner

The purple spinner is `syncing_view`, shown when a task has `isSaving == true`.

- Edit a task and save it. The spinner should appear only while saving and disappear afterwards.
- Restart the app. The spinner must not reappear.
- In offline builds, `ApiClientImpl.updateTask` returns the same object; the repository must explicitly clear `isSaving` before saving the response.

If a task still spins, check `TaskRepositoryImpl.updateTask`/`createTask` and `RealmTaskLocalRepository.clearStaleSavingFlags()`.

## Known test state

As of 2026-12-06 the full `:emberkeep:testProdDebugUnitTest` suite reports roughly 880 passing and 37 failing tests. The failures are **pre-existing** and come from the fully-offline conversion, not from the rename:

- `ApiClientImplTest` still asserts that calls such as `getStatus()` reach a MockWebServer. The offline `ApiClientImpl` answers locally and makes no request, so `takeRequest()` returns null.
- `MainActivityViewModelTest` still expects `PushNotificationManager.setUser`/push-device registration. The offline flow deliberately skips push registration.

Rename-related tests (`MarkdownProcessingTest`, `TaskRepositoryImplTest`, `SubscriptionPlanTest`) pass. If you make these offline tests green, update this section and the task record.

## Troubleshooting build failures

| Symptom | Cause | Fix |
| --- | --- | --- |
| `getEmberkeep() is already defined` | Root project and `:emberkeep` share a name | Keep `rootProject.name = "emberkeep-root"`. |
| `emberkeep/emberkeep-flavor.json (No such file)` | Flavor file not renamed/moved with the module | Ensure each app module has `emberkeep-flavor.json`. |
| `class X is public, should be declared in a file named X.java` | Bulk rename changed a public Java class name but not its file | Rename the `.java` file to match the public class exactly. |
| `Unresolved reference 'Dialogemberkeep...Binding'` | View-binding capitalization changed | Use `DialogEmberkeep...Binding` and ensure the layout is `dialog_emberkeep_*.xml`. |
| `Unresolved reference 'usingemberkeepWrapper'` | View-binding camelCase is wrong | Use the generated name, e.g. `usingEmberkeepWrapper`. |
| `Unresolved reference 'SUBSCRIPTION_...'` | Property name shadows enum class name | Give the property a distinct name (e.g. `emberkeepProductPlan`). |

## GitHub release builds

`.github/workflows/android-release.yml` runs on every branch push and on manual dispatch:

1. Decodes the release keystore from repository secrets and writes the ignored root `signingrelease.properties` file (`STORE_FILE` points into `$RUNNER_TEMP`).
2. Runs `./gradlew :emberkeep:assembleProdRelease -PdisablePreDex --no-daemon --stacktrace -x uploadCrashlyticsMappingFileProdRelease` (the Crashlytics mapping upload is skipped because the offline fork's placeholder Firebase project rejects it).
3. Verifies the signed `ProdRelease` APK with `apksigner`, stages it as `emberkeep.apk`, and uploads it as the `emberkeep-prod-release` workflow artifact.
4. On `main` only, publishes a single rolling GitHub Release at tag `latest`, titled `Latest Build`, and replaces its `emberkeep.apk` asset. The release tag is moved to the pushed commit and the release notes record the version, commit, run link and APK SHA-256.

The README download link is static and resolves through GitHub's latest-release redirect:

`https://github.com/Pranav-Kumar-Singh-038/emberkeep/releases/latest/download/emberkeep.apk`

Required repository secrets (`Settings → Secrets and variables → Actions`):

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64 of the release keystore, e.g. `base64 -w0 emberkeep-release.keystore` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore (store) password |
| `ANDROID_KEY_ALIAS` | Key alias inside the keystore |
| `ANDROID_KEY_PASSWORD` | Key password |

Example setup (keep the keystore file outside the repository and back it up securely — losing it prevents upgrading an installed build without uninstalling and losing Realm data):

```sh
gh secret set ANDROID_KEYSTORE_BASE64 --repo Pranav-Kumar-Singh-038/emberkeep < <(base64 -w0 /path/to/emberkeep-release.keystore)
gh secret set ANDROID_KEYSTORE_PASSWORD --repo Pranav-Kumar-Singh-038/emberkeep
gh secret set ANDROID_KEY_ALIAS --repo Pranav-Kumar-Singh-038/emberkeep
gh secret set ANDROID_KEY_PASSWORD --repo Pranav-Kumar-Singh-038/emberkeep
```

The workflow fails early with a list of missing secrets if any are absent. Never commit a keystore, `*.jks`, or `signingrelease.properties`. Release builds are signed with the CI key, which differs from a local debug key; moving from a debug-signed install to the CI release APK requires one uninstall (which wipes app data), and all later CI updates must keep using the same keystore. Current release certificate SHA-256: `BC:F7:21:37:B4:5B:92:48:66:B2:F5:14:B3:9F:A2:18:B9:67:A3:E6:91:93:3B:F8:08:22:A9:19:2F:B3:AA:AD` (DN `CN=Emberkeep, OU=Mobile, O=Emberkeep, C=IN`, RSA 4096).

## Git hygiene before committing

- `git status` must not include `emberkeep-old/`, local properties/resources, google-services files, APKs, or `/tmp` backups.
- Generated build output stays in ignored `build/` directories.
- Keep renames and functional fixes in the same commit only when they are part of the same verified change set.
