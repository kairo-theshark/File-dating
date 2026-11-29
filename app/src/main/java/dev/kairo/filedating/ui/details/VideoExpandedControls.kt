package dev.kairo.filedating.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import dev.kairo.filedating.data.metadata.ExternalViewerLauncher
import dev.kairo.filedating.domain.model.CleanableItem
import dev.kairo.filedating.domain.util.DateFormatter
import kotlinx.coroutines.delay

/**
 * Interactive video playback controls (audio, scrubbing, external player) inside an expanded card.
 */
@Composable
fun VideoExpandedControls(
    video: CleanableItem.VideoItem,
    player: ExoPlayer,
    onExternalViewerMissing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isMuted by remember(video.id) { mutableStateOf(false) }
    var isPlaying by remember(video.id) { mutableStateOf(player.isPlaying) }
    var positionMs by remember(video.id) { mutableLongStateOf(player.currentPosition.coerceAtLeast(0L)) }
    var durationMs by remember(video.id) { mutableLongStateOf(video.durationMs.coerceAtLeast(1L)) }
    var isScrubbing by remember { mutableStateOf(false) }

    DisposableEffect(player, video.id) {
        player.volume = 1f
        onDispose {
            player.volume = 0f
        }
    }

    LaunchedEffect(player, video.id, isScrubbing) {
        while (true) {
            if (!isScrubbing) {
                positionMs = player.currentPosition.coerceAtLeast(0L)
                val playerDuration = player.duration
                if (playerDuration > 0L) durationMs = playerDuration
                isPlaying = player.isPlaying
            }
            delay(200)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Slider(
            value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
            onValueChange = { next ->
                isScrubbing = true
                positionMs = next.toLong()
            },
            onValueChangeFinished = {
                player.seekTo(positionMs)
                isScrubbing = false
            },
            valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = DateFormatter.formatDuration(positionMs),
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = DateFormatter.formatDuration(durationMs),
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = {
                    isPlaying = if (player.isPlaying) {
                        player.pause()
                        false
                    } else {
                        player.play()
                        true
                    }
                },
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Пауза" else "Воспроизвести",
                )
            }

            FilledTonalIconButton(
                onClick = {
                    isMuted = !isMuted
                    player.volume = if (isMuted) 0f else 1f
                },
            ) {
                Icon(
                    imageVector = if (isMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = if (isMuted) "Включить звук" else "Выключить звук",
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    player.pause()
                    val launched = ExternalViewerLauncher.openVideo(context, video)
                    if (!launched) onExternalViewerMissing()
                },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 6.dp),
                )
                Text("Внешний плеер")
            }
        }
    }
}
