package dev.kairo.filedating.data.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Builds system Settings intents for special access permissions (All Files & Usage Stats).
 */
object PermissionIntents {

    fun createManageAllFilesIntent(context: Context): Intent {
        val packageUri = Uri.fromParts("package", context.packageName, null)
        val appSpecific = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, packageUri)
        return if (appSpecific.resolveActivity(context.packageManager) != null) {
            appSpecific
        } else {
            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        }
    }

    fun createUsageAccessIntent(context: Context): Intent {
        val packageUri = Uri.fromParts("package", context.packageName, null)
        val appSpecific = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, packageUri)
        return if (appSpecific.resolveActivity(context.packageManager) != null) {
            appSpecific
        } else {
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        }
    }

    fun createAppDetailsIntent(context: Context): Intent {
        val packageUri = Uri.fromParts("package", context.packageName, null)
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri)
    }
}
