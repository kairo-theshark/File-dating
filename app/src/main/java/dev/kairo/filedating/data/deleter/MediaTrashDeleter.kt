package dev.kairo.filedating.data.deleter

import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.provider.MediaStore

/**
 * Creates a single batch system Trash request via MediaStore.createTrashRequest (API 30+).
 */
class MediaTrashDeleter(private val context: Context) {

    fun createBatchTrashIntentSender(uris: List<Uri>): IntentSender? {
        if (uris.isEmpty()) return null
        val pendingIntent = MediaStore.createTrashRequest(
            context.contentResolver,
            uris,
            true,
        )
        return pendingIntent.intentSender
    }
}
