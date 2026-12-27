package com.yurivolkov.mediatimelinesorter

import java.io.IOException
import java.nio.file.DirectoryIteratorException
import java.nio.file.Files
import java.nio.file.Path

class Sorter(val dir: Path) {
    init {
        println("Processing the directory: ${dir.toAbsolutePath()}")
    }

    fun getFiles(): MutableList<MediaFile> {
        val files = mutableListOf<MediaFile>()
        try {
            Files.newDirectoryStream(dir).use { entries ->
                for (path in entries) {
                    if (Files.isRegularFile(path)) {
                        val file = MediaFile(path)
                        files.add(file)
                        println(file)
                    }
                }
            }
        } catch (e: IOException) {
            System.err.println(e)
        } catch (e: DirectoryIteratorException) {
            System.err.println(e)
        }
        return files
    }

    fun fixFileTime(files: List<MediaFile>) {
        for (timeline in files.groupBy { it.name.sourceKey }.values) {
            fixTimeForOneTimeline(timeline.sortedBy { it.name.sourceOrder })
        }
    }

    private fun fixTimeForOneTimeline(files: List<MediaFile>) {
        var previous = -1
        for (next in 0..files.size) {
            val end = files.getOrNull(next)
            if (end != null && !end.hasFirmTime()) continue

            // Adjust the whole interval if any file is out of order or past its upper bound.
            val interval = (previous + 1) until next
            if (interval.any { index ->
                    val time = files[index].bestTime
                    (index > 0 && files[index - 1].bestTime > time) || (end != null && time > end.bestTime)
                }
            ) {
                adjustTimes(files, previous, next)
            }

            if (end != null) {
                check(previous < 0 || files[previous].bestTime <= end.bestTime) {
                    "file 1 is older than file 2\n1. ${files[previous].nameAndTime()}\n2. ${end.nameAndTime()}"
                }
                end.tryToSetTimeFromName()
                previous = next
            }
        }
    }

    private fun adjustTimes(files: List<MediaFile>, previous: Int, next: Int) {
        val start = files.getOrNull(previous)
        val end = files.getOrNull(next)
        var lower = start?.fileTime ?: 0L
        var upper = if (end == null) 0L else (end.bestTime - 1000L * (next - previous)).coerceAtLeast(0)
        if (end != null && upper > 0 && upper < lower) {
            upper = lower + end.bestTime
        }

        val forward = if (start == null) 0L else start.bestTime - files[previous + 1].bestTime + 1000
        val backward = if (end == null) 0L else files[next - 1].bestTime + 1000 - end.bestTime
        val shift = when {
            forward > 0 -> forward
            backward > 0 -> -backward
            else -> return
        }

        var lastTime = lower
        for (index in (previous + 1) until next) {
            val file = files[index]
            var time = file.bestTime + shift
            if (time <= lastTime) time = lastTime + 1000
            if (lower > 0 && time <= lower) {
                time = lower
                lower += 1000
            }
            if (upper in 1..time) {
                time = upper
                upper += 1000
            }
            file.fileTime = time
            lastTime = time
        }
    }

    fun sort(files: MutableList<MediaFile>) {
        files.sort()
        val digits = calcNDigits(files.size)
        files.forEachIndexed { index, file ->
            file.fileName = "%0${digits}d-%s".format(index + 1, file.name.permanentNamePart)
        }
    }

    fun saveChanges(files: List<MediaFile>) {
        val saved = files.count { it.save() }
        println("Saved $saved of ${files.size} files")
    }

    fun calcNDigits(size: Int) = if (size == 0) 0 else size.toString().length
}
