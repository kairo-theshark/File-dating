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
import dev.kairo.filedating.ui.home.HomeScreen
import dev.kairo.filedating.ui.home.HomeViewModel
import dev.kairo.filedating.ui.queue.QueueScreen
import dev.kairo.filedating.ui.queue.QueueViewModel

/**
 * Lightweight state-driven navigation host connecting Home, Deck, and Queue screens.
 */
@Composable
fun FileDatingNavHost(appContainer: AppContainer) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var previousDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(
            keepHistoryRepository = appContainer.keepHistoryRepository,
            favoritesRepository = appContainer.favoritesRepository,
            deletionQueueRepository = appContainer.deletionQueueRepository,
            permissionChecker = appContainer.permissionChecker,
        ),
    )

    val deckViewModel: DeckViewModel = viewModel(
        factory = DeckViewModel.Factory(
            categoryScanner = appContainer.categoryScanner,
            deletionQueueRepository = appContainer.deletionQueueRepository,
            keepHistoryRepository = appContainer.keepHistoryRepository,
            favoritesRepository = appContainer.favoritesRepository,
            permissionChecker = appContainer.permissionChecker,
        ),
    )

    val queueViewModel: QueueViewModel = viewModel(
        factory = QueueViewModel.Factory(
            deletionQueueRepository = appContainer.deletionQueueRepository,
        ),
    )

    fun navigateToHome() {
        currentDestination = AppDestination.HOME
        homeViewModel.refresh()
    }

    fun navigateBackFromQueue() {
        currentDestination = previousDestination
        if (previousDestination == AppDestination.DECK) {
            deckViewModel.refreshPermissionsAndReload()
        } else {
            homeViewModel.refresh()
        }
    }

    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        when (currentDestination) {
            AppDestination.DECK -> navigateToHome()
            AppDestination.QUEUE -> navigateBackFromQueue()
            AppDestination.HOME -> Unit
        }
    }

    when (currentDestination) {
        AppDestination.HOME -> HomeScreen(
            viewModel = homeViewModel,
            permissionChecker = appContainer.permissionChecker,
            onSelectCategory = { category ->
                deckViewModel.selectCategory(category)
                deckViewModel.refreshPermissionsAndReload()
                currentDestination = AppDestination.DECK
            },
            onOpenQueue = {
                previousDestination = AppDestination.HOME
                currentDestination = AppDestination.QUEUE
            },
        )
        AppDestination.DECK -> DeckScreen(
            viewModel = deckViewModel,
            permissionChecker = appContainer.permissionChecker,
            exifMetadataReader = appContainer.exifMetadataReader,
            onBack = ::navigateToHome,
            onOpenQueue = {
                previousDestination = AppDestination.DECK
                currentDestination = AppDestination.QUEUE
            },
        )
        AppDestination.QUEUE -> QueueScreen(
            viewModel = queueViewModel,
            mediaTrashDeleter = appContainer.mediaTrashDeleter,
            fileDeleter = appContainer.fileDeleter,
            appUninstaller = appContainer.appUninstaller,
            onBack = ::navigateBackFromQueue,
        )
    }
}
