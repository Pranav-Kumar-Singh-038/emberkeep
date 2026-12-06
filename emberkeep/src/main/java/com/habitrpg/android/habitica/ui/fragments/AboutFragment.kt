package com.habitrpg.android.emberkeep.ui.fragments

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.FragmentAboutBinding
import com.habitrpg.android.emberkeep.extensions.openBrowserLink
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AboutFragment : BaseMainFragment<FragmentAboutBinding>() {
    private val repositoryLink = "https://github.com/Pranav-Kumar-Singh-038/emberkeep"

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentAboutBinding = FragmentAboutBinding.inflate(layoutInflater, container, false)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        this.hidesToolbar = true
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    private val versionName: String by lazy {
        try {
            @Suppress("DEPRECATION")
            mainActivity
                ?.packageManager
                ?.getPackageInfo(
                    mainActivity?.packageName ?: "",
                    0,
                )?.versionName ?: ""
        } catch (e: PackageManager.NameNotFoundException) {
            ""
        }
    }

    private val versionCode: Int by lazy {
        try {
            @Suppress("DEPRECATION")
            mainActivity
                ?.packageManager
                ?.getPackageInfo(
                    mainActivity?.packageName ?: "",
                    0,
                )?.versionCode ?: 0
        } catch (e: PackageManager.NameNotFoundException) {
            0
        }
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding?.versionInfo?.text = getString(R.string.version_info, versionName, versionCode)
        binding?.sourceCodeButton?.setOnClickListener { openBrowserLink(repositoryLink) }
    }

    override var binding: FragmentAboutBinding? = null
}
