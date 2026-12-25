package com.habitrpg.android.emberkeep.web

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import java.net.Inet4Address
import java.net.NetworkInterface
import java.security.SecureRandom

/**
 * Settings and connection info for the optional local web UI server.
 * The server only binds the local device interfaces and never talks to the internet.
 */
object WebUiPreferences {
    const val PORT = 5100
    const val KEY_ENABLED = "web_ui_enabled"
    const val KEY_PIN = "web_ui_pin"

    private val random = SecureRandom()

    private fun prefs(context: Context) = PreferenceManager.getDefaultSharedPreferences(context)

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, false)

    /**
     * Android 17 (API 37) blocks local-network traffic unless ACCESS_LOCAL_NETWORK is granted.
     * Loopback (adb forward) still works without it; the USB tethering address needs it.
     */
    fun hasLocalNetworkPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_LOCAL_NETWORK,
            ) == PackageManager.PERMISSION_GRANTED

    fun setEnabled(
        context: Context,
        enabled: Boolean,
    ) {
        prefs(context).edit { putBoolean(KEY_ENABLED, enabled) }
    }

    /**
     * Returns the six digit PIN, generating and persisting one on first use.
     */
    @Synchronized
    fun getOrCreatePin(context: Context): String {
        val preferences = prefs(context)
        val existing = preferences.getString(KEY_PIN, null)
        if (!existing.isNullOrBlank()) {
            return existing
        }
        val generated = "%06d".format(random.nextInt(1_000_000))
        preferences.edit { putString(KEY_PIN, generated) }
        return generated
    }

    /**
     * Lists the http URLs reachable from other devices (for example the laptop over USB
     * tethering). Loopback is omitted because the laptop reaches that through adb forward.
     */
    fun addresses(): List<String> {
        val candidates = mutableListOf<Pair<Int, String>>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return emptyList()
            for (networkInterface in interfaces) {
                if (!networkInterface.isUp || networkInterface.isLoopback) continue
                val name = networkInterface.name.lowercase()
                // Cellular interfaces (rmnet/pdp) and tunnels are not reachable from a laptop.
                if (name.startsWith("rmnet") ||
                    name.startsWith("v4-") ||
                    name.startsWith("ccmni") ||
                    name.startsWith("pdp") ||
                    name.startsWith("dummy") ||
                    name.startsWith("tun") ||
                    name.startsWith("ppp")
                ) {
                    continue
                }
                val priority =
                    when {
                        name.startsWith("ncm") ||
                            name.startsWith("rndis") ||
                            name.startsWith("usb") -> 0

                        name.startsWith("wlan") -> 1
                        name.startsWith("eth") -> 2
                        else -> 3
                    }
                for (address in networkInterface.inetAddresses) {
                    if (address !is Inet4Address) continue
                    if (address.isLoopbackAddress || address.isLinkLocalAddress) continue
                    val host = address.hostAddress ?: continue
                    candidates.add(priority to "http://$host:$PORT")
                }
            }
        } catch (_: Exception) {
            // Interface enumeration is best effort; the UI still shows the PIN.
        }
        return candidates.sortedBy { it.first }.map { it.second }.distinct()
    }
}
