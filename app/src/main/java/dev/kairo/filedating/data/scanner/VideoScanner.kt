package dev.kairo.filedating.data.scanner

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import dev.kairo.filedating.domain.model.CleanableItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Scans device videos using MediaStore.Video, excluding already trashed entries.
 */
class VideoScanner(private val context: Context) {

    suspend fun scan(): List<CleanableItem.VideoItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<CleanableItem.VideoItem>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_MODIFIED,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.DATA,
        )

        val selection = "${MediaStore.MediaColumns.IS_TRASHED} = 0 AND ${MediaStore.Video.Media.SIZE} > 0"

        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            null,
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val modCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
            val addCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val dataCol = cursor.getColumnIndex(MediaStore.Video.Media.DATA)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val size = cursor.getLong(sizeCol)
                if (size <= 0L) continue

                val modifiedSec = cursor.getLong(modCol)
                val addedSec = cursor.getLong(addCol)
                val timestampMs = (if (modifiedSec > 0L) modifiedSec else addedSec) * 1000L

                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id,
                )

                items.add(
                    CleanableItem.VideoItem(
                        id = "video_$id",
                        displayName = cursor.getString(nameCol) ?: "video_$id",
                        sizeBytes = size,
                        relevantTimestampMs = timestampMs,
                        contentUri = contentUri,
                        filePath = if (dataCol >= 0) cursor.getString(dataCol) else null,
                        durationMs = cursor.getLong(durCol),
                        width = cursor.getInt(widthCol),
                        height = cursor.getInt(heightCol),
                        mimeType = cursor.getString(mimeCol) ?: "video/*",
                    ),
                )
            }
        }
        items
    }
}
