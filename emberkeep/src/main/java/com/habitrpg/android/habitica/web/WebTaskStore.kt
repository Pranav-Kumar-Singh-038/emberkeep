package com.habitrpg.android.emberkeep.web

import android.content.Context
import com.habitrpg.android.emberkeep.data.offline.OfflineData
import com.habitrpg.android.emberkeep.helpers.TaskSchedule
import com.habitrpg.android.emberkeep.interactors.ScoreTaskLocallyInteractor
import com.habitrpg.android.emberkeep.models.tasks.Days
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.shared.emberkeep.models.responses.TaskDirection
import com.habitrpg.shared.emberkeep.models.responses.TaskDirectionData
import com.habitrpg.shared.emberkeep.models.tasks.Frequency
import com.habitrpg.shared.emberkeep.models.tasks.TaskType
import io.realm.Realm
import io.realm.Sort
import java.time.LocalDate
import java.util.Date
import java.util.UUID

/**
 * Reads and scores tasks for the local web UI.
 *
 * Every operation opens its own Realm instance so the server can run on background threads while
 * remaining in sync with the Android UI (which observes the same database through Realm flows).
 * Scoring mirrors [com.habitrpg.android.emberkeep.data.implementation.TaskRepositoryImpl.taskChecked]
 * and [com.habitrpg.android.emberkeep.data.local.implementation.RealmTaskLocalRepository.handleTaskResponse]
 * for the offline build.
 */
class WebTaskStore(
    context: Context,
) {
    private val offlineData = OfflineData(context.applicationContext)
    private val lock = Any()

    fun state(): WebState =
        synchronized(lock) {
            offlineData.refreshDailyState()
            buildState()
        }

    fun scoreTask(
        taskId: String,
        direction: TaskDirection,
    ): WebState =
        synchronized(lock) {
            val realm = Realm.getDefaultInstance()
            try {
                realm.executeTransaction { r ->
                    val task = r.where(Task::class.java).equalTo("id", taskId).findFirst()
                        ?: throw WebApiException(404, "Task not found")
                    val user = r.where(User::class.java).equalTo("id", OfflineData.USER_ID).findFirst()
                        ?: throw WebApiException(404, "User not found")

                    val type = task.type ?: throw WebApiException(400, "Task has no type")
                    val up = direction == TaskDirection.UP

                    if (type == TaskType.REWARD && up) {
                        throw WebApiException(400, "Rewards can only be purchased")
                    }
                    if (type == TaskType.HABIT) {
                        if (up && task.up != true) throw WebApiException(400, "This habit cannot be scored up")
                        if (!up && task.down != true) throw WebApiException(400, "This habit cannot be scored down")
                    }
                    if (type == TaskType.DAILY || type == TaskType.TODO) {
                        // Idempotent toggle: ignore duplicate/stale requests instead of double scoring.
                        if (up == task.completed) {
                            return@executeTransaction
                        }
                    }

                    val taskCopy = r.copyFromRealm(task)
                    val userCopy = r.copyFromRealm(user)
                    val res = calculateScore(userCopy, taskCopy, direction)

                    task.updatedAt = Date()
                    if (type != TaskType.REWARD && task.value + res.delta != task.value) {
                        task.value = task.value + res.delta
                        when (type) {
                            TaskType.DAILY -> {
                                task.streak = (task.streak ?: 0) + if (up) 1 else -1
                            }

                            TaskType.HABIT -> {
                                if (up) {
                                    task.counterUp = (task.counterUp ?: 0) + 1
                                } else {
                                    task.counterDown = (task.counterDown ?: 0) + 1
                                }
                            }

                            else -> {}
                        }
                    }

                    if (type == TaskType.DAILY || type == TaskType.TODO) {
                        task.completeForUser(OfflineData.USER_ID, up)
                    }

                    val id = task.id
                    if (id != null) {
                        r
                            .where(Task::class.java)
                            .equalTo("id", id)
                            .findAll()
                            .filter { it.ownerID != task.ownerID }
                            .forEach { sibling ->
                                sibling.value = task.value
                                sibling.streak = task.streak
                                sibling.completed = task.completed
                                sibling.counterUp = task.counterUp
                                sibling.counterDown = task.counterDown
                            }
                    }

                    user.stats?.let { stats ->
                        stats.hp = res.hp
                        stats.exp = res.exp
                        stats.mp = res.mp
                        stats.gp = res.gp
                        stats.lvl = res.lvl
                    }
                }
            } finally {
                realm.close()
            }
            offlineData.refreshDailyState()
            buildState()
        }

    fun setChecklistItemCompleted(
        taskId: String,
        itemId: String,
        completed: Boolean,
    ): WebState =
        synchronized(lock) {
            offlineData.refreshDailyState()
            val realm = Realm.getDefaultInstance()
            try {
                realm.executeTransaction { r ->
                    val task =
                        r.where(Task::class.java).equalTo("id", taskId).findFirst()
                            ?: throw WebApiException(404, "Task not found")
                    val item =
                        task.checklist?.firstOrNull { it.id == itemId }
                            ?: throw WebApiException(404, "Checklist item not found")
                    item.completed = completed
                }
            } finally {
                realm.close()
            }
            buildState()
        }

    fun createTask(request: WebCreateTaskRequest): WebState =
        synchronized(lock) {
            val type =
                TaskType.from(request.type?.trim()?.lowercase())
                    ?: throw WebApiException(400, "Expected task type: habit, daily, todo, or reward")
            val text = request.text?.trim().orEmpty()
            if (text.isEmpty()) throw WebApiException(400, "Task title is required")
            if (text.length > MAX_TITLE_LENGTH) throw WebApiException(400, "Task title is too long")
            val notes = request.notes?.trim()?.takeIf { it.isNotEmpty() }?.take(MAX_NOTES_LENGTH)
            val priority = normalizePriority(request.priority)
            val now = Date()

            val realm = Realm.getDefaultInstance()
            try {
                realm.executeTransaction { r ->
                    r.where(User::class.java).equalTo("id", OfflineData.USER_ID).findFirst()
                        ?: throw WebApiException(404, "User not found")
                    val task = Task()
                    task.id = UUID.randomUUID().toString()
                    task.ownerID = OfflineData.USER_ID
                    task.type = type
                    task.text = text
                    task.notes = notes
                    task.priority = priority
                    task.dateCreated = now
                    task.updatedAt = now
                    val lastPosition =
                        r
                            .where(Task::class.java)
                            .equalTo("ownerID", OfflineData.USER_ID)
                            .equalTo("typeValue", type.value)
                            .sort("position", Sort.DESCENDING)
                            .findFirst()
                            ?.position ?: -1
                    task.position = lastPosition + 1

                    when (type) {
                        TaskType.HABIT -> {
                            val up = request.up ?: true
                            val down = request.down ?: true
                            if (!up && !down) {
                                throw WebApiException(400, "A habit needs at least one scoring direction")
                            }
                            task.up = up
                            task.down = down
                            task.frequency =
                                when (request.frequency?.trim()?.lowercase()) {
                                    "weekly" -> Frequency.WEEKLY
                                    "monthly" -> Frequency.MONTHLY
                                    else -> Frequency.DAILY
                                }
                        }

                        TaskType.DAILY -> {
                            val frequency = parseFrequency(request.frequency, Frequency.DAILY)
                            task.frequency = frequency
                            task.everyX = (request.everyX ?: 1).coerceIn(1, 365)
                            task.startDate = request.startDate?.let { Date(it) } ?: now
                            task.repeat =
                                Days(
                                    m = request.repeat?.m ?: true,
                                    t = request.repeat?.t ?: true,
                                    w = request.repeat?.w ?: true,
                                    th = request.repeat?.th ?: true,
                                    f = request.repeat?.f ?: true,
                                    s = request.repeat?.s ?: true,
                                    su = request.repeat?.su ?: true,
                                )
                            if (frequency == Frequency.MONTHLY) {
                                val days = request.daysOfMonth?.filter { it in 1..31 }
                                if (!days.isNullOrEmpty()) task.setDaysOfMonth(days)
                                val weeks = request.weeksOfMonth?.filter { it in -1..4 }
                                if (!weeks.isNullOrEmpty()) task.setWeeksOfMonth(weeks)
                            }
                            task.isDue = TaskSchedule.isDue(task, LocalDate.now())
                        }

                        TaskType.TODO -> {
                            task.dueDate = request.dueDate?.let { Date(it) }
                        }

                        TaskType.REWARD -> {
                            val value = request.value ?: throw WebApiException(400, "Reward cost is required")
                            if (!value.isFinite() || value < 0.0) {
                                throw WebApiException(400, "Reward cost must be zero or more")
                            }
                            task.value = value
                        }
                    }
                    r.copyToRealm(task)
                }
            } finally {
                realm.close()
            }
            offlineData.refreshDailyState()
            buildState()
        }

    private fun parseFrequency(
        value: String?,
        default: Frequency,
    ): Frequency = Frequency.from(value?.trim()?.lowercase()) ?: default

    private fun normalizePriority(value: Double?): Float {
        val raw = value?.toFloat() ?: 1f
        return when {
            raw <= 0.1f -> 0.1f
            raw <= 1f -> 1f
            raw <= 1.5f -> 1.5f
            else -> 2f
        }
    }

    private fun calculateScore(
        user: User,
        task: Task,
        direction: TaskDirection,
    ): TaskDirectionData {
        // Mirrors OfflineData.scoreTask, evaluated against the live values in the transaction.
        if (task.type == TaskType.REWARD) {
            return uncheckedDirectionData(user).apply {
                gp = (user.stats?.gp ?: 0.0) + task.value
            }
        }
        return ScoreTaskLocallyInteractor.score(user, task, direction) ?: uncheckedDirectionData(user)
    }

    private fun uncheckedDirectionData(user: User): TaskDirectionData =
        TaskDirectionData().apply {
            hp = user.stats?.hp ?: 0.0
            exp = user.stats?.exp ?: 0.0
            gp = user.stats?.gp ?: 0.0
            mp = user.stats?.mp ?: 0.0
            lvl = user.stats?.lvl ?: 0
            delta = 0f
        }

    private fun buildState(): WebState {
        val user = offlineData.currentUser() ?: offlineData.user()
        val stats = user.stats
        val tasks = offlineData.storedTasks() ?: emptyList()
        return WebState(
            user =
                WebUser(
                    name = user.profile?.name?.takeIf { it.isNotBlank() } ?: "Emberkeep",
                    level = stats?.lvl ?: 1,
                    hp = stats?.hp ?: 0.0,
                    maxHp = stats?.maxHealth ?: 50,
                    exp = stats?.exp ?: 0.0,
                    toNextLevel = stats?.toNextLevel ?: 0,
                    gp = stats?.gp ?: 0.0,
                    mp = stats?.mp ?: 0.0,
                    maxMp = stats?.maxMP ?: 30,
                ),
            tasks = tasks.mapNotNull { it.toWebTask() },
            serverTime = System.currentTimeMillis(),
        )
    }

    private fun Task.toWebTask(): WebTask? {
        val taskId = id ?: return null
        return WebTask(
            id = taskId,
            type = type?.value ?: TaskType.TODO.value,
            text = text,
            notes = notes?.takeIf { it.isNotBlank() },
            completed = completed,
            value = value,
            priority = priority.toDouble(),
            streak = streak ?: 0,
            isDue = if (type == TaskType.DAILY) isDue else null,
            up = if (type == TaskType.HABIT) up else null,
            down = if (type == TaskType.HABIT) down else null,
            counterUp = counterUp ?: 0,
            counterDown = counterDown ?: 0,
            dueDate = dueDate?.time,
            frequency = frequency?.value,
            everyX = everyX,
            startDate = startDate?.time,
            repeat =
                repeat?.let {
                    WebRepeat(
                        m = it.m,
                        t = it.t,
                        w = it.w,
                        th = it.th,
                        f = it.f,
                        s = it.s,
                        su = it.su,
                    )
                },
            daysOfMonth = if (type == TaskType.DAILY) getDaysOfMonth() else null,
            weeksOfMonth = if (type == TaskType.DAILY) getWeeksOfMonth() else null,
            tags = tags?.mapNotNull { it.name } ?: emptyList(),
            checklist =
                checklist?.map { item ->
                    WebChecklistItem(
                        id = item.id,
                        text = item.text,
                        completed = item.completed,
                    )
                } ?: emptyList(),
        )
    }

    companion object {
        private const val MAX_TITLE_LENGTH = 500
        private const val MAX_NOTES_LENGTH = 4000
    }
}
