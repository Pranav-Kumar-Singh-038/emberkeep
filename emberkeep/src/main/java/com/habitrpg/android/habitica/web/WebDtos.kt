package com.habitrpg.android.emberkeep.web

data class WebState(
    val user: WebUser,
    val tasks: List<WebTask>,
    val serverTime: Long,
)

data class WebUser(
    val name: String,
    val level: Int,
    val hp: Double,
    val maxHp: Int,
    val exp: Double,
    val toNextLevel: Int,
    val gp: Double,
    val mp: Double,
    val maxMp: Int,
)

data class WebTask(
    val id: String,
    val type: String,
    val text: String,
    val notes: String?,
    val completed: Boolean,
    val value: Double,
    val priority: Double,
    val streak: Int,
    val isDue: Boolean?,
    val up: Boolean?,
    val down: Boolean?,
    val counterUp: Int,
    val counterDown: Int,
    val dueDate: Long?,
    val frequency: String?,
    val everyX: Int?,
    val startDate: Long?,
    val repeat: WebRepeat?,
    val daysOfMonth: List<Int>?,
    val weeksOfMonth: List<Int>?,
    val tags: List<String>,
    val checklist: List<WebChecklistItem>,
)

data class WebRepeat(
    val m: Boolean? = null,
    val t: Boolean? = null,
    val w: Boolean? = null,
    val th: Boolean? = null,
    val f: Boolean? = null,
    val s: Boolean? = null,
    val su: Boolean? = null,
)

data class WebCreateTaskRequest(
    val type: String? = null,
    val text: String? = null,
    val notes: String? = null,
    val priority: Double? = null,
    val up: Boolean? = null,
    val down: Boolean? = null,
    val frequency: String? = null,
    val everyX: Int? = null,
    val startDate: Long? = null,
    val repeat: WebRepeat? = null,
    val daysOfMonth: List<Int>? = null,
    val weeksOfMonth: List<Int>? = null,
    val dueDate: Long? = null,
    val value: Double? = null,
)

data class WebChecklistItem(
    val id: String?,
    val text: String?,
    val completed: Boolean,
)

class WebApiException(
    val statusCode: Int,
    message: String,
) : Exception(message)
