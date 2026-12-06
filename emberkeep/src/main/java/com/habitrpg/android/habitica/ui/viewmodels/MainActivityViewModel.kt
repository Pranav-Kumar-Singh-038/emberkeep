package com.habitrpg.android.emberkeep.ui.viewmodels

import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.api.MaintenanceApiService
import com.habitrpg.android.emberkeep.data.ContentRepository
import com.habitrpg.android.emberkeep.data.InventoryRepository
import com.habitrpg.android.emberkeep.data.TaskRepository
import com.habitrpg.android.emberkeep.data.UserRepository
import com.habitrpg.android.emberkeep.helpers.AnalyticsManager
import com.habitrpg.android.emberkeep.helpers.TaskAlarmManager
import com.habitrpg.android.emberkeep.helpers.notifications.PushNotificationManager
import com.habitrpg.android.emberkeep.models.TutorialStep
import com.habitrpg.android.emberkeep.models.inventory.Egg
import com.habitrpg.android.emberkeep.ui.TutorialView
import com.habitrpg.common.emberkeep.api.HostConfig
import com.habitrpg.common.emberkeep.helpers.ExceptionHandler
import com.habitrpg.common.emberkeep.helpers.launchCatching
import com.habitrpg.shared.emberkeep.models.responses.MaintenanceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel
    @Inject
    constructor(
        userRepository: UserRepository,
        userViewModel: MainUserViewModel,
        val hostConfig: HostConfig,
        val pushNotificationManager: PushNotificationManager,
        val sharedPreferences: SharedPreferences,
        val contentRepository: ContentRepository,
        val taskRepository: TaskRepository,
        val inventoryRepository: InventoryRepository,
        val taskAlarmManager: TaskAlarmManager,
        val maintenanceService: MaintenanceApiService,
        private val analytics: AnalyticsManager,
    ) : BaseViewModel(userRepository, userViewModel),
        TutorialView.OnTutorialReaction {
        val isAuthenticated: Boolean
            get() = hostConfig.hasAuthentication()
        val launchScreen: String?
            get() = sharedPreferences.getString("launch_screen", "")
        var preferenceLanguage: String?
            get() = sharedPreferences.getString("language", "en")
            set(value) {
                sharedPreferences.edit {
                    putString("language", value)
                }
            }
        var requestNotificationPermission = MutableLiveData(false)

        val canShowTeamPlanHeader = mutableStateOf(false)

        override fun onCleared() {
            taskRepository.close()
            inventoryRepository.close()
            contentRepository.close()
            super.onCleared()
        }

        fun onCreate() {
            try {
                viewModelScope.launch(ExceptionHandler.coroutine()) {
                    taskAlarmManager.scheduleAllSavedAlarms(
                        sharedPreferences.getBoolean(
                            "preventDailyReminder",
                            false,
                        ),
                    )
                }
            } catch (e: Exception) {
                analytics.logException(e)
            }
        }

        fun onResume() {
            // Track when the app was last opened, so that we can use this to send out special reminders after a week of inactivity
            sharedPreferences.edit {
                putLong("lastAppLaunch", Date().time)
                putBoolean("preventDailyReminder", false)
            }
        }

        fun retrieveUser(forced: Boolean = false) {
            viewModelScope.launch(ExceptionHandler.coroutine()) {
                if (!hostConfig.isInitialized) {
                    hostConfig.awaitReady()
                }
                if (!hostConfig.hasAuthentication()) return@launch
                contentRepository.retrieveWorldState()
                // Emberkeep is fully offline, so there is no push-notification registration.
                userRepository.retrieveUser(true, forced)
                inventoryRepository.retrieveInAppRewards()
                contentRepository.retrieveContent()
            }
            viewModelScope.launchCatching {
                if (!hostConfig.isInitialized) {
                    hostConfig.awaitReady()
                }
                if (!hostConfig.hasAuthentication()) return@launchCatching
                userRepository.retrieveTeamPlans()
            }
        }

        fun updateAllowPushNotifications(allowPushNotifications: Boolean) {
            sharedPreferences.getBoolean("usePushNotifications", true)
            sharedPreferences.edit {
                putBoolean("usePushNotifications", allowPushNotifications)
            }
        }

        override fun onTutorialCompleted(step: TutorialStep) {
            updateUser("flags.tutorial." + step.tutorialGroup + "." + step.identifier, true)
        }

        override fun onTutorialDeferred(step: TutorialStep) {
            taskRepository.modify(step) { it.displayedOn = Date() }
        }

        fun ifNeedsMaintenance(onResult: ((MaintenanceResponse) -> Unit)) {
            // Offline builds do not check the remote maintenance endpoint.
        }

        fun getToolbarTitle(
            id: Int,
            label: CharSequence?,
            eggType: String?,
            onSuccess: ((CharSequence?) -> Unit),
        ) {
            if (id == R.id.petDetailRecyclerFragment || id == R.id.mountDetailRecyclerFragment) {
                viewModelScope.launchCatching {
                    val item = inventoryRepository.getItem("egg", eggType ?: "").firstOrNull()
                    onSuccess(
                        if (id == R.id.petDetailRecyclerFragment) {
                            (item as? Egg)?.text
                        } else {
                            (item as? Egg)?.mountText
                        },
                    )
                }
            } else {
                onSuccess(
                    if (id == R.id.promoInfoFragment) {
                        ""
                    } else if (label.isNullOrEmpty() && user.value?.isValid == true) {
                        user.value?.profile?.name
                    } else {
                        label ?: ""
                    },
                )
            }
        }
    }
