# Voice summary integration

Switchboard can play a short, server-authored voice summary of an assistant response while keeping
the complete response visible in the chat. This is an optional extension: standard LibreChat does
not generate this value, and the mobile client never fabricates it or sends a hidden second model
request.

## Message contract (version 1)

Attach the summary to the assistant message's existing `metadata` object:

```json
{
  "messageId": "assistant-message-id",
  "conversationId": "conversation-id",
  "isCreatedByUser": false,
  "text": "The complete assistant response remains here.",
  "metadata": {
    "switchboard": {
      "voiceSummary": {
        "version": 1,
        "text": "A short, self-contained plain-text summary for speech."
      }
    }
  }
}
```

Contract requirements:

- `metadata.switchboard.voiceSummary.version` must be the JSON number `1`.
- `metadata.switchboard.voiceSummary.text` must be a non-blank JSON string containing plain text
  suitable for TTS. Do not place SSML, Markdown controls, or the full response in this field.
- Put the extension on assistant messages only. The full answer in `text`/`content` is unchanged.
- Merge with existing `metadata`; do not replace fields such as usage, context, or provider data.
- Persist the same metadata on the message returned by `GET /api/messages/:conversationId`.
- Include it on `responseMessage` (or legacy `message`) in the final SSE frame so the action is
  available immediately when streaming finishes.

Malformed values, blank text, and unsupported versions are ignored safely.

## LibreChat server integration

Summary generation is intentionally server-side and implementation-specific. Produce the short
summary as part of your configured model/workflow, then merge it into the response message before
that message is saved and before the final SSE event is emitted. The merge shape is:

```js
responseMessage.metadata = {
  ...(responseMessage.metadata ?? {}),
  switchboard: {
    ...(responseMessage.metadata?.switchboard ?? {}),
    voiceSummary: {
      version: 1,
      text: summaryText.trim(),
    },
  },
};
```

The upstream LibreChat message schema already stores `metadata` as a Mixed object, so no MongoDB
schema field is required. The generation hook must still be added to your server or model pipeline;
unmodified LibreChat does not populate `metadata.switchboard.voiceSummary`.

For durable behavior, verify both server paths after integration:

1. A completed chat's final SSE payload contains the summary under the assistant
   `responseMessage.metadata`.
2. Reloading the conversation through `GET /api/messages/:conversationId` returns the identical
   metadata on that assistant message.

## Client behavior and fallback

- The standard **Read aloud** action continues to speak the complete answer.
- The separate **Read voice summary** action speaks only the contracted summary.
- If no valid summary is present, the summary action remains visible but disabled and is announced
  to accessibility services as “Voice summary unavailable.” It does not fall back to the full
  answer and does not issue another network/model request.
- If automatic read-aloud is enabled, a valid voice summary is preferred. When an ordinary server
  provides no summary, the existing full-response auto-read behavior remains unchanged.
- The existing platform TTS source and speech settings are reused on Android and iOS.

The value is cached inside the existing local message metadata, so it remains available offline
after that conversation has been loaded once.
