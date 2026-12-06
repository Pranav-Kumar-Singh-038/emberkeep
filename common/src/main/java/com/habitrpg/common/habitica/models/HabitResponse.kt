package com.habitrpg.common.emberkeep.models

class HabitResponse<T> {
    var data: T? = null
    var notifications: List<Notification>? = null
    var success: Boolean? = null
    var message: String? = null
    var statusCode: Int? = null
}
