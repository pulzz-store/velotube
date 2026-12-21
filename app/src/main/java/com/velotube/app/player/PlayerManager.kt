package com.velotube.app.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.velotube.app.data.models.SponsorSegment

class PlayerManager(context: Context) {
    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        playWhenReady = true
    }

    private var sponsorSegments: List<SponsorSegment> = emptyList()

    fun loadMedia(url: String, segments: List<SponsorSegment> = emptyList()) {
        sponsorSegments = segments
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    fun switchQuality(url: String) {
        val currentPos = exoPlayer.currentPosition
        val wasPlaying = exoPlayer.isPlaying
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.seekTo(currentPos)
        exoPlayer.playWhenReady = wasPlaying
    }

    fun setSpeed(speed: Float) {
        exoPlayer.playbackParameters = PlaybackParameters(speed)
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    fun checkAndSkipSponsor(): String? {
        if (sponsorSegments.isEmpty() || !exoPlayer.isPlaying) return null
        val currentSeconds = exoPlayer.currentPosition / 1000.0
        for (segment in sponsorSegments) {
            if (currentSeconds >= segment.startSeconds && currentSeconds < segment.endSeconds - 0.5) {
                exoPlayer.seekTo((segment.endSeconds * 1000).toLong())
                return segment.category
            }
        }
        return null
    }

    fun isPlaying(): Boolean = exoPlayer.playbackState == Player.STATE_READY && exoPlayer.isPlaying

    fun release() {
        exoPlayer.release()
    }
}
