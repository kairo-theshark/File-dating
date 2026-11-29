package dev.kairo.filedating

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.video.VideoFrameDecoder
import dev.kairo.filedating.data.coil.AppIconFetcher
import dev.kairo.filedating.di.AppContainer

/**
 * Application entry point initializing the manual DI container and offline Coil ImageLoader.
 */
class FileDatingApp : Application(), SingletonImageLoader.Factory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(VideoFrameDecoder.Factory())
                add(AppIconFetcher.Factory(this@FileDatingApp))
            }
            .build()
    }
}
