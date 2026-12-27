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

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime
import java.util.Date
import kotlin.math.abs

private val firmTimeExtensions = setOf("jpg", "jpeg", "raw")

class MediaFile(val path: Path) : Comparable<MediaFile> {
    var fileName = path.fileName.toString()
    val name = ParsedName.parse(fileName)
    val fileTimeInitial = try {
        if (exists()) {
            Files.getLastModifiedTime(path).toMillis()
        } else {
            println("Not a file: $path")
            0L
        }
    } catch (e: IOException) {
        e.printStackTrace()
        0L
    }
    var fileTime = fileTimeInitial

    val targetPath: Path get() = path.resolveSibling(fileName)
    val bestTime: Long get() = if (name.parsedTime > 0) name.parsedTime else fileTime

    fun exists() = Files.isRegularFile(path)
    fun targetExists() = Files.isRegularFile(targetPath)
    fun hasSourceTimeline() = name.hasSourceTimeline()
    fun hasFirmTime() = name.parsedTime > 0 || name.extension.lowercase() in firmTimeExtensions

    fun tryToSetTimeFromName() {
        fileTime = bestTime
    }

    override fun compareTo(other: MediaFile) = fileTime.compareTo(other.fileTime)

    fun changed() = nameChanged() || timeChanged()
    fun nameChanged() = name.name != fileName
    fun timeChanged() = fileTime != fileTimeInitial

    fun save(): Boolean {
        if (!changed()) {
            println("No changes for ${name.name}")
            return false
        }
        if (!exists()) {
            System.err.println("Source doesn't exist: $path")
            return false
        }
        if (nameChanged()) {
            if (targetExists()) {
                System.err.println("Target exists for: $path, target: $targetPath")
                return false
            }
            if (!applyChange("Renaming ${name.name} to $fileName") { Files.move(path, targetPath) }) {
                return false
            }
        }
        if (timeChanged()) {
            if (!targetExists()) {
                System.err.println("Target doesn't exist for: $path, target: $targetPath")
                return false
            }
            val message = "Changing time of ${name.name}: ${timeDifference()} to ${Date(fileTime)}"
            return applyChange(message) {
                Files.setLastModifiedTime(targetPath, FileTime.fromMillis(fileTime))
            }
        }
        return true
    }

    private inline fun applyChange(message: String, action: () -> Unit): Boolean = try {
        action()
        println(message)
        true
    } catch (e: IOException) {
        System.err.println("$message, error:${e.message}")
        e.printStackTrace()
        false
    }

    private fun timeDifference(): String {
        val shift = fileTime - fileTimeInitial
        return when {
            abs(shift) > 600_000 -> "${shift / 60_000} min"
            abs(shift) > 10_000 -> "${shift / 1000} sec"
            else -> "$shift ms"
        }
    }

    fun nameAndTime(): String {
        val time = if (fileTime == 0L) " - " else Date(fileTime).toString()
        val change = if (timeChanged()) ", ${fileTime - fileTimeInitial}ms" else ""
        return "${name.name}, $time$change"
    }

    override fun toString(): String {
        val time = if (fileTime == 0L) " - " else Date(fileTime).toString()
        val change = if (timeChanged()) ", ${fileTime - fileTimeInitial}ms" else ""
        return "MediaFile{$name, $time$change}"
    }
}
