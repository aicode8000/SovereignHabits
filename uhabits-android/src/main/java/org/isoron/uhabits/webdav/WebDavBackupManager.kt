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
import kotlinx.coroutines.delay
import org.isoron.uhabits.AndroidDirFinder
import org.isoron.uhabits.utils.DatabaseUtils
import java.io.File
import java.io.IOException

class WebDavBackupManager(
    private val context: Context,
    private val config: WebDavConfig
) {
    suspend fun testConnectionDetailed(): WebDavOperationResult = withClient { client ->
        try {
            val response = retryWithBackoff { client.propfind(depth = 0) }
            val ok = response.code == 207
            WebDavOperationResult(
                success = ok,
                statusCode = response.code,
                statusMessage = response.message
            )
        } catch (e: Exception) {
            WebDavOperationResult(
                success = false,
                exceptionClass = e.javaClass.simpleName,
                exceptionMessage = e.message
            )
        }
    }

    suspend fun uploadAndVerify(): WebDavUploadResult = withClient { client ->
        try {
            val ensure = ensureFolderExists(client, createIfMissing = true)
            if (!ensure.success) return@withClient WebDavUploadResult(ensure, null)

            val backupFile = createLocalBackup()
            val remoteName = WebDavBackupNaming.buildFilename()
            val response = retryWithBackoff { client.put(remoteName, backupFile) }
            val ok = response.code in 200..299
            if (!ok) {
                return@withClient WebDavUploadResult(
                    WebDavOperationResult(
                        success = false,
                        statusCode = response.code,
                        statusMessage = response.message
                    ),
                    null
                )
            }

            val listResult = listRemoteBackupsInternal(client)
            if (!listResult.result.success) return@withClient WebDavUploadResult(listResult.result, null)
            val found = listResult.backups.any { it.name == remoteName }
            if (!found) {
                return@withClient WebDavUploadResult(
                    WebDavOperationResult(
                        success = false,
                        statusMessage = "Uploaded file not found in listing"
                    ),
                    null
                )
            }

            WebDavUploadResult(
                WebDavOperationResult(
                    success = true,
                    statusCode = response.code,
                    statusMessage = response.message
                ),
                remoteName
            )
        } catch (e: Exception) {
            WebDavUploadResult(
                WebDavOperationResult(
                    success = false,
                    exceptionClass = e.javaClass.simpleName,
                    exceptionMessage = e.message
                ),
                null
            )
        }
    }

    suspend fun listRemoteBackupsDetailed(): WebDavListResult = withClient { client ->
        listRemoteBackupsInternal(client)
    }

    suspend fun downloadAndRestore(backup: WebDavBackupFile) = withClient { client ->
        val bytes = retryWithBackoff { client.get(backup.name) }
        val tempFile = File.createTempFile("webdav-restore", ".db", context.cacheDir)
        tempFile.writeBytes(bytes)
        DatabaseUtils.restoreDatabaseFromFile(context, tempFile)
        tempFile.delete()
    }

    suspend fun rotateRemoteBackups(keepLastN: Int): Int = withClient { client ->
        val backups = listRemoteBackupsInternal(client).backups
        val toDelete = backups.drop(keepLastN.coerceAtLeast(0))
        var deleted = 0
        for (backup in toDelete) {
            val response = retryWithBackoff { client.delete(backup.name) }
            if (response.code in 200..299) deleted += 1
        }
        deleted
    }

    private fun createLocalBackup(): File {
        val dir = AndroidDirFinder(context).getFilesDir("Backups")
            ?: throw IOException("Backup directory unavailable")
        val path = DatabaseUtils.saveDatabaseCopy(context, dir)
        return File(path)
    }

    private suspend fun <T> withClient(block: suspend (WebDavClient) -> T): T {
        WebDavClient(config).use { client ->
            return block(client)
        }
    }

    private suspend fun ensureFolderExists(
        client: WebDavClient,
        createIfMissing: Boolean
    ): WebDavOperationResult {
        val response = retryWithBackoff { client.propfind(depth = 0) }
        if (response.code == 207) {
            return WebDavOperationResult(true, response.code, response.message)
        }
        if (response.code == 404 && createIfMissing) {
            val mkcol = retryWithBackoff { client.mkcol() }
            if (mkcol.code == 201 || mkcol.code == 204) {
                return WebDavOperationResult(true, mkcol.code, mkcol.message)
            }
            if (mkcol.code == 405) {
                if (mkcol.body.contains("already exists", ignoreCase = true)) {
                    return WebDavOperationResult(true, mkcol.code, mkcol.message)
                }
            }
            return WebDavOperationResult(
                success = false,
                statusCode = mkcol.code,
                statusMessage = mkcol.message
            )
        }
        return WebDavOperationResult(
            success = false,
            statusCode = response.code,
            statusMessage = response.message
        )
    }

    private suspend fun listRemoteBackupsInternal(client: WebDavClient): WebDavListResult {
        val ensure = ensureFolderExists(client, createIfMissing = false)
        if (!ensure.success) return WebDavListResult(emptyList(), ensure)
        val response = retryWithBackoff { client.propfind(depth = 1) }
        if (response.code != 207) {
            return WebDavListResult(
                emptyList(),
                WebDavOperationResult(
                    success = false,
                    statusCode = response.code,
                    statusMessage = response.message
                )
            )
        }
        val names = WebDavXmlParser.extractFilenames(response.body)
        val backups = names.mapNotNull { WebDavBackupNaming.parse(it) }
            .sortedByDescending { it.timestamp }
        return WebDavListResult(backups, WebDavOperationResult(true, 207, response.message))
    }

    private suspend fun <T> retryWithBackoff(
        attempts: Int = 3,
        baseDelayMs: Long = 500,
        block: suspend () -> T
    ): T {
        var lastError: Throwable? = null
        for (attempt in 0 until attempts) {
            try {
                return block()
            } catch (e: Exception) {
                lastError = e
                if (attempt < attempts - 1) {
                    delay(baseDelayMs * (1 shl attempt))
                }
            }
        }
        throw lastError ?: WebDavException("Unknown error")
    }
}

data class WebDavListResult(val backups: List<WebDavBackupFile>, val result: WebDavOperationResult)

data class WebDavUploadResult(val result: WebDavOperationResult, val filename: String?)

class WebDavException(message: String) : RuntimeException(message)
