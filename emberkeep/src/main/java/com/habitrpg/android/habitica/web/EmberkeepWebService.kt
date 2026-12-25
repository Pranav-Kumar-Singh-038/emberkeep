package com.habitrpg.android.emberkeep.web

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.ui.activities.MainActivity

/**
 * Keeps the optional local web UI server alive while the setting is enabled.
 */
class EmberkeepWebService : Service() {
    private var server: EmberkeepWebServer? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification(getString(R.string.web_ui_starting)))

        val webServer = EmberkeepWebServer(applicationContext)
        server = webServer
        try {
            webServer.start()
            updateNotification(buildRunningText())
        } catch (exception: Exception) {
            Log.e(TAG, "Failed to start web server", exception)
            updateNotification(getString(R.string.web_ui_start_failed, WebUiPreferences.PORT))
        }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        if (intent?.action == ACTION_STOP) {
            WebUiPreferences.setEnabled(this, false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        if (isEnabled()) {
            updateNotification(buildRunningText())
        } else {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        server?.stop()
        server = null
        isRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun isEnabled(): Boolean = WebUiPreferences.isEnabled(this)

    private fun buildRunningText(): String {
        if (!WebUiPreferences.hasLocalNetworkPermission(this)) {
            return getString(R.string.web_ui_permission_short)
        }
        val addresses = WebUiPreferences.addresses()
        return if (addresses.isNotEmpty()) {
            addresses.first()
        } else {
            getString(R.string.web_ui_localhost_text, WebUiPreferences.PORT)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.web_ui_notification_channel),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.web_ui_notification_channel_description)
                setShowBadge(false)
            }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        val openIntent =
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val stopIntent =
            PendingIntent.getService(
                this,
                1,
                Intent(this, EmberkeepWebService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        return NotificationCompat
            .Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_gryphon_white)
            .setContentTitle(getString(R.string.web_ui_notification_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, getString(R.string.web_ui_notification_stop), stopIntent)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = ContextCompat.getSystemService(this, NotificationManager::class.java) ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(text))
    }

    companion object {
        private const val TAG = "EmberkeepWebService"
        private const val CHANNEL_ID = "emberkeep_web_ui"
        private const val NOTIFICATION_ID = 5120
        private const val ACTION_STOP = "com.emberkeep.app.action.STOP_WEB_UI"

        @Volatile
        private var isRunning = false

        fun start(context: Context) {
            val intent = Intent(context, EmberkeepWebService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, EmberkeepWebService::class.java))
        }

        fun startIfEnabled(context: Context) {
            if (WebUiPreferences.isEnabled(context) && !isRunning) {
                start(context)
            }
        }
    }
}
