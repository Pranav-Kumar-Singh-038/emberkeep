package com.habitrpg.android.emberkeep.widget.glance.data

import android.content.Context
import com.habitrpg.android.emberkeep.data.TaskRepository
import com.habitrpg.android.emberkeep.data.UserRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun userRepository(): UserRepository

    fun taskRepository(): TaskRepository
}

fun widgetEntryPoint(context: Context): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
