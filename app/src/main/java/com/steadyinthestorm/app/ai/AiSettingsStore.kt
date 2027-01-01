package com.steadyinthestorm.app.ai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class AiSettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("steady_ai", Context.MODE_PRIVATE)

    var aiEnabled: Boolean
        get() = prefs.getBoolean("ai_enabled", false)
        set(value) = prefs.edit().putBoolean("ai_enabled", value).apply()

    var activeProviderId: String
        get() = prefs.getString("active_provider_id", "") ?: ""
        set(value) = prefs.edit().putString("active_provider_id", value).apply()

    var activeLocalModelId: String
        get() = prefs.getString("active_local_model_id", "") ?: ""
        set(value) = prefs.edit().putString("active_local_model_id", value).apply()

    var outputLanguage: String
        get() = prefs.getString("output_language", "") ?: ""
        set(value) = prefs.edit().putString("output_language", value).apply()

    var autoMemory: Boolean
        get() = prefs.getBoolean("auto_memory", true)
        set(value) = prefs.edit().putBoolean("auto_memory", value).apply()

    var memoryInPrompt: Boolean
        get() = prefs.getBoolean("memory_in_prompt", true)
        set(value) = prefs.edit().putBoolean("memory_in_prompt", value).apply()

    fun providers(): List<AiProvider> {
        val raw = prefs.getString("providers", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val type = runCatching {
                        ProviderType.valueOf(obj.optString("type", ProviderType.OPENAI.name))
                    }.getOrDefault(ProviderType.OPENAI)
                    if (type == ProviderType.LOCAL) continue
                    val modelsArray = obj.optJSONArray("models") ?: JSONArray()
                    val models = buildList {
                        for (j in 0 until modelsArray.length()) {
                            val id = modelsArray.optString(j)
                            if (id.isNotBlank()) add(id)
                        }
                    }
                    add(
                        AiProvider(
                            id = obj.optString("id").ifBlank { "prv-$i" },
                            name = obj.optString("name").ifBlank { "AI provider" },
                            type = type,
                            baseUrl = obj.optString("baseUrl"),
                            apiKey = obj.optString("apiKey"),
                            models = models,
                            selectedModel = obj.optString("selectedModel"),
                            createdAt = obj.optLong("createdAt")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveProviders(providers: List<AiProvider>) {
        val array = JSONArray()
        providers.forEach { provider ->
            val models = JSONArray()
            provider.models.forEach { models.put(it) }
            array.put(
                JSONObject()
                    .put("id", provider.id)
                    .put("name", provider.name)
                    .put("type", provider.type.name)
                    .put("baseUrl", provider.baseUrl)
                    .put("apiKey", provider.apiKey)
                    .put("models", models)
                    .put("selectedModel", provider.selectedModel)
                    .put("createdAt", provider.createdAt)
            )
        }
        prefs.edit().putString("providers", array.toString()).apply()
    }

    fun customLocalModels(): List<LocalModelSpec> {
        val raw = prefs.getString("custom_local_models", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val fileName = obj.optString("fileName")
                    if (fileName.isBlank()) continue
                    add(
                        LocalModelSpec(
                            id = obj.optString("id").ifBlank { "imported-$i" },
                            name = obj.optString("name").ifBlank { "Imported model" },
                            description = obj.optString(
                                "description",
                                "Imported model file. Compatibility depends on the model format."
                            ),
                            url = "",
                            fileName = fileName,
                            sizeBytes = obj.optLong("sizeBytes"),
                            minRamGb = obj.optInt("minRamGb", 3),
                            speed = obj.optString("speed", "Varies by phone"),
                            maxTokens = obj.optInt("maxTokens", 1024),
                            promptFormat = obj.optString("promptFormat", "chatml"),
                            isCustom = true
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomLocalModels(models: List<LocalModelSpec>) {
        val array = JSONArray()
        models.filter { it.isCustom }.forEach { model ->
            array.put(
                JSONObject()
                    .put("id", model.id)
                    .put("name", model.name)
                    .put("description", model.description)
                    .put("fileName", model.fileName)
                    .put("sizeBytes", model.sizeBytes)
                    .put("minRamGb", model.minRamGb)
                    .put("speed", model.speed)
                    .put("maxTokens", model.maxTokens)
                    .put("promptFormat", model.promptFormat)
            )
        }
        prefs.edit().putString("custom_local_models", array.toString()).apply()
    }
}
