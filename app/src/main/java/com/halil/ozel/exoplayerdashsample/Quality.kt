package com.halil.ozel.exoplayerdashsample

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import java.util.Locale

/** One of the video qualities that a DASH manifest offers. */
data class Quality(val height: Int, val bitrate: Int, val group: TrackGroup, val index: Int) {
    val label: String
        get() = if (bitrate > 0) "${height}p, %.1f Mbps".format(Locale.US, bitrate / 1_000_000f) else "${height}p"
}

/** The qualities this device can play, best first, with one entry for each height. */
fun Tracks.videoQualities(): List<Quality> = groups
    .filter { it.type == C.TRACK_TYPE_VIDEO }
    .flatMap { group ->
        (0 until group.length).filter(group::isTrackSupported).map { index ->
            val format = group.getTrackFormat(index)
            Quality(format.height, format.knownBitrate, group.mediaTrackGroup, index)
        }
    }
    .bestPerHeight()

fun List<Quality>.bestPerHeight(): List<Quality> =
    groupBy(Quality::height).map { (_, same) -> same.maxBy(Quality::bitrate) }.sortedByDescending(Quality::height)

@get:OptIn(UnstableApi::class)
private val Format.knownBitrate: Int
    get() = bitrate.takeIf { it != Format.NO_VALUE } ?: 0

/** Keeps the player on one quality. Null lets it adapt to the connection again. */
fun Player.select(quality: Quality?) {
    trackSelectionParameters = trackSelectionParameters.buildUpon()
        .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        .apply { if (quality != null) addOverride(TrackSelectionOverride(quality.group, quality.index)) }
        .build()
}
