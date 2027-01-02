package com.steadyinthestorm.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Script(
    val id: String,
    val label: String,
    val en: String,
    val ru: String = ""
)

data class Audit(
    val date: String,
    val tone: Boolean,
    val oneshot: Boolean,
    val freeze: Boolean,
    val jade: Boolean,
    val note: String
)

data class Morning(
    val friction: String,
    val anchor: String,
    val completedAt: String
)

object Defaults {
    val scripts = listOf(
        Script(
            id = "def-tone",
            label = "Tone Gate",
            en = "I'm not talking about money. I'm talking about tone. I won't tolerate attacks and silent treatment.",
            ru = "Я не про деньги. Я про тон. Наезды и игнор терпеть не буду."
        ),
        Script(
            id = "def-freeze",
            label = "Ultimatum Freeze",
            en = "I don't make decisions like this on emotion and I'm not discussing money right now. We'll talk calmly tomorrow.",
            ru = "На эмоциях я такие решения не принимаю и деньги сейчас обсуждать не буду. Поговорим спокойно завтра."
        ),
        Script(
            id = "def-privacy",
            label = "Privacy Boundary",
            en = "Let's keep one rule for both of us: we don't take each other's phones without asking. If you're curious, just ask.",
            ru = "Давай закроем это для нас обоих: чужие телефоны без спроса не трогаем. Если что-то интересно, просто спрашиваем."
        ),
        Script(
            id = "def-darvo",
            label = "DARVO Flip",
            en = "I'm not going to argue about how it looked. The rule stands for both of us: no taking phones without asking.",
            ru = "Я не буду спорить о том, как это выглядело. Правило для нас обоих простое: без спроса телефоны не берём."
        ),
        Script(
            id = "def-mindread",
            label = "Mind-Reading Rejection",
            en = "I am not disgusted by you. I said what I meant, and I'm not going to argue about it.",
            ru = "Я не испытываю к тебе отвращения. Я сказал то, что имел в виду, и спорить об этом не буду."
        ),
        Script(
            id = "def-closure",
            label = "Closing Closure",
            en = "I said what I think.",
            ru = "Я сказал, что думаю."
        )
    )

    val frictions = listOf(
        "Sharp tone or sudden criticism",
        "Silent treatment or cold exclusion",
        "Blame-shifting or DARVO flip",
        "Late-night ultimatum or threat to leave",
        "Accusation of an invented motive"
    )

    val anchors = listOf(
        "Drop shoulders, keep hands still, count to 3",
        "Set item down, move to another activity in 30s",
        "Put phone face-down, state 24-hour freeze",
        "Close mouth, 15-second slow nasal exhale"
    )
}

fun todayKey(): String = LocalDate.now().toString()

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("steady_prefs", Context.MODE_PRIVATE)

    var theme: String
        get() = prefs.getString("theme", "dark") ?: "dark"
        set(value) = prefs.edit().putString("theme", value).apply()

    var language: String
        get() = prefs.getString("language", null) ?: systemLanguage()
        set(value) = prefs.edit().putString("language", value).apply()

    private fun systemLanguage(): String {
        return when (java.util.Locale.getDefault().language) {
            "ru" -> "ru"
            "he" -> "he"
            "iw" -> "he"
            "ar" -> "ar"
            "uk" -> "uk"
            "ka" -> "ka"
            else -> "en"
        }
    }

    var freezeEnd: Long
        get() = prefs.getLong("freeze_end", 0L)
        set(value) = prefs.edit().putLong("freeze_end", value).apply()

    var freezeCompleted: Boolean
        get() = prefs.getBoolean("freeze_completed", false)
        set(value) = prefs.edit().putBoolean("freeze_completed", value).apply()

    var langMode: String
        get() = prefs.getString("lang_mode", "both") ?: "both"
        set(value) = prefs.edit().putString("lang_mode", value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    var onboardingIntention: String
        get() = prefs.getString("onboarding_intention", "calm") ?: "calm"
        set(value) = prefs.edit().putString("onboarding_intention", value).apply()

    fun hasAnyPriorSettings(): Boolean {
        val known = setOf(
            "theme", "language", "lang_mode", "freeze_end", "freeze_completed",
            "custom_scripts", "audits", "mornings"
        )
        return prefs.all.keys.any { it in known }
    }

    fun customScripts(): List<Script> {
        val raw = prefs.getString("custom_scripts", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val label = obj.optString("label")
                    val en = obj.optString("en")
                    if (label.isBlank() || en.isBlank()) continue
                    add(
                        Script(
                            id = obj.optString("id").ifBlank { "usr-$i" },
                            label = label,
                            en = en,
                            ru = obj.optString("ru")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomScripts(scripts: List<Script>) {
        val array = JSONArray()
        scripts.forEach { script ->
            array.put(
                JSONObject()
                    .put("id", script.id)
                    .put("label", script.label)
                    .put("en", script.en)
                    .put("ru", script.ru)
            )
        }
        prefs.edit().putString("custom_scripts", array.toString()).apply()
    }

    fun audits(): Map<String, Audit> {
        val raw = prefs.getString("audits", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val entry = obj.optJSONObject(key) ?: return@forEach
                    put(
                        key,
                        Audit(
                            date = entry.optString("date", key),
                            tone = entry.optBoolean("tone"),
                            oneshot = entry.optBoolean("oneshot"),
                            freeze = entry.optBoolean("freeze"),
                            jade = entry.optBoolean("jade"),
                            note = entry.optString("note")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun saveAudit(audit: Audit) {
        val obj = try {
            JSONObject(prefs.getString("audits", null) ?: "{}")
        } catch (e: Exception) {
            JSONObject()
        }
        obj.put(
            audit.date,
            JSONObject()
                .put("date", audit.date)
                .put("tone", audit.tone)
                .put("oneshot", audit.oneshot)
                .put("freeze", audit.freeze)
                .put("jade", audit.jade)
                .put("note", audit.note)
        )
        prefs.edit().putString("audits", obj.toString()).apply()
    }

    fun mornings(): Map<String, Morning> {
        val raw = prefs.getString("mornings", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val entry = obj.optJSONObject(key) ?: return@forEach
                    put(
                        key,
                        Morning(
                            friction = entry.optString("friction"),
                            anchor = entry.optString("anchor"),
                            completedAt = entry.optString("completedAt")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun saveMorning(date: String, morning: Morning) {
        val obj = try {
            JSONObject(prefs.getString("mornings", null) ?: "{}")
        } catch (e: Exception) {
            JSONObject()
        }
        obj.put(
            date,
            JSONObject()
                .put("friction", morning.friction)
                .put("anchor", morning.anchor)
                .put("completedAt", morning.completedAt)
        )
        prefs.edit().putString("mornings", obj.toString()).apply()
    }

    fun clearPersonalData() {
        prefs.edit()
            .remove("audits")
            .remove("mornings")
            .remove("freeze_end")
            .remove("freeze_completed")
            .remove("custom_scripts")
            .apply()
    }

    fun exportSettings(): JSONObject {
        val root = JSONObject()
            .put("theme", theme)
            .put("language", language)
            .put("langMode", langMode)
            .put("onboardingIntention", onboardingIntention)
            .put("freezeEnd", freezeEnd)
            .put("freezeCompleted", freezeCompleted)
        val scriptsArray = JSONArray()
        customScripts().forEach { script ->
            scriptsArray.put(
                JSONObject()
                    .put("id", script.id)
                    .put("label", script.label)
                    .put("en", script.en)
                    .put("ru", script.ru)
            )
        }
        root.put("customScripts", scriptsArray)
        val auditsObj = JSONObject()
        audits().forEach { (key, audit) ->
            auditsObj.put(
                key,
                JSONObject()
                    .put("date", audit.date)
                    .put("tone", audit.tone)
                    .put("oneshot", audit.oneshot)
                    .put("freeze", audit.freeze)
                    .put("jade", audit.jade)
                    .put("note", audit.note)
            )
        }
        root.put("audits", auditsObj)
        val morningsObj = JSONObject()
        mornings().forEach { (key, morning) ->
            morningsObj.put(
                key,
                JSONObject()
                    .put("friction", morning.friction)
                    .put("anchor", morning.anchor)
                    .put("completedAt", morning.completedAt)
            )
        }
        root.put("mornings", morningsObj)
        return root
    }

    fun importSettings(obj: JSONObject, replace: Boolean) {
        if (replace) {
            prefs.edit()
                .remove("audits")
                .remove("mornings")
                .remove("freeze_end")
                .remove("freeze_completed")
                .remove("custom_scripts")
                .apply()
        }
        val editor = prefs.edit()
        if (obj.has("theme")) {
            val value = obj.optString("theme", "dark").takeIf { it == "light" || it == "dark" } ?: "dark"
            editor.putString("theme", value)
        }
        if (obj.has("language")) {
            editor.putString("language", obj.optString("language", "en"))
        }
        if (obj.has("langMode")) {
            editor.putString("lang_mode", obj.optString("langMode", "both"))
        }
        if (obj.has("onboardingIntention")) {
            editor.putString("onboarding_intention", obj.optString("onboardingIntention", "calm"))
        }
        if (obj.has("freezeEnd") && replace) {
            editor.putLong("freeze_end", obj.optLong("freezeEnd", 0L))
        }
        if (obj.has("freezeCompleted") && replace) {
            editor.putBoolean("freeze_completed", obj.optBoolean("freezeCompleted", false))
        }
        editor.apply()

        obj.optJSONArray("customScripts")?.let { array ->
            val existing = customScripts().associateBy { it.id }.toMutableMap()
            val imported = mutableListOf<Script>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val label = item.optString("label")
                val en = item.optString("en")
                if (label.isBlank() || en.isBlank()) continue
                val script = Script(
                    id = item.optString("id").ifBlank { "usr-imp-${System.currentTimeMillis()}-$i" },
                    label = label,
                    en = en,
                    ru = item.optString("ru")
                )
                imported.add(script)
            }
            val merged = if (replace) imported else {
                (existing.values + imported).distinctBy { it.id }
            }
            saveCustomScripts(merged)
        }

        obj.optJSONObject("audits")?.let { auditsObj ->
            val current = if (replace) mutableMapOf() else audits().toMutableMap()
            auditsObj.keys().forEach { key ->
                val entry = auditsObj.optJSONObject(key) ?: return@forEach
                current[key] = Audit(
                    date = entry.optString("date", key),
                    tone = entry.optBoolean("tone"),
                    oneshot = entry.optBoolean("oneshot"),
                    freeze = entry.optBoolean("freeze"),
                    jade = entry.optBoolean("jade"),
                    note = entry.optString("note")
                )
            }
            val out = JSONObject()
            current.forEach { (key, audit) ->
                out.put(
                    key,
                    JSONObject()
                        .put("date", audit.date)
                        .put("tone", audit.tone)
                        .put("oneshot", audit.oneshot)
                        .put("freeze", audit.freeze)
                        .put("jade", audit.jade)
                        .put("note", audit.note)
                )
            }
            prefs.edit().putString("audits", out.toString()).apply()
        }

        obj.optJSONObject("mornings")?.let { morningsObj ->
            val current = if (replace) mutableMapOf() else mornings().toMutableMap()
            morningsObj.keys().forEach { key ->
                val entry = morningsObj.optJSONObject(key) ?: return@forEach
                current[key] = Morning(
                    friction = entry.optString("friction"),
                    anchor = entry.optString("anchor"),
                    completedAt = entry.optString("completedAt")
                )
            }
            val out = JSONObject()
            current.forEach { (key, morning) ->
                out.put(
                    key,
                    JSONObject()
                        .put("friction", morning.friction)
                        .put("anchor", morning.anchor)
                        .put("completedAt", morning.completedAt)
                )
            }
            prefs.edit().putString("mornings", out.toString()).apply()
        }
    }
}
