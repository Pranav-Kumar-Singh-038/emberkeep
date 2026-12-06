package com.habitrpg.android.emberkeep.modules

import android.content.Context
import android.content.SharedPreferences
import com.habitrpg.android.emberkeep.api.GSonFactoryCreator
import com.habitrpg.android.emberkeep.api.MaintenanceApiService
import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.implementation.ApiClientImpl
import com.habitrpg.android.emberkeep.helpers.AnalyticsManager
import com.habitrpg.android.emberkeep.helpers.MainNotificationsManager
import com.habitrpg.android.emberkeep.helpers.PerformanceMonitor
import com.habitrpg.android.emberkeep.helpers.NotificationsManager
import com.habitrpg.common.emberkeep.api.HostConfig
import com.habitrpg.common.emberkeep.helpers.KeyHelper
import com.habitrpg.shared.emberkeep.models.responses.MaintenanceResponse
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.ref.WeakReference
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
open class ApiModule {
    @Provides
    @Singleton
    fun providesHostConfig(
        sharedPreferences: SharedPreferences,
        keyHelper: KeyHelper?,
        @ApplicationContext context: Context,
    ): HostConfig = HostConfig(sharedPreferences, keyHelper, context)

    @Provides
    fun providesGsonConverterFactory(performanceMonitor: PerformanceMonitor): GsonConverterFactory =
        GSonFactoryCreator.create(performanceMonitor)

    @Provides
    @Singleton
    fun providesPopupNotificationsManager(): NotificationsManager = MainNotificationsManager()

    @Provides
    @Singleton
    fun providesApiHelper(
        gsonConverter: GsonConverterFactory,
        hostConfig: HostConfig,
        notificationsManager: NotificationsManager,
        @ApplicationContext context: Context,
        analytics: AnalyticsManager,
    ): ApiClient {
        val apiClient =
            ApiClientImpl(
                gsonConverter,
                hostConfig,
                notificationsManager,
                context,
                analytics,
            )
        notificationsManager.apiClient = WeakReference(apiClient)
        return apiClient
    }

    @Provides
    fun providesMaintenanceApiService(): MaintenanceApiService =
        object : MaintenanceApiService {
            override suspend fun getMaintenanceStatus(): MaintenanceResponse? = null

            override suspend fun getDepricationStatus(): MaintenanceResponse? = null
        }
}
