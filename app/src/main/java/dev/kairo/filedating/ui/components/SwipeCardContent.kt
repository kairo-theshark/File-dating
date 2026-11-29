package dev.kairo.filedating.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import dev.kairo.filedating.data.metadata.ExifMetadataReader
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.ui.details.CardExpandedDetailsSection
import dev.kairo.filedating.ui.details.VideoExpandedControls

/**
 * Unified swipe card whose bottom metadata panel pulls up the preview and reveals extended details.
 */
@Composable
fun SwipeCardContent(
    item: CleanableItem,
    horizontalProgress: Float,
    expandProgress: Float,
    activeVideoPlayer: ExoPlayer?,
    exifMetadataReader: ExifMetadataReader?,
    onToggleExpand: () -> Unit,
    onExternalViewerMissing: () -> Unit,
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
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxDetailsHeight = maxHeight * 0.50f

            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    CardPreviewBackground(
                        item = item,
                        activeVideoPlayer = activeVideoPlayer,
                        isExpanded = expandProgress > 0.5f,
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.22f),
                                    ),
                                ),
                            ),
                    )

                    SwipeDirectionStamps(
                        horizontalProgress = horizontalProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                            .align(Alignment.TopCenter),
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onToggleExpand,
                                )
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .padding(bottom = 10.dp)
                                    .width(38.dp)
                                    .height(4.dp),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            ) {}

                            CardMetadataFooter(
                                item = item,
                                expandProgress = expandProgress,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        if (expandProgress > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(maxDetailsHeight * expandProgress)
                                    .graphicsLayer { alpha = expandProgress },
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                                ) {
                                    if (item is CleanableItem.VideoItem && activeVideoPlayer != null) {
                                        VideoExpandedControls(
                                            video = item,
                                            player = activeVideoPlayer,
                                            onExternalViewerMissing = onExternalViewerMissing,
                                            modifier = Modifier.padding(bottom = 8.dp),
                                        )
                                    }

                                    CardExpandedDetailsSection(
                                        item = item,
                                        exifMetadataReader = exifMetadataReader,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
