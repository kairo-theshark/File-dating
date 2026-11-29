package dev.kairo.filedating.data.scanner

import android.os.Environment
import android.webkit.MimeTypeMap
import dev.kairo.filedating.domain.model.CleanableItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Scans user directories (Downloads, Documents, etc.) and any files larger than 5 MB
 * across internal storage, strictly excluding Android/, hidden dot-paths, and photo/video media.
 */
class FileScanner {

    suspend fun scan(): List<CleanableItem.FileItem> = withContext(Dispatchers.IO) {
        val root = Environment.getExternalStorageDirectory()
        if (!root.exists() || !root.canRead()) return@withContext emptyList()

        val rootPath = root.absolutePath
        val userFolderPaths = setOf(
            File(root, Environment.DIRECTORY_DOWNLOADS).absolutePath,
            File(root, Environment.DIRECTORY_DOCUMENTS).absolutePath,
        )

        val collected = ArrayList<CleanableItem.FileItem>()
        val stack = ArrayDeque<File>()
        stack.addLast(root)

        while (stack.isNotEmpty()) {
            val dir = stack.removeLast()
            val children = dir.listFiles() ?: continue

            for (entry in children) {
                val name = entry.name
                if (name.startsWith(".")) continue

                if (entry.isDirectory) {
                    if (isExcludedDirectory(entry, rootPath)) continue
                    stack.addLast(entry)
                } else if (entry.isFile) {
                    val size = entry.length()
                    if (size <= 0L) continue
                    if (isMediaFile(entry)) continue

                    val inUserFolder = userFolderPaths.any { prefix ->
                        entry.absolutePath.startsWith("$prefix/")
                    }
                    if (!inUserFolder && size <= LARGE_FILE_THRESHOLD_BYTES) continue

                    collected.add(
                        CleanableItem.FileItem(
                            id = "file_${entry.absolutePath}",
                            displayName = name,
                            sizeBytes = size,
                            relevantTimestampMs = entry.lastModified(),
                            absolutePath = entry.absolutePath,
                            extension = entry.extension.lowercase(Locale.US),
                            parentFolder = entry.parentFile?.name ?: "Внутренняя память",
                        ),
                    )
                }
            }
        }
        collected
    }

    private fun isExcludedDirectory(dir: File, rootPath: String): Boolean {
        val path = dir.absolutePath
        return path == "$rootPath/Android" || path.startsWith("$rootPath/Android/")
    }

    private fun isMediaFile(file: File): Boolean {
        val ext = file.extension.lowercase(Locale.US)
        if (ext in MEDIA_EXTENSIONS) return true
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: return false
        return mime.startsWith("image/") || mime.startsWith("video/")
    }

    private companion object {
        const val LARGE_FILE_THRESHOLD_BYTES = 5L * 1024L * 1024L

        val MEDIA_EXTENSIONS = setOf(
            "jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp", "dng", "raw",
            "mp4", "mkv", "mov", "avi", "webm", "3gp", "m4v", "ts",
        )
    }
}
