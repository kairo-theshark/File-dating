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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import dev.kairo.filedating.domain.util.DateFormatter
import dev.kairo.filedating.ui.theme.SwipeInfoColor
import dev.kairo.filedating.ui.theme.SwipeKeepColor
import dev.kairo.filedating.ui.theme.SwipeTrashColor
import kotlin.math.abs

/**
 * Swipe direction stamps ("ОСТАВИТЬ", "В ОЧЕРЕДЬ", "ДЕТАЛИ") drawn above the card preview.
 */
@Composable
fun SwipeDirectionStamps(
    horizontalProgress: Float,
    verticalProgress: Float,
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
        if (verticalProgress > 0.12f) {
            SwipeStamp(
                text = "ДЕТАЛИ",
                color = SwipeInfoColor,
                alpha = verticalProgress.coerceIn(0f, 1f),
                modifier = Modifier.align(Alignment.TopCenter),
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
 * Bottom metadata overlay on a swipe card displaying weight, title, and relevant date.
 */
@Composable
fun CardMetadataFooter(
    item: CleanableItem,
    modifier: Modifier = Modifier,
) {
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
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
            ) {
                Text(
                    text = ByteSizeFormatter.format(item.sizeBytes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            if (item is CleanableItem.VideoItem) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = DateFormatter.formatDuration(item.durationMs),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        Text(
            text = item.displayName,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            maxLines = 2,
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
                color = Color.White.copy(alpha = 0.82f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Детали",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f),
                )
            }
        }
    }
}
