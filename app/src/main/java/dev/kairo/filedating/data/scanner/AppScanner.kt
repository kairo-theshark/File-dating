package dev.kairo.filedating.data.scanner

import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Process
import dev.kairo.filedating.domain.model.CleanableItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Scans user-installed applications (FLAG_SYSTEM == 0, excluding File-dating itself),
 * computing total storage (APK + data + cache) and last used timestamp.
 */
class AppScanner(private val context: Context) {

    suspend fun scan(): List<CleanableItem.AppItem> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val storageStatsManager = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
        val usageMap = queryLastUsedTimestamps()
        val userHandle = Process.myUserHandle()

        val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        val items = ArrayList<CleanableItem.AppItem>()

        for (appInfo in installedApps) {
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystem || appInfo.packageName == context.packageName) continue

            val packageInfo = runCatching {
                packageManager.getPackageInfo(appInfo.packageName, 0)
            }.getOrNull()

            val sizes = queryStorageSizes(storageStatsManager, appInfo, userHandle)
            if (sizes.totalBytes <= 0L) continue

            val lastUsedMs = usageMap[appInfo.packageName] ?: 0L
            val label = appInfo.loadLabel(packageManager).toString().ifBlank { appInfo.packageName }

            items.add(
                CleanableItem.AppItem(
                    id = "app_${appInfo.packageName}",
                    displayName = label,
                    sizeBytes = sizes.totalBytes,
                    relevantTimestampMs = lastUsedMs,
                    packageName = appInfo.packageName,
                    versionName = packageInfo?.versionName ?: "—",
                    apkSizeBytes = sizes.apkBytes,
                    dataSizeBytes = sizes.dataBytes,
                    cacheSizeBytes = sizes.cacheBytes,
                    installedAtMs = packageInfo?.firstInstallTime ?: 0L,
                    updatedAtMs = packageInfo?.lastUpdateTime ?: 0L,
                    lastUsedAtMs = lastUsedMs,
                ),
            )
        }
        items
    }

    private fun queryLastUsedTimestamps(): Map<String, Long> {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val start = now - TimeUnit.DAYS.toMillis(365L * 3L)
        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_YEARLY, start, now)
            ?: return emptyMap()

        val map = HashMap<String, Long>()
        for (stat in stats) {
            if (stat.lastTimeUsed <= 0L) continue
            val prev = map[stat.packageName] ?: 0L
            if (stat.lastTimeUsed > prev) {
                map[stat.packageName] = stat.lastTimeUsed
            }
        }
        return map
    }

    private fun queryStorageSizes(
        storageStatsManager: StorageStatsManager,
        appInfo: ApplicationInfo,
        userHandle: android.os.UserHandle,
    ): AppStorageSizes {
        return try {
            val stats = storageStatsManager.queryStatsForPackage(
                appInfo.storageUuid,
                appInfo.packageName,
                userHandle,
            )
            AppStorageSizes(
                apkBytes = stats.appBytes,
                dataBytes = stats.dataBytes,
                cacheBytes = stats.cacheBytes,
            )
        } catch (_: Exception) {
            val apkSize = runCatching { File(appInfo.sourceDir).length() }.getOrDefault(0L)
            AppStorageSizes(apkBytes = apkSize, dataBytes = 0L, cacheBytes = 0L)
        }
    }

    private data class AppStorageSizes(
        val apkBytes: Long,
        val dataBytes: Long,
        val cacheBytes: Long,
    ) {
        val totalBytes: Long get() = apkBytes + dataBytes + cacheBytes
    }
}
