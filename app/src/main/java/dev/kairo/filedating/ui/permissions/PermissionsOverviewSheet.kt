package dev.kairo.filedating.ui.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.domain.model.CategoryType
import dev.kairo.filedating.ui.theme.SwipeKeepColor

/**
 * Onboarding and status sheet allowing users to inspect and grant permissions per category.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsOverviewSheet(
    permissionStatus: Map<CategoryType, Boolean>,
    onGrantCategory: (CategoryType) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Разрешения приложения",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "File-dating работает полностью офлайн (без INTERNET в манифесте). Вы можете выдавать права только для нужных вкладок.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            CategoryType.entries
                .filter { it != CategoryType.FAVORITES }
                .forEach { category ->
                    val granted = permissionStatus[category] == true
                    PermissionStatusRow(
                        category = category,
                        granted = granted,
                        onGrant = { onGrantCategory(category) },
                    )
                }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    category: CategoryType,
    granted: Boolean,
    onGrant: () -> Unit,
) {
    val subtitle = when (category) {
        CategoryType.PHOTOS -> "READ_MEDIA_IMAGES"
        CategoryType.VIDEOS -> "READ_MEDIA_VIDEO"
        CategoryType.FILES -> "MANAGE_EXTERNAL_STORAGE"
        CategoryType.APPS -> "PACKAGE_USAGE_STATS"
        CategoryType.FAVORITES -> ""
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (granted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Выдано",
                    tint = SwipeKeepColor,
                )
            } else {
                OutlinedButton(onClick = onGrant) {
                    Text("Выдать")
                }
            }
        }
    }
}
