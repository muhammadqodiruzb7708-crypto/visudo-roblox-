package dev.visudo

import java.io.File

object Scripts {
    fun save(file: File, text: String) {
        val tmp = File(file.path + ".tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) file.writeText(text)
    }

    fun all(dir: File): List<File> =
        dir.listFiles { f -> f.extension == "luau" }.orEmpty().sortedBy { it.name }

    fun create(dir: File, text: String = ""): File {
        var n = 1
        while (File(dir, "script$n.luau").exists()) n++
        return File(dir, "script$n.luau").also { save(it, text) }
    }

    /** Returns null if the name is empty or taken. */
    fun rename(file: File, input: String): File? {
        val base = input.trim().removeSuffix(".luau").filter { it.isLetterOrDigit() || it in "_- " }.take(60).trim()
        if (base.isEmpty()) return null
        val target = File(file.parentFile, "$base.luau")
        return if (!target.exists() && file.renameTo(target)) target else null
    }
}
