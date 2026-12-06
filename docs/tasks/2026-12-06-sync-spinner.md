# 2026-12-06 — Fix stuck purple sync spinner

**Status:** done
**Related commit(s):** included in the rename commit

## Goal

Explain and fix the purple loader that stayed beside a task after changing it from a weekly to a daily schedule.

## Context

- Spinner view: `syncing_view` in `daily_item_card.xml` / `habit_item_card.xml` / `todo_item_card.xml` / `reward_item_card.xml`.
- Visibility: `BaseTaskViewHolder` shows it when `task.isSaving == true`.
- `Task.isSaving` is a persisted Realm field, so a wrong value survives app restarts.
- This app is offline: `ApiClientImpl.updateTask(id, item)` returns the same `item` object instead of a server response.

## Root cause

`TaskRepositoryImpl.updateTask` did this:

1. Copy the task, set `isSaving = true`, save it locally.
2. Call the offline API, which returns the **same object** still carrying `isSaving = true`.
3. Save the returned object again without clearing the flag.

The task therefore stayed permanently "saving", and the purple spinner never went away. `createTask` had the same problem with `isSaving`/`isCreating`.

## Changes

- `TaskRepositoryImpl.createTask`: on success, clear `isSaving`, `isCreating`, and `hasErrored` before saving the result.
- `TaskRepositoryImpl.updateTask`: on success, clear `isSaving` and `hasErrored` before saving the result.
- `TaskLocalRepository` / `RealmTaskLocalRepository`: added `clearStaleSavingFlags()`, which resets persisted `isSaving` values.
- `TaskRepositoryImpl` calls `clearStaleSavingFlags()` on creation so tasks already stuck from an older build heal without requiring a re-edit.

The failure paths already set `hasErrored = true` and `isSaving = false`, so retry behavior via `syncErroredTasks()` is unchanged.

## Verification

- `:emberkeep:assembleProdDebug` builds successfully.
- Reinstalled over existing data and launched: task data preserved, and `uiautomator` found no `syncing_view` node on the tasks/dailies screen.
- Targeted unit tests (`TaskRepositoryImplTest`) pass with the stale-flag cleanup stubbed.
- Existing stuck tasks are cleared on first open of the task repository; a newly edited task no longer keeps the flag after saving.

## Follow-ups

- If a future backend is added, make sure successful responses clear the local `isSaving`/`isCreating` flags regardless of whether the server echoes them.
- Do not reuse `isSaving` as a retry marker; use `hasErrored`/`isCreating`.

## Files touched

- `emberkeep/src/main/java/.../data/implementation/TaskRepositoryImpl.kt`
- `emberkeep/src/main/java/.../data/local/TaskLocalRepository.kt`
- `emberkeep/src/main/java/.../data/local/implementation/RealmTaskLocalRepository.kt`
