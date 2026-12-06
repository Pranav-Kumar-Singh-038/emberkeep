package com.habitrpg.wearos.emberkeep

import android.app.Application
import android.content.Intent
import com.habitrpg.common.emberkeep.extensions.setupCoil
import com.habitrpg.common.emberkeep.helpers.MarkdownParser
import com.habitrpg.wearos.emberkeep.data.repositories.TaskRepository
import com.habitrpg.wearos.emberkeep.data.repositories.UserRepository
import com.habitrpg.wearos.emberkeep.helpers.Analytics
import com.habitrpg.wearos.emberkeep.ui.activities.BaseActivity
import com.habitrpg.wearos.emberkeep.ui.activities.FaintActivity
import com.habitrpg.wearos.emberkeep.ui.activities.LoginActivity
import com.habitrpg.wearos.emberkeep.ui.activities.MainActivity
import com.habitrpg.wearos.emberkeep.ui.activities.RYAActivity
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltAndroidApp
class MainApplication : Application() {
    @Inject lateinit var userRepository: UserRepository

    @Inject lateinit var taskRepository: TaskRepository

    override fun onCreate() {
        super.onCreate()
        MarkdownParser.setup(this)
        setupCoil()
        Analytics.initialize()

        MainScope().launch {
            userRepository
                .getUser()
                .onEach {
                    Analytics.setUserID(if (userRepository.hasAuthentication) userRepository.userID else null)
                    Analytics.setAnalyticsConsent(it?.preferences?.analyticsConsent)
                }.filterNotNull()
                .onEach {
                    if (it.isDead && BaseActivity.currentActivityClassName == MainActivity::class.java.name) {
                        val intent = Intent(this@MainApplication, FaintActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    } else if (it.needsCron &&
                        BaseActivity.currentActivityClassName != RYAActivity::class.java.name &&
                        BaseActivity.currentActivityClassName != LoginActivity::class.java.name
                    ) {
                        val intent = Intent(this@MainApplication, RYAActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    }
                    delay(1.seconds)
                }.collect()
        }
    }
}
