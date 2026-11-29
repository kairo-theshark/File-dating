package dev.kairo.filedating.data.metadata

import android.content.Context
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PhotoExifInfo(
    val cameraModel: String?,
    val dateTaken: String?,
    val aperture: String?,
    val iso: String?,
    val hasGps: Boolean,
)

/**
 * Reads EXIF metadata from MediaStore photo content URIs on an IO dispatcher.
 */
class ExifMetadataReader(private val context: Context) {

    suspend fun read(uri: Uri): PhotoExifInfo? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim().orEmpty()
                val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim().orEmpty()
                val camera = listOf(make, model)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(" ")
                    .ifBlank { null }

                val dateTaken = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                    ?.trim()
                    ?.ifBlank { null }
                val fNumber = exif.getAttribute(ExifInterface.TAG_F_NUMBER)
                    ?.trim()
                    ?.ifBlank { null }
                    ?.let { "f/$it" }
                val iso = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)
                    ?.trim()
                    ?.ifBlank { null }
                    ?.let { "ISO $it" }
                val hasGps = exif.latLong != null

                PhotoExifInfo(
                    cameraModel = camera,
                    dateTaken = dateTaken,
                    aperture = fNumber,
                    iso = iso,
                    hasGps = hasGps,
                )
            }
        }.getOrNull()
    }
}
