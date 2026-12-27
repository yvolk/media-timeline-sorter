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

import io.kotest.assertions.withClue
import io.kotest.matchers.longs.shouldBeLessThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime

class SorterTest {
    private val baseTime = System.currentTimeMillis()

    @ParameterizedTest
    @CsvSource("0, 0", "1, 1", "9, 1", "10, 2", "99, 2", "100, 3", "999, 3", "1000, 4")
    fun calcNDigits(size: Int, expected: Int) {
        Sorter(Path.of("")).calcNDigits(size) shouldBe expected
    }

    @Test
    fun wholeProcess(@TempDir testFilesToChange: Path) {
        val yp38 = addFile(testFilesToChange, "yp0038.jpg", 0)
        val yp39 = addFile(testFilesToChange, "yp0039.mp4", -200)
        val yp40 = addFile(testFilesToChange, "yp0040.mp4", -200)
        val yp45 = addFile(testFilesToChange, "yp0045.jpg", 300)

        val yc19 = addFile(testFilesToChange, "yc019.jpg", -500)
        val yc21 = addFile(testFilesToChange, "yc021.mp4", -1000)
        val yc50 = addFile(testFilesToChange, "yc050.mp4", -850)

        val pa1 = addFile(testFilesToChange, "pa1.mp4", 0)
        val pa2 = addFile(testFilesToChange, "pa2.mp4", -200)
        val pa3 = addFile(testFilesToChange, "pa3.jpg", -1010)
        val pa4 = addFile(testFilesToChange, "pa4.jpg", 300)

        val s1468 = addFile(testFilesToChange, "s1468.jpg", 100)
        val s1469 = addFile(testFilesToChange, "s1469.mp4", 10000)
        val s1470 = addFile(testFilesToChange, "s1470.jpg", 150)

        addFile(testFilesToChange, "056-ri055-IMG_6392.JPG", -2)
        val ri058 = addFile(testFilesToChange, "057-ri058-IMG_6401.JPG", 98)
        addFile(testFilesToChange, "111-ri126-IMG_6831.JPG", 5000)
        addFile(testFilesToChange, "112-ri056-IMG_6394.MOV", 10000)
        addFile(testFilesToChange, "113-ri067-IMG_6475.MOV", 10100)
        val ri057 = addFile(testFilesToChange, "121-ri057-IMG_6395.MOV", 11000)
        addFile(testFilesToChange, "122-ri086-IMG_6627.MOV", 11010)
        addFile(testFilesToChange, "123-ri127-1ccf9068-ae59-40a2-848b-91b16244b4b3.jpg", 10100)

        val sorter = Sorter(testFilesToChange)
        var files = sorter.getFiles()
        sorter.fixFileTime(files)
        sorter.sort(files)
        sorter.saveChanges(files)

        files = sorter.getFiles()

        var time1 = 0
        assertTime(files, yp38, time1)
        assertTime(files, yp39, time1 + 1)
        assertTime(files, yp40, time1 + 2)
        assertTime(files, yp45, 300)

        time1 = -500
        assertTime(files, yc19, time1)
        assertTime(files, yc21, time1 + 1)
        assertTime(files, yc50, time1 + 1 + 150)

        time1 = -1010
        assertTime(files, pa3, time1)
        assertTime(files, pa4, 300)
        assertTime(files, pa1, time1 - 3)
        assertTime(files, pa2, time1 - 2)

        assertTime(files, s1468, 100)
        assertTime(files, s1469, 148)
        assertTime(files, s1470, 150)
        val s1469s = s1469.getSameFile(files)
        val s1470s = s1470.getSameFile(files)
        s1469s.name.globalOrder shouldBeLessThan s1470s.name.globalOrder

        val ri057s = ri057.getSameFile(files)
        val ri058s = ri058.getSameFile(files)
        ri057s.name.globalOrder shouldBeLessThan ri058s.name.globalOrder
    }

    private fun MediaFile.getSameFile(files: List<MediaFile>) =
        files.single { it.name.permanentNamePart == name.permanentNamePart }

    private fun assertTime(files: List<MediaFile>, file: MediaFile, seconds: Int) {
        withClue(file.name.name) {
            (file.getSameFile(files).fileTime - baseTime) shouldBe seconds * 1000L
        }
    }

    private fun addFile(dir: Path, fileName: String, seconds: Int): MediaFile {
        val path = Files.createFile(dir.resolve(fileName))
        Files.setLastModifiedTime(path, FileTime.fromMillis(baseTime + seconds * 1000L))
        return MediaFile(path)
    }
}
