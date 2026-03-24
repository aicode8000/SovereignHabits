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

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object WebDavBackupNaming {
    private const val PREFIX = "sovereignhabits-backup-"
    private val pattern = Regex("^${PREFIX}(\\d{8})-(\\d{4})\\.(db|sqlite)$")

    private fun newDateFormat() = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun buildFilename(now: Date = Date()): String {
        val stamp = newDateFormat().format(now)
        return "${PREFIX}${stamp}.db"
    }

    fun parse(filename: String): WebDavBackupFile? {
        val match = pattern.matchEntire(filename) ?: return null
        val timestamp = try {
            newDateFormat().parse("${match.groupValues[1]}-${match.groupValues[2]}")?.time
        } catch (e: ParseException) {
            null
        } ?: return null
        return WebDavBackupFile(filename, timestamp)
    }
}

data class WebDavBackupFile(val name: String, val timestamp: Long)
