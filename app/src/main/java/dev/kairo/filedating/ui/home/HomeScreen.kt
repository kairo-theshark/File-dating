package dev.kairo.filedating.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.domain.model.KeepHistorySummary
import dev.kairo.filedating.domain.util.DateFormatter
import dev.kairo.filedating.ui.components.QueueSummaryBadge
import dev.kairo.filedating.ui.components.icon
import dev.kairo.filedating.ui.permissions.PermissionsOverviewSheet
import dev.kairo.filedating.ui.permissions.rememberCategoryPermissionRequester

/**
 * Initial hub screen for picking a cleanup category, inspecting keep-history retention, and resetting it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    permissionChecker: PermissionChecker,
    onSelectCategory: (CategoryType) -> Unit,
    onOpenQueue: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val requestPermission = rememberCategoryPermissionRequester(
        permissionChecker = permissionChecker,
        onPermissionsChanged = viewModel::refresh,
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
                title = { Text("File-dating") },
                actions = {
                    QueueSummaryBadge(
                        count = uiState.queueCount,
                        totalBytes = uiState.queueTotalBytes,
                        onClick = onOpenQueue,
                    )
                    IconButton(onClick = viewModel::openPermissionsSheet) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "Разрешения",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    text = "Выберите категорию",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }

            items(CategoryType.entries) { category ->
                CategoryMenuItem(
                    category = category,
                    hasAccess = uiState.permissionStatus[category] == true,
                    favoritesCount = uiState.favoritesCount,
                    onClick = { onSelectCategory(category) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                KeepHistoryCard(
                    summary = uiState.historySummary,
                    onReset = viewModel::resetHistory,
                )
            }
        }
    }

    if (uiState.showPermissionsSheet) {
        PermissionsOverviewSheet(
            permissionStatus = uiState.permissionStatus,
            onGrantCategory = requestPermission,
            onDismiss = viewModel::closePermissionsSheet,
        )
    }
}

@Composable
private fun CategoryMenuItem(
    category: CategoryType,
    hasAccess: Boolean,
    favoritesCount: Int,
    onClick: () -> Unit,
) {
    val subtitle = when (category) {
        CategoryType.PHOTOS -> "Изображения и скриншоты"
        CategoryType.VIDEOS -> "Видеоролики с автопредпросмотром"
        CategoryType.FILES -> "Загрузки, Документы и файлы > 5 МБ"
        CategoryType.APPS -> "Установленные приложения и их кэш"
        CategoryType.FAVORITES -> "Отмечено: $favoritesCount • история не удаляется никогда"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = category.icon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.titleMedium,
                )
                val statusHint = if (hasAccess) subtitle else "$subtitle • нужен доступ"
                Text(
                    text = statusHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun KeepHistoryCard(
    summary: KeepHistorySummary,
    onReset: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "История оставленных (${summary.retentionDays} дней)",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            val expirationText = summary.latestExpirationMs?.let { expiryMs ->
                "Запомнено: ${summary.activeCount} шт. • Хранится до ${DateFormatter.formatDateTime(expiryMs)}"
            } ?: "История пуста — все файлы показываются в колоде."

            Text(
                text = expirationText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedButton(
                onClick = onReset,
                enabled = summary.activeCount > 0,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 6.dp),
                )
                Text("Сбросить историю")
            }
        }
    }
}
