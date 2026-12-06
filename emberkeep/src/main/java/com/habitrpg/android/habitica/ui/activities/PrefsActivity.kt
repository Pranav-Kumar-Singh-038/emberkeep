package com.habitrpg.android.emberkeep.ui.activities

import android.os.Bundle
import android.view.ViewGroup
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceScreen
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.ui.fragments.preferences.PreferencesFragment
import com.habitrpg.android.emberkeep.ui.views.SnackbarActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PrefsActivity :
    BaseActivity(),
    PreferenceFragmentCompat.OnPreferenceStartScreenCallback,
    SnackbarActivity {
    override fun getLayoutResId(): Int = R.layout.activity_prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, PreferencesFragment())
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        if (supportFragmentManager.backStackEntryCount > 0) {
            onBackPressed()
            return true
        }
        return super.onSupportNavigateUp()
    }

    override fun onPreferenceStartScreen(
        preferenceFragment: PreferenceFragmentCompat,
        preferenceScreen: PreferenceScreen,
    ): Boolean = false

    override fun snackbarContainer(): ViewGroup = findViewById(R.id.snackbar_container)
}
