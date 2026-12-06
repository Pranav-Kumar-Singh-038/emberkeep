package com.habitrpg.android.emberkeep.modules

import android.content.Context
import com.habitrpg.android.emberkeep.helpers.AnalyticsManager
import com.habitrpg.android.emberkeep.helpers.CrashReporter
import com.habitrpg.android.emberkeep.helpers.FirebaseAnalyticsManager
import com.habitrpg.android.emberkeep.helpers.FirebaseCrashReporter
import com.habitrpg.android.emberkeep.helpers.FirebasePerformanceMonitor
import com.habitrpg.android.emberkeep.helpers.LocalRemoteConfigSource
import com.habitrpg.android.emberkeep.helpers.PerformanceMonitor
import com.habitrpg.android.emberkeep.helpers.RemoteConfig
import com.habitrpg.common.emberkeep.helpers.MainNavigationController
import com.habitrpg.common.emberkeep.helpers.Navigator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
abstract class PlatformServicesModule {
    @Binds
    abstract fun bindAnalyticsManager(manager: FirebaseAnalyticsManager): AnalyticsManager

    @Binds
    abstract fun bindCrashReporter(reporter: FirebaseCrashReporter): CrashReporter

    @Binds
    abstract fun bindRemoteConfig(config: LocalRemoteConfigSource): RemoteConfig

    @Binds
    abstract fun bindPerformanceMonitor(monitor: FirebasePerformanceMonitor): PerformanceMonitor

    companion object {
        @Provides
        fun provideNavigator(): Navigator = MainNavigationController
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PlatformServicesEntryPoint {
    fun navigator(): Navigator

    fun performanceMonitor(): PerformanceMonitor
}

val Context.platformServices: PlatformServicesEntryPoint
    get() = EntryPointAccessors.fromApplication(applicationContext, PlatformServicesEntryPoint::class.java)

val Context.navigator: Navigator
    get() = platformServices.navigator()
