package com.habitrpg.android.emberkeep.data.implementation

import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.TagRepository
import com.habitrpg.android.emberkeep.data.TaskRepository
import com.habitrpg.android.emberkeep.data.local.TaskLocalRepository
import com.habitrpg.android.emberkeep.helpers.AppConfigManager
import com.habitrpg.android.emberkeep.helpers.TaskSchedule
import com.habitrpg.android.emberkeep.interactors.ScoreTaskLocallyInteractor
import com.habitrpg.android.emberkeep.models.BaseMainObject
import com.habitrpg.android.emberkeep.models.responses.BulkTaskScoringData
import com.habitrpg.android.emberkeep.models.tasks.ChecklistItem
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.models.tasks.TaskList
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.android.emberkeep.modules.AuthenticationHandler
import com.habitrpg.common.emberkeep.helpers.launchCatching
import com.habitrpg.shared.emberkeep.models.responses.TaskDirection
import com.habitrpg.shared.emberkeep.models.responses.TaskScoringResult
import com.habitrpg.shared.emberkeep.models.tasks.TaskType
import com.habitrpg.shared.emberkeep.models.tasks.TasksOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

@ExperimentalCoroutinesApi
class TaskRepositoryImpl(
    localRepository: TaskLocalRepository,
    apiClient: ApiClient,
    authenticationHandler: AuthenticationHandler,
    val appConfigManager: AppConfigManager,
    private val tagRepository: TagRepository,
) : BaseRepositoryImpl<TaskLocalRepository>(localRepository, apiClient, authenticationHandler),
    TaskRepository {
    private var lastTaskAction: Long = 0

    init {
        // Older builds could persist isSaving = true when an offline save completed,
        // which left the sync spinner visible forever. Reset that transient UI flag.
        localRepository.clearStaleSavingFlags()
    }

    private suspend fun resolveTagReferences(tasks: Collection<Task>) {
        val hasUnresolvedTags = tasks.any { task -> task.tags?.any { it.name.isEmpty() } == true }
        if (!hasUnresolvedTags) return
        val knownTags = tagRepository.getTags(currentUserID).firstOrNull() ?: return
        for (task in tasks) {
            val taskTags = task.tags ?: continue
            val resolved = taskTags.mapNotNull { tag -> if (tag.name.isEmpty()) knownTags.firstOrNull { it.id == tag.id } else tag }
            taskTags.clear()
            taskTags.addAll(resolved)
        }
    }

    override fun getTasks(
        taskType: TaskType,
        userID: String?,
        includedGroupIDs: Array<String>,
    ): Flow<List<Task>> =
        this.localRepository.getTasks(
            taskType,
            userID ?: authenticationHandler.currentUserID ?: "",
            includedGroupIDs,
        )

    override suspend fun saveTasks(
        userId: String,
        order: TasksOrder,
        tasks: TaskList,
    ) {
        resolveTagReferences(tasks.tasks.values)
        localRepository.saveTasks(userId, order, tasks)
    }

    override suspend fun retrieveTasks(
        userId: String,
        tasksOrder: TasksOrder,
    ): TaskList? {
        val tasks = apiClient.getTasks() ?: return null
        resolveTagReferences(tasks.tasks.values)
        this.localRepository.saveTasks(userId, tasksOrder, tasks)
        return tasks
    }

    override suspend fun retrieveCompletedTodos(userId: String?): TaskList? {
        val taskList = this.apiClient.getTasks("completedTodos") ?: return null
        val tasks = taskList.tasks
        resolveTagReferences(tasks.values)
        this.localRepository.saveCompletedTodos(
            userId ?: authenticationHandler.currentUserID ?: "",
            tasks.values,
        )
        return taskList
    }

    override suspend fun retrieveTasks(
        userId: String,
        tasksOrder: TasksOrder,
        dueDate: Date,
    ): TaskList? {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZZZZZ", Locale.US)
        val taskList = this.apiClient.getTasks("dailys", formatter.format(dueDate)) ?: return null
        resolveTagReferences(taskList.tasks.values)
        this.localRepository.saveTasks(userId, tasksOrder, taskList)
        return taskList
    }

    @Suppress("ReturnCount")
    override suspend fun taskChecked(
        user: User?,
        task: Task,
        up: Boolean,
        force: Boolean,
        notifyFunc: ((TaskScoringResult) -> Unit)?,
    ): TaskScoringResult? {
        val localData =
            if (user != null && appConfigManager.enableLocalTaskScoring()) {
                ScoreTaskLocallyInteractor.score(
                    user,
                    task,
                    if (up) TaskDirection.UP else TaskDirection.DOWN,
                )
            } else {
                null
            }
        if (user != null && localData != null) {
            val stats = user.stats
            val result = TaskScoringResult(localData, stats)
            notifyFunc?.invoke(result)

            localRepository.handleTaskResponse(user, localData, task, up, 0f)
        }
        val now = Date().time
        val id = task.id
        if ((lastTaskAction > now - 500 && !force) || id == null) {
            return null
        }

        lastTaskAction = now
        val res =
            this.apiClient.postTaskDirection(
                id,
                (if (up) TaskDirection.UP else TaskDirection.DOWN).text,
            ) ?: return null
        // There are cases where the user object is not set correctly. So the app refetches it as a fallback
        val thisUser =
            user ?: localRepository.getUser(authenticationHandler.currentUserID ?: "").firstOrNull()
                ?: return null
        // save local task changes

        if (res.lvl == 0) {
            // Team tasks that require approval have weird data that we should just ignore.
            return TaskScoringResult()
        }
        val result = TaskScoringResult(res, thisUser.stats)
        if (localData == null) {
            notifyFunc?.invoke(result)
        }
        localRepository.handleTaskResponse(thisUser, res, task, up, localData?.delta ?: 0f)
        return result
    }

    override suspend fun bulkScoreTasks(data: List<Map<String, String>>): BulkTaskScoringData? = apiClient.bulkScoreTasks(data)

    override suspend fun markTaskNeedsWork(
        task: Task,
        userID: String,
    ) {
        val savedTask = apiClient.markTaskNeedsWork(task.id ?: "", userID)
        if (savedTask != null) {
            savedTask.id = task.id
            savedTask.position = task.position
            savedTask.group?.assignedUsersDetail?.firstOrNull { it.assignedUserID == userID }?.let {
                it.completed = false
                it.completedDate = null
            }
            localRepository.save(savedTask)
        }
    }

    override suspend fun taskChecked(
        user: User?,
        taskId: String,
        up: Boolean,
        force: Boolean,
        notifyFunc: ((TaskScoringResult) -> Unit)?,
    ): TaskScoringResult? {
        val task = localRepository.getTask(taskId).firstOrNull() ?: return null
        return taskChecked(user, task, up, force, notifyFunc)
    }

    override suspend fun scoreChecklistItem(
        taskId: String,
        itemId: String,
    ): Task? {
        val task = apiClient.scoreChecklistItem(taskId, itemId)
        val updatedItem: ChecklistItem? = task?.checklist?.lastOrNull { itemId == it.id }
        if (updatedItem != null) {
            localRepository.save(updatedItem)
        }
        return task
    }

    override fun getTask(taskId: String) = localRepository.getTask(taskId)

    override fun getTaskCopy(taskId: String) = localRepository.getTaskCopy(taskId)

    override suspend fun createTask(
        task: Task,
        force: Boolean,
    ): Task? {
        val now = Date().time
        if (lastTaskAction > now - 500 && !force) {
            return null
        }
        lastTaskAction = now

        task.isSaving = true
        task.isCreating = true
        task.hasErrored = false
        task.ownerID =
            if (task.isGroupTask) {
                task.group?.groupID ?: ""
            } else {
                authenticationHandler.currentUserID ?: ""
            }
        if (task.id == null) {
            task.id = UUID.randomUUID().toString()
        }
        updateDailyDueState(task)
        localRepository.save(task)

        val savedTask =
            if (task.isGroupTask) {
                apiClient.createGroupTask(task.group?.groupID ?: "", task)
            } else {
                apiClient.createTask(task)
            }
        savedTask?.dateCreated = Date()
        if (savedTask != null) {
            savedTask.tags = task.tags
            savedTask.isSaving = false
            savedTask.isCreating = false
            savedTask.hasErrored = false
            updateDailyDueState(savedTask)
            localRepository.save(savedTask)
        } else {
            task.hasErrored = true
            task.isSaving = false
            localRepository.save(task)
        }
        return savedTask
    }

    @Suppress("ReturnCount")
    override suspend fun updateTask(
        task: Task,
        force: Boolean,
    ): Task? {
        val now = Date().time
        if ((lastTaskAction > now - 500 && !force) || !task.isValid) {
            return task
        }
        lastTaskAction = now
        val id = task.id ?: return task
        val unmanagedTask = localRepository.getUnmanagedCopy(task)
        unmanagedTask.isSaving = true
        unmanagedTask.hasErrored = false
        updateDailyDueState(unmanagedTask)
        localRepository.save(unmanagedTask)
        val savedTask = apiClient.updateTask(id, unmanagedTask)
        savedTask?.position = task.position
        savedTask?.id = task.id
        savedTask?.ownerID = task.ownerID
        if (savedTask != null) {
            savedTask.tags = task.tags
            savedTask.isSaving = false
            savedTask.hasErrored = false
            updateDailyDueState(savedTask)
            localRepository.save(savedTask)
        } else {
            unmanagedTask.hasErrored = true
            unmanagedTask.isSaving = false
            localRepository.save(unmanagedTask)
        }
        return savedTask
    }

    override suspend fun deleteTask(taskId: String): Void? {
        apiClient.deleteTask(taskId)
        localRepository.deleteTask(taskId)
        return null
    }

    override fun saveTask(task: Task) {
        updateDailyDueState(task)
        localRepository.save(task)
    }

    private fun updateDailyDueState(task: Task) {
        if (task.type == TaskType.DAILY) {
            task.isDue = TaskSchedule.isDue(task, LocalDate.now())
        }
    }

    override suspend fun createTasks(newTasks: List<Task>) = apiClient.createTasks(newTasks)

    override fun markTaskCompleted(
        taskId: String,
        isCompleted: Boolean,
    ) {
        localRepository.markTaskCompleted(taskId, isCompleted)
    }

    override fun <T : BaseMainObject> modify(
        obj: T,
        transaction: (T) -> Unit,
    ) {
        localRepository.modify(obj, transaction)
    }

    override fun swapTaskPosition(
        firstPosition: Int,
        secondPosition: Int,
    ) {
        localRepository.swapTaskPosition(firstPosition, secondPosition)
    }

    override suspend fun updateTaskPosition(
        taskType: TaskType,
        taskID: String,
        newPosition: Int,
    ): List<String>? {
        val task = getTask(taskID).firstOrNull()
        val positions =
            if (task?.isGroupTask == true) {
                apiClient.postGroupTaskNewPosition(taskID, newPosition)
            } else {
                apiClient.postTaskNewPosition(taskID, newPosition)
            } ?: return null
        localRepository.updateTaskPositions(positions)
        return positions
    }

    override fun getUnmanagedTask(taskid: String) = getTask(taskid).map { localRepository.getUnmanagedCopy(it) }

    override fun updateTaskInBackground(
        task: Task,
        assignChanges: Map<String, MutableList<String>>,
        onComplete: (suspend () -> Unit)?,
    ) {
        MainScope().launchCatching {
            val updatedTask = updateTask(task) ?: return@launchCatching
            handleAssignmentChanges(updatedTask, assignChanges)
            awaitTaskPersisted(updatedTask)
            onComplete?.invoke()
        }
    }

    override fun createTaskInBackground(
        task: Task,
        assignChanges: Map<String, MutableList<String>>,
        onComplete: (suspend () -> Unit)?,
    ) {
        MainScope().launchCatching {
            val createdTask = createTask(task) ?: return@launchCatching
            handleAssignmentChanges(createdTask, assignChanges)
            awaitTaskPersisted(createdTask)
            onComplete?.invoke()
        }
    }

    private suspend fun awaitTaskPersisted(task: Task) {
        val id = task.id ?: return
        withTimeoutOrNull(3.seconds) {
            localRepository.getTasks(task.ownerID).first { tasks -> tasks.any { it.id == id } }
        }
    }

    private suspend fun handleAssignmentChanges(
        task: Task,
        assignChanges: Map<String, MutableList<String>>,
    ) {
        val taskID = task.id ?: return
        assignChanges["assign"]?.let { assignments ->
            if (assignments.isEmpty()) return@let
            val savedTask = apiClient.assignToTask(taskID, assignments) ?: return@let
            savedTask.id = task.id
            savedTask.ownerID = task.ownerID
            savedTask.position = task.position
            localRepository.save(savedTask)
        }

        assignChanges["unassign"]?.let { unassignments ->
            var savedTask: Task? = null
            for (unassignment in unassignments) {
                savedTask = apiClient.unassignFromTask(taskID, unassignment)
            }
            if (savedTask != null) {
                savedTask.id = task.id
                savedTask.position = task.position
                savedTask.ownerID = task.ownerID
                localRepository.save(savedTask)
            }
        }
    }

    override fun getTaskCopies(): Flow<List<Task>> =
        authenticationHandler.userIDFlow
            .flatMapLatest {
                localRepository.getTasks(it)
            }.map { localRepository.getUnmanagedCopy(it) }

    override fun getTaskCopies(tasks: List<Task>): List<Task> = localRepository.getUnmanagedCopy(tasks)

    override suspend fun retrieveDailiesFromDate(date: Date): TaskList? {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZZZZZ", Locale.US)
        val taskList = apiClient.getTasks("dailys", formatter.format(date)) ?: return null
        resolveTagReferences(taskList.tasks.values)
        return taskList
    }

    override suspend fun syncErroredTasks(): List<Task>? {
        val tasks = localRepository.getErroredTasks(currentUserID).firstOrNull()
        return tasks?.map { localRepository.getUnmanagedCopy(it) }?.mapNotNull {
            if (it.isCreating) {
                createTask(it, true)
            } else {
                updateTask(it, true)
            }
        }
    }

    override suspend fun unlinkAllTasks(
        challengeID: String?,
        keepOption: String,
    ): Void? = apiClient.unlinkAllTasks(challengeID, keepOption)

    override fun getTasksForChallenge(challengeID: String?): Flow<List<Task>> =
        localRepository.getTasksForChallenge(challengeID, currentUserID)
}
