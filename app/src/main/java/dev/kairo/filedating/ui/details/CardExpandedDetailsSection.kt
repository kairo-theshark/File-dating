package dev.kairo.filedating.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.data.metadata.ExifMetadataReader
import dev.kairo.filedating.data.metadata.PhotoExifInfo
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import dev.kairo.filedating.domain.util.DateFormatter

/**
 * Extended metadata block rendered inside the expanded bottom portion of a swipe card.
 */
@Composable
fun CardExpandedDetailsSection(
    item: CleanableItem,
    exifMetadataReader: ExifMetadataReader?,
    modifier: Modifier = Modifier,
) {
    var exifInfo by remember(item.id) { mutableStateOf<PhotoExifInfo?>(null) }

    LaunchedEffect(item.id, exifMetadataReader) {
        exifInfo = if (item is CleanableItem.PhotoItem && exifMetadataReader != null) {
            exifMetadataReader.read(item.contentUri)
        } else {
            null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

        when (item) {
            is CleanableItem.PhotoItem -> {
                DetailRow("Разрешение", "${item.width} × ${item.height}")
                DetailRow("MIME-тип", item.mimeType)
                DetailRow("Дата", DateFormatter.formatDateTime(item.relevantTimestampMs))
                DetailRow("Путь", item.filePath ?: item.contentUri.toString())
                exifInfo?.let { exif ->
                    exif.cameraModel?.let { DetailRow("Камера", it) }
                    exif.dateTaken?.let { DetailRow("Снято (EXIF)", it) }
                    val exposure = listOfNotNull(exif.aperture, exif.iso).joinToString(" • ")
                    if (exposure.isNotBlank()) DetailRow("Экспозиция", exposure)
                    if (exif.hasGps) DetailRow("Геометка", "Присутствует в EXIF")
                }
            }
            is CleanableItem.VideoItem -> {
                DetailRow("Длительность", DateFormatter.formatDuration(item.durationMs))
                DetailRow("Разрешение", "${item.width} × ${item.height}")
                DetailRow("MIME-тип", item.mimeType)
                DetailRow("Дата", DateFormatter.formatDateTime(item.relevantTimestampMs))
                DetailRow("Путь", item.filePath ?: item.contentUri.toString())
            }
            is CleanableItem.FileItem -> {
                DetailRow("Папка", item.parentFolder)
                DetailRow("Расширение", item.extension.ifBlank { "—" })
                DetailRow("Изменён", DateFormatter.formatDateTime(item.relevantTimestampMs))
                DetailRow("Полный путь", item.absolutePath)
            }
            is CleanableItem.AppItem -> {
                DetailRow("Пакет", item.packageName)
                DetailRow("Версия", item.versionName)
                DetailRow("APK", ByteSizeFormatter.format(item.apkSizeBytes))
                DetailRow("Данные", ByteSizeFormatter.format(item.dataSizeBytes))
                DetailRow("Кэш", ByteSizeFormatter.format(item.cacheSizeBytes))
                DetailRow("Установлено", DateFormatter.formatDateTime(item.installedAtMs))
                DetailRow("Обновлено", DateFormatter.formatDateTime(item.updatedAtMs))
                DetailRow(
                    label = "Последний запуск",
                    value = DateFormatter.formatDateTime(
                        timestampMs = item.lastUsedAtMs,
                        fallback = "Нет данных / Давно",
                    ),
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.35f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.65f),
        )
    }
}
