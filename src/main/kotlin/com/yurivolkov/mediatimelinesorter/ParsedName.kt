/*
 * Copyright (c) 2017 yvolk (Yuri Volkov), http://yurivolkov.com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.yurivolkov.mediatimelinesorter

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date

class ParsedName private constructor(val name: String) {
    companion object {
        fun parse(name: String) = ParsedName(name)
    }

    private val prefix = name.takeWhile { it in '0'..'9' }
    private val hasSeparator = name.getOrNull(prefix.length) == '-'
    val globalOrder = if (hasSeparator && prefix.isNotEmpty()) prefix.toLong() else 0L
    private val permanentStart = if (hasSeparator && name.length > prefix.length + 1) prefix.length + 1 else 0
    val permanentNamePart = name.substring(permanentStart)
    val sourceKey = permanentNamePart.takeWhile { it !in '0'..'9' && it != '-' }
        .takeIf { permanentNamePart.getOrNull(it.length) in '0'..'9' }.orEmpty()
    private val orderDigits = if (hasSourceTimeline()) {
        permanentNamePart.drop(sourceKey.length).takeWhile { it in '0'..'9' }
    } else {
        ""
    }
    val sourceOrder = if (orderDigits.isEmpty()) 0L else orderDigits.toLong()
    val extension = name.substringAfterLast('.', "")
    val parsedTime = parseTimeFromName()

    fun hasSourceTimeline() = sourceKey.isNotEmpty()

    val nameAfterSourceTimelineOrder: String
        get() = if (hasSourceTimeline()) {
            permanentNamePart.drop(sourceKey.length + orderDigits.length).removePrefix("-")
        } else {
            name
        }

    private fun parseTimeFromName(): Long {
        val timestamp = nameAfterSourceTimelineOrder.substringBeforeLast('.')
            .dropWhile { it !in '0'..'9' }
            .takeWhile { it != '-' && it != '~' && it != '.' }

        // Only timestamps with milliseconds are UTC. The local time zone is unknown.
        if (timestamp.length != 18) return 0L
        return try {
            SimpleDateFormat("yyyyMMdd_HHmmssSSSX").parse("${timestamp}+00").time
        } catch (_: ParseException) {
            0L
        }
    }

    override fun toString(): String {
        val time = if (parsedTime == 0L) "" else ", ${Date(parsedTime)}"
        return "ParsedName{name='$name', globalOrder='$globalOrder', indPermanentFileNamePart=$permanentStart, " +
            "sourceKey='$sourceKey', sourceOrder=$sourceOrder$time}"
    }
}
