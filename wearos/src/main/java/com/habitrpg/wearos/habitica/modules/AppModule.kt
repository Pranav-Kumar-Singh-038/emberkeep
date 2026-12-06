package com.habitrpg.wearos.emberkeep.modules

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.habitrpg.android.emberkeep.BuildConfig
import com.habitrpg.common.emberkeep.api.HostConfig
import com.habitrpg.common.emberkeep.helpers.AppTestingLevel
import com.habitrpg.common.emberkeep.helpers.KeyHelper
import com.habitrpg.shared.emberkeep.HLogger
import com.habitrpg.wearos.emberkeep.data.ApiClient
import com.habitrpg.wearos.emberkeep.managers.AppStateManager
import com.habitrpg.wearos.emberkeep.models.tasks.WrappedTasklistAdapter
import com.habitrpg.wearos.emberkeep.util.AttributeAdapter
import com.habitrpg.wearos.emberkeep.util.FrequencyAdapter
import com.habitrpg.wearos.emberkeep.util.TaskTypeAdapter
import com.habitrpg.wearos.emberkeep.util.customDateAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Converter
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {
    @Provides
    @Singleton
    fun providesHostConfig(
        sharedPreferences: SharedPreferences,
        keyHelper: KeyHelper?,
        @ApplicationContext context: Context,
    ): HostConfig = HostConfig(sharedPreferences, keyHelper, context)

    @Provides
    fun providesConverterFactory(moshi: Moshi): Converter.Factory =
        MoshiConverterFactory
            .create(
                moshi,
            ).asLenient()

    @Provides
    fun providesMoshi(): Moshi =
        Moshi
            .Builder()
            .add(WrappedTasklistAdapter())
            .add(customDateAdapter)
            .add(FrequencyAdapter())
            .add(TaskTypeAdapter())
            .add(AttributeAdapter())
            .addLast(KotlinJsonAdapterFactory())
            .build()

    @Provides
    @Singleton
    fun providesApiHClient(
        hostConfig: HostConfig,
        @ApplicationContext context: Context,
        converter: Converter.Factory,
        appStateManager: AppStateManager,
    ): ApiClient =
        ApiClient(
            converter,
            hostConfig,
            appStateManager,
            context,
        )

    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context,
    ): SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    @Provides
    fun provideKeyStore(): KeyStore? {
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            return keyStore
        } catch (e: KeyStoreException) {
            HLogger.logException("KeyHelper", "Error initializing", e)
        } catch (e: CertificateException) {
            HLogger.logException("KeyHelper", "Error initializing", e)
        } catch (e: NoSuchAlgorithmException) {
            HLogger.logException("KeyHelper", "Error initializing", e)
        } catch (e: IOException) {
            HLogger.logException("KeyHelper", "Error initializing", e)
        }
        return null
    }

    @Provides
    fun provideKeyHelper(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences,
        keyStore: KeyStore?,
    ): KeyHelper? =
        if (keyStore == null) {
            null
        } else {
            KeyHelper.getInstance(context, sharedPreferences, keyStore)
        }

    @Provides
    @Singleton
    fun provideTestingLevel(): AppTestingLevel = AppTestingLevel.valueOf(BuildConfig.TESTING_LEVEL.uppercase())
}
