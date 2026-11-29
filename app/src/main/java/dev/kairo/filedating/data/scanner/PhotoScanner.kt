package dev.kairo.filedating.data.scanner

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import dev.kairo.filedating.domain.model.CleanableItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Scans device photos using MediaStore.Images, excluding already trashed entries.
 */
class PhotoScanner(private val context: Context) {

    suspend fun scan(): List<CleanableItem.PhotoItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<CleanableItem.PhotoItem>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.DATA,
        )

        val selection = "${MediaStore.MediaColumns.IS_TRASHED} = 0 AND ${MediaStore.Images.Media.SIZE} > 0"

        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            null,
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val modCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
            val addCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val dataCol = cursor.getColumnIndex(MediaStore.Images.Media.DATA)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val size = cursor.getLong(sizeCol)
                if (size <= 0L) continue

                val modifiedSec = cursor.getLong(modCol)
                val addedSec = cursor.getLong(addCol)
                val timestampMs = (if (modifiedSec > 0L) modifiedSec else addedSec) * 1000L

                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id,
                )

                items.add(
                    CleanableItem.PhotoItem(
                        id = "photo_$id",
                        displayName = cursor.getString(nameCol) ?: "photo_$id",
                        sizeBytes = size,
                        relevantTimestampMs = timestampMs,
                        contentUri = contentUri,
                        filePath = if (dataCol >= 0) cursor.getString(dataCol) else null,
                        width = cursor.getInt(widthCol),
                        height = cursor.getInt(heightCol),
                        mimeType = cursor.getString(mimeCol) ?: "image/*",
                    ),
                )
            }
        }
        items
    }
}
