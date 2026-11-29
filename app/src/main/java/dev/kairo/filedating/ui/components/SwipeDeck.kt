package dev.kairo.filedating.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import dev.kairo.filedating.domain.model.CleanableItem

/**
 * Stacked Tinder-style card deck displaying up to three cards with interactive top gestures.
 */
@Composable
fun SwipeDeck(
    items: List<CleanableItem>,
    topCardState: SwipeCardState?,
    activeVideoPlayer: ExoPlayer?,
    onSwipedLeft: (CleanableItem) -> Unit,
    onSwipedRight: (CleanableItem) -> Unit,
    onSwipedUp: (CleanableItem) -> Unit,
    onResetKeptHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty() || topCardState == null) {
        EmptyDeckPlaceholder(
            onResetKeptHistory = onResetKeptHistory,
            modifier = modifier.fillMaxSize(),
        )
        return
    }

    val visibleCards = items.take(3)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        visibleCards.asReversed().forEach { item ->
            val depthIndex = visibleCards.indexOf(item)
            key(item.id) {
                if (depthIndex == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = topCardState.offsetX.value
                                translationY = topCardState.offsetY.value
                                rotationZ = (topCardState.offsetX.value / 38f).coerceIn(-18f, 18f)
                            }
                            .pointerInput(item.id) {
                                detectDragGestures(
                                    onDragStart = { topCardState.onDragStart() },
                                    onDragCancel = {
                                        topCardState.onDragEnd(
                                            onSwipedLeft = { onSwipedLeft(item) },
                                            onSwipedRight = { onSwipedRight(item) },
                                            onSwipedUp = { onSwipedUp(item) },
                                        )
                                    },
                                    onDragEnd = {
                                        topCardState.onDragEnd(
                                            onSwipedLeft = { onSwipedLeft(item) },
                                            onSwipedRight = { onSwipedRight(item) },
                                            onSwipedUp = { onSwipedUp(item) },
                                        )
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        topCardState.onDrag(dragAmount.x, dragAmount.y)
                                    },
                                )
                            },
                    ) {
                        SwipeCardContent(
                            item = item,
                            horizontalProgress = topCardState.horizontalProgress,
                            verticalProgress = topCardState.verticalProgress,
                            activeVideoPlayer = activeVideoPlayer,
                        )
                    }
                } else {
                    val scale = 1f - (depthIndex * 0.045f)
                    val offsetY = depthIndex * 22f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationY = offsetY
                            },
                    ) {
                        SwipeCardContent(
                            item = item,
                            horizontalProgress = 0f,
                            verticalProgress = 0f,
                            activeVideoPlayer = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDeckPlaceholder(
    onResetKeptHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(72.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Все карточки в этой категории просмотрены",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Оставленные элементы скрыты на 14 дней. Вы можете сбросить историю, чтобы пересмотреть их заново.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedButton(onClick = onResetKeptHistory) {
            Text(text = "Сбросить запомненное")
        }
    }
}
