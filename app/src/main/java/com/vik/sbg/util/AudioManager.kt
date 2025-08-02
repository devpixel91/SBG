package com.vik.sbg.util

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exoPlayer: ExoPlayer,
    private val audioFileManager: AudioFileManager
) {
    
    private var currentAudioUrl: String? = null
    private var isPlaying = false
    private var currentChapter: Int = 0
    private var currentShlok: Int = 0
    
    init {
        setupPlayer()
    }
    
    private fun setupPlayer() {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        isPlaying = exoPlayer.isPlaying
                        Log.d("AudioManager", "Player ready, isPlaying: $isPlaying")
                    }
                    Player.STATE_ENDED -> {
                        isPlaying = false
                        Log.d("AudioManager", "Playback ended")
                    }
                    Player.STATE_BUFFERING -> {
                        Log.d("AudioManager", "Player buffering")
                    }
                    Player.STATE_IDLE -> {
                        Log.d("AudioManager", "Player idle")
                    }
                }
            }
            
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e("AudioManager", "Player error: ${error.message}")
                isPlaying = false
                // Handle error - could show a toast or notification to user
            }
        })
    }
    
    fun playShlokAudio(chapter: Int, shlokNumber: Int) {
        try {
            if (!isAudioAvailable(chapter, shlokNumber)) {
                Log.w("AudioManager", "Audio not available for Chapter $chapter, Shlok $shlokNumber")
                return
            }
            
            val audioUrl = getAudioUrl(chapter, shlokNumber)
            Log.d("AudioManager", "Attempting to play: $audioUrl")
            
            if (audioUrl != currentAudioUrl) {
                currentAudioUrl = audioUrl
                currentChapter = chapter
                currentShlok = shlokNumber
                
                val mediaItem = MediaItem.fromUri(audioUrl)
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
            }
            
            exoPlayer.play()
            isPlaying = true
            
            // Start background service for notification controls
            AudioService.startService(context, audioUrl, "अध्याय $chapter, श्लोक $shlokNumber")
            
        } catch (e: Exception) {
            Log.e("AudioManager", "Error playing audio: ${e.message}")
            isPlaying = false
            // Could show a toast here: "Audio not available for this shlok"
        }
    }
    
    fun pauseAudio() {
        exoPlayer.pause()
        isPlaying = false
        Log.d("AudioManager", "Audio paused")
    }
    
    fun resumeAudio() {
        exoPlayer.play()
        isPlaying = true
        Log.d("AudioManager", "Audio resumed")
    }
    
    fun stopAudio() {
        exoPlayer.stop()
        isPlaying = false
        currentAudioUrl = null
        AudioService.stopService(context)
        Log.d("AudioManager", "Audio stopped")
    }
    
    fun isCurrentlyPlaying(): Boolean = isPlaying
    
    fun getCurrentPosition(): Long = exoPlayer.currentPosition
    
    fun getDuration(): Long = exoPlayer.duration
    
    fun seekTo(position: Long) {
        exoPlayer.seekTo(position)
    }
    
    fun setPlaybackSpeed(speed: Float) {
        exoPlayer.playbackParameters = exoPlayer.playbackParameters.withSpeed(speed)
    }
    
    fun isAudioAvailable(chapter: Int, shlokNumber: Int): Boolean {
        return audioFileManager.isAudioAvailable(chapter, shlokNumber)
    }
    
    private fun getAudioUrl(chapter: Int, shlokNumber: Int): String {
        // For local assets, use the file:///android_asset/ prefix
        return "file:///android_asset/audio/chapter${chapter}_shlok${shlokNumber}.mp3"
    }
    
    fun getAudioStatistics(): AudioFileManager.AudioStatistics {
        return audioFileManager.getAudioStatistics()
    }
    
    fun release() {
        exoPlayer.release()
        Log.d("AudioManager", "AudioManager released")
    }
} 