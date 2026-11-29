package dev.kairo.filedating.ui.deck

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kairo.filedating.ui.components.CategorySelectorBar
import dev.kairo.filedating.ui.components.DeckBottomActions
import dev.kairo.filedating.ui.components.DeckTopBar
import dev.kairo.filedating.ui.components.SwipeDeck
import dev.kairo.filedating.ui.components.rememberSwipeCardState
import dev.kairo.filedating.ui.details.ItemDetailsSheet

/**
 * Main screen containing category selector, swipe card stack, undo/action controls, and queue badge.
 */
@Composable
fun DeckScreen(
    viewModel: DeckViewModel,
    onOpenQueue: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeStatusMessage()
    }

    val topItem = uiState.cards.firstOrNull()
    val topCardState = topItem?.let { rememberSwipeCardState(cardKey = it.id) }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeckTopBar(
                queueCount = uiState.queueCount,
                queueTotalBytes = uiState.queueTotalBytes,
                sortOrder = uiState.sortOrder,
                onOpenQueue = onOpenQueue,
                onSelectSortOrder = viewModel::selectSortOrder,
                onResetKeepHistory = viewModel::resetKeepHistory,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            CategorySelectorBar(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = viewModel::selectCategory,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "Осталось: ${uiState.cards.size} • ${uiState.sortOrder.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    SwipeDeck(
                        items = uiState.cards,
                        topCardState = topCardState,
                        onSwipedLeft = viewModel::onSwipedLeft,
                        onSwipedRight = viewModel::onSwipedRight,
                        onSwipedUp = viewModel::openDetails,
                        onResetKeptHistory = viewModel::resetKeepHistory,
                    )
                }
            }

            DeckBottomActions(
                hasTopCard = topItem != null,
                canUndo = uiState.canUndo,
                onTrashClick = {
                    if (topItem != null && topCardState != null) {
                        topCardState.dismissLeft { viewModel.onSwipedLeft(topItem) }
                    }
                },
                onUndoClick = viewModel::undoLastSwipe,
                onDetailsClick = {
                    if (topItem != null) viewModel.openDetails(topItem)
                },
                onKeepClick = {
                    if (topItem != null && topCardState != null) {
                        topCardState.dismissRight { viewModel.onSwipedRight(topItem) }
                    }
                },
            )
        }
    }

    uiState.inspectedItem?.let { item ->
        ItemDetailsSheet(
            item = item,
            onDismiss = viewModel::closeDetails,
        )
    }
}
