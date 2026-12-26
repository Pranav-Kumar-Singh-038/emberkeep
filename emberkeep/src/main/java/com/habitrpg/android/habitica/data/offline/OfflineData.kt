package com.habitrpg.android.emberkeep.data.offline

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.habitrpg.android.emberkeep.api.GSonFactoryCreator
import com.habitrpg.android.emberkeep.interactors.ScoreTaskLocallyInteractor
import com.habitrpg.android.emberkeep.models.ContentResult
import com.habitrpg.android.emberkeep.models.WorldState
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.models.tasks.TaskList
import com.habitrpg.android.emberkeep.models.user.Profile
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.shared.emberkeep.models.responses.TaskDirection
import com.habitrpg.shared.emberkeep.models.responses.TaskDirectionData
import com.habitrpg.shared.emberkeep.models.tasks.Frequency
import com.habitrpg.shared.emberkeep.models.tasks.TaskType
import io.realm.Realm
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Loads the bundled emberkeep fixture data so the app can run without any network access.
 * User id/token are fixed so that the locally seeded Realm data always resolves to the same account.
 */
class OfflineData(
    private val context: Context,
) {
    companion object {
        const val USER_ID = "MOCK"
        const val API_TOKEN = "emberkeep-offline-token"
        private const val ASSET_DIR = "offline"
        private const val PREFERENCES_NAME = "emberkeep.offline"
        private const val KEY_LAST_DAILY_RESET = "lastDailyResetDay"
    }

    private val gson: Gson by lazy { GSonFactoryCreator.createGson() }

    private val preferences: SharedPreferences by lazy {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    @Volatile
    private var lastDailyRefresh: LocalDate? = null

    private fun <T> readAsset(
        name: String,
        type: Class<T>,
    ): T =
        context.assets.open("$ASSET_DIR/$name").bufferedReader().use { reader ->
            gson.fromJson(reader, type)
        }

    fun user(): User = readAsset("user.json", User::class.java)

    fun tasks(): TaskList = readAsset("tasks.json", TaskList::class.java)

    /**
     * Returns the tasks currently stored in Realm, falling back to the bundled fixture on first launch.
     * This keeps locally scored/completed task state from being reset on every refresh.
     */
    fun taskList(): TaskList {
        val stored = storedTasks() ?: return tasks()
        val taskList = TaskList()
        stored.forEach { task ->
            task.id?.let { taskList.tasks[it] = task }
        }
        return taskList
    }

    fun storedTasks(): List<Task>? =
        withRealm { realm ->
            val tasks =
                realm
                    .where(Task::class.java)
                    .equalTo("ownerID", USER_ID)
                    .sort("position")
                    .findAll()
            if (tasks.isEmpty()) {
                null
            } else {
                realm.copyFromRealm(tasks)
            }
        }

    fun content(): ContentResult = readAsset("content.json", ContentResult::class.java)

    fun worldState(): WorldState = readAsset("world-state.json", WorldState::class.java)

    /**
     * Returns the user as it is currently stored in Realm (so scoring accumulates across actions).
     */
    fun currentUser(): User? =
        withRealm { realm ->
            realm
                .where(User::class.java)
                .equalTo("id", USER_ID)
                .findFirst()
                ?.let { realm.copyFromRealm(it) }
        }

    /**
     * Applies a subset of user update paths (currently profile fields) to the stored offline
     * user so edits such as the display name survive app restarts.
     */
    fun updateUser(updateDictionary: Map<String, Any?>): User? {
        val storedUser = currentUser()
        val updatedUser = storedUser ?: user()
        updateDictionary.forEach { (path, value) ->
            applyProfileUpdate(updatedUser, path, value)
        }
        if (storedUser != null) {
            withRealm { realm ->
                val liveUser =
                    realm
                        .where(User::class.java)
                        .equalTo("id", USER_ID)
                        .findFirst() ?: return@withRealm null
                realm.executeTransaction {
                    updateDictionary.forEach { (path, value) ->
                        applyProfileUpdate(liveUser, path, value)
                    }
                }
                null
            }
        }
        return updatedUser
    }

    private fun applyProfileUpdate(
        user: User,
        path: String,
        value: Any?,
    ) {
        if (!path.startsWith("profile.")) return
        val profile = user.profile ?: Profile().also { user.profile = it }
        val text = value?.toString()
        when (path) {
            "profile.name" -> profile.name = text
            "profile.blurb" -> profile.blurb = text
            "profile.imageUrl" -> profile.imageUrl = text
        }
    }

    fun currentTask(id: String): Task? =
        withRealm { realm ->
            realm
                .where(Task::class.java)
                .equalTo("id", id)
                .findFirst()
                ?.let { realm.copyFromRealm(it) }
        }

    /**
     * Recomputes which dailies are due today from their real emberkeep schedule, resets
     * dailies completed on a previous day, and unchecks their checklist items on the
     * first refresh of a new day. Without this the imported schedules would be frozen
     * at the export date and checklist items would stay ticked forever.
     */
    fun refreshDailyState(force: Boolean = false) {
        val today = LocalDate.now(ZoneId.systemDefault())
        if (!force && lastDailyRefresh == today) return

        val isNewDay = preferences.getLong(KEY_LAST_DAILY_RESET, Long.MIN_VALUE) != today.toEpochDay()

        val realm =
            try {
                Realm.getDefaultInstance()
            } catch (_: IllegalStateException) {
                return
            }
        try {
            val dailies =
                realm
                    .where(Task::class.java)
                    .equalTo("ownerID", USER_ID)
                    .equalTo("typeValue", TaskType.DAILY.value)
                    .findAll()
            if (dailies.isEmpty()) {
                return
            }
            realm.executeTransaction { _ ->
                for (task in dailies) {
                    val start = task.startDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
                    val completedOn = task.updatedAt?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
                    if (task.completed && completedOn != null && completedOn.isBefore(today)) {
                        task.completed = false
                    }
                    if (isNewDay) {
                        task.checklist?.forEach { item -> item.completed = false }
                    }
                    task.isDue = isDailyDue(task, today, start)
                }
            }
            if (isNewDay) {
                preferences.edit().putLong(KEY_LAST_DAILY_RESET, today.toEpochDay()).apply()
            }
            lastDailyRefresh = today
        } finally {
            realm.close()
        }
    }

    private fun isDailyDue(
        task: Task,
        today: LocalDate,
        startDate: LocalDate?,
    ): Boolean {
        val frequency = task.frequency ?: return false
        val everyX = (task.everyX ?: 1).coerceAtLeast(1)
        val start = startDate ?: today
        if (today.isBefore(start)) return false

        return when (frequency) {
            Frequency.DAILY -> ChronoUnit.DAYS.between(start, today) % everyX == 0L
            Frequency.WEEKLY -> {
                if (ChronoUnit.DAYS.between(start, today) / 7 % everyX != 0L) return false
                matchesWeekday(today.dayOfWeek, task)
            }
            Frequency.MONTHLY -> {
                val months = (today.year - start.year) * 12 + (today.monthValue - start.monthValue)
                if (months % everyX != 0) return false
                val days = task.getDaysOfMonth()
                if (!days.isNullOrEmpty() && days.contains(today.dayOfMonth)) {
                    return true
                }
                val weeks = task.getWeeksOfMonth()
                if (!weeks.isNullOrEmpty()) {
                    val weekOfMonth = (today.dayOfMonth - 1) / 7
                    val isLastWeek = today.dayOfMonth + 7 > today.lengthOfMonth()
                    return (weeks.contains(weekOfMonth) || (weeks.contains(-1) && isLastWeek)) &&
                        matchesWeekday(today.dayOfWeek, task)
                }
                days.isNullOrEmpty() && today.dayOfMonth == start.dayOfMonth
            }
            Frequency.YEARLY -> {
                val years = today.year - start.year
                years % everyX == 0 &&
                    today.monthValue == start.monthValue &&
                    today.dayOfMonth == start.dayOfMonth
            }
        }
    }

    private fun matchesWeekday(
        day: DayOfWeek,
        task: Task,
    ): Boolean {
        val repeat = task.repeat ?: return false
        return when (day) {
            DayOfWeek.MONDAY -> repeat.m
            DayOfWeek.TUESDAY -> repeat.t
            DayOfWeek.WEDNESDAY -> repeat.w
            DayOfWeek.THURSDAY -> repeat.th
            DayOfWeek.FRIDAY -> repeat.f
            DayOfWeek.SATURDAY -> repeat.s
            DayOfWeek.SUNDAY -> repeat.su
        }
    }

    fun scoreTask(
        id: String,
        direction: TaskDirection,
    ): TaskDirectionData? {
        val task = currentTask(id) ?: return null
        val user = currentUser() ?: return null
        // Rewards are purchased, not completed: spend gold equal to the (negative) task value.
        // The rewards list triggers the purchase with TaskDirection.DOWN.
        if (task.type == TaskType.REWARD) {
            return uncheckedDirectionData(user).apply {
                gp = (user.stats?.gp ?: 0.0) + task.value
            }
        }
        return ScoreTaskLocallyInteractor.score(user, task, direction) ?: uncheckedDirectionData(user)
    }

    fun toggleChecklistItem(
        taskId: String,
        itemId: String,
    ): Task? {
        val task = currentTask(taskId) ?: return null
        val item = task.checklist?.firstOrNull { it.id == itemId } ?: return task
        item.completed = !item.completed
        return task
    }

    /**
     * Reorders the locally stored tasks of the same type and returns the new id order,
     * which is what the repository uses to persist positions.
     */
    fun newTaskPosition(
        id: String,
        newPosition: Int,
    ): List<String>? =
        withRealm { realm ->
            val task = realm.where(Task::class.java).equalTo("id", id).findFirst() ?: return@withRealm null
            val type = task.type?.value ?: return@withRealm null
            val ids =
                realm
                    .where(Task::class.java)
                    .equalTo("ownerID", USER_ID)
                    .equalTo("typeValue", type)
                    .sort("position")
                    .findAll()
                    .mapNotNull { it.id }
                    .toMutableList()
            if (!ids.remove(id)) return@withRealm null
            val target = newPosition.coerceIn(0, ids.size)
            ids.add(target, id)
            ids
        }

    private fun uncheckedDirectionData(user: User): TaskDirectionData {
        val data = TaskDirectionData()
        data.hp = user.stats?.hp ?: 0.0
        data.exp = user.stats?.exp ?: 0.0
        data.gp = user.stats?.gp ?: 0.0
        data.mp = user.stats?.mp ?: 0.0
        data.lvl = user.stats?.lvl ?: 0
        data.delta = 0f
        return data
    }

    private fun <T> withRealm(block: (Realm) -> T?): T? {
        val realm = Realm.getDefaultInstance()
        return try {
            block(realm)
        } finally {
            realm.close()
        }
    }
}
