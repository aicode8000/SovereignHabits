/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.isoron.uhabits.webdav

import android.content.Context
import org.isoron.uhabits.BuildConfig
import androidx.preference.PreferenceManager

class WebDavSettings(private val context: Context) {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val secureStore = WebDavSecureStore(context)

    fun loadConfig(): WebDavConfig? {
        val url = prefs.getString(WebDavKeys.URL, null)?.trim().orEmpty()
        if (url.isBlank()) return null
        if (!isUrlAllowed(url)) return null
        val username = secureStore.getUsername().orEmpty()
        val password = secureStore.getPassword().orEmpty()
        if (username.isBlank() || password.isBlank()) return null
        val allowSelfSigned = prefs.getBoolean(WebDavKeys.ALLOW_SELF_SIGNED, false)
        val keepLastN = prefs.getString(WebDavKeys.KEEP_LAST_N, DEFAULT_KEEP_LAST_N.toString())
            ?.toIntOrNull() ?: DEFAULT_KEEP_LAST_N
        return WebDavConfig(
            baseUrl = url,
            username = username,
            password = password,
            allowSelfSigned = allowSelfSigned,
            keepLastN = keepLastN
        )
    }

    fun getSyncMode(): WebDavSyncMode {
        val value = prefs.getString(WebDavKeys.SYNC_MODE, WebDavSyncMode.MANUAL.value)
        return WebDavSyncMode.from(value)
    }

    private fun isUrlAllowed(url: String): Boolean {
        if (url.startsWith("https://")) return true
        if (!BuildConfig.DEBUG) return false
        if (!url.startsWith("http://")) return false
        val allowHttpLocal = prefs.getBoolean(WebDavKeys.ALLOW_HTTP_LOCAL, false)
        if (!allowHttpLocal) return false
        return try {
            val host = java.net.URI(url).host ?: return false
            host == "10.0.2.2" || host.startsWith("192.168.")
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        const val DEFAULT_KEEP_LAST_N = 10
    }
}

data class WebDavConfig(
    val baseUrl: String,
    val username: String,
    val password: String,
    val allowSelfSigned: Boolean,
    val keepLastN: Int
)

enum class WebDavSyncMode(val value: String) {
    MANUAL("manual"),
    DAILY("daily"),
    WEEKLY("weekly");

    companion object {
        fun from(value: String?): WebDavSyncMode {
            return entries.firstOrNull { it.value == value } ?: MANUAL
        }
    }
}
