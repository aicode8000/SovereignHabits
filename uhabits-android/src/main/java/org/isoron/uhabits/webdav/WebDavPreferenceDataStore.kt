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
import androidx.preference.PreferenceDataStore
import androidx.preference.PreferenceManager

class WebDavPreferenceDataStore(context: Context) : PreferenceDataStore() {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val secureStore = WebDavSecureStore(context)

    override fun putString(key: String, value: String?) {
        when (key) {
            WebDavKeys.USERNAME -> secureStore.setUsername(value)
            WebDavKeys.PASSWORD -> secureStore.setPassword(value)
            else -> prefs.edit().putString(key, value).apply()
        }
    }

    override fun getString(key: String, defValue: String?): String? {
        return when (key) {
            WebDavKeys.USERNAME -> secureStore.getUsername() ?: defValue
            WebDavKeys.PASSWORD -> secureStore.getPassword() ?: defValue
            else -> prefs.getString(key, defValue)
        }
    }

    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    override fun getInt(key: String, defValue: Int): Int {
        return prefs.getInt(key, defValue)
    }

    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    override fun getBoolean(key: String, defValue: Boolean): Boolean {
        return prefs.getBoolean(key, defValue)
    }
}
