package dev.kairo.filedating.ui.components

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import coil3.compose.SubcomposeAsyncImage
import dev.kairo.filedating.data.coil.AppIconModel
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.DateFormatter

/**
 * Preview surface for photo, video, file, and app cards.
 */
@OptIn(UnstableApi::class)
@Composable
fun CardPreviewBackground(
    item: CleanableItem,
    activeVideoPlayer: ExoPlayer?,
    isExpanded: Boolean,
) {
    when (item) {
        is CleanableItem.PhotoItem -> MediaPreview(model = item.contentUri, item = item)
        is CleanableItem.VideoItem -> {
            if (activeVideoPlayer != null) {
                val resizeMode = if (isExpanded) {
                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                } else {
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
                ExoPlayerSurface(
                    player = activeVideoPlayer,
                    resizeMode = resizeMode,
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
                modifier = Modifier.size(96.dp),
                error = {
                    Icon(
                        imageVector = item.category.icon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(76.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "v${item.versionName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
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
                modifier = Modifier.size(76.dp),
            )
            if (badgeText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
