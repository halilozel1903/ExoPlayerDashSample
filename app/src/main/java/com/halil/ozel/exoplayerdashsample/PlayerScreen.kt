package com.halil.ozel.exoplayerdashsample

import android.content.res.Configuration
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/** Sintel, an open movie by the Blender Foundation, as a DASH stream with several qualities and subtitles. */
private const val STREAM_URL = "https://storage.googleapis.com/shaka-demo-assets/sintel/dash.mpd"
private const val SEEK_INCREMENT_MS = 15_000L

@Composable
fun PlayerScreen() {
    val context = LocalContext.current
    var position by rememberSaveable { mutableLongStateOf(0L) }
    var playWhenReady by rememberSaveable { mutableStateOf(true) }
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    var qualities by remember { mutableStateOf(emptyList<Quality>()) }
    var playing by remember { mutableStateOf<VideoSize?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    // The decoder and the network are only in use while the app is visible.
    LifecycleStartEffect(Unit) {
        val exoPlayer = ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(SEEK_INCREMENT_MS)
            .setSeekForwardIncrementMs(SEEK_INCREMENT_MS)
            .build()
        exoPlayer.addListener(object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                qualities = tracks.videoQualities()
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                playing = videoSize
            }

            override fun onPlayerErrorChanged(playbackError: PlaybackException?) {
                error = playbackError?.errorCodeName
            }
        })
        exoPlayer.setMediaItem(MediaItem.fromUri(STREAM_URL), position)
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()
        player = exoPlayer

        onStopOrDispose {
            position = exoPlayer.currentPosition
            playWhenReady = exoPlayer.playWhenReady
            player = null
            exoPlayer.release()
        }
    }

    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        Video(player, Modifier.fillMaxSize())
    } else {
        Scaffold(topBar = { TopBar() }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
                Video(player, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sintel", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = when {
                            error != null -> "Playback failed: $error"
                            playing == null || playing?.height == 0 -> "Loading the stream"
                            else -> "Playing in ${playing?.width} x ${playing?.height}"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (error != null) {
                        Button(onClick = { player?.prepare() }) { Text("Try again") }
                    }
                    if (qualities.isNotEmpty()) {
                        QualityPicker(qualities) { player?.select(it) }
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar() = TopAppBar(title = { Text("ExoPlayer DASH") })

@OptIn(UnstableApi::class)
@Composable
private fun Video(player: Player?, modifier: Modifier) {
    AndroidView(
        factory = {
            PlayerView(it).apply {
                setShowSubtitleButton(true)
                setShowNextButton(false)
                setShowPreviousButton(false)
                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                controllerAutoShow = false
                keepScreenOn = true
            }
        },
        update = { it.player = player },
        modifier = modifier.background(Color.Black),
    )
}

@Composable
private fun QualityPicker(qualities: List<Quality>, onSelect: (Quality?) -> Unit) {
    var selected by remember { mutableStateOf<Int?>(null) }
    Text("Quality", style = MaterialTheme.typography.titleMedium)
    Column(Modifier.selectableGroup()) {
        // Without a choice, the player picks the quality that fits the connection.
        (listOf(null) + qualities).forEach { quality ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = selected == quality?.height, role = Role.RadioButton) {
                        selected = quality?.height
                        onSelect(quality)
                    }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected == quality?.height, onClick = null)
                Text(quality?.label ?: "Automatic")
            }
        }
    }
}
