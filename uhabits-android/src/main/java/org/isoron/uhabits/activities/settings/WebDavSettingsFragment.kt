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
package org.isoron.uhabits.activities.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import androidx.preference.EditTextPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceDialogFragmentCompat
import androidx.preference.EditTextPreferenceDialogFragmentCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.isoron.uhabits.BuildConfig
import org.isoron.uhabits.R
import org.isoron.uhabits.activities.habits.list.ListHabitsActivity
import org.isoron.uhabits.utils.applyBottomInset
import org.isoron.uhabits.utils.StyledResources
import org.isoron.uhabits.utils.showMessage
import org.isoron.uhabits.webdav.WebDavBackupFile
import org.isoron.uhabits.webdav.WebDavBackupManager
import org.isoron.uhabits.webdav.WebDavKeys
import org.isoron.uhabits.webdav.WebDavOperationResult
import org.isoron.uhabits.webdav.WebDavPreferenceDataStore
import org.isoron.uhabits.webdav.WebDavSecureStore
import org.isoron.uhabits.webdav.WebDavSettings
import org.isoron.uhabits.webdav.WebDavSyncMode
import org.isoron.uhabits.webdav.WebDavSyncLogStore
import org.isoron.uhabits.webdav.WebDavSyncScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class WebDavSettingsFragment : PreferenceFragmentCompat() {
    private lateinit var secureStore: WebDavSecureStore

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        secureStore = WebDavSecureStore(requireContext())
        preferenceManager.preferenceDataStore = WebDavPreferenceDataStore(requireContext())
        setPreferencesFromResource(R.xml.preferences_webdav, rootKey)
        setupPreferences()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val sr = StyledResources(requireContext())
        view.setBackgroundColor(sr.getColor(R.attr.contrast0))
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onCreateRecyclerView(
        inflater: LayoutInflater?,
        parent: ViewGroup?,
        savedInstanceState: Bundle?,
    ): RecyclerView? {
        return super.onCreateRecyclerView(inflater, parent, savedInstanceState)
            .also { it?.applyBottomInset() }
    }

    override fun onResume() {
        super.onResume()
        WebDavSyncScheduler.scheduleFromSettings(requireContext())
        updateSummaries()
        if (!BuildConfig.DEBUG) {
            findPreference("webdavDebugCategory")?.isVisible = false
        }
    }

    override fun onDisplayPreferenceDialog(preference: Preference) {
        if (preference is EditTextPreference) {
            val dialog = PasteEditTextPreferenceDialogFragment.newInstance(preference.key)
            dialog.setTargetFragment(this, 0)
            dialog.show(parentFragmentManager, "EditTextPreferenceDialog")
            return
        }
        super.onDisplayPreferenceDialog(preference)
    }

    private fun setupPreferences() {
        val urlPref = findEditTextPreference(WebDavKeys.URL)
        urlPref?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { pref, newValue ->
            val url = (newValue as? String)?.trim().orEmpty()
            if (url.isNotBlank() && !isUrlAllowed(url)) {
                safeShowMessage(getString(R.string.nextcloud_webdav_invalid_url))
                return@OnPreferenceChangeListener false
            }
            val normalized = normalizeBaseUrl(url)
            if (pref is EditTextPreference) {
                pref.text = normalized
                updateSummariesWithOverrides(url = normalized)
            }
            false
        }

        val usernamePref = findEditTextPreference(WebDavKeys.USERNAME)
        usernamePref?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { pref, newValue ->
            if (pref is EditTextPreference) {
                pref.text = (newValue as? String).orEmpty()
                updateSummariesWithOverrides(username = pref.text)
            }
            false
        }

        val passwordPref = findEditTextPreference(WebDavKeys.PASSWORD)
        passwordPref?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { pref, newValue ->
            if (pref is EditTextPreference) {
                pref.text = (newValue as? String).orEmpty()
                updateSummariesWithOverrides(passwordSet = pref.text.isNotBlank())
            }
            false
        }

        val syncModePref = findListPreference(WebDavKeys.SYNC_MODE)
        syncModePref?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, newValue ->
            val mode = WebDavSyncMode.from(newValue as? String)
            WebDavSyncScheduler.schedule(requireContext(), mode)
            updateSummaries()
            true
        }

        val keepLastPref = findEditTextPreference(WebDavKeys.KEEP_LAST_N)
        keepLastPref?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { pref, newValue ->
            val value = (newValue as? String)?.toIntOrNull()
            if (value == null || value < 1) {
                safeShowMessage(getString(R.string.nextcloud_webdav_invalid_keep_last_n))
                return@OnPreferenceChangeListener false
            }
            if (pref is EditTextPreference) {
                pref.text = value.toString()
                updateSummaries()
            }
            false
        }

        val allowHttpPref = findPreference(WebDavKeys.ALLOW_HTTP_LOCAL)
        allowHttpPref?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, _ ->
            updateSummaries()
            true
        }

        findPreference("webdav_test_connection")?.setOnPreferenceClickListener {
            testConnection()
            true
        }
        findPreference("webdav_sync_now")?.setOnPreferenceClickListener {
            syncNow()
            true
        }
        findPreference("webdav_list_backups")?.setOnPreferenceClickListener {
            listBackups()
            true
        }
    }

    private fun testConnection() {
        withManager { manager ->
            val result = withContext(Dispatchers.IO) { manager.testConnectionDetailed() }
            logAttempt("TEST", result)
            if (result.success) {
                safeShowMessage(formatResultMessage(R.string.nextcloud_webdav_test_ok, result))
            } else {
                safeShowMessage(formatResultMessage(R.string.nextcloud_webdav_test_failed, result))
            }
            updateLastSyncLogSummary()
        }
    }

    private fun syncNow() {
        withManager { manager ->
            val upload = withContext(Dispatchers.IO) { manager.uploadAndVerify() }
            if (upload.result.success) {
                val keepLast = WebDavSettings(requireContext()).loadConfig()?.keepLastN
                    ?: WebDavSettings.DEFAULT_KEEP_LAST_N
                withContext(Dispatchers.IO) { manager.rotateRemoteBackups(keepLast) }
                safeShowMessage(formatResultMessage(R.string.nextcloud_webdav_sync_ok, upload.result))
            } else {
                safeShowMessage(formatResultMessage(R.string.nextcloud_webdav_sync_failed, upload.result))
            }
            logAttempt("UPLOAD", upload.result)
            updateLastSyncLogSummary()
        }
    }

    private fun listBackups() {
        withManager { manager ->
            val result = withContext(Dispatchers.IO) { manager.listRemoteBackupsDetailed() }
            if (!result.result.success) {
                safeShowMessage(formatResultMessage(R.string.nextcloud_webdav_list_failed, result.result))
                logAttempt("LIST", result.result)
                updateLastSyncLogSummary()
                return@withManager
            }
            if (result.backups.isEmpty()) {
                safeShowMessage(getString(R.string.nextcloud_webdav_no_backups))
                logAttempt("LIST", result.result)
                updateLastSyncLogSummary()
                return@withManager
            }
            logAttempt("LIST", result.result)
            updateLastSyncLogSummary()
            showBackupPicker(result.backups, manager)
        }
    }

    private fun showBackupPicker(backups: List<WebDavBackupFile>, manager: WebDavBackupManager) {
        val items = backups.map { formatBackupLabel(it) }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.nextcloud_webdav_list_backups))
            .setItems(items) { _, which ->
                confirmRestore(backups[which], manager)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun confirmRestore(backup: WebDavBackupFile, manager: WebDavBackupManager) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.nextcloud_webdav_restore_confirm_title))
            .setMessage(getString(R.string.nextcloud_webdav_restore_confirm_message))
            .setPositiveButton(android.R.string.ok) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val result = runCatching {
                        withContext(Dispatchers.IO) { manager.downloadAndRestore(backup) }
                    }
                    if (result.isSuccess) {
                        safeShowMessage(getString(R.string.nextcloud_webdav_restore_ok))
                        restartApp()
                    } else {
                        safeShowMessage(getString(R.string.nextcloud_webdav_restore_failed))
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun formatBackupLabel(backup: WebDavBackupFile): String {
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return df.format(Date(backup.timestamp)) + "  " + backup.name
    }

    private fun restartApp() {
        val intent = Intent(requireContext(), ListHabitsActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        Runtime.getRuntime().exit(0)
    }

    private fun withManager(block: suspend (WebDavBackupManager) -> Unit) {
        val config = WebDavSettings(requireContext()).loadConfig()
        if (config == null) {
            safeShowMessage(getString(R.string.nextcloud_webdav_missing_config))
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            block(WebDavBackupManager(requireContext(), config))
        }
    }

    private fun updateSummaries() {
        updateSummariesWithOverrides(null, null, null)
    }

    private fun updateSummariesWithOverrides(
        url: String? = null,
        username: String? = null,
        passwordSet: Boolean? = null
    ) {
        val urlPref = findEditTextPreference(WebDavKeys.URL)
        val urlValue = url ?: urlPref?.text.orEmpty()
        urlPref?.summary = urlValue.takeIf { it.isNotBlank() }
            ?: getString(R.string.nextcloud_webdav_url_summary)

        val usernamePref = findEditTextPreference(WebDavKeys.USERNAME)
        val userValue = username ?: secureStore.getUsername().orEmpty()
        usernamePref?.summary = if (userValue.isNotBlank()) userValue else getString(R.string.nextcloud_webdav_not_set)

        val passwordPref = findEditTextPreference(WebDavKeys.PASSWORD)
        val isSet = passwordSet ?: secureStore.hasPassword()
        passwordPref?.summary = if (isSet) {
            getString(R.string.nextcloud_webdav_set)
        } else {
            getString(R.string.nextcloud_webdav_not_set)
        }

        val keepLastPref = findEditTextPreference(WebDavKeys.KEEP_LAST_N)
        keepLastPref?.summary = getString(R.string.nextcloud_webdav_keep_last_n_summary)

        val syncModePref = findListPreference(WebDavKeys.SYNC_MODE)
        if (syncModePref != null) {
            val index = syncModePref.findIndexOfValue(syncModePref.value)
            if (index >= 0) {
                syncModePref.summary = syncModePref.entries[index]
            }
        }
        updateLastSyncLogSummary()
    }

    private fun updateLastSyncLogSummary() {
        val pref = findPreference("webdav_last_sync_log")
        if (pref != null) {
            pref.summary = WebDavSyncLogStore(requireContext()).summary()
        }
    }

    private fun logAttempt(label: String, result: WebDavOperationResult) {
        val host = runCatching {
            val url = WebDavSettings(requireContext()).loadConfig()?.baseUrl.orEmpty()
            java.net.URI(url).host ?: "unknown"
        }.getOrElse { "unknown" }
        val status = if (result.statusCode != null) {
            "$label HTTP ${result.statusCode} ${result.statusMessage.orEmpty()}".trim()
        } else {
            val error = listOfNotNull(result.exceptionClass, result.exceptionMessage).joinToString(": ")
            "$label ${error.ifBlank { "Error" }}".trim()
        }
        WebDavSyncLogStore(requireContext()).save(host, status)
    }

    private fun formatResultMessage(baseRes: Int, result: WebDavOperationResult): String {
        val base = getString(baseRes)
        return if (result.statusCode != null) {
            "$base (HTTP ${result.statusCode} ${result.statusMessage.orEmpty()})".trim()
        } else if (result.exceptionClass != null || result.exceptionMessage != null) {
            val error = listOfNotNull(result.exceptionClass, result.exceptionMessage).joinToString(": ")
            "$base ($error)".trim()
        } else {
            base
        }
    }

    private fun isUrlAllowed(url: String): Boolean {
        if (url.startsWith("https://")) return true
        if (!BuildConfig.DEBUG) return false
        if (!url.startsWith("http://")) return false
        val allowHttpLocal = preferenceManager.sharedPreferences
            ?.getBoolean(WebDavKeys.ALLOW_HTTP_LOCAL, false) ?: false
        if (!allowHttpLocal) return false
        return try {
            val host = java.net.URI(url).host ?: return false
            host == "10.0.2.2" || host.startsWith("192.168.")
        } catch (_: Exception) {
            false
        }
    }

    private fun normalizeBaseUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return trimmed
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun findEditTextPreference(key: String): EditTextPreference? {
        val pref = findPreference(key)
        return pref as? EditTextPreference
    }

    private fun findListPreference(key: String): ListPreference? {
        val pref = findPreference(key)
        return pref as? ListPreference
    }

    private fun safeShowMessage(message: String) {
        val activity = activity ?: return
        activity.showMessage(message)
    }

    class PasteEditTextPreferenceDialogFragment : EditTextPreferenceDialogFragmentCompat() {
        override fun onPrepareDialogBuilder(builder: AlertDialog.Builder) {
            super.onPrepareDialogBuilder(builder)
            // Déclare le bouton ici pour qu'il soit créé, mais le listener
            // est posé dans onStart() — AlertDialog ferme le dialogue avant
            // d'exécuter le lambda de setNeutralButton, rendant dialog/field null.
            builder.setNeutralButton(R.string.paste, null)
        }

        override fun onStart() {
            super.onStart()
            (dialog as? AlertDialog)?.getButton(AlertDialog.BUTTON_NEUTRAL)
                ?.setOnClickListener {
                    val clipboard = context?.getSystemService(Context.CLIPBOARD_SERVICE)
                        as? ClipboardManager ?: return@setOnClickListener
                    val text = clipboard.primaryClip
                        ?.getItemAt(0)?.coerceToText(context)?.toString()
                        ?: return@setOnClickListener
                    val field = dialog?.findViewById<android.widget.EditText>(android.R.id.edit)
                        ?: return@setOnClickListener
                    field.setText(text)
                    field.setSelection(text.length)
                }
        }

        companion object {
            fun newInstance(key: String): PasteEditTextPreferenceDialogFragment {
                val fragment = PasteEditTextPreferenceDialogFragment()
                val args = Bundle(1)
                args.putString(PreferenceDialogFragmentCompat.ARG_KEY, key)
                fragment.arguments = args
                return fragment
            }
        }
    }
}
