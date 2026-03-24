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
import androidx.preference.PreferenceManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WebDavSyncLogStore(context: Context) {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    fun save(host: String, status: String) {
        prefs.edit()
            .putLong(KEY_TIMESTAMP, System.currentTimeMillis())
            .putString(KEY_HOST, host)
            .putString(KEY_STATUS, status)
            .apply()
    }

    fun summary(): String {
        val timestamp = prefs.getLong(KEY_TIMESTAMP, 0L)
        val host = prefs.getString(KEY_HOST, null) ?: return "No sync attempts yet"
        val status = prefs.getString(KEY_STATUS, "") ?: ""
        val time = if (timestamp > 0) {
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            df.format(Date(timestamp))
        } else {
            "unknown time"
        }
        return "$time • $host • $status"
    }

    companion object {
        private const val KEY_TIMESTAMP = "webdav_last_sync_timestamp"
        private const val KEY_HOST = "webdav_last_sync_host"
        private const val KEY_STATUS = "webdav_last_sync_status"
    }
}
