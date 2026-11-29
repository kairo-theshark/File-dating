package dev.kairo.filedating.ui.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import dev.kairo.filedating.data.coil.AppIconModel
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.model.QueueEntry
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import dev.kairo.filedating.ui.components.icon

/**
 * Single row inside the deletion queue with selection checkbox, thumbnail, size, and quick remove.
 */
@Composable
fun QueueItemRow(
    entry: QueueEntry,
    onToggle: () -> Unit,
    onRemoveFromQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = entry.item

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Checkbox(
                checked = entry.isSelected,
                onCheckedChange = { onToggle() },
            )

            QueueThumbnail(item = item)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = when (item) {
                    is CleanableItem.FileItem -> "${item.category.label} • Безвозвратно"
                    is CleanableItem.AppItem -> "${item.category.label} • Деинсталляция"
                    else -> "${item.category.label} • В корзину"
                }
                Text(
                    text = "${ByteSizeFormatter.format(item.sizeBytes)} • $subtitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onRemoveFromQueue) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Убрать из очереди",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun QueueThumbnail(item: CleanableItem) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        when (item) {
            is CleanableItem.PhotoItem -> ThumbnailImage(item.contentUri, item)
            is CleanableItem.VideoItem -> ThumbnailImage(item.contentUri, item)
            is CleanableItem.AppItem -> ThumbnailImage(AppIconModel(item.packageName), item)
            is CleanableItem.FileItem -> Icon(
                imageVector = item.category.icon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ThumbnailImage(model: Any, item: CleanableItem) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = item.displayName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        error = {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.category.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
    )
}
