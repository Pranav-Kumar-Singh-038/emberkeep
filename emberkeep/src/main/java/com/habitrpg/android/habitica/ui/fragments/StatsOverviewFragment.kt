package com.habitrpg.android.emberkeep.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.FragmentStatsOverviewBinding
import com.habitrpg.android.emberkeep.extensions.addCancelButton
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.android.emberkeep.ui.helpers.KeyboardUtil
import com.habitrpg.android.emberkeep.ui.viewmodels.MainUserViewModel
import com.habitrpg.android.emberkeep.ui.views.ValidatingEditText
import com.habitrpg.android.emberkeep.ui.views.dialogs.emberkeepAlertDialog
import com.habitrpg.common.emberkeep.extensions.dpToPx
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.helpers.NumberAbbreviator
import com.habitrpg.common.emberkeep.helpers.launchCatching
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class StatsOverviewFragment : BaseMainFragment<FragmentStatsOverviewBinding>() {
    @Inject
    lateinit var userViewModel: MainUserViewModel

    override var binding: FragmentStatsOverviewBinding? = null

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentStatsOverviewBinding = FragmentStatsOverviewBinding.inflate(inflater, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding?.editDisplayNameButton?.setOnClickListener {
            showEditDisplayNameDialog()
        }

        userViewModel.user.observe(viewLifecycleOwner) { user ->
            updateUi(user)
        }
    }

    private fun updateUi(user: User?) {
        val stats = user?.stats
        val displayName =
            user?.profile?.name?.takeIf { it.isNotBlank() }
                ?: user?.username?.takeIf { it.isNotBlank() }
        binding?.displayName?.text = displayName ?: getString(R.string.not_set)
        binding?.levelValue?.text = getString(R.string.level_unabbreviated, stats?.lvl ?: 0)

        val experience = stats?.exp ?: 0.0
        val experienceToNextLevel = (stats?.toNextLevel ?: 0).coerceAtLeast(0)
        binding?.experienceValue?.text =
            getString(
                R.string.stats_overview_experience_value,
                experience.toInt(),
                experienceToNextLevel,
            )
        binding?.experienceProgress?.apply {
            max = experienceToNextLevel.coerceAtLeast(1)
            progress = experience.toInt().coerceIn(0, max)
        }

        val gold = stats?.gp ?: 0.0
        binding?.goldValue?.text =
            NumberAbbreviator.abbreviate(
                context,
                gold,
                numberOfDecimals = 0,
                minForAbbrevation = 1000,
            )
    }

    private fun showEditDisplayNameDialog() {
        val context = context ?: return
        val view = context.layoutInflater.inflate(R.layout.dialog_edittext, null)
        val editText = view.findViewById<ValidatingEditText>(R.id.edit_text)
        editText.text = userViewModel.user.value?.profile?.name
        editText.hint = getString(R.string.display_name)
        editText.validator = { value ->
            val trimmed = value?.trim().orEmpty()
            trimmed.isNotEmpty() && trimmed.length <= 30
        }
        editText.errorText = getString(R.string.display_name_length_error)

        val dialog = emberkeepAlertDialog(context)
        dialog.setTitle(R.string.change_display_name)
        dialog.addButton(R.string.save, true, autoDismiss = false) { _, _ ->
            KeyboardUtil.dismissKeyboard(activity)
            editText.showErrorIfNecessary()
            if (!editText.isValid) return@addButton
            val newDisplayName = editText.text?.trim().orEmpty()
            viewLifecycleOwner.lifecycleScope.launchCatching {
                userRepository.updateUser("profile.name", newDisplayName)
            }
            dialog.dismiss()
        }
        dialog.addCancelButton()
        dialog.setAdditionalContentView(view)
        dialog.setAdditionalContentSidePadding(12.dpToPx(context))
        dialog.scrollView.isScrollable = false
        dialog.show()
    }
}
