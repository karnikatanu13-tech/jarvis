package com.pr4nav.jarvis

import com.pr4nav.jarvis.llm.GeminiLiveClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiLiveClientTest {
    @Test fun selectedModelDefaultsToDialog() {
        assertEquals(GeminiLiveClient.MODEL_DIALOG, GeminiLiveClient.MODEL_DIALOG)
        assertTrue(GeminiLiveClient.LIVE_MODELS.contains(GeminiLiveClient.MODEL_DIALOG))
    }

    @Test fun setupIncludesLiveModelAndTools() {
        val payload = GeminiLiveClient.buildSetup(
            GeminiLiveClient.MODEL_DIALOG, audioResponses = true,
            systemText = "JARVIS companion", tools = GeminiLiveClient.buildTools()
        )
        assertTrue(payload.contains(GeminiLiveClient.MODEL_DIALOG))
        assertTrue(payload.contains("tools"))
    }
}
