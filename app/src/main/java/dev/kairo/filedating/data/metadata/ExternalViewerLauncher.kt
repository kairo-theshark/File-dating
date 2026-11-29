package dev.kairo.filedating.data.metadata

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import dev.kairo.filedating.domain.model.CleanableItem
import java.io.File

/**
 * Launches external system video players using MediaStore URIs or FileProvider fallback.
 */
object ExternalViewerLauncher {

    fun openVideo(context: Context, video: CleanableItem.VideoItem): Boolean {
        val targetUri = video.filePath
            ?.let { path -> File(path).takeIf { it.exists() } }
            ?.let { file ->
                runCatching {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file,
                    )
                }.getOrNull()
            } ?: video.contentUri

        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(targetUri, video.mimeType.ifBlank { "video/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return runCatching {
            val chooser = Intent.createChooser(viewIntent, "Открыть в плеере").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
