package com.yurivolkov.mediatimelinesorter

import java.nio.file.Path

object Main {
    @JvmStatic
    fun main(args: Array<String>) {
        val sorter = Sorter(Path.of(""))
        val files = sorter.getFiles()
        sorter.fixFileTime(files)
        sorter.sort(files)
        sorter.saveChanges(files)
    }
}
