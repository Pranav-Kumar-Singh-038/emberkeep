package com.habitrpg.android.emberkeep.helpers

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import javax.inject.Inject

interface RemoteConfig {
    fun getBoolean(key: String): Boolean

    fun getLong(key: String): Long

    fun getString(key: String): String
}

class FirebaseRemoteConfigSource
    @Inject
    constructor() : RemoteConfig {
        private val remoteConfig: FirebaseRemoteConfig
            get() = FirebaseRemoteConfig.getInstance()

        override fun getBoolean(key: String): Boolean = remoteConfig.getBoolean(key)

        override fun getLong(key: String): Long = remoteConfig.getLong(key)

        override fun getString(key: String): String = remoteConfig.getString(key)
    }

/**
 * Offline replacement for Firebase Remote Config. There is no remote source any more, so this
 * returns static, local values that make sense for a fully offline Emberkeep experience.
 */
class LocalRemoteConfigSource
    @Inject
    constructor() : RemoteConfig {
        override fun getBoolean(key: String): Boolean =
            when (key) {
                "enableLocalChanges" -> true
                "enableTaskDisplayMode" -> true
                "hideChallenges" -> true
                "enableLocalTaskScoring" -> false
                "enableUsernameAutocomplete" -> false
                "showSubscriptionBanner" -> false
                "showSubscriptionSubtitle" -> false
                "enableReviewPrompt" -> false
                "enableArmoireAds" -> false
                "enableFaintAds" -> false
                "enableSpellAds" -> false
                "useNewMysteryBenefits" -> false
                "showAltDeathText" -> false
                "reorderMenu" -> false
                else -> false
            }

        override fun getLong(key: String): Long =
            when (key) {
                "maxChatLength" -> 3000L
                "lastVersionCode" -> 0L
                "minimumPasswordLength" -> 8L
                "reviewCheckingMinCount" -> 1L
                else -> 0L
            }

        override fun getString(key: String): String =
            when (key) {
                "supportEmail" -> "support@emberkeep.app"
                "lastVersionNumber" -> "1.0"
                "knownIssues" -> "[]"
                else -> ""
            }
    }
