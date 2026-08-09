package com.garfiec.librechat.feature.chat.viewmodel.delegate

/**
 * Android implementation of [PlatformTts] that wraps [TextToSpeechDelegate].
 */
class AndroidTts(
    private val delegate: TextToSpeechDelegate,
) : PlatformTts {
    override fun readAloud(messageId: String) = delegate.readAloud(messageId)
    override fun readVoiceSummary(messageId: String, summaryText: String) =
        delegate.readVoiceSummary(messageId, summaryText)
    override fun stopReading() = delegate.stopReading()
    override fun maybeAutoReadResponse(responseText: String, voiceSummaryText: String?) =
        delegate.maybeAutoReadResponse(responseText, voiceSummaryText)
    override fun release() = delegate.release()
}
