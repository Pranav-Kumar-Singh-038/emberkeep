# Optional cleanup

Emberkeep's user-facing experience only exposes **Tasks**, the **Calendar**, **Settings** and **About**. The game and social screens from the original codebase are no longer reachable from the drawer, bottom navigation, deep links or notification handlers, so they are safe to leave in place for now.

This document describes how to remove that dead code if you want a smaller, simpler repository. The cleanup is optional and should be done in small, separately tested steps.

> **Before you start:** make a branch and commit after each step. Run `./gradlew :emberkeep:assembleProdDebug` after every removal so Kotlin and resource references are caught immediately.

## 1. Remove unused navigation destinations

Open `emberkeep/res/navigation/navigation.xml` and delete the destinations for the screens that are no longer shown. The groups are:

| Area | Destination ids |
| --- | --- |
| Stats / achievements | `statsFragment`, `achievementsFragment` |
| Avatar / equipment / items / pets / mounts | `avatarOverviewFragment`, `composeAvatarEquipmentFragment`, `ComposeAvatarCustomizationFragment`, `equipmentOverviewFragment`, `equipmentDetailFragment`, `itemsFragment`, `stableFragment`, `petDetailRecyclerFragment`, `mountDetailRecyclerFragment` |
| Shops / purchases | `marketFragment`, `questShopFragment`, `seasonalShopFragment`, `timeTravelersShopFragment`, `customizationsShopFragment`, `subscriptionPurchaseFragment`, `gemPurchaseFragment`, `giftGemsActivity`, `giftSubscriptionActivity`, `armoireActivity`, `birthdayActivity` |
| Social | `partyFragment`, `noPartyFragment`, `partyInvitationFragment`, `questDetailFragment`, `inboxFragment`, `inboxMessageListFragment`, `guildFragment`, `challengesOverviewFragment`, `challengeDetailFragment`, `fullProfileActivity`, `reportMessageActivity`, `groupFormActivity`, `guidelinesActivity` |
| Misc legacy | `skillsFragment`, `newsFragment`, `notificationsActivity`, `classSelectionActivity`, `adventureGuideActivity`, `promoInfoFragment`, `promoWebFragment`, `supportMainFragment`, `FAQOverviewFragment`, `FAQDetailFragment`, `bugFixFragment` |

Also remove the matching global actions at the end of the file (`action_global_reportMessageActivity`, `action_global_classSelectionActivity`, `openProfileActivity`, `openArmoireActivity`).

Some legacy screens still contain code that navigates to other legacy screens (for example `NotificationsViewModel`, `NotificationOpenHandler`, `PetBottomSheet` and the shop fragments). Remove those navigation calls as you delete the destinations, or temporarily keep the destinations until the callers are gone.

## 2. Remove unused UI code

Delete the fragments, activities, adapters, view models, views and layouts that only belong to the destinations removed above. Typical locations:

- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/StatsFragment.kt`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/AchievementsFragment.kt`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/inventory/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/social/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/skills/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/support/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/fragments/purchases/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/adapter/inventory/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/adapter/social/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/viewmodels/inventory/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/views/equipment/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/views/shops/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/views/social/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/views/stable/`
- `emberkeep/src/main/java/com/habitrpg/android/emberkeep/ui/views/stats/`
- The matching `emberkeep/res/layout/` files and drawables.

The exact set depends on what is still referenced. Use search before deleting:

```sh
grep -rn "StatsFragment" emberkeep/src/main/java emberkeep/res
grep -rn "avatarOverviewFragment\|itemsFragment\|stableFragment\|partyFragment" emberkeep/src/main/java emberkeep/res
```

Remove strings that are no longer used, then run the build to let Android lint/resource shrinking report leftovers.

## 3. Remove unused game models and API methods

Once the screens are gone, the game-specific models and API methods can be removed incrementally:

- `models/user/Items.kt`, `Gear.kt`, `OwnedItem.kt`, `OwnedPet.kt`, `OwnedMount.kt`, `OwnedEquipment.kt`, `Outfit.kt`
- `models/tasks` fields that only exist for game scoring
- `models/Achievement.kt`, `QuestAchievement.kt`, and related achievement code
- Game/social methods on `ApiClientImpl` and `ApiService` (shops, parties, guilds, challenges, quests, pets, mounts, equipment, gems, subscriptions)

> **Realm warning:** Emberkeep uses Realm for local storage. Removing a `RealmObject` field or class changes the Realm schema. Existing installs may need a Realm migration, or the app may reset local data. The current app intentionally avoids this risk by keeping the schema intact. If preserving user data matters, either:
> - keep the Realm model fields and remove only the UI/API code, or
> - add a proper Realm migration and test an upgrade from the currently released version.

## 4. Remove bundled game content (optional)

`emberkeep/src/main/assets/offline/content.json` and `world-state.json` contain the legacy game catalogue. They are only needed while game screens or game API methods remain.

To remove them:

1. Delete the two asset files.
2. Remove `OfflineData.content()` / `OfflineData.worldState()` and every caller (for example `ApiClientImpl.getContent()` and `getWorldState()`).
3. Build and fix any remaining references.

The sanitized `user.json` and `tasks.json` seed files should stay: they provide a clean first-run experience.

## 5. Remove development-only tooling

`tools/import_user_data.py` imports a legacy user-data export into the offline seed assets. It is not used by the app at runtime.

- Delete `tools/` if you no longer need to regenerate the seed.
- The local `emberkeep-old/` directory (already ignored by git) contains personal export files. Keep it ignored, or delete it after the seed assets are finalized.

## 6. Final check

```sh
./gradlew :emberkeep:assembleProdDebug
```

Then install over an existing build with `adb install -r` and confirm:

- Tasks, Calendar, Settings and About still open.
- Creating, editing, completing and deleting tasks still works.
- Existing tasks survive the upgrade.

Do not uninstall the app before testing an upgrade unless you explicitly want to discard local data.
