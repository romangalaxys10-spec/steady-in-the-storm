package com.steadyinthestorm.app.ai

import org.json.JSONArray
import org.json.JSONObject

/**
 * A2UI-inspired, strictly allowlisted declarative UI catalog for Steady in the Storm.
 * The model sends layout data only, never executable code. Unknown types, actions and
 * oversized strings are dropped so hallucinations cannot break the app.
 */
sealed interface SteadyComponent {
    data class ActionChips(
        val title: String,
        val items: List<ChipItem>
    ) : SteadyComponent

    data class ChipItem(
        val label: String,
        val action: String,
        val value: String
    )

    data class Checklist(
        val title: String,
        val items: List<String>
    ) : SteadyComponent

    data class IfThen(
        val title: String,
        val trigger: String,
        val action: String
    ) : SteadyComponent

    data class Launch(
        val title: String,
        val button: String,
        val action: String,
        val value: String
    ) : SteadyComponent
}

data class SteadyUiSurface(
    val text: String,
    val components: List<SteadyComponent>
)

object SteadyUiParser {

    private const val MAX_COMPONENTS = 4
    private const val MAX_ITEMS = 4
    private const val MAX_CHARS = 180
    private val ALLOWED_CHIP_ACTIONS = setOf("fill", "copy")
    private val ALLOWED_LAUNCH_ACTIONS = setOf("openReset", "saveToolbox", "copy")

    private val closedFence = Regex("(?s)```(?:steady-ui|a2ui)[^\\n]*\\n(.*?)```", RegexOption.IGNORE_CASE)
    private val openFence = Regex("(?s)```(?:steady-ui|a2ui)[^\\n]*\\n.*", RegexOption.IGNORE_CASE)
    private val bareCatalog = Regex("(?s)\\{\\s*\"catalog\"\\s*:\\s*\"steady\\.v1\".*", RegexOption.IGNORE_CASE)

    /** Removes any leaked generative UI block, even if truncated or unclosed. */
    fun stripCatalog(raw: String): String {
        var text = raw
        closedFence.findAll(text).toList().asReversed().forEach { match ->
            text = text.removeRange(match.range.first, match.range.last + 1)
        }
        if (closedFence.containsMatchIn(raw) == false) {
            openFence.find(text)?.let { match ->
                text = text.substring(0, match.range.first)
            }
            bareCatalog.find(text)?.let { match ->
                text = text.substring(0, match.range.first)
            }
        }
        return text
            .replace(Regex("(?m)^\\s*```(?:steady-ui|a2ui)\\s*$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("(?m)^\\s*```\\s*$"), "")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    fun parse(raw: String): SteadyUiSurface {
        val match = closedFence.find(raw)
        val jsonText = match?.groupValues?.get(1)?.trim().orEmpty()
        val components = if (jsonText.isNotBlank()) {
            runCatching { parseCatalog(JSONObject(jsonText)) }.getOrDefault(emptyList())
        } else {
            runCatching {
                bareCatalog.find(raw)?.value?.let { parseCatalog(JSONObject(it)) } ?: emptyList()
            }.getOrDefault(emptyList())
        }
        return SteadyUiSurface(stripCatalog(raw), components)
    }

    internal fun parseCatalog(root: JSONObject): List<SteadyComponent> {
        if (root.optString("catalog", "steady.v1") != "steady.v1") return emptyList()
        val array = root.optJSONArray("components") ?: return emptyList()
        return buildList {
            for (i in 0 until minOf(array.length(), MAX_COMPONENTS)) {
                val obj = array.optJSONObject(i) ?: continue
                when (obj.optString("type")) {
                    "actionChips" -> {
                        val items = safeArray(obj.optJSONArray("items"))
                        val chips = buildList {
                            for (j in 0 until minOf(items.length(), MAX_ITEMS)) {
                                val item = items.optJSONObject(j) ?: continue
                                val action = item.optString("action")
                                if (action !in ALLOWED_CHIP_ACTIONS) continue
                                val label = clean(item.optString("label"))
                                val value = clean(item.optString("value"))
                                if (label.isBlank() || value.isBlank()) continue
                                add(SteadyComponent.ChipItem(label, action, value))
                            }
                        }
                        if (chips.isNotEmpty()) add(SteadyComponent.ActionChips(clean(obj.optString("title")), chips))
                    }
                    "checklist" -> {
                        val items = safeArray(obj.optJSONArray("items"))
                            .let { arr -> (0 until minOf(arr.length(), MAX_ITEMS)).mapNotNull { idx -> clean(arr.optString(idx)).takeIf { it.isNotBlank() } } }
                        if (items.isNotEmpty()) add(SteadyComponent.Checklist(clean(obj.optString("title")), items))
                    }
                    "ifThen" -> {
                        val trigger = clean(obj.optString("trigger"))
                        val action = clean(obj.optString("action"))
                        if (trigger.isNotBlank() && action.isNotBlank()) {
                            add(SteadyComponent.IfThen(clean(obj.optString("title")), trigger, action))
                        }
                    }
                    "launch" -> {
                        val action = obj.optString("action")
                        if (action !in ALLOWED_LAUNCH_ACTIONS) continue
                        val button = clean(obj.optString("button"))
                        val title = clean(obj.optString("title"))
                        if (button.isBlank()) continue
                        add(SteadyComponent.Launch(title, button, action, clean(obj.optString("value"))))
                    }
                }
            }
        }
    }

    private fun safeArray(value: Any?): JSONArray = value as? JSONArray ?: JSONArray()

    private fun clean(raw: String): String = raw
        .replace(Regex("[\\r\\n\\t]+"), " ")
        .replace(Regex("\\s{2,}"), " ")
        .trim()
        .take(MAX_CHARS)
}
