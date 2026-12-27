package com.pr4nav.jarvis.router

import android.content.Context
import com.pr4nav.jarvis.tools.CanonicalToolRegistry
import com.pr4nav.jarvis.tools.ToolResult
import org.json.JSONObject

enum class RouterTier { DETERMINISTIC_SKILL }

data class RouterDecision(val tier: RouterTier, val tool: String? = null, val arguments: JSONObject? = null, val confidence: Float = 0f, val reason: String = "", val executionResult: ToolResult? = null)

/** No local model or background agent: only deterministic skill matching. */
class CanonicalRouter {
    fun route(context: Context, prompt: String): RouterDecision {
        val normalized = LanguageNormalizer.normalize(prompt.trim())
            ?: return RouterDecision(RouterTier.DETERMINISTIC_SKILL, reason = "No deterministic skill match; use Gemini Live or MCP")
        if (normalized.confidence < 0.85f) return RouterDecision(RouterTier.DETERMINISTIC_SKILL, confidence = normalized.confidence, reason = "Use Gemini Live or MCP")
        CanonicalToolRegistry.init(context)
        val result = CanonicalToolRegistry.execute(context, normalized.tool, normalized.args)
        return RouterDecision(RouterTier.DETERMINISTIC_SKILL, normalized.tool, normalized.args, normalized.confidence, "Deterministic skill", result)
    }
}
