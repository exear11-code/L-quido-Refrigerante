package com.hyperboost.pro.util

import android.content.Context
import android.os.Environment
import com.hyperboost.pro.model.CleanCategory
import com.hyperboost.pro.model.CleanableFileItem
import java.io.File
import java.util.Locale

object CleanerHelper {

    private const val LARGE_FILE_THRESHOLD = 50L * 1024L * 1024L // 50 MB
    private val TEMP_EXTENSIONS = setOf("tmp", "temp", "log", "bak", "cache", "chk")

    fun scanAllCategories(context: Context): List<CleanableFileItem> {
        val results = mutableListOf<CleanableFileItem>()

        // 1. Caché interna y externa propia
        scanDirForTemp(context.cacheDir, CleanCategory.TEMP, results)
        context.externalCacheDir?.let { scanDirForTemp(it, CleanCategory.TEMP, results) }

        // 2. Almacenamiento compartido (requiere MANAGE_EXTERNAL_STORAGE en Android 11+)
        val root = Environment.getExternalStorageDirectory()
        if (root != null && root.exists() && root.canRead()) {
            walkStorage(root, results, depth = 0)
        }

        return results.sortedByDescending { it.sizeBytes }
    }

    private fun scanDirForTemp(dir: File, category: CleanCategory, out: MutableList<CleanableFileItem>) {
        val files = dir.listFiles() ?: return
        for (f in files) {
            if (f.isDirectory) {
                scanDirForTemp(f, category, out)
            } else if (f.length() > 0) {
                out.add(
                    CleanableFileItem(
                        path = f.absolutePath,
                        name = f.name,
                        sizeBytes = f.length(),
                        category = category
                    )
                )
            }
        }
    }

    private fun walkStorage(dir: File, out: MutableList<CleanableFileItem>, depth: Int) {
        if (depth > 5) return
        val nameLower = dir.name.lowercase(Locale.getDefault())
        if (nameLower == "android" && depth == 1) {
            // Evitar tocar datos protegidos de otras apps, solo revisar thumbnails/temp comunes
            return
        }

        val files = dir.listFiles() ?: return
        if (files.isEmpty() && depth > 1) {
            out.add(
                CleanableFileItem(
                    path = dir.absolutePath,
                    name = "${dir.name} (Carpeta vacía)",
                    sizeBytes = 0L,
                    category = CleanCategory.OTHER
                )
            )
            return
        }

        for (file in files) {
            if (file.isDirectory) {
                if (file.name.equals(".thumbnails", ignoreCase = true) ||
                    file.name.equals("cache", ignoreCase = true)
                ) {
                    scanDirForTemp(file, CleanCategory.DEEP, out)
                } else {
                    walkStorage(file, out, depth + 1)
                }
            } else {
                val ext = file.extension.lowercase(Locale.getDefault())
                val size = file.length()
                when {
                    ext in TEMP_EXTENSIONS -> {
                        out.add(CleanableFileItem(file.absolutePath, file.name, size, CleanCategory.TEMP))
                    }
                    ext == "apk" -> {
                        out.add(CleanableFileItem(file.absolutePath, "${file.name} (Instalador APK)", size, CleanCategory.OTHER))
                    }
                    size >= LARGE_FILE_THRESHOLD -> {
                        out.add(CleanableFileItem(file.absolutePath, file.name, size, CleanCategory.LARGE, selected = false))
                    }
                }
            }
        }
    }

    fun deleteItems(items: List<CleanableFileItem>): Pair<Int, Long> {
        var deletedCount = 0
        var freedBytes = 0L
        for (item in items) {
            val f = File(item.path)
            if (f.exists()) {
                val size = if (f.isFile) f.length() else 0L
                if (f.deleteRecursively()) {
                    deletedCount++
                    freedBytes += size
                }
            }
        }
        return deletedCount to freedBytes
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.getDefault(), "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.getDefault(), "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.getDefault(), "%.0f KB", kb)
            else -> "$bytes B"
        }
    }
}
