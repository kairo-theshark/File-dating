package dev.kairo.filedating.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kairo.filedating.di.AppContainer
import dev.kairo.filedating.ui.deck.DeckScreen
import dev.kairo.filedating.ui.deck.DeckViewModel
import dev.kairo.filedating.ui.queue.QueueScreen
import dev.kairo.filedating.ui.queue.QueueViewModel

/**
 * Lightweight state-driven navigation host between the swipe deck and deletion queue.
 */
@Composable
fun FileDatingNavHost(appContainer: AppContainer) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.DECK) }

    val deckViewModel: DeckViewModel = viewModel(
        factory = DeckViewModel.Factory(
            categoryScanner = appContainer.categoryScanner,
            deletionQueueRepository = appContainer.deletionQueueRepository,
            keepHistoryRepository = appContainer.keepHistoryRepository,
            permissionChecker = appContainer.permissionChecker,
        ),
    )

    val queueViewModel: QueueViewModel = viewModel(
        factory = QueueViewModel.Factory(
            deletionQueueRepository = appContainer.deletionQueueRepository,
        ),
    )

    BackHandler(enabled = currentDestination == AppDestination.QUEUE) {
        currentDestination = AppDestination.DECK
        deckViewModel.refreshPermissionsAndReload()
    }

    when (currentDestination) {
        AppDestination.DECK -> DeckScreen(
            viewModel = deckViewModel,
            permissionChecker = appContainer.permissionChecker,
            exifMetadataReader = appContainer.exifMetadataReader,
            onOpenQueue = { currentDestination = AppDestination.QUEUE },
        )
        AppDestination.QUEUE -> QueueScreen(
            viewModel = queueViewModel,
            mediaTrashDeleter = appContainer.mediaTrashDeleter,
            fileDeleter = appContainer.fileDeleter,
            appUninstaller = appContainer.appUninstaller,
            onBack = {
                currentDestination = AppDestination.DECK
                deckViewModel.refreshPermissionsAndReload()
            },
        )
    }
}
