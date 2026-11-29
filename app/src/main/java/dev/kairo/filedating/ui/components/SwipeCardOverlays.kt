package dev.kairo.filedating.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import dev.kairo.filedating.domain.util.DateFormatter
import dev.kairo.filedating.ui.theme.SwipeKeepColor
import dev.kairo.filedating.ui.theme.SwipeTrashColor
import kotlin.math.abs

/**
 * Swipe direction stamps ("ОСТАВИТЬ", "В ОЧЕРЕДЬ") drawn above the card preview.
 */
@Composable
fun SwipeDirectionStamps(
    horizontalProgress: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        if (horizontalProgress > 0.08f) {
            SwipeStamp(
                text = "ОСТАВИТЬ",
                color = SwipeKeepColor,
                alpha = horizontalProgress.coerceIn(0f, 1f),
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
        if (horizontalProgress < -0.08f) {
            SwipeStamp(
                text = "В ОЧЕРЕДЬ",
                color = SwipeTrashColor,
                alpha = abs(horizontalProgress).coerceIn(0f, 1f),
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

@Composable
private fun SwipeStamp(
    text: String,
    color: Color,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.alpha(alpha),
        shape = RoundedCornerShape(10.dp),
        color = Color.Black.copy(alpha = 0.55f),
        border = BorderStroke(2.dp, color),
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

/**
 * Integrated bottom metadata header that pulls the file preview up when dragged or tapped.
 */
@Composable
fun CardMetadataFooter(
    item: CleanableItem,
    expandProgress: Float,
    modifier: Modifier = Modifier,
) {
    val isExpanded = expandProgress > 0.5f

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = ByteSizeFormatter.format(item.sizeBytes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            if (item is CleanableItem.VideoItem) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        text = DateFormatter.formatDuration(item.durationMs),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Text(
            text = item.displayName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (isExpanded) 3 else 2,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val dateLabel = when (item) {
                is CleanableItem.AppItem -> "Запуск: ${DateFormatter.formatShortDate(item.lastUsedAtMs)}"
                else -> "Дата: ${DateFormatter.formatShortDate(item.relevantTimestampMs)}"
            }
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = 180f * expandProgress },
                )
                Text(
                    text = if (isExpanded) "Скрыть" else "Детали",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
