package com.habitrpg.shared.emberkeep

import android.os.Parcel
import kotlin.reflect.KClass

actual typealias HParcel = Parcel
actual typealias HClassLoader = ClassLoader

actual fun <T : Any> getClassLoader(obj: KClass<T>?): HClassLoader? = obj?.java?.classLoader
