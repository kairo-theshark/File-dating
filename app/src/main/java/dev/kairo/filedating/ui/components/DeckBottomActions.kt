package dev.kairo.filedating.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.ui.theme.SwipeInfoColor
import dev.kairo.filedating.ui.theme.SwipeKeepColor
import dev.kairo.filedating.ui.theme.SwipeStarColor
import dev.kairo.filedating.ui.theme.SwipeTrashColor

/**
 * Action bar beneath the deck for Trash (left), Undo, Star (Favorites), Details (up), and Keep (right).
 */
@Composable
fun DeckBottomActions(
    hasTopCard: Boolean,
    canUndo: Boolean,
    isFavoritesCategory: Boolean,
    onTrashClick: () -> Unit,
    onUndoClick: () -> Unit,
    onStarClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onKeepClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = onTrashClick,
            enabled = hasTopCard,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = SwipeTrashColor.copy(alpha = 0.18f),
                contentColor = SwipeTrashColor,
            ),
            modifier = Modifier.size(56.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "В очередь на удаление",
                modifier = Modifier.size(26.dp),
            )
        }

        FilledTonalIconButton(
            onClick = onUndoClick,
            enabled = canUndo,
            shape = CircleShape,
            modifier = Modifier.size(46.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Отменить последний свайп",
            )
        }

        FilledTonalIconButton(
            onClick = onStarClick,
            enabled = hasTopCard,
            shape = CircleShape,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = SwipeStarColor.copy(alpha = 0.2f),
                contentColor = SwipeStarColor,
            ),
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = if (isFavoritesCategory) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isFavoritesCategory) "Убрать из Любимого" else "В Любимое",
            )
        }

        FilledTonalIconButton(
            onClick = onDetailsClick,
            enabled = hasTopCard,
            shape = CircleShape,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = SwipeInfoColor.copy(alpha = 0.18f),
                contentColor = SwipeInfoColor,
            ),
            modifier = Modifier.size(46.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Подробнее",
            )
        }

        FilledIconButton(
            onClick = onKeepClick,
            enabled = hasTopCard,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = SwipeKeepColor.copy(alpha = 0.18f),
                contentColor = SwipeKeepColor,
            ),
            modifier = Modifier.size(56.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Оставить",
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
