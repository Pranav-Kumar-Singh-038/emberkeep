package com.habitrpg.android.emberkeep.interactors

import android.content.Context
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.core.graphics.createBitmap
import androidx.core.view.doOnNextLayout
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.habitrpg.android.emberkeep.emberkeepBaseApplication
import com.habitrpg.android.emberkeep.databinding.MountImageviewBinding
import com.habitrpg.android.emberkeep.ui.activities.BaseActivity
import com.habitrpg.android.emberkeep.ui.views.BackgroundScene
import com.habitrpg.common.emberkeep.extensions.dpToPx
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.theme.emberkeepTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class ShareMountUseCase : UseCase<ShareMountUseCase.RequestValues, Unit>() {
    class RequestValues(
        val mountKey: String,
        val message: String,
        val context: Context,
    ) : UseCase.RequestValues

    override suspend fun run(requestValues: RequestValues) {
        val mountWrapper = MountImageviewBinding.inflate(requestValues.context.layoutInflater)
        mountWrapper.root.visibility = View.INVISIBLE
        val width =
            if (mountWrapper.root.width > 0) mountWrapper.root.width else 300.dpToPx(requestValues.context)
        val height = 124.dpToPx(requestValues.context)
        mountWrapper.root.layout(0, 0, width, height)
        mountWrapper.mountImageview.setMount(requestValues.mountKey)
        val currentActivity =
            emberkeepBaseApplication.getInstance(requestValues.context)?.currentActivity?.get()
        // Add the view to the decorView so that it can be layouted
        val containerView = (currentActivity?.window?.decorView as? ViewGroup)
        containerView?.addView(mountWrapper.root)
        if (currentActivity != null) {
            mountWrapper.backgroundView.setContent {
                emberkeepTheme {
                    BackgroundScene(Modifier.clip(emberkeepTheme.shapes.large))
                }
            }
            mountWrapper.root.setViewTreeSavedStateRegistryOwner(currentActivity)
            mountWrapper.root.setViewTreeLifecycleOwner(currentActivity)
        }
        mountWrapper.backgroundView.layout(0, 0, width, height)
        mountWrapper.mountImageview.layout(0, 0, width, height)
        val sharedImage =
            createBitmap(width, height)
        val canvas = Canvas(sharedImage)
        var attempts = 0
        while (!mountWrapper.mountImageview.hasLoadedImages && attempts < 200) {
            delay(100.milliseconds)
            attempts++
        }
        // Draw it to the canvas once it's layouted
        mountWrapper.root.doOnNextLayout {
            mountWrapper.root.draw(canvas)
            (
                (requestValues.context as? BaseActivity) ?: emberkeepBaseApplication
                    .getInstance(
                        requestValues.context,
                    )?.currentActivity
                    ?.get()
            )?.shareContent("pet", requestValues.message, sharedImage)
            containerView?.removeView(mountWrapper.root)
        }
        // trigger layout
        val m = FrameLayout.LayoutParams(width, height)
        mountWrapper.root.layoutParams = m
    }
}
