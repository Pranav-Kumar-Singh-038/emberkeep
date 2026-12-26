package com.habitrpg.android.emberkeep.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.SimpleItemAnimator
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.DrawerMainBinding
import com.habitrpg.android.emberkeep.extensions.consumeWindowInsetsAbove30
import com.habitrpg.android.emberkeep.ui.adapter.NavigationDrawerAdapter
import com.habitrpg.android.emberkeep.ui.menu.emberkeepDrawerItem
import com.habitrpg.android.emberkeep.ui.viewmodels.NotificationsViewModel
import com.habitrpg.common.emberkeep.extensions.getThemeColor
import com.habitrpg.common.emberkeep.helpers.MainNavigationController
import dagger.hilt.android.AndroidEntryPoint

/**
 * Minimal navigation drawer for Emberkeep. Only the task list, stats overview, About screen
 * and settings remain; inventory, social, subscription and promotional sections have been removed.
 */
@AndroidEntryPoint
class NavigationDrawerFragment : DialogFragment() {
    private var binding: DrawerMainBinding? = null

    private var drawerLayout: DrawerLayout? = null
    private var fragmentContainerView: View? = null

    private lateinit var adapter: NavigationDrawerAdapter

    val isDrawerOpen: Boolean
        get() = drawerLayout?.isDrawerOpen(GravityCompat.START) ?: false

    private val shouldUsePersistentDrawer: Boolean
        get() {
            val activity = activity ?: return false
            val config = resources.configuration
            return if (activity.isInMultiWindowMode) {
                config.screenWidthDp >= PERSISTENT_DRAWER_MIN_WIDTH_DP
            } else {
                config.smallestScreenWidthDp >= PERSISTENT_DRAWER_MIN_WIDTH_DP
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        val context = context
        adapter =
            if (context != null) {
                NavigationDrawerAdapter(
                    context.getThemeColor(R.attr.colorPrimaryText),
                    context.getThemeColor(R.attr.colorPrimaryOffset),
                )
            } else {
                NavigationDrawerAdapter(0, 0)
            }
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? = inflater.inflate(R.layout.drawer_main, container, false) as? ViewGroup

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        binding = DrawerMainBinding.bind(view)
        binding?.toolbarTitle?.text = getString(R.string.app_name)

        binding?.recyclerView?.adapter = adapter
        binding?.recyclerView?.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(context)
        (binding?.recyclerView?.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations =
            false
        initializeMenuItems()

        binding?.menuHeaderView?.let {
            ViewCompat.setOnApplyWindowInsetsListener(it) { v, windowInsets ->
                val insets =
                    windowInsets.getInsets(
                        WindowInsetsCompat.Type.systemBars()
                            or WindowInsetsCompat.Type.displayCutout(),
                    )
                v.updatePadding(top = insets.top)
                consumeWindowInsetsAbove30(windowInsets)
            }
        }

        binding?.recyclerView?.let {
            ViewCompat.setOnApplyWindowInsetsListener(it) { v, insets ->
                val bars =
                    insets.getInsets(
                        WindowInsetsCompat.Type.systemBars()
                            or WindowInsetsCompat.Type.displayCutout(),
                    )
                v.updatePadding(
                    bottom = bars.bottom,
                    left = bars.left,
                )
                consumeWindowInsetsAbove30(insets)
            }
        }

        adapter.itemSelectedEvents = {
            setSelection(it.transitionId, it.bundle, true, it.preventReselect)
        }

        binding?.settingsButtonWrapper?.setOnClickListener {
            setSelection(
                R.id.prefsActivity,
                null,
                true,
                preventReselection = false,
            )
        }
    }

    private fun initializeMenuItems() {
        val items = ArrayList<emberkeepDrawerItem>()
        context?.let { context ->
            items.add(
                emberkeepDrawerItem(
                    R.id.tasksFragment,
                    SIDEBAR_TASKS,
                    context.getString(R.string.sidebar_tasks),
                ),
            )
            items.add(
                emberkeepDrawerItem(
                    R.id.statsOverviewFragment,
                    SIDEBAR_STATS,
                    context.getString(R.string.sidebar_stats),
                ),
            )
            items.add(
                emberkeepDrawerItem(
                    R.id.aboutFragment,
                    SIDEBAR_ABOUT,
                    context.getString(R.string.about),
                ),
            )
        }

        adapter.updateItems(items)
    }

    fun setSelection(
        transitionId: Int?,
        bundle: Bundle? = null,
        openSelection: Boolean = true,
        preventReselection: Boolean = true,
    ) {
        if (!shouldUsePersistentDrawer) {
            closeDrawer()
        }
        if (adapter.selectedItem != null &&
            adapter.selectedItem == transitionId &&
            bundle == null &&
            preventReselection
        ) {
            return
        }
        if (preventReselection) {
            adapter.selectedItem = transitionId
        }

        if (!openSelection) {
            return
        }

        if (transitionId != null) {
            if (bundle != null) {
                MainNavigationController.navigate(transitionId, bundle)
            } else {
                MainNavigationController.navigate(transitionId)
            }
        }
    }

    /**
     * Users of this fragment must call this method to set UP the navigation drawer interactions.
     *
     * @param fragmentId   The android:id of this fragment in its activity's layout.
     * @param drawerLayout The DrawerLayout containing this fragment's UI.
     */
    fun setUp(
        fragmentId: Int,
        drawerLayout: DrawerLayout,
        viewModel: NotificationsViewModel,
    ) {
        fragmentContainerView = activity?.findViewById(fragmentId)
        this.drawerLayout = drawerLayout
    }

    fun openDrawer() {
        val containerView = fragmentContainerView
        if (containerView != null && containerView.parent is DrawerLayout) {
            drawerLayout?.openDrawer(containerView)
        } else {
            containerView?.isVisible = true
        }
    }

    fun closeDrawer() {
        val containerView = fragmentContainerView
        if (containerView != null && containerView.parent is DrawerLayout) {
            drawerLayout?.closeDrawer(containerView)
        } else {
            containerView?.isVisible = false
        }
    }

    fun toggleDrawer() {
        val containerView = fragmentContainerView
        if (containerView != null && containerView.parent is DrawerLayout) {
            if (drawerLayout?.isDrawerOpen(containerView) == true) {
                closeDrawer()
            } else {
                openDrawer()
            }
        } else {
            containerView?.isVisible = containerView?.isVisible != true
        }
    }

    /** Promotions no longer exist in Emberkeep; kept as a no-op for callers. */
    fun updatePromo() = Unit

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    companion object {
        private const val PERSISTENT_DRAWER_MIN_WIDTH_DP = 600

        const val SIDEBAR_TASKS = "tasks"
        const val SIDEBAR_STATS = "stats"
        const val SIDEBAR_ABOUT = "about"

    }
}
