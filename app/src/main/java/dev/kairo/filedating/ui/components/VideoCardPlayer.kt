package dev.kairo.filedating.ui.components

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

/**
 * Creates and owns a single reusable ExoPlayer instance scoped to the deck screen lifecycle.
 */
@Composable
fun rememberDeckExoPlayer(): ExoPlayer {
    val context = LocalContext.current
    val player = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
        }
    }

    LifecycleStartEffect(player) {
        onStopOrDispose {
            player.pause()
        }
    }

    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }

    return player
}

/**
 * Binds the top video card URI to the shared ExoPlayer (muted loop when collapsed).
 */
@Composable
fun SyncDeckVideoPlayback(
    player: ExoPlayer,
    activeVideoUri: Uri?,
    isExpanded: Boolean,
) {
    LaunchedEffect(activeVideoUri) {
        if (activeVideoUri == null) {
            player.pause()
            player.clearMediaItems()
            return@LaunchedEffect
        }

        val currentUri = player.currentMediaItem?.localConfiguration?.uri
        if (currentUri != activeVideoUri) {
            player.setMediaItem(MediaItem.fromUri(activeVideoUri))
            player.prepare()
        }

        player.volume = 0f
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.playWhenReady = true
        player.play()
    }

    LaunchedEffect(activeVideoUri, isExpanded) {
        if (activeVideoUri != null && !isExpanded) {
            player.volume = 0f
            player.playWhenReady = true
            if (!player.isPlaying) {
                player.play()
            }
        }
    }
}

/**
 * Lightweight PlayerView surface used on the active top video card.
 */
@OptIn(UnstableApi::class)
@Composable
fun ExoPlayerSurface(
    player: ExoPlayer,
    resizeMode: Int = AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                this.resizeMode = resizeMode
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                this.player = player
            }
        },
        update = { view ->
            if (view.player !== player) {
                view.player = player
            }
            view.resizeMode = resizeMode
        },
        onRelease = { view ->
            view.player = null
        },
    )
}
