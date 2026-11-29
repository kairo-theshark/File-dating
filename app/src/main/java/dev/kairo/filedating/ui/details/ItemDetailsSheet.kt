package dev.kairo.filedating.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
 * Modal bottom sheet showing extended metadata (including EXIF for photos) on swipe-up or info tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsSheet(
    item: CleanableItem,
    exifMetadataReader: ExifMetadataReader,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var exifInfo by remember(item.id) { mutableStateOf<PhotoExifInfo?>(null) }

    LaunchedEffect(item.id) {
        exifInfo = if (item is CleanableItem.PhotoItem) {
            exifMetadataReader.read(item.contentUri)
        } else {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = item.displayName,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "${item.category.label} • ${ByteSizeFormatter.format(item.sizeBytes)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            when (item) {
                is CleanableItem.PhotoItem -> PhotoDetailsRows(item = item, exif = exifInfo)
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
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PhotoDetailsRows(
    item: CleanableItem.PhotoItem,
    exif: PhotoExifInfo?,
) {
    DetailRow("Разрешение", "${item.width} × ${item.height}")
    DetailRow("MIME-тип", item.mimeType)
    DetailRow("Дата", DateFormatter.formatDateTime(item.relevantTimestampMs))
    DetailRow("Путь", item.filePath ?: item.contentUri.toString())

    if (exif != null) {
        exif.cameraModel?.let { DetailRow("Камера", it) }
        exif.dateTaken?.let { DetailRow("Снято (EXIF)", it) }
        val exposure = listOfNotNull(exif.aperture, exif.iso).joinToString(" • ")
        if (exposure.isNotBlank()) DetailRow("Экспозиция", exposure)
        if (exif.hasGps) DetailRow("Геометка", "Присутствует в EXIF")
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.36f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.64f),
        )
    }
}
