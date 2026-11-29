package dev.kairo.filedating.ui.queue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kairo.filedating.data.deleter.AppUninstaller
import dev.kairo.filedating.data.deleter.FileDeleter
import dev.kairo.filedating.data.deleter.MediaTrashDeleter
import dev.kairo.filedating.domain.util.ByteSizeFormatter

/**
 * Confirmation screen listing queued items with checkboxes, warning banner, and real deletion execution.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(
    viewModel: QueueViewModel,
    mediaTrashDeleter: MediaTrashDeleter,
    fileDeleter: FileDeleter,
    appUninstaller: AppUninstaller,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val startRealDeletion = rememberDeletionCoordinator(
        mediaTrashDeleter = mediaTrashDeleter,
        fileDeleter = fileDeleter,
        appUninstaller = appUninstaller,
        onDeletionStarted = { viewModel.setDeleting(true) },
        onDeletionCompleted = viewModel::onDeletionFinished,
    )

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeStatusMessage()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Очередь удаления") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !uiState.isDeleting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Назад",
                        )
                    }
                },
                actions = {
                    if (uiState.entries.isNotEmpty()) {
                        TextButton(
                            onClick = viewModel::toggleSelectAll,
                            enabled = !uiState.isDeleting,
                        ) {
                            Text(if (uiState.allSelected) "Снять все" else "Выбрать все")
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (uiState.entries.isNotEmpty()) {
                Surface(
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (uiState.hasSelectedFilesWarning) {
                            PermanentFilesWarningBanner()
                        }
                        Button(
                            onClick = {
                                val selectedItems = uiState.entries.filter { it.isSelected }.map { it.item }
                                if (uiState.hasSelectedFilesWarning) {
                                    viewModel.showPermanentDeleteDialog()
                                } else {
                                    startRealDeletion(selectedItems)
                                }
                            },
                            enabled = uiState.selectedCount > 0 && !uiState.isDeleting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            if (uiState.isDeleting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onError,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteForever,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                                Text(
                                    text = "Удалить (${uiState.selectedCount}) • ${ByteSizeFormatter.format(uiState.selectedBytes)}",
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (uiState.entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Очередь пуста",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Свайпайте карточки влево на главном экране, чтобы собрать их здесь перед удалением.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = uiState.entries,
                    key = { it.item.id },
                ) { entry ->
                    QueueItemRow(
                        entry = entry,
                        onToggle = { viewModel.toggleItem(entry.item.id) },
                        onRemoveFromQueue = { viewModel.removeFromQueue(entry.item.id) },
                    )
                }
            }
        }
    }

    if (uiState.showPermanentDeleteDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissPermanentDeleteDialog,
            title = { Text("Подтвердите удаление файлов") },
            text = {
                Text(
                    "Обычные файлы будут удалены с накопителя безвозвратно (минуя корзину). " +
                        "Фото и видео отправятся в системную корзину Android.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedItems = uiState.entries.filter { it.isSelected }.map { it.item }
                        startRealDeletion(selectedItems)
                    },
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissPermanentDeleteDialog) {
                    Text("Отмена")
                }
            },
        )
    }
}

@Composable
private fun PermanentFilesWarningBanner() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Обычные файлы удаляются с накопителя безвозвратно (минуя корзину Android). Фото и видео перемещаются в корзину.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}
