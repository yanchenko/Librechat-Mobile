package com.garfiec.librechat.feature.chat.viewmodel.delegate

/**
 * Platform-abstracted text-to-speech handling.
 * Android: wraps TextToSpeechDelegate with Android TTS engine + MediaPlayer.
 * iOS: wraps AVSpeechSynthesizer, with device fallback for server TTS.
 */
interface PlatformTts {
    fun readAloud(messageId: String)
    fun readVoiceSummary(messageId: String, summaryText: String)
    fun stopReading()
    fun maybeAutoReadResponse(responseText: String, voiceSummaryText: String? = null)
    fun release()
}

internal const val VOICE_SUMMARY_PLAYBACK_PREFIX = "voice_summary:"

internal fun voiceSummaryPlaybackId(messageId: String): String =
    "$VOICE_SUMMARY_PLAYBACK_PREFIX$messageId"
