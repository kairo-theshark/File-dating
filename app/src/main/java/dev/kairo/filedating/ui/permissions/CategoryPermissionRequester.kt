package dev.kairo.filedating.ui.permissions

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.kairo.filedating.data.permissions.PermissionChecker
import dev.kairo.filedating.data.permissions.PermissionIntents
import dev.kairo.filedating.domain.model.CategoryType

/**
 * Coordinates runtime and Settings-based permission requests and refreshes on resume.
 */
@Composable
fun rememberCategoryPermissionRequester(
    permissionChecker: PermissionChecker,
    onPermissionsChanged: () -> Unit,
): (CategoryType) -> Unit {
    val context = LocalContext.current

    val runtimeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        onPermissionsChanged()
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        onPermissionsChanged()
    }

    LifecycleResumeEffect(Unit) {
        onPermissionsChanged()
        onPauseOrDispose { }
    }

    return remember(context, permissionChecker) {
        { category: CategoryType ->
            when (category) {
                CategoryType.PHOTOS, CategoryType.VIDEOS -> {
                    val permissions = permissionChecker.runtimePermissionsFor(category)
                    if (permissions.isNotEmpty()) {
                        runtimeLauncher.launch(permissions)
                    }
                }
                CategoryType.FILES -> {
                    settingsLauncher.launch(PermissionIntents.createManageAllFilesIntent(context))
                }
                CategoryType.APPS -> {
                    settingsLauncher.launch(PermissionIntents.createUsageAccessIntent(context))
                }
                CategoryType.FAVORITES -> Unit
            }
        }
    }
}
