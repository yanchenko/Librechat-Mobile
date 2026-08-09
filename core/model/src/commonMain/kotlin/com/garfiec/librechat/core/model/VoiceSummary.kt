package com.garfiec.librechat.core.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/**
 * A short, server-authored plain-text version of an assistant response intended for TTS.
 *
 * The wire value is deliberately namespaced inside the existing extensible message metadata:
 * `metadata.switchboard.voiceSummary`. Keeping it there lets unmodified LibreChat servers ignore
 * the feature while preserving it through their Mixed metadata field.
 */
@Serializable
data class VoiceSummary(
    val version: Int,
    val text: String,
)

private const val SUPPORTED_VOICE_SUMMARY_VERSION = 1

/** Returns a validated voice summary, or null when the server did not provide a supported one. */
val Message.voiceSummary: VoiceSummary?
    get() {
        val switchboard = metadata?.get("switchboard") as? JsonObject ?: return null
        val value = switchboard["voiceSummary"] as? JsonObject ?: return null
        val versionValue = value["version"] as? JsonPrimitive ?: return null
        if (versionValue.isString) return null
        val version = versionValue.intOrNull ?: return null
        if (version != SUPPORTED_VOICE_SUMMARY_VERSION) return null
        val textValue = value["text"] as? JsonPrimitive ?: return null
        if (!textValue.isString) return null
        val text = textValue.contentOrNull?.trim().orEmpty()
        if (text.isBlank()) return null
        return VoiceSummary(version = version, text = text)
    }
