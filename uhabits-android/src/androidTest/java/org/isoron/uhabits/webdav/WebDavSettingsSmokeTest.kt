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
import android.content.Intent
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.preference.PreferenceManager
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiObjectNotFoundException
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import org.isoron.uhabits.R
import org.isoron.uhabits.activities.settings.SettingsActivity
import org.isoron.uhabits.webdav.WebDavKeys
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WebDavSettingsSmokeTest {
    private lateinit var device: UiDevice
    private lateinit var context: Context

    private val defaultUrl = "http://10.0.2.2:8080/remote.php/dav/files/test/SovereignHabits/"

    @Before
    fun setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        context = ApplicationProvider.getApplicationContext()
        launchSettings()
    }

    @Test
    fun webdavSettingsFlowDoesNotCrash() {
        val args = InstrumentationRegistry.getArguments()
        val url = args.getString("WEBDAV_URL")?.trim().orEmpty().ifEmpty { defaultUrl }
        val user = args.getString("WEBDAV_USER")?.trim().orEmpty()
        val pass = args.getString("WEBDAV_PASS")?.trim().orEmpty()

        openWebDavSettings()
        if (url.startsWith("http://")) {
            toggleAllowHttpIfNeeded()
        }

        setEditPreference(context.getString(R.string.nextcloud_webdav_url), url)
        if (user.isNotEmpty()) {
            setEditPreference(context.getString(R.string.nextcloud_webdav_username), user)
        }
        if (pass.isNotEmpty()) {
            setEditPreference(context.getString(R.string.nextcloud_webdav_password), pass)
        }

        clickPreferenceOrFail(context.getString(R.string.nextcloud_webdav_test_connection))
        assertMessageShown(
            listOf(
                context.getString(R.string.nextcloud_webdav_test_ok),
                context.getString(R.string.nextcloud_webdav_test_failed)
            ),
            timeoutMs = 20000
        )

        clickPreferenceOrFail(context.getString(R.string.nextcloud_webdav_list_backups))
        assertListBackupsResult()

        clickPreferenceOrFail(context.getString(R.string.nextcloud_webdav_sync_now))
        assertMessageShown(
            listOf(
                context.getString(R.string.nextcloud_webdav_sync_ok),
                context.getString(R.string.nextcloud_webdav_sync_failed)
            ),
            timeoutMs = 30000
        )

        assertNotNull(device.findObject(By.text(context.getString(R.string.nextcloud_webdav_sync))))
    }

    private fun launchSettings() {
        val intent = Intent(context, SettingsActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        device.wait(Until.hasObject(By.pkg(context.packageName).depth(0)), 5000)
        device.waitForIdle()
    }

    private fun openWebDavSettings() {
        val title = context.getString(R.string.nextcloud_webdav)
        if (!clickPreferenceIfFound(title)) {
            if (!clickPreferenceIfFound("WebDAV", contains = true)) {
                fail("Preference not found: $title")
            }
        }
        device.wait(Until.hasObject(By.text(context.getString(R.string.nextcloud_webdav_credentials))), 5000)
    }

    private fun setEditPreference(title: String, value: String) {
        clickPreferenceOrFail(title)
        val field = device.wait(Until.findObject(By.res("android:id/edit")), 3000)
        assertNotNull(field)
        field.setText(value)
        device.findObject(By.res("android:id/button1"))?.click()
        device.waitForIdle()
    }

    private fun toggleAllowHttpIfNeeded() {
        val title = context.getString(R.string.nextcloud_webdav_allow_http_local)
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        if (!prefs.getBoolean(WebDavKeys.ALLOW_HTTP_LOCAL, false)) {
            scrollToText(title)?.click()
            device.waitForIdle()
        }
    }

    private fun clickPreferenceIfFound(text: String, contains: Boolean = false): Boolean {
        val obj = if (contains) {
            scrollToTextContains(text)
        } else {
            scrollToText(text)
        }
        if (obj == null) return false
        obj.click()
        device.waitForIdle()
        return true
    }

    private fun clickPreferenceOrFail(text: String) {
        if (!clickPreferenceIfFound(text)) {
            fail("Preference not found: $text")
        }
    }

    private fun scrollToText(text: String): UiObject2? {
        device.findObject(By.text(text))?.let { return it }
        val selectors = listOf(
            UiSelector().className("androidx.preference.PreferenceRecyclerView"),
            UiSelector().className("androidx.recyclerview.widget.RecyclerView"),
            UiSelector().scrollable(true)
        )
        for (selector in selectors) {
            try {
                val scrollable = UiScrollable(selector)
                scrollable.setAsVerticalList()
                scrollable.scrollTextIntoView(text)
                device.findObject(By.text(text))?.let { return it }
            } catch (_: UiObjectNotFoundException) {
                continue
            }
        }
        return null
    }

    private fun scrollToTextContains(text: String): UiObject2? {
        device.findObject(By.textContains(text))?.let { return it }
        val selectors = listOf(
            UiSelector().className("androidx.preference.PreferenceRecyclerView"),
            UiSelector().className("androidx.recyclerview.widget.RecyclerView"),
            UiSelector().scrollable(true)
        )
        for (selector in selectors) {
            try {
                val scrollable = UiScrollable(selector)
                scrollable.setAsVerticalList()
                scrollable.scrollTextIntoView(text)
                device.findObject(By.textContains(text))?.let { return it }
            } catch (_: UiObjectNotFoundException) {
                continue
            }
        }
        return null
    }

    private fun assertMessageShown(prefixes: List<String>, timeoutMs: Long) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            for (prefix in prefixes) {
                if (device.hasObject(By.textContains(prefix))) return
            }
            SystemClock.sleep(300)
        }
        fail("Expected message not shown: ${prefixes.joinToString()}")
    }

    private fun assertListBackupsResult() {
        val failed = context.getString(R.string.nextcloud_webdav_list_failed)
        val none = context.getString(R.string.nextcloud_webdav_no_backups)
        val title = context.getString(R.string.nextcloud_webdav_list_backups)

        val deadline = SystemClock.uptimeMillis() + 20000
        while (SystemClock.uptimeMillis() < deadline) {
            if (device.hasObject(By.textContains(failed))) {
                fail("List backups failed")
            }
            if (device.hasObject(By.textContains(none))) {
                return
            }
            if (device.hasObject(By.text(title))) {
                device.findObject(By.res("android:id/button2"))?.click()
                return
            }
            SystemClock.sleep(300)
        }
        fail("No list backups result found")
    }
}
