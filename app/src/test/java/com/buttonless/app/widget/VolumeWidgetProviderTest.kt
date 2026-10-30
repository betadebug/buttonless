package com.buttonless.app.widget

import android.media.AudioManager
import com.buttonless.app.data.model.RingerMode
import com.buttonless.app.data.repository.VolumeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Test

class VolumeWidgetProviderTest {

    private class FakeVolumeRepository(
        var volume: Int = 10,
        var minVol: Int = 0,
        var maxVol: Int = 20,
        var muted: Boolean = false
    ) : VolumeRepository {
        override fun showVolumePanel() {}
        override fun getStreamVolume(streamType: Int): Int = volume
        override fun getStreamMinVolume(streamType: Int): Int = minVol
        override fun getStreamMaxVolume(streamType: Int): Int = maxVol
        override fun setStreamVolume(streamType: Int, volume: Int) { this.volume = volume }
        override fun isStreamMuted(streamType: Int): Boolean = muted
        override fun toggleMuteMedia(): Boolean { muted = !muted; return muted }
        override fun getRingerMode(): RingerMode = RingerMode.NORMAL
        override fun setRingerMode(mode: RingerMode) {}
        override fun observeVolume(streamType: Int): Flow<Int> = emptyFlow()
        override fun observeRingerMode(): Flow<RingerMode> = emptyFlow()
    }

    private fun calculatePercentage(repo: VolumeRepository): Int {
        val currentVol = repo.getStreamVolume(AudioManager.STREAM_MUSIC)
        val minVol = repo.getStreamMinVolume(AudioManager.STREAM_MUSIC)
        val maxVol = repo.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(minVol + 1)
        val isMuted = repo.isStreamMuted(AudioManager.STREAM_MUSIC) || currentVol <= minVol

        val percentage = if (maxVol > minVol) {
            (((currentVol - minVol).toFloat() / (maxVol - minVol)) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
        return if (isMuted) 0 else percentage
    }

    @Test
    fun calculatePercentage_normalVolume_calculatesAccurately() {
        val repo = FakeVolumeRepository(volume = 10, minVol = 0, maxVol = 20, muted = false)
        assertEquals(50, calculatePercentage(repo))
    }

    @Test
    fun calculatePercentage_maxVolume_returns100() {
        val repo = FakeVolumeRepository(volume = 15, minVol = 0, maxVol = 15, muted = false)
        assertEquals(100, calculatePercentage(repo))
    }

    @Test
    fun calculatePercentage_zeroVolume_returns0() {
        val repo = FakeVolumeRepository(volume = 0, minVol = 0, maxVol = 15, muted = false)
        assertEquals(0, calculatePercentage(repo))
    }

    @Test
    fun calculatePercentage_muted_returns0() {
        val repo = FakeVolumeRepository(volume = 12, minVol = 0, maxVol = 15, muted = true)
        assertEquals(0, calculatePercentage(repo))
    }

    @Test
    fun calculatePercentage_withNonZeroMin_calculatesOffsetCorrectly() {
        val repo = FakeVolumeRepository(volume = 6, minVol = 2, maxVol = 10, muted = false)
        // (6 - 2) / (10 - 2) = 4 / 8 = 50%
        assertEquals(50, calculatePercentage(repo))
    }
}
