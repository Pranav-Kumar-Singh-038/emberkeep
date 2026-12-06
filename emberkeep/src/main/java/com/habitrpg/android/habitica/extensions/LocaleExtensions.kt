package com.habitrpg.android.emberkeep.extensions

import com.habitrpg.common.emberkeep.helpers.LanguageHelper
import java.util.Locale

fun Locale.getSystemDefault(): Locale = LanguageHelper.systemLocale
