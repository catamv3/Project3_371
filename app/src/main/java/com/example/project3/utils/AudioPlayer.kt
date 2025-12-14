package com.example.project3.utils

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes

/**
 * Utility class for playing audio files.
 * Manages MediaPlayer lifecycle and provides simple play methods.
 *
 * @property context Application context
 */
class AudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var isMuted = false

    /**
     * Play a sound effect from raw resources.
     *
     * @param resId Resource ID of the audio file in res/raw
     */
    fun playSound(@RawRes resId: Int) {
        if (isMuted) return

        try {
            // Release previous instance if it exists
            mediaPlayer?.release()

            // Create and play new sound
            mediaPlayer = MediaPlayer.create(context, resId).apply {
                setOnCompletionListener {
                    it.release()
                }
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Play background music in a loop.
     *
     * @param resId Resource ID of the audio file
     */
    fun playBackgroundMusic(@RawRes resId: Int) {
        if (isMuted) return

        try {
            mediaPlayer?.release()

            mediaPlayer = MediaPlayer.create(context, resId).apply {
                isLooping = true
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Stop currently playing audio.
     */
    fun stop() {
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            release()
        }
        mediaPlayer = null
    }

    /**
     * Pause currently playing audio.
     */
    fun pause() {
        mediaPlayer?.pause()
    }

    /**
     * Resume paused audio.
     */
    fun resume() {
        if (!isMuted) {
            mediaPlayer?.start()
        }
    }

    /**
     * Toggle mute state.
     */
    fun toggleMute() {
        isMuted = !isMuted
        if (isMuted) {
            pause()
        } else {
            resume()
        }
    }

    /**
     * Set mute state.
     */
    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            pause()
        }
    }

    /**
     * Clean up resources.
     * Call this when the audio player is no longer needed.
     */
    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

/**
 * Enum for common sound effects in the game.
 * NOTE: You'll need to add actual audio files to res/raw folder.
 */
object SoundEffects {
    // const val BUTTON_CLICK = R.raw.button_click
    // const val SUCCESS = R.raw.success
    // const val ERROR = R.raw.error
    // const val MOVE = R.raw.move
    // const val WIN = R.raw.win
    // const val BACKGROUND_MUSIC = R.raw.background_music
}
