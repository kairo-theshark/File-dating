package dev.kairo.filedating.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import coil3.compose.SubcomposeAsyncImage
import dev.kairo.filedating.data.coil.AppIconModel
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.DateFormatter

/**
 * Visual card container combining preview/video surface, swipe direction stamps, and metadata footer.
 */
@Composable
fun SwipeCardContent(
    item: CleanableItem,
    horizontalProgress: Float,
    verticalProgress: Float,
    activeVideoPlayer: ExoPlayer?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CardPreviewBackground(
                item = item,
                activeVideoPlayer = activeVideoPlayer,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.85f),
                            ),
                        ),
                    ),
            )

            SwipeDirectionStamps(
                horizontalProgress = horizontalProgress,
                verticalProgress = verticalProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .align(Alignment.TopCenter),
            )

            CardMetadataFooter(
                item = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
            )
        }
    }
}

@Composable
private fun CardPreviewBackground(
    item: CleanableItem,
    activeVideoPlayer: ExoPlayer?,
) {
    when (item) {
        is CleanableItem.PhotoItem -> MediaPreview(model = item.contentUri, item = item)
        is CleanableItem.VideoItem -> {
            if (activeVideoPlayer != null) {
                ExoPlayerSurface(
                    player = activeVideoPlayer,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                MediaPreview(model = item.contentUri, item = item)
            }
        }
        is CleanableItem.FileItem -> FallbackPreview(item = item, badgeText = item.extension.uppercase())
        is CleanableItem.AppItem -> AppPreview(item = item)
    }
}

@Composable
private fun AppPreview(item: CleanableItem.AppItem) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SubcomposeAsyncImage(
                model = AppIconModel(item.packageName),
                contentDescription = item.displayName,
                modifier = Modifier.size(112.dp),
                error = {
                    Icon(
                        imageVector = item.category.icon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(88.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "v${item.versionName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun MediaPreview(model: Any, item: CleanableItem) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = item.displayName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        error = {
            val badge = when (item) {
                is CleanableItem.VideoItem -> DateFormatter.formatDuration(item.durationMs)
                is CleanableItem.PhotoItem -> "${item.width}×${item.height}"
                else -> item.category.label
            }
            FallbackPreview(item = item, badgeText = badge)
        },
    )
}

@Composable
private fun FallbackPreview(item: CleanableItem, badgeText: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = item.category.icon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(88.dp),
            )
            if (badgeText.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
