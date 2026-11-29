package dev.kairo.filedating.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.domain.model.SortOrder

/**
 * Top bar of the deck screen with back button, queue badge, sort selector, permissions, and reset history.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckTopBar(
    queueCount: Int,
    queueTotalBytes: Long,
    sortOrder: SortOrder,
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onOpenPermissions: () -> Unit,
    onResetKeepHistory: () -> Unit,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var overflowMenuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = "File-dating",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "На главный экран",
                )
            }
        },
        actions = {
            QueueSummaryBadge(
                count = queueCount,
                totalBytes = queueTotalBytes,
                onClick = onOpenQueue,
                modifier = Modifier.padding(end = 4.dp),
            )
            Box {
                IconButton(onClick = { sortMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Сортировка",
                    )
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false },
                ) {
                    SortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = {
                                val prefix = if (order == sortOrder) "✓ " else ""
                                Text(text = "$prefix${order.label}")
                            },
                            onClick = {
                                sortMenuExpanded = false
                                onSelectSortOrder(order)
                            },
                        )
                    }
                }
            }
            Box {
                IconButton(onClick = { overflowMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Меню",
                    )
                }
                DropdownMenu(
                    expanded = overflowMenuExpanded,
                    onDismissRequest = { overflowMenuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Разрешения") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Security, contentDescription = null)
                        },
                        onClick = {
                            overflowMenuExpanded = false
                            onOpenPermissions()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Сбросить запомненное") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                        },
                        onClick = {
                            overflowMenuExpanded = false
                            onResetKeepHistory()
                        },
                    )
                }
            }
        },
    )
}
