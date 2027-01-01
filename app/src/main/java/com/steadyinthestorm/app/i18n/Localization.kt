package com.steadyinthestorm.app.i18n

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val shortLabel: String,
    val englishName: String,
    val rtl: Boolean
) {
    ENGLISH("en", "English", "EN", "English", false),
    RUSSIAN("ru", "Русский", "РУ", "Russian", false),
    HEBREW("he", "עברית", "עב", "Hebrew", true),
    ARABIC("ar", "العربية", "عر", "Arabic", true),
    UKRAINIAN("uk", "Українська", "УК", "Ukrainian", false),
    GEORGIAN("ka", "ქართული", "ქა", "Georgian", false);

    val locale: Locale get() = Locale.forLanguageTag(code)

    companion object {
        val all: List<AppLanguage> get() = entries
        val codes: List<String> get() = entries.map { it.code }
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

/**
 * Translates English source text into the active app language.
 * 1. Exact match against the generated dictionary.
 * 2. Dynamic templates such as "Now using {0}".
 * 3. Multi-line text is translated line by line.
 * 4. Text joined with " · " is translated part by part.
 * Unknown text (user input, AI answers, model names) is returned unchanged.
 */
class AppStrings(val language: String) {
    val appLanguage: AppLanguage = AppLanguage.fromCode(language)
    val isRtl: Boolean get() = appLanguage.rtl

    private val exactMap: Map<String, String>? = translationsByLanguage[appLanguage.code]
    private val translatedTemplates: Map<String, String>? = templateTranslations[appLanguage.code]
    private val lowerIndex: Map<String, String> by lazy {
        exactMap?.entries?.associate { it.key.lowercase(Locale.ROOT) to it.value } ?: emptyMap()
    }

    private val compiledTemplates: List<CompiledTemplate> by lazy {
        if (appLanguage == AppLanguage.ENGLISH || translatedTemplates == null) return@lazy emptyList()
        templateSpecs.sortedByDescending { it.english.length }.mapNotNull { spec ->
            val translated = translatedTemplates[spec.english] ?: return@mapNotNull null
            val regex = buildRegex(spec) ?: return@mapNotNull null
            CompiledTemplate(regex, translated)
        }
    }

    private fun buildRegex(spec: TemplateSpec): Regex? {
        val english = spec.english
        val pattern = StringBuilder("^")
        var i = 0
        var found = false
        while (i < english.length) {
            if (english[i] == '{') {
                val end = english.indexOf('}', i)
                if (end > i) {
                    val index = english.substring(i + 1, end).toIntOrNull()
                    if (index != null) {
                        pattern.append(if (index in spec.numeric) "(\\d+)" else "(.+)")
                        found = true
                        i = end + 1
                        continue
                    }
                }
            }
            val next = english.indexOf('{', i).let { if (it == -1) english.length else it }
            pattern.append(Regex.escape(english.substring(i, next)))
            i = next
        }
        if (!found) return null
        pattern.append("$")
        return Regex(pattern.toString())
    }

    fun t(text: String): String = translate(text, 0)

    private fun translate(text: String, depth: Int): String {
        if (appLanguage == AppLanguage.ENGLISH || text.isEmpty() || depth > 4) return text
        exactMap?.get(text)?.let { return it }
        val lower = text.lowercase(Locale.ROOT)
        if (lower != text || text == text.uppercase(Locale.ROOT)) {
            lowerIndex[lower]?.let { if (text == text.uppercase(Locale.ROOT) || text == lower) return it }
        }
        if (text.contains('\n')) {
            val parts = text.split('\n')
            val translated = parts.map { translate(it, depth + 1) }
            return translated.joinToString("\n")
        }
        for (template in compiledTemplates) {
            val match = template.regex.matchEntire(text) ?: continue
            var out = template.translated
            for (groupIndex in match.groupValues.indices.drop(1)) {
                val value = translate(match.groupValues[groupIndex], depth + 1)
                out = out.replace("{${groupIndex - 1}}", value)
            }
            return out
        }
        if (text.contains(" · ")) {
            val parts = text.split(" · ")
            val translated = parts.map { translate(it, depth + 1) }
            if (translated != parts) return translated.joinToString(" · ")
        }
        return text
    }

    private data class CompiledTemplate(val regex: Regex, val translated: String)
}

/** Returns the app language code, used by helpers that need a Locale. */
fun languageLocale(code: String): Locale = AppLanguage.fromCode(code).locale
