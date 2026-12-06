package com.habitrpg.android.emberkeep.ui.fragments.preferences

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import androidx.preference.ListPreference
import androidx.preference.Preference
import com.habitrpg.android.emberkeep.emberkeepBaseApplication
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.data.ContentRepository
import com.habitrpg.android.emberkeep.helpers.AppConfigManager
import com.habitrpg.android.emberkeep.helpers.SoundManager
import com.habitrpg.android.emberkeep.helpers.TaskAlarmManager
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.android.emberkeep.prefs.TimePreference
import com.habitrpg.android.emberkeep.ui.activities.MainActivity
import com.habitrpg.android.emberkeep.ui.activities.PrefsActivity
import com.habitrpg.android.emberkeep.ui.views.emberkeepSnackbar
import com.habitrpg.android.emberkeep.ui.views.SnackbarActivity
import com.habitrpg.android.emberkeep.ui.views.dialogs.emberkeepAlertDialog
import com.habitrpg.android.emberkeep.widget.glance.work.WidgetRefreshWorker
import com.habitrpg.common.emberkeep.helpers.LanguageHelper
import com.habitrpg.common.emberkeep.helpers.launchCatching
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.MainScope
import javax.inject.Inject

@AndroidEntryPoint
class PreferencesFragment :
    BasePreferencesFragment(),
    SharedPreferences.OnSharedPreferenceChangeListener {
    @Inject
    lateinit var contentRepository: ContentRepository

    @Inject
    lateinit var soundManager: SoundManager

    @Inject
    lateinit var configManager: AppConfigManager

    private var timePreference: TimePreference? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        listView.itemAnimator = null
    }

    override fun onDestroy() {
        contentRepository.close()
        super.onDestroy()
    }

    override fun setupPreferences() {
        timePreference = findPreference("reminder_time") as? TimePreference
        val useReminder = preferenceManager.sharedPreferences?.getBoolean("use_reminder", false)
        timePreference?.isEnabled = useReminder ?: false
        timePreference?.let { updatePreferenceEnabledView(it) }

        val weekdayPreference = findPreference("FirstDayOfTheWeek") as? ListPreference
        weekdayPreference?.summary = weekdayPreference.entry

        val themePreference = findPreference("theme_name") as? ListPreference
        themePreference?.summary = themePreference.entry ?: "Default"
        val themeModePreference = findPreference("theme_mode") as? ListPreference
        themeModePreference?.summary = themeModePreference.entry ?: "Follow System"

        val launchScreenPreference = findPreference("launch_screen") as? ListPreference
        launchScreenPreference?.summary = launchScreenPreference.entry ?: "Habits"

        val taskDisplayPreference = findPreference("task_display") as? ListPreference
        if (configManager.enableTaskDisplayMode()) {
            taskDisplayPreference?.isVisible = true
            taskDisplayPreference?.summary = taskDisplayPreference.entry
        } else {
            taskDisplayPreference?.isVisible = false
        }
    }

    private fun updatePreferenceEnabledView(preference: Preference) {
        val isEnabled = preference.isEnabled
        preference.layoutResource =
            if (isEnabled) R.layout.preference_child_summary else R.layout.preference_child_summary_disabled
    }

    override fun onResume() {
        super.onResume()
        preferenceManager.sharedPreferences?.registerOnSharedPreferenceChangeListener(this)
    }

    override fun onPause() {
        preferenceManager.sharedPreferences?.unregisterOnSharedPreferenceChangeListener(this)
        super.onPause()
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        when (preference.key) {
            "reload_content" -> {
                (activity as? SnackbarActivity)?.showSnackbar(
                    content = context?.getString(R.string.reloading_content),
                )
                reloadContent(true)
            }

            "clear_database" -> {
                context?.let { context ->
                    emberkeepBaseApplication.deleteDatabase(context)
                    lifecycleScope.launchCatching {
                        userRepository.retrieveUser(true, forced = true)
                        (activity as? SnackbarActivity)?.showSnackbar(
                            content = context.getString(R.string.cleared_cache),
                            displayType = emberkeepSnackbar.SnackbarDisplayType.SUCCESS,
                        )
                        reloadContent(true)
                    }
                }
            }
        }
        return super.onPreferenceTreeClick(preference)
    }

    private fun reloadContent(withConfirmation: Boolean) {
        lifecycleScope.launchCatching {
            contentRepository.retrieveContent(true)
            contentRepository.retrieveWorldState(true)
            userRepository.retrieveUser(true, true)
            if (withConfirmation) {
                (activity as? SnackbarActivity)?.showSnackbar(
                    content = context?.getString(R.string.reloaded_content),
                    displayType = emberkeepSnackbar.SnackbarDisplayType.SUCCESS,
                )
            }
        }
    }

    override fun onSharedPreferenceChanged(
        sharedPreferences: SharedPreferences,
        key: String?,
    ) {
        when (key) {
            "use_reminder" -> {
                val useReminder = sharedPreferences.getBoolean(key, false)
                timePreference?.isEnabled = useReminder
                timePreference?.let { updatePreferenceEnabledView(it) }
                if (useReminder) {
                    TaskAlarmManager.scheduleDailyReminder(context)
                } else {
                    TaskAlarmManager.removeDailyReminder(context)
                }
            }

            "reminder_time" -> {
                TaskAlarmManager.removeDailyReminder(context)
                TaskAlarmManager.scheduleDailyReminder(context)
            }

            "cds_time" -> {
                val timeval = sharedPreferences.getString("cds_time", "0") ?: "0"
                val hour = Integer.parseInt(timeval)
                lifecycleScope.launchCatching {
                    userRepository.changeCustomDayStart(hour)
                }
                val preference = findPreference<ListPreference>(key)
                preference?.summary = preference.entry
            }

            "language" -> {
                val selectedLanguage = sharedPreferences.getString(key, "en") ?: "en"
                val languageHelper = LanguageHelper(selectedLanguage)

                if (user?.preferences?.language != languageHelper.languageCode) {
                    MainScope().launchCatching {
                        userRepository.updateLanguage(languageHelper.languageCode ?: "en")
                    }
                }

                val appContext = requireContext().applicationContext
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(LanguageHelper.getLanguageTag(selectedLanguage)),
                )
                WidgetRefreshWorker.enqueueOneTime(appContext)

                val intent = Intent(activity, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }

            "audioTheme" -> {
                val newAudioTheme = sharedPreferences.getString(key, "off")
                if (newAudioTheme != null) {
                    lifecycleScope.launchCatching {
                        userRepository.updateUser("preferences.sound", newAudioTheme)
                    }
                    soundManager.soundTheme = newAudioTheme
                    soundManager.preloadAllFiles()
                }
            }

            "theme_name" -> {
                val activity = activity as? PrefsActivity ?: return
                activity.reload()
            }

            "theme_mode" -> {
                val activity = activity as? PrefsActivity ?: return
                activity.reload()
            }

            "task_display" -> {
                val preference = findPreference<ListPreference>(key)
                preference?.summary = preference.entry
            }

            "FirstDayOfTheWeek" -> {
                val preference = findPreference<ListPreference>(key)
                preference?.summary = preference.entry
            }

            "launch_screen" -> {
                val preference = findPreference<ListPreference>(key)
                preference?.summary = preference.entry ?: "Habits"
            }
        }
    }

    override fun onDisplayPreferenceDialog(preference: Preference) {
        if (preference is TimePreference) {
            if (parentFragmentManager.findFragmentByTag(TimePreferenceDialogFragment.TAG) == null) {
                TimePreferenceDialogFragment
                    .newInstance(this, preference.key)
                    .show(parentFragmentManager, TimePreferenceDialogFragment.TAG)
            }
        } else {
            super.onDisplayPreferenceDialog(preference)
        }
    }

    override fun setUser(user: User?) {
        super.setUser(user)

        val themePreference = findPreference("theme_name") as? ListPreference
        if (themePreference?.value == "Default") themePreference.value = "purple"

        val themeModePreference = findPreference("theme_mode") as? ListPreference
        if (themeModePreference?.value == "Follow System") themeModePreference.value = "system"

        val cdsTimePreference = findPreference("cds_time") as? ListPreference
        cdsTimePreference?.value = user?.preferences?.dayStart.toString()
        cdsTimePreference?.summary = cdsTimePreference.entry
        val languagePreference = findPreference("language") as? ListPreference
        val savedLanguage = preferenceManager.sharedPreferences?.getString("language", null)
        languagePreference?.value = savedLanguage ?: user?.preferences?.language
        languagePreference?.summary = languagePreference.entry
        val audioThemePreference = findPreference("audioTheme") as? ListPreference
        audioThemePreference?.value = user?.preferences?.sound
        audioThemePreference?.summary = audioThemePreference.entry

        val launchScreenPreference = findPreference<ListPreference>("launch_screen")
        if (launchScreenPreference?.value == "habits") {
            launchScreenPreference.value = "/user/tasks/habits"
        }
    }
}
