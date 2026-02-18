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

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import java.util.Base64

class WebDavJvmIntegrationTest {
    @Test
    fun webdavRoundTrip() {
        val client = OkHttpClient()
        val filename = "sovereignhabits-test-${System.currentTimeMillis()}.txt"
        val payload = "hello-webdav".toByteArray(StandardCharsets.UTF_8)

        val propfind = execute(
            client,
            request("PROPFIND", BASE_URL)
                .header("Depth", "0")
                .method("PROPFIND", ByteArray(0).toRequestBody(null))
        )
        assertEquals(
            "PROPFIND expected 207, got ${propfind.code}. Body: ${snippet(propfind.body)}",
            207,
            propfind.code
        )

        val put = execute(
            client,
            request("PUT", BASE_URL + filename)
                .method("PUT", payload.toRequestBody(OCTET_STREAM))
        )
        assertTrue(put.code == 201 || put.code == 204)

        val list = execute(
            client,
            request("PROPFIND", BASE_URL)
                .header("Depth", "1")
                .method("PROPFIND", ByteArray(0).toRequestBody(null))
        )
        assertEquals(
            "PROPFIND Depth:1 expected 207, got ${list.code}. Body: ${snippet(list.body)}",
            207,
            list.code
        )
        assertTrue(list.body.contains(filename))

        val get = execute(
            client,
            request("GET", BASE_URL + filename)
                .get()
        )
        assertEquals(String(payload, StandardCharsets.UTF_8), get.body)

        val del = execute(
            client,
            request("DELETE", BASE_URL + filename)
                .delete()
        )
        assertEquals(204, del.code)
    }

    private fun request(method: String, url: String): Request.Builder {
        return Request.Builder()
            .url(url)
            .header("Authorization", basicAuth(USERNAME, PASSWORD))
            .header("Accept", "*/*")
            .header("User-Agent", "SovereignHabits-Test")
    }

    private fun execute(client: OkHttpClient, builder: Request.Builder): HttpResult {
        client.newCall(builder.build()).execute().use { response ->
            return HttpResult(response.code, response.body?.string().orEmpty())
        }
    }

    private fun basicAuth(username: String, password: String): String {
        val token = Base64.getEncoder().encodeToString("$username:$password".toByteArray(StandardCharsets.UTF_8))
        return "Basic $token"
    }

    private data class HttpResult(val code: Int, val body: String)

    companion object {
        private val BASE_URL = env("WEBDAV_URL")
            ?: "http://localhost:8080/remote.php/dav/files/test/SovereignHabits/"
        private val USERNAME = env("WEBDAV_USER") ?: "test"
        private val PASSWORD = env("WEBDAV_PASS") ?: "testpass"
        private val OCTET_STREAM = "application/octet-stream".toMediaType()

        private fun env(key: String): String? {
            val value = System.getenv(key)?.trim()
            return if (value.isNullOrEmpty()) null else value
        }

        private fun snippet(body: String, max: Int = 300): String {
            val sanitized = body.replace(Regex("\\s+"), " ").trim()
            return if (sanitized.length <= max) sanitized else sanitized.substring(0, max) + "…"
        }
    }
}
