package com.habitrpg.android.emberkeep.modules

import android.content.Context
import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.ChallengeRepository
import com.habitrpg.android.emberkeep.data.CustomizationRepository
import com.habitrpg.android.emberkeep.data.FAQRepository
import com.habitrpg.android.emberkeep.data.InventoryRepository
import com.habitrpg.android.emberkeep.data.SetupCustomizationRepository
import com.habitrpg.android.emberkeep.data.SocialRepository
import com.habitrpg.android.emberkeep.data.TagRepository
import com.habitrpg.android.emberkeep.data.TaskRepository
import com.habitrpg.android.emberkeep.data.TutorialRepository
import com.habitrpg.android.emberkeep.data.UserRepository
import com.habitrpg.android.emberkeep.data.implementation.ChallengeRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.CustomizationRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.FAQRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.InventoryRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.SetupCustomizationRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.SocialRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.TagRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.TaskRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.TutorialRepositoryImpl
import com.habitrpg.android.emberkeep.data.implementation.UserRepositoryImpl
import com.habitrpg.android.emberkeep.data.local.ChallengeLocalRepository
import com.habitrpg.android.emberkeep.data.local.CustomizationLocalRepository
import com.habitrpg.android.emberkeep.data.local.FAQLocalRepository
import com.habitrpg.android.emberkeep.data.local.InventoryLocalRepository
import com.habitrpg.android.emberkeep.data.local.SocialLocalRepository
import com.habitrpg.android.emberkeep.data.local.TagLocalRepository
import com.habitrpg.android.emberkeep.data.local.TaskLocalRepository
import com.habitrpg.android.emberkeep.data.local.TutorialLocalRepository
import com.habitrpg.android.emberkeep.data.local.UserLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmChallengeLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmCustomizationLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmFAQLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmInventoryLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmSocialLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmTagLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmTaskLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmTutorialLocalRepository
import com.habitrpg.android.emberkeep.data.local.implementation.RealmUserLocalRepository
import com.habitrpg.android.emberkeep.helpers.AppConfigManager
import com.habitrpg.android.emberkeep.helpers.CrashReporter
import com.habitrpg.android.emberkeep.helpers.PurchaseHandler
import com.habitrpg.android.emberkeep.ui.viewmodels.MainUserViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.realm.Realm
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class UserRepositoryModule {
    @Provides
    fun providesSetupCustomizationRepository(
        @ApplicationContext context: Context,
    ): SetupCustomizationRepository = SetupCustomizationRepositoryImpl(context)

    @Provides
    fun providesTaskLocalRepository(realm: Realm): TaskLocalRepository = RealmTaskLocalRepository(realm)

    @Provides
    fun providesTaskRepository(
        localRepository: TaskLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
        appConfigManager: AppConfigManager,
        tagRepository: TagRepository,
    ): TaskRepository =
        TaskRepositoryImpl(
            localRepository,
            apiClient,
            authenticationHandler,
            appConfigManager,
            tagRepository,
        )

    @Provides
    fun providesTagLocalRepository(realm: Realm): TagLocalRepository = RealmTagLocalRepository(realm)

    @Provides
    fun providesTagRepository(
        localRepository: TagLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
    ): TagRepository = TagRepositoryImpl(localRepository, apiClient, authenticationHandler)

    @Provides
    fun provideChallengeLocalRepository(realm: Realm): ChallengeLocalRepository = RealmChallengeLocalRepository(realm)

    @Provides
    fun providesChallengeRepository(
        localRepository: ChallengeLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
    ): ChallengeRepository = ChallengeRepositoryImpl(localRepository, apiClient, authenticationHandler)

    @Provides
    fun providesUserLocalRepository(realm: Realm): UserLocalRepository = RealmUserLocalRepository(realm)

    @Provides
    fun providesUserRepository(
        localRepository: UserLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
        taskRepository: TaskRepository,
        appConfigManager: AppConfigManager,
        @ApplicationContext context: Context,
        inventoryLocalRepository: InventoryLocalRepository,
    ): UserRepository =
        UserRepositoryImpl(
            localRepository,
            apiClient,
            authenticationHandler,
            taskRepository,
            appConfigManager,
            context,
            inventoryLocalRepository,
        )

    @Provides
    fun providesSocialLocalRepository(realm: Realm): SocialLocalRepository = RealmSocialLocalRepository(realm)

    @Provides
    fun providesSocialRepository(
        localRepository: SocialLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
    ): SocialRepository = SocialRepositoryImpl(localRepository, apiClient, authenticationHandler)

    @Provides
    fun providesInventoryLocalRepository(realm: Realm): InventoryLocalRepository = RealmInventoryLocalRepository(realm)

    @Provides
    fun providesInventoryRepository(
        localRepository: InventoryLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
        remoteConfig: AppConfigManager,
    ): InventoryRepository =
        InventoryRepositoryImpl(
            localRepository,
            apiClient,
            authenticationHandler,
            remoteConfig,
        )

    @Provides
    fun providesFAQLocalRepository(realm: Realm): FAQLocalRepository = RealmFAQLocalRepository(realm)

    @Provides
    fun providesFAQRepository(
        localRepository: FAQLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
    ): FAQRepository = FAQRepositoryImpl(localRepository, apiClient, authenticationHandler)

    @Provides
    fun providesTutorialLocalRepository(realm: Realm): TutorialLocalRepository = RealmTutorialLocalRepository(realm)

    @Provides
    fun providesTutorialRepository(
        localRepository: TutorialLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
    ): TutorialRepository = TutorialRepositoryImpl(localRepository, apiClient, authenticationHandler)

    @Provides
    fun providesCustomizationLocalRepository(realm: Realm): CustomizationLocalRepository = RealmCustomizationLocalRepository(realm)

    @Provides
    fun providesCustomizationRepository(
        localRepository: CustomizationLocalRepository,
        apiClient: ApiClient,
        authenticationHandler: AuthenticationHandler,
    ): CustomizationRepository = CustomizationRepositoryImpl(localRepository, apiClient, authenticationHandler)

    @Provides
    @Singleton
    fun providesPurchaseHandler(
        @ApplicationContext context: Context,
        apiClient: ApiClient,
        userViewModel: MainUserViewModel,
        appConfigManager: AppConfigManager,
        crashReporter: CrashReporter,
    ): PurchaseHandler = PurchaseHandler(context, apiClient, userViewModel, appConfigManager, crashReporter)
}
