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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kairo.filedating.data.metadata.ExifMetadataReader
import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.ui.components.CategorySelectorBar
import dev.kairo.filedating.ui.components.DeckBottomActions
import dev.kairo.filedating.ui.components.DeckTopBar
import dev.kairo.filedating.ui.components.SwipeDeck
import dev.kairo.filedating.ui.components.SyncDeckVideoPlayback
import dev.kairo.filedating.ui.components.rememberDeckExoPlayer
import dev.kairo.filedating.ui.components.rememberSwipeCardState
import dev.kairo.filedating.ui.details.ItemDetailsSheet
import dev.kairo.filedating.ui.details.VideoDetailsPlayerSheet
import dev.kairo.filedating.ui.permissions.CategoryPermissionGate
import dev.kairo.filedating.ui.permissions.PermissionsOverviewSheet
import dev.kairo.filedating.ui.permissions.rememberCategoryPermissionRequester
import kotlinx.coroutines.launch

/**
 * Main screen containing category selector, permission gate, swipe deck with video playback, and details sheets.
 */
@Composable
fun DeckScreen(
    viewModel: DeckViewModel,
    permissionChecker: PermissionChecker,
    exifMetadataReader: ExifMetadataReader,
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val requestPermission = rememberCategoryPermissionRequester(
        permissionChecker = permissionChecker,
        onPermissionsChanged = viewModel::refreshPermissionsAndReload,
    )

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeStatusMessage()
    }

    val topItem = if (uiState.hasCategoryAccess) uiState.cards.firstOrNull() else null
    val topCardState = topItem?.let { rememberSwipeCardState(cardKey = it.id) }
    val exoPlayer = rememberDeckExoPlayer()

    val activeVideoUri = (topItem as? CleanableItem.VideoItem)?.contentUri
    val inspectedVideo = uiState.inspectedItem as? CleanableItem.VideoItem

    SyncDeckVideoPlayback(
        player = exoPlayer,
        activeVideoUri = activeVideoUri,
        isPausedBySheet = inspectedVideo != null,
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeckTopBar(
                queueCount = uiState.queueCount,
                queueTotalBytes = uiState.queueTotalBytes,
                sortOrder = uiState.sortOrder,
                onBack = {
                    exoPlayer.pause()
                    onBack()
                },
                onOpenQueue = {
                    exoPlayer.pause()
                    onOpenQueue()
                },
                onSelectSortOrder = viewModel::selectSortOrder,
                onOpenPermissions = viewModel::openPermissionsSheet,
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
                val subtitle = if (uiState.hasCategoryAccess) {
                    "Осталось: ${uiState.cards.size} • ${uiState.sortOrder.label}"
                } else {
                    "Требуется разрешение • ${uiState.selectedCategory.label}"
                }
                Text(
                    text = subtitle,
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
                when {
                    !uiState.hasCategoryAccess -> CategoryPermissionGate(
                        category = uiState.selectedCategory,
                        onRequestPermission = { requestPermission(uiState.selectedCategory) },
                    )
                    uiState.isLoading -> CircularProgressIndicator()
                    else -> SwipeDeck(
                        items = uiState.cards,
                        topCardState = topCardState,
                        activeVideoPlayer = if (inspectedVideo == null) exoPlayer else null,
                        isFavoritesCategory = uiState.selectedCategory == dev.kairo.filedating.domain.model.CategoryType.FAVORITES,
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
                isFavoritesCategory = uiState.selectedCategory == dev.kairo.filedating.domain.model.CategoryType.FAVORITES,
                onTrashClick = {
                    if (topItem != null && topCardState != null) {
                        topCardState.dismissLeft { viewModel.onSwipedLeft(topItem) }
                    }
                },
                onUndoClick = viewModel::undoLastSwipe,
                onStarClick = {
                    if (topItem != null && topCardState != null) {
                        topCardState.dismissRight { viewModel.onToggleFavorite(topItem) }
                    }
                },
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

    when (val item = uiState.inspectedItem) {
        is CleanableItem.VideoItem -> VideoDetailsPlayerSheet(
            video = item,
            player = exoPlayer,
            onDismiss = viewModel::closeDetails,
            onExternalViewerMissing = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Не найден внешний видеоплеер")
                }
            },
        )
        null -> Unit
        else -> ItemDetailsSheet(
            item = item,
            exifMetadataReader = exifMetadataReader,
            onDismiss = viewModel::closeDetails,
        )
    }

    if (uiState.showPermissionsSheet) {
        PermissionsOverviewSheet(
            permissionStatus = uiState.permissionStatus,
            onGrantCategory = requestPermission,
            onDismiss = viewModel::closePermissionsSheet,
        )
    }
}
