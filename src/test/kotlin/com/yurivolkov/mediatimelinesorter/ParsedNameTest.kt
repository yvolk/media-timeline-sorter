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

import io.kotest.matchers.shouldBe
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.Instant

class ParsedNameTest {
    @ParameterizedTest
    @CsvSource(
        "00010-yp0038.jpg, 10, yp0038.jpg, true, yp, 38, jpg",
        "-yp0038.jpg, 0, yp0038.jpg, true, yp, 38, jpg",
        "yp38.jpg, 0, yp38.jpg, true, yp, 38, jpg",
        "1-yp38.mp4, 1, yp38.mp4, true, yp, 38, mp4",
        "zagv036-вода-бурлит.mov, 0, zagv036-вода-бурлит.mov, true, zagv, 36, mov",
    )
    fun parse(
        name: String,
        globalOrder: Long,
        permanentNamePart: String,
        hasSourceTimeline: Boolean,
        sourceKey: String,
        sourceOrder: Long,
        extension: String,
    ) {
        val parsedName = ParsedName.parse(name)
        parsedName.globalOrder shouldBe globalOrder
        parsedName.permanentNamePart shouldBe permanentNamePart
        parsedName.hasSourceTimeline() shouldBe hasSourceTimeline
        parsedName.sourceKey shouldBe sourceKey
        parsedName.sourceOrder shouldBe sourceOrder
        parsedName.extension shouldBe extension
    }

    @ParameterizedTest
    @CsvSource(
        "yv015-VID_20200718_210725000.mp4, 2020-07-18T21:07:25Z",
        "yv015-VID_20200718_210725.mp4, 1970-01-01T00:00:00Z",
        "yv015-VID_20200718_210725000_Organic_Maps.mp4, 1970-01-01T00:00:00Z",
        "yv015-20200718_210725000.mp4, 2020-07-18T21:07:25Z",
        "yv015-20200718_210725000-super.mp4, 2020-07-18T21:07:25Z",
        "yv015-20200718_210725000~2.mp4, 2020-07-18T21:07:25Z",
        "125-yv015-VID_20200718_210725000.mp4, 2020-07-18T21:07:25Z",
        "003-yv015-VID_20200718_210725000-best-clip.mp4, 2020-07-18T21:07:25Z",
        "zagv036-вода-бурлит.mov, 1970-01-01T00:00:00Z",
        "yp003-20200718_210725000-10.jpg, 2020-07-18T21:07:25Z",
        "yp003-20200718_210725910.jpg, 2020-07-18T21:07:25.910Z",
        "yp003-20200718_210725910.MP.jpg, 2020-07-18T21:07:25.910Z",
    )
    fun parseTime(name: String, expected: Instant) {
        ParsedName.parse(name).parsedTime shouldBe expected.toEpochMilli()
    }
}
