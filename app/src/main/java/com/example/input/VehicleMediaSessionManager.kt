package com.example.input

import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState

/**
 * Handles steering-wheel media buttons reliably even when the screen is in the background
 * using the standard platform [MediaSession] API (no extra dependencies, no hidden APIs).
 */
class VehicleMediaSessionManager(
    context: Context,
    private val onCommand: (VehicleCommand, InputDebugEvent) -> Unit
) {
    private var mediaSession: MediaSession? = null
    private var nextEventId = 10_000L

    fun start(cityName: String, conditionLabel: String) {
        if (mediaSession == null) {
            mediaSession = MediaSession(contextTag, "MeteoAutoMediaSession").apply {
                setCallback(object : MediaSession.Callback() {
                    override fun onPlay() {
                        dispatch(VehicleCommand.MEDIA_PLAY, "onPlay", "play")
                    }

                    override fun onPause() {
                        dispatch(VehicleCommand.MEDIA_PAUSE, "onPause", "pause")
                    }

                    override fun onSkipToNext() {
                        dispatch(VehicleCommand.MEDIA_NEXT, "onSkipToNext", "next_city")
                    }

                    override fun onSkipToPrevious() {
                        dispatch(VehicleCommand.MEDIA_PREVIOUS, "onSkipToPrevious", "prev_city")
                    }

                    override fun onSeekTo(pos: Long) {
                        val debug = VehicleInputNormalizer.createDebugEvent(
                            id = nextEventId++,
                            eventType = "MEDIA_SESSION",
                            source = "STEERING_WHEEL",
                            code = "onSeekTo",
                            value = "${pos}ms",
                            command = null
                        )
                        onCommand(VehicleCommand.ROTATE_CW, debug)
                    }
                })
                isActive = true
            }
        }
        updateMetadata(cityName, conditionLabel)
    }

    private val contextTag: Context = context.applicationContext

    fun updateMetadata(cityName: String, conditionLabel: String) {
        val session = mediaSession ?: return
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, cityName)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, conditionLabel)
            .build()
        session.setMetadata(metadata)

        val state = PlaybackState.Builder()
            .setActions(
                PlaybackState.ACTION_PLAY or
                    PlaybackState.ACTION_PAUSE or
                    PlaybackState.ACTION_PLAY_PAUSE or
                    PlaybackState.ACTION_SKIP_TO_NEXT or
                    PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                    PlaybackState.ACTION_SEEK_TO
            )
            .setState(PlaybackState.STATE_PLAYING, 0L, 1f)
            .build()
        session.setPlaybackState(state)
    }

    private fun dispatch(command: VehicleCommand, callbackName: String, value: String) {
        val debug = VehicleInputNormalizer.createDebugEvent(
            id = nextEventId++,
            eventType = "MEDIA_SESSION",
            source = "STEERING_WHEEL",
            code = callbackName,
            value = value,
            command = command
        )
        onCommand(command, debug)
    }

    fun release() {
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
    }
}
