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

import android.net.Uri
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.File
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class WebDavClient(private val config: WebDavConfig) : AutoCloseable {
    private val baseUrl: String = config.baseUrl.trim().trimEnd('/') + "/"
    private val authHeader = Credentials.basic(config.username, config.password)
    private val client: OkHttpClient = buildClient()

    fun propfind(depth: Int): WebDavResponse {
        val request = Request.Builder()
            .url(baseUrl)
            .header("Authorization", authHeader)
            .header("Depth", depth.toString())
            .header("Accept", "application/xml")
            .method("PROPFIND", ByteArray(0).toRequestBody(null))
            .build()
        return execute(request)
    }

    fun put(filename: String, file: File): WebDavResponse {
        val request = Request.Builder()
            .url(resolve(filename))
            .header("Authorization", authHeader)
            .method("PUT", file.readBytes().toRequestBody(OCTET_STREAM))
            .build()
        return execute(request)
    }

    fun get(filename: String): ByteArray {
        val request = Request.Builder()
            .url(resolve(filename))
            .header("Authorization", authHeader)
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw WebDavException("GET failed with status ${response.code}")
            }
            return response.body?.bytes() ?: ByteArray(0)
        }
    }

    fun delete(filename: String): WebDavResponse {
        val request = Request.Builder()
            .url(resolve(filename))
            .header("Authorization", authHeader)
            .delete()
            .build()
        return execute(request)
    }

    fun mkcol(): WebDavResponse {
        val request = Request.Builder()
            .url(baseUrl)
            .header("Authorization", authHeader)
            .method("MKCOL", ByteArray(0).toRequestBody(null))
            .build()
        return execute(request)
    }

    fun resolve(filename: String): String {
        val encoded = Uri.encode(filename)
        return java.net.URI(baseUrl).resolve(encoded).toString()
    }

    override fun close() {
        // OkHttpClient does its own pooling; nothing to close.
    }

    private fun execute(request: Request): WebDavResponse {
        client.newCall(request).execute().use { response ->
            return response.toWebDavResponse()
        }
    }

    private fun Response.toWebDavResponse(): WebDavResponse {
        val body = body?.string().orEmpty()
        return WebDavResponse(code, message, body)
    }

    private fun buildClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        if (config.allowSelfSigned) {
            val trustAllCerts = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<java.security.cert.X509Certificate>, authType: String) = Unit
                    override fun checkServerTrusted(chain: Array<java.security.cert.X509Certificate>, authType: String) = Unit
                    override fun getAcceptedIssuers(): Array<java.security.cert.X509Certificate> = emptyArray()
                }
            )
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, java.security.SecureRandom())
            builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            builder.hostnameVerifier(HostnameVerifier { _, _ -> true })
        }

        return builder.build()
    }

    companion object {
        private val OCTET_STREAM = "application/octet-stream".toMediaType()
    }
}

data class WebDavResponse(val code: Int, val message: String?, val body: String)
