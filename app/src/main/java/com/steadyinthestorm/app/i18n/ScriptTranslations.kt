package com.steadyinthestorm.app.i18n

import com.steadyinthestorm.app.data.Script

// Built-in phrasebook scripts in all supported languages. Custom scripts use the user text.
private val defaultScriptTexts: Map<String, Map<String, String>> = mapOf(
    "def-tone" to mapOf(
        "en" to "I'm not talking about money. I'm talking about tone. I won't tolerate attacks and silent treatment.",
        "ru" to "Я не про деньги. Я про тон. Наезды и игнор терпеть не буду.",
        "he" to "אני לא מדבר על כסף. אני מדבר על טון. אני לא אסבול התקפות וטיפול שקט.",
        "ar" to "أنا لا أتحدث عن المال. أنا أتحدث عن لهجة. لن أتسامح مع الهجمات والمعاملة الصامتة.",
        "uk" to "Я не кажу про гроші. Я говорю про тон. Я не потерплю нападок і мовчазного ставлення.",
        "ka" to "ფულზე არ ვსაუბრობ. ტონზე მაქვს საუბარი. არ მოვითმენ შეტევებს და ჩუმ მოპყრობას.",
    ),
    "def-freeze" to mapOf(
        "en" to "I don't make decisions like this on emotion and I'm not discussing money right now. We'll talk calmly tomorrow.",
        "ru" to "На эмоциях я такие решения не принимаю и деньги сейчас обсуждать не буду. Поговорим спокойно завтра.",
        "he" to "אני לא מקבל החלטות כאלה על רגש ואני לא מדבר על כסף כרגע. נדבר מחר בשקט.",
        "ar" to "أنا لا أتخذ قرارات كهذه بناءً على العاطفة، ولا أناقش المال الآن. سنتحدث بهدوء غدا.",
        "uk" to "Я не приймаю такі рішення на емоціях і не обговорюю зараз гроші. Завтра поговоримо спокійно.",
        "ka" to "მე არ ვიღებ მსგავს გადაწყვეტილებებს ემოციებზე და ახლა არ განვიხილავ ფულს. ხვალ მშვიდად ვილაპარაკოთ.",
    ),
    "def-privacy" to mapOf(
        "en" to "Let's keep one rule for both of us: we don't take each other's phones without asking. If you're curious, just ask.",
        "ru" to "Давай закроем это для нас обоих: чужие телефоны без спроса не трогаем. Если что-то интересно, просто спрашиваем.",
        "he" to "בואו נשמור על כלל אחד לשנינו: אנחנו לא לוקחים את הטלפונים אחד של השני בלי לשאול. אם אתה סקרן, פשוט תשאל.",
        "ar" to "دعونا نحتفظ بقاعدة واحدة لكلينا: ألا نأخذ هواتف بعضنا البعض دون أن نطلب ذلك. إذا كنت فضوليا، اسأل فقط.",
        "uk" to "Давайте дотримуватися одного правила для нас обох: ми не беремо телефони один в одного без запиту. Якщо вам цікаво, просто запитайте.",
        "ka" to "ორივეს ერთი წესი დავიცვათ: ერთმანეთს ტელეფონს არ ვიღებთ უკითხავად. თუ გაინტერესებთ, უბრალოდ ჰკითხეთ.",
    ),
    "def-darvo" to mapOf(
        "en" to "I'm not going to argue about how it looked. The rule stands for both of us: no taking phones without asking.",
        "ru" to "Я не буду спорить о том, как это выглядело. Правило для нас обоих простое: без спроса телефоны не берём.",
        "he" to "אני לא הולך להתווכח על איך זה נראה. הכלל עומד לשנינו: אסור לקחת טלפונים בלי לשאול.",
        "ar" to "لن أجادل حول كيف بدا الأمر. القاعدة تنطبق على كلا منا: لا يجوز أخذ الهواتف دون طلب.",
        "uk" to "Я не буду сперечатися про те, як це виглядало. Для нас обох діє правило: не можна брати телефони без запитань.",
        "ka" to "არ ვაპირებ კამათს იმაზე, თუ როგორ გამოიყურებოდა. წესი ორივესთვის მოქმედებს: არ აიღოთ ტელეფონები უკითხავად.",
    ),
    "def-mindread" to mapOf(
        "en" to "I am not disgusted by you. I said what I meant, and I'm not going to argue about it.",
        "ru" to "Я не испытываю к тебе отвращения. Я сказал то, что имел в виду, и спорить об этом не буду.",
        "he" to "אני לא נגעל ממך. אמרתי למה התכוונתי, ואני לא מתכוון להתווכח על זה.",
        "ar" to "أنا لا أشعر بالاشمئزاز منك. لقد قلت ما قصدته، ولن أجادل في ذلك.",
        "uk" to "Я не відчуваю огиди до вас. Я сказав те, що мав на увазі, і не збираюся сперечатися з цього приводу.",
        "ka" to "მე არ ვზივარ შენგან. მე ვთქვი რასაც ვგულისხმობდი და არ ვაპირებ ამაზე კამათს.",
    ),
    "def-closure" to mapOf(
        "en" to "I said what I think.",
        "ru" to "Я сказал, что думаю.",
        "he" to "אמרתי מה שאני חושב.",
        "ar" to "قلت ما أعتقده.",
        "uk" to "Я сказав те, що думаю.",
        "ka" to "მე ვთქვი რასაც ვფიქრობ.",
    ),
)

fun localizedScript(script: Script, language: String): String {
    if (script.id.startsWith("def-")) {
        defaultScriptTexts[script.id]?.get(language)?.let { return it }
    }
    if (language == "ru" && script.ru.isNotBlank()) return script.ru
    return script.en
}
