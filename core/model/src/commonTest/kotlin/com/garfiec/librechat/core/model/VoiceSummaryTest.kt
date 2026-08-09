package com.garfiec.librechat.core.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VoiceSummaryTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parsesVersionedSummaryFromNamespacedMetadata() {
        val message = json.decodeFromString<Message>(
            """
                {
                  "messageId": "assistant-1",
                  "conversationId": "conversation-1",
                  "text": "A long answer remains visible in full.",
                  "isCreatedByUser": false,
                  "metadata": {
                    "switchboard": {
                      "voiceSummary": {
                        "version": 1,
                        "text": "  The short spoken answer.  "
                      }
                    }
                  }
                }
            """.trimIndent(),
        )

        assertEquals(VoiceSummary(version = 1, text = "The short spoken answer."), message.voiceSummary)
        assertEquals("A long answer remains visible in full.", message.text)
    }

    @Test
    fun rejectsMissingBlankMalformedAndUnsupportedSummaries() {
        val base = Message(messageId = "m1", conversationId = "c1")
        assertNull(base.voiceSummary)
        assertNull(base.withVoiceSummary(JsonPrimitive("not-an-object")).voiceSummary)
        assertNull(base.withVoiceSummary(summaryObject(version = 1, text = "   ")).voiceSummary)
        assertNull(base.withVoiceSummary(summaryObject(version = 2, text = "Future format")).voiceSummary)
        assertNull(
            base.withVoiceSummary(
                JsonObject(
                    mapOf(
                        "version" to JsonPrimitive("1"),
                        "text" to JsonPrimitive("Wrong version type"),
                    ),
                ),
            ).voiceSummary,
        )
        assertNull(
            base.withVoiceSummary(
                JsonObject(
                    mapOf(
                        "version" to JsonPrimitive(1),
                        "text" to JsonPrimitive(123),
                    ),
                ),
            ).voiceSummary,
        )
    }

    private fun Message.withVoiceSummary(value: kotlinx.serialization.json.JsonElement): Message = copy(
        metadata = JsonObject(
            mapOf(
                "switchboard" to JsonObject(mapOf("voiceSummary" to value)),
            ),
        ),
    )

    private fun summaryObject(version: Int, text: String) = JsonObject(
        mapOf(
            "version" to JsonPrimitive(version),
            "text" to JsonPrimitive(text),
        ),
    )
}
