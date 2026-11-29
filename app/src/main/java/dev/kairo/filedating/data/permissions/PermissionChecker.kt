package dev.kairo.filedating.data.permissions

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.Process
import androidx.core.content.ContextCompat
import dev.kairo.filedating.domain.model.CategoryType

/**
 * Evaluates runtime and special permissions independently for each cleanup category.
 */
class PermissionChecker(private val context: Context) {

    fun hasCategoryAccess(category: CategoryType): Boolean {
        return when (category) {
            CategoryType.PHOTOS -> hasPhotoAccess()
            CategoryType.VIDEOS -> hasVideoAccess()
            CategoryType.FILES -> hasAllFilesAccess()
            CategoryType.APPS -> hasUsageStatsAccess()
            CategoryType.FAVORITES -> true
        }
    }

    fun hasPhotoAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isGranted(Manifest.permission.READ_MEDIA_IMAGES) || hasPartialVisualAccess()
        } else {
            isGranted(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    fun hasVideoAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isGranted(Manifest.permission.READ_MEDIA_VIDEO) || hasPartialVisualAccess()
        } else {
            isGranted(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    fun hasAllFilesAccess(): Boolean {
        return Environment.isExternalStorageManager()
    }

    @Suppress("DEPRECATION")
    fun hasUsageStatsAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun runtimePermissionsFor(category: CategoryType): Array<String> {
        return when (category) {
            CategoryType.PHOTOS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            CategoryType.VIDEOS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
            } else {
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            CategoryType.FILES, CategoryType.APPS, CategoryType.FAVORITES -> emptyArray()
        }
    }

    private fun hasPartialVisualAccess(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            isGranted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    }

    private fun isGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }
}
