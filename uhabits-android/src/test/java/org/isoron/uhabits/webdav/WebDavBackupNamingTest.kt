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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WebDavBackupNamingTest {
    @Test
    fun parsesValidFilename() {
        val parsed = WebDavBackupNaming.parse("sovereignhabits-backup-20250102-1345.db")
        assertNotNull(parsed)
        assertEquals("sovereignhabits-backup-20250102-1345.db", parsed!!.name)
    }

    @Test
    fun ignoresInvalidFilename() {
        val parsed = WebDavBackupNaming.parse("loop-backup-20250102.db")
        assertNull(parsed)
    }

    @Test
    fun sortsByTimestampDescending() {
        val items = listOf(
            WebDavBackupNaming.parse("sovereignhabits-backup-20250102-1345.db")!!,
            WebDavBackupNaming.parse("sovereignhabits-backup-20240102-1345.db")!!
        )
        val sorted = items.sortedByDescending { it.timestamp }
        assertEquals("sovereignhabits-backup-20250102-1345.db", sorted[0].name)
    }
}
