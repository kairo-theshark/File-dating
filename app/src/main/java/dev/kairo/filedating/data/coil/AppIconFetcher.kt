package dev.kairo.filedating.data.coil

import android.content.Context
import androidx.core.graphics.drawable.toBitmap
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.Options

/**
 * Coil 3 fetcher loading installed app launcher icons via PackageManager without network access.
 */
class AppIconFetcher(
    private val context: Context,
    private val packageName: String,
) : Fetcher {

    override suspend fun fetch(): FetchResult {
        val drawable = context.packageManager.getApplicationIcon(packageName)
        val bitmap = drawable.toBitmap()
        return ImageFetchResult(
            image = bitmap.asImage(),
            isSampled = false,
            dataSource = DataSource.DISK,
        )
    }

    class Factory(private val context: Context) : Fetcher.Factory<AppIconModel> {
        override fun create(
            data: AppIconModel,
            options: Options,
            imageLoader: ImageLoader,
        ): Fetcher {
            return AppIconFetcher(context = context, packageName = data.packageName)
        }
    }
}
