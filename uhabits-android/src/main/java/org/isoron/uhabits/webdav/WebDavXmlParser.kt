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
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

object WebDavXmlParser {
    fun extractFilenames(xml: String): List<String> {
        val docBuilder = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder()
        val doc = docBuilder.parse(ByteArrayInputStream(xml.toByteArray()))
        val responses = doc.getElementsByTagNameNS("*", "response")
        val result = mutableListOf<String>()
        for (i in 0 until responses.length) {
            val response = responses.item(i) as? Element ?: continue
            val hrefNodes = response.getElementsByTagNameNS("*", "href")
            if (hrefNodes.length == 0) continue
            val href = hrefNodes.item(0).textContent ?: continue
            val decoded = Uri.decode(href)
            if (decoded.endsWith("/")) continue
            val path = Uri.parse(decoded).path ?: decoded
            val name = path.substringAfterLast('/')
            if (name.isNotBlank()) result.add(name)
        }
        return result
    }
}
