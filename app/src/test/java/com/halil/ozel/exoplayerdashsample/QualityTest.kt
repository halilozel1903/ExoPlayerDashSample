package com.halil.ozel.exoplayerdashsample

import androidx.compose.foundation.layout.height
import androidx.media3.common.Format
import androidx.media3.common.TrackGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class QualityTest {
    private val group = TrackGroup(Format.Builder().build())

    private fun quality(height: Int, bitrate: Int) = Quality(height, bitrate, group, 0)

    @Test
    fun `keeps the best bitrate for each height, highest first`() {
        val qualities = listOf(quality(480, 1_000_000), quality(1080, 4_000_000), quality(480, 1_500_000))

        assertEquals(listOf(1080 to 4_000_000, 480 to 1_500_000), qualities.bestPerHeight().map { it.height to it.bitrate })
    }

    @Test
    fun `the label shows the bitrate when it is known`() {
        assertEquals("720p, 2.4 Mbps", quality(720, 2_400_000).label)
        assertEquals("720p", quality(720, 0).label)
    }
}
