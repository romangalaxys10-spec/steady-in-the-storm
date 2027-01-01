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

    var autoToolbox: Boolean
        get() = prefs.getBoolean("auto_toolbox", true)
        set(value) = prefs.edit().putBoolean("auto_toolbox", value).apply()

    var activeTherapistId: String
        get() = prefs.getString("active_therapist_id", DEFAULT_THERAPIST_ID) ?: DEFAULT_THERAPIST_ID
        set(value) = prefs.edit().putString("active_therapist_id", value).apply()

    var roundtableEnabled: Boolean
        get() = prefs.getBoolean("roundtable_enabled", false)
        set(value) = prefs.edit().putBoolean("roundtable_enabled", value).apply()

    var roundtableTherapistIds: String
        get() = prefs.getString("roundtable_therapist_ids", DEFAULT_ROUNDTABLE_IDS) ?: DEFAULT_ROUNDTABLE_IDS
        set(value) = prefs.edit().putString("roundtable_therapist_ids", value).apply()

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

    fun exportSettings(includeApiKeys: Boolean): JSONObject {
        val root = JSONObject()
            .put("aiEnabled", aiEnabled)
            .put("activeProviderId", activeProviderId)
            .put("activeLocalModelId", activeLocalModelId)
            .put("outputLanguage", outputLanguage)
            .put("autoMemory", autoMemory)
            .put("memoryInPrompt", memoryInPrompt)
            .put("autoToolbox", autoToolbox)
            .put("activeTherapistId", activeTherapistId)
            .put("roundtableEnabled", roundtableEnabled)
            .put("roundtableTherapistIds", roundtableTherapistIds)
        val providerArray = JSONArray()
        providers().forEach { provider ->
            val models = JSONArray()
            provider.models.forEach { models.put(it) }
            providerArray.put(
                JSONObject()
                    .put("id", provider.id)
                    .put("name", provider.name)
                    .put("type", provider.type.name)
                    .put("baseUrl", provider.baseUrl)
                    .put("apiKey", if (includeApiKeys) provider.apiKey else "")
                    .put("models", models)
                    .put("selectedModel", provider.selectedModel)
                    .put("createdAt", provider.createdAt)
            )
        }
        root.put("providers", providerArray)
        val customModels = JSONArray()
        customLocalModels().forEach { model ->
            customModels.put(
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
        root.put("customLocalModels", customModels)
        return root
    }

    fun importSettings(obj: JSONObject, replace: Boolean) {
        val editor = prefs.edit()
        if (obj.has("aiEnabled")) editor.putBoolean("ai_enabled", obj.optBoolean("aiEnabled", false))
        if (obj.has("activeProviderId")) editor.putString("active_provider_id", obj.optString("activeProviderId", ""))
        if (obj.has("activeLocalModelId")) editor.putString("active_local_model_id", obj.optString("activeLocalModelId", ""))
        if (obj.has("outputLanguage")) editor.putString("output_language", obj.optString("outputLanguage", ""))
        if (obj.has("autoMemory")) editor.putBoolean("auto_memory", obj.optBoolean("autoMemory", true))
        if (obj.has("memoryInPrompt")) editor.putBoolean("memory_in_prompt", obj.optBoolean("memoryInPrompt", true))
        if (obj.has("autoToolbox")) editor.putBoolean("auto_toolbox", obj.optBoolean("autoToolbox", true))
        if (obj.has("activeTherapistId")) editor.putString("active_therapist_id", obj.optString("activeTherapistId", DEFAULT_THERAPIST_ID))
        if (obj.has("roundtableEnabled")) editor.putBoolean("roundtable_enabled", obj.optBoolean("roundtableEnabled", false))
        if (obj.has("roundtableTherapistIds")) editor.putString("roundtable_therapist_ids", obj.optString("roundtableTherapistIds", DEFAULT_ROUNDTABLE_IDS))
        editor.apply()

        obj.optJSONArray("providers")?.let { array ->
            val existingById = providers().associateBy { it.id }
            val imported = buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val type = runCatching {
                        ProviderType.valueOf(item.optString("type", ProviderType.OPENAI.name))
                    }.getOrDefault(ProviderType.OPENAI)
                    if (type == ProviderType.LOCAL) continue
                    val modelsArray = item.optJSONArray("models") ?: JSONArray()
                    val models = buildList {
                        for (j in 0 until modelsArray.length()) {
                            val id = modelsArray.optString(j)
                            if (id.isNotBlank()) add(id)
                        }
                    }
                    val id = item.optString("id").ifBlank { "prv-imp-$i" }
                    val importedKey = item.optString("apiKey")
                    // Never wipe an existing provider key when a backup was exported without keys.
                    val preservedKey = if (importedKey.isBlank()) existingById[id]?.apiKey.orEmpty() else importedKey
                    add(
                        AiProvider(
                            id = id,
                            name = item.optString("name").ifBlank { "AI provider" },
                            type = type,
                            baseUrl = item.optString("baseUrl"),
                            apiKey = preservedKey,
                            models = models,
                            selectedModel = item.optString("selectedModel"),
                            createdAt = item.optLong("createdAt")
                        )
                    )
                }
            }
            val merged = if (replace) imported else {
                val map = existingById.toMutableMap()
                imported.forEach { map[it.id] = it }
                map.values.toList()
            }
            saveProviders(merged)
        }

        obj.optJSONArray("customLocalModels")?.let { array ->
            val existing = customLocalModels().associateBy { it.id }
            val imported = buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val fileName = item.optString("fileName")
                    if (fileName.isBlank()) continue
                    add(
                        LocalModelSpec(
                            id = item.optString("id").ifBlank { "imported-imp-$i" },
                            name = item.optString("name").ifBlank { "Imported model" },
                            description = item.optString("description", "Imported model file."),
                            url = "",
                            fileName = fileName,
                            sizeBytes = item.optLong("sizeBytes"),
                            minRamGb = item.optInt("minRamGb", 3),
                            speed = item.optString("speed", "Varies by phone"),
                            maxTokens = item.optInt("maxTokens", 1024),
                            promptFormat = item.optString("promptFormat", "chatml"),
                            isCustom = true
                        )
                    )
                }
            }
            val merged = if (replace) imported else {
                val map = existing.toMutableMap()
                imported.forEach { map[it.id] = it }
                map.values.toList()
            }
            saveCustomLocalModels(merged)
        }
    }
}
