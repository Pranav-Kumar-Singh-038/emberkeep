package com.habitrpg.android.emberkeep.extensions

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.core.graphics.drawable.toDrawable

fun Bitmap.asDrawable(resources: Resources): Drawable = this.toDrawable(resources)
