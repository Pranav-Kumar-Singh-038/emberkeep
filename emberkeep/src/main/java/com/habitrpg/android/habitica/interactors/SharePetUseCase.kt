package com.habitrpg.android.emberkeep.interactors

import android.content.Context
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.findViewTreeCompositionContext
import androidx.core.graphics.createBitmap
import androidx.core.view.doOnNextLayout
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.habitrpg.android.emberkeep.emberkeepBaseApplication
import com.habitrpg.android.emberkeep.databinding.PetImageviewBinding
import com.habitrpg.android.emberkeep.ui.activities.BaseActivity
import com.habitrpg.android.emberkeep.ui.views.BackgroundScene
import com.habitrpg.common.emberkeep.extensions.dpToPx
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.extensions.loadImage
import com.habitrpg.common.emberkeep.theme.emberkeepTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class SharePetUseCase : UseCase<SharePetUseCase.RequestValues, Unit>() {
    class RequestValues(
        val petKey: String,
        val message: String,
        val context: Context,
    ) : UseCase.RequestValues

    override suspend fun run(requestValues: RequestValues) {
        val petWrapper = PetImageviewBinding.inflate(requestValues.context.layoutInflater)
        petWrapper.petImageview.loadImage("stable_Pet-" + requestValues.petKey)
        petWrapper.root.visibility = View.INVISIBLE
        val currentActivity =
            emberkeepBaseApplication.getInstance(requestValues.context)?.currentActivity?.get()
        val containerView = (currentActivity?.window?.decorView as? ViewGroup)
        containerView?.addView(petWrapper.root)
        if (currentActivity != null) {
            petWrapper.backgroundView.setContent {
                emberkeepTheme {
                    BackgroundScene(Modifier.clip(emberkeepTheme.shapes.large))
                }
            }
            petWrapper.backgroundView.setParentCompositionContext(currentActivity.toolbar?.findViewTreeCompositionContext())
            petWrapper.root.setViewTreeSavedStateRegistryOwner(currentActivity)
            petWrapper.root.setViewTreeLifecycleOwner(currentActivity)
        }
        val width =
            if (petWrapper.root.width > 0) petWrapper.root.width else 300.dpToPx(requestValues.context)
        val height = 124.dpToPx(requestValues.context)
        val sharedImage =
            createBitmap(width, height)
        val canvas = Canvas(sharedImage)
        var attempts = 0
        while (petWrapper.petImageview.bitmap == null && attempts < 200) {
            delay(100.milliseconds)
            attempts++
        }
        petWrapper.root.doOnNextLayout {
            petWrapper.root.draw(canvas)
            (
                (requestValues.context as? BaseActivity) ?: emberkeepBaseApplication
                    .getInstance(
                        requestValues.context,
                    )?.currentActivity
                    ?.get()
            )?.shareContent("pet", requestValues.message, sharedImage)
            containerView?.removeView(petWrapper.root)
        }
        val m = FrameLayout.LayoutParams(width, height)
        petWrapper.root.layoutParams = m
    }
}
