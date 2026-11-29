package dev.kairo.filedating.ui.queue

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import dev.kairo.filedating.data.deleter.AppUninstaller
import dev.kairo.filedating.data.deleter.FileDeleter
import dev.kairo.filedating.data.deleter.MediaTrashDeleter
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.ByteSizeFormatter
import kotlinx.coroutines.launch

private data class PendingDeletionBatch(
    val mediaItems: List<CleanableItem>,
    val fileItems: List<CleanableItem.FileItem>,
    val appItems: List<CleanableItem.AppItem>,
    val removedIds: Set<String> = emptySet(),
    val freedBytes: Long = 0L,
    val appIndex: Int = 0,
)

/**
 * Coordinates multi-step real deletion across MediaStore trash requests, direct file deletion,
 * and sequential system app uninstall dialogs.
 */
@Composable
fun rememberDeletionCoordinator(
    mediaTrashDeleter: MediaTrashDeleter,
    fileDeleter: FileDeleter,
    appUninstaller: AppUninstaller,
    onDeletionStarted: () -> Unit,
    onDeletionCompleted: (removedIds: Set<String>, message: String) -> Unit,
): (List<CleanableItem>) -> Unit {
    val scope = rememberCoroutineScope()
    var activeBatch by remember { mutableStateOf<PendingDeletionBatch?>(null) }
    val continueAppsPipeline = remember { mutableStateOf<((PendingDeletionBatch) -> Unit)?>(null) }

    val uninstallLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        val batch = activeBatch ?: return@rememberLauncherForActivityResult
        val currentApp = batch.appItems.getOrNull(batch.appIndex)
        var updatedIds = batch.removedIds
        var updatedBytes = batch.freedBytes

        if (currentApp != null && !appUninstaller.isPackageInstalled(currentApp.packageName)) {
            updatedIds = updatedIds + currentApp.id
            updatedBytes += currentApp.sizeBytes
        }

        val nextBatch = batch.copy(
            removedIds = updatedIds,
            freedBytes = updatedBytes,
            appIndex = batch.appIndex + 1,
        )
        continueAppsPipeline.value?.invoke(nextBatch)
    }

    continueAppsPipeline.value = { batch ->
        val nextApp = batch.appItems.getOrNull(batch.appIndex)
        if (nextApp != null) {
            activeBatch = batch
            uninstallLauncher.launch(appUninstaller.createUninstallIntent(nextApp.packageName))
        } else {
            activeBatch = null
            onDeletionCompleted(
                batch.removedIds,
                buildSummaryMessage(batch.removedIds.size, batch.freedBytes),
            )
        }
    }

    fun executeFilesThenApps(batch: PendingDeletionBatch) {
        scope.launch {
            var updatedIds = batch.removedIds
            var updatedBytes = batch.freedBytes

            if (batch.fileItems.isNotEmpty()) {
                val fileResult = fileDeleter.deleteFiles(batch.fileItems)
                updatedIds = updatedIds + fileResult.deletedIds
                updatedBytes += fileResult.deletedBytes
            }

            val nextBatch = batch.copy(
                removedIds = updatedIds,
                freedBytes = updatedBytes,
                appIndex = 0,
            )
            continueAppsPipeline.value?.invoke(nextBatch)
        }
    }

    val mediaTrashLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val batch = activeBatch ?: return@rememberLauncherForActivityResult
        val updatedIds = if (result.resultCode == Activity.RESULT_OK) {
            batch.removedIds + batch.mediaItems.map { it.id }
        } else {
            batch.removedIds
        }
        val updatedBytes = if (result.resultCode == Activity.RESULT_OK) {
            batch.freedBytes + batch.mediaItems.sumOf { it.sizeBytes }
        } else {
            batch.freedBytes
        }

        executeFilesThenApps(
            batch.copy(
                removedIds = updatedIds,
                freedBytes = updatedBytes,
            ),
        )
    }

    return remember(mediaTrashDeleter, fileDeleter, appUninstaller) {
        { selectedItems: List<CleanableItem> ->
            if (selectedItems.isNotEmpty()) {
                onDeletionStarted()
                val mediaItems = selectedItems.filter {
                    it is CleanableItem.PhotoItem || it is CleanableItem.VideoItem
                }
                val fileItems = selectedItems.filterIsInstance<CleanableItem.FileItem>()
                val appItems = selectedItems.filterIsInstance<CleanableItem.AppItem>()

                val initialBatch = PendingDeletionBatch(
                    mediaItems = mediaItems,
                    fileItems = fileItems,
                    appItems = appItems,
                )

                val uris = mediaItems.mapNotNull { item ->
                    when (item) {
                        is CleanableItem.PhotoItem -> item.contentUri
                        is CleanableItem.VideoItem -> item.contentUri
                        else -> null
                    }
                }

                val intentSender = mediaTrashDeleter.createBatchTrashIntentSender(uris)
                if (intentSender != null) {
                    activeBatch = initialBatch
                    mediaTrashLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                } else {
                    executeFilesThenApps(initialBatch)
                }
            }
        }
    }
}

private fun buildSummaryMessage(deletedCount: Int, freedBytes: Long): String {
    return if (deletedCount > 0) {
        "Обработано: $deletedCount шт. • Освобождено ${ByteSizeFormatter.format(freedBytes)}"
    } else {
        "Удаление отменено"
    }
}
