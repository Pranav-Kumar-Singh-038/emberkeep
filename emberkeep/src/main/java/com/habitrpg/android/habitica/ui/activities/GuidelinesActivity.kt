package com.habitrpg.android.emberkeep.ui.activities

import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import com.habitrpg.android.emberkeep.R
import com.habitrpg.common.emberkeep.helpers.setMarkdown
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GuidelinesActivity : BaseActivity() {
    override fun getLayoutResId(): Int = R.layout.activity_guidelines

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Emberkeep is offline, so show the bundled guidelines text instead of fetching it.
        findViewById<TextView>(R.id.text_view).setMarkdown(getString(R.string.guidelines_description))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
}
