package com.examont.core.content

import com.examont.core.model.Task
import com.examont.core.model.TaskCollection

private data class GapWord(val gap: String, val full: String)

private fun rotated3(pool: List<String>, start: Int): List<String> =
    (0..2).map { pool[(start + it) % pool.size] }

private fun rotated3Words(pool: List<GapWord>, start: Int): List<GapWord> =
    (0..2).map { pool[(start + it) % pool.size] }

private fun russianTask(
    id: String,
    topic: String,
    text: String,
    correct: String,
    wrongs: List<String>,
    hint: String,
    explanation: String
): Task = choiceTask(
    id = id,
    exam = "ЕГЭ",
    subject = "Русский язык",
    topic = topic,
    text = text,
    correct = correct,
    wrongs = wrongs,
    hint = hint,
    explanation = explanation
)

/** Русский язык · ЕГЭ · Сборник 1: Орфография и ударения (62 задания). */
internal fun buildRussianCollection1(): TaskCollection {
    val tasks = mutableListOf<Task>()

    // 1. Орфоэпия — 12 заданий.
    val stressed = listOf(
        "звонИт", "каталОг", "докумЕнт", "красИвее", "облегчИть", "углубИть",
        "тамОжня", "цемЕнт", "квартАл", "алфавИт", "баловАть", "договОр"
    )
    val wrongStress = listOf(
        "звОнит", "звОнят", "звОнишь", "катАлог", "докУмент", "красивЕе",
        "облЕгчить", "облЕгчит", "углУбить", "тАможня", "цЕмент", "квАртал",
        "алфАвит", "бАловать", "дОговор", "тортЫ", "средствА", "шарфЫ",
        "кранЫ", "бантЫ", "лекторЫ", "инженерА", "шОферы", "стОляр"
    )
    stressed.forEachIndexed { i, correct ->
        val wrongs = rotated3(wrongStress, i * 3)
        tasks += russianTask(
            id = "rus1-${(i + 1).toString().padStart(3, '0')}",
            topic = "Орфоэпия",
            text = "В каком слове верно выделена буква, обозначающая ударный гласный звук?",
            correct = correct,
            wrongs = wrongs,
            hint = "Проверьте постановку ударения: в каждом слове ударным может быть только один гласный. Вспомните нормы литературного произношения.",
            explanation = "Верно: $correct. В остальных вариантах ударение поставлено неверно: ${wrongs.joinToString(", ")}."
        )
    }

    // 2. Н и НН — 12 заданий.
    val nnWords = listOf(
        "деревянный", "стеклянный", "оловянный", "длинный", "туманный", "старинный",
        "клюквенный", "торжественный", "искусственный", "традиционный", "соломенный", "тыквенный"
    )
    val nWords = listOf(
        "ветреный", "кожаный", "серебряный", "песчаный", "льняной", "ледяной",
        "глиняный", "румяный", "багряный", "юный", "свиной", "пряный"
    )
    nnWords.forEachIndexed { i, correct ->
        val wrongs = rotated3(nWords, i * 3)
        tasks += russianTask(
            id = "rus1-${(13 + i).toString().padStart(3, '0')}",
            topic = "Правописание Н и НН",
            text = "В каком слове пишется НН?",
            correct = correct,
            wrongs = wrongs,
            hint = "Определите, от какой части речи образовано слово и какой суффикс в нём выделяется. В прилагательных суффиксы -енн- и -онн- пишутся с НН, а -ан-, -ян-, -ин- — с одной Н (есть исключения).",
            explanation = "Верно: $correct (пишется НН). В словах ${wrongs.joinToString(", ")} пишется одна Н."
        )
    }

    // 3. Чередующиеся гласные в корне — 10 заданий.
    val rootsA = listOf(
        GapWord("к..саться", "касаться"),
        GapWord("предл..гать", "предлагать"),
        GapWord("р..стение", "растение"),
        GapWord("изл..гать", "излагать"),
        GapWord("ск..кать", "скакать"),
        GapWord("прил..гать", "прилагать"),
        GapWord("выр..стать", "вырастать"),
        GapWord("пол..гать", "полагать"),
        GapWord("предпол..гать", "предполагать"),
        GapWord("зар..стать", "зарастать")
    )
    val rootsO = listOf(
        GapWord("к..снуться", "коснуться"),
        GapWord("пол..жить", "положить"),
        GapWord("выр..сли", "выросли"),
        GapWord("изл..жение", "изложение"),
        GapWord("р..сли", "росли"),
        GapWord("прил..жение", "приложение"),
        GapWord("предпол..жить", "предположить"),
        GapWord("возл..жить", "возложить"),
        GapWord("к..снулся", "коснулся"),
        GapWord("пор..сль", "поросль"),
        GapWord("зар..сли", "заросли"),
        GapWord("изл..жить", "изложить")
    )
    rootsA.forEachIndexed { i, correct ->
        val wrongs = rotated3Words(rootsO, i * 3)
        tasks += russianTask(
            id = "rus1-${(25 + i).toString().padStart(3, '0')}",
            topic = "Чередующиеся гласные в корне",
            text = "В каком слове на месте пропуска пишется буква А?",
            correct = correct.gap,
            wrongs = wrongs.map { it.gap },
            hint = "Определите корень с чередованием и вспомните условие выбора гласной: -кас-/-кос-, -лаг-/-лож-, -раст-/-ращ-/-рос-, -скак-/-скоч-.",
            explanation = "Верно: ${correct.gap} → ${correct.full} (пишется А). В остальных словах пишется О: ${wrongs.joinToString(", ") { "${it.gap} → ${it.full}" }}."
        )
    }

    // 4. Приставки ПРЕ- и ПРИ- — 12 заданий.
    val preWords = listOf(
        "преграда", "премудрый", "преувеличить", "прекратить", "преобразовать", "преодолеть",
        "преследовать", "преимущество", "преклоняться", "препятствие", "преисполнен", "преступить"
    )
    val priWords = listOf(
        "приехать", "пришить", "пришкольный", "присесть", "приоткрыть", "прибрежный",
        "привязать", "пригласить", "придумать", "прилететь", "приклеить", "приплыть"
    )
    preWords.forEachIndexed { i, correct ->
        val wrongs = rotated3(priWords, i * 3)
        tasks += russianTask(
            id = "rus1-${(35 + i).toString().padStart(3, '0')}",
            topic = "Приставки ПРЕ- и ПРИ-",
            text = "В каком слове пишется приставка ПРЕ-?",
            correct = correct,
            wrongs = wrongs,
            hint = "Вспомните значения приставок: ПРЕ- близка к «пере-» или означает «очень», ПРИ- — приближение, присоединение, неполное действие или нахождение рядом.",
            explanation = "Верно: $correct (приставка ПРЕ-). В остальных словах — приставка ПРИ-: ${wrongs.joinToString(", ")}."
        )
    }

    // 5. Разделительные Ъ и Ь — 8 заданий.
    val hardSign = listOf(
        GapWord("об..явление", "объявление"),
        GapWord("под..езд", "подъезд"),
        GapWord("с..ёжился", "съёжился"),
        GapWord("раз..езд", "разъезд"),
        GapWord("об..ём", "объём"),
        GapWord("об..яснение", "объяснение"),
        GapWord("под..ём", "подъём"),
        GapWord("с..ел", "съел")
    )
    val softSign = listOf(
        GapWord("в..юга", "вьюга"),
        GapWord("сем..я", "семья"),
        GapWord("дерев..я", "деревья"),
        GapWord("п..еса", "пьеса"),
        GapWord("вороб..и", "воробьи"),
        GapWord("солов..и", "соловьи"),
        GapWord("руч..и", "ручьи"),
        GapWord("плат..е", "платье"),
        GapWord("крыл..я", "крылья"),
        GapWord("брат..я", "братья"),
        GapWord("обез..яна", "обезьяна"),
        GapWord("лист..я", "листья")
    )
    hardSign.forEachIndexed { i, correct ->
        val wrongs = rotated3Words(softSign, i * 3)
        tasks += russianTask(
            id = "rus1-${(47 + i).toString().padStart(3, '0')}",
            topic = "Разделительные Ъ и Ь",
            text = "В каком слове на месте пропуска пишется разделительный Ъ?",
            correct = correct.gap,
            wrongs = wrongs.map { it.gap },
            hint = "Разделительный Ъ пишется после приставок на согласную перед буквами Е, Ё, Ю, Я, а разделительный Ь — в корне или после корня перед теми же буквами.",
            explanation = "Верно: ${correct.gap} → ${correct.full} (разделительный Ъ после приставки). В остальных словах — разделительный Ь: ${wrongs.joinToString(", ") { "${it.gap} → ${it.full}" }}."
        )
    }

    // 6. Чередующиеся Е и И в корне — 8 заданий.
    val rootsI = listOf(
        GapWord("соб..рать", "собирать"),
        GapWord("зам..рать", "замирать"),
        GapWord("зап..рать", "запирать"),
        GapWord("ст..рать", "стирать"),
        GapWord("бл..стать", "блистать"),
        GapWord("выж..гать", "выжигать"),
        GapWord("расст..лать", "расстилать"),
        GapWord("выч..тать", "вычитать")
    )
    val rootsE = listOf(
        GapWord("соб..ру", "соберу"),
        GapWord("зам..реть", "замереть"),
        GapWord("зап..реть", "запереть"),
        GapWord("ст..реть", "стереть"),
        GapWord("бл..стеть", "блестеть"),
        GapWord("выж..чь", "выжечь"),
        GapWord("расст..лить", "расстелить"),
        GapWord("выч..т", "вычет")
    )
    rootsI.forEachIndexed { i, correct ->
        val wrongs = rotated3Words(rootsE, i * 3)
        tasks += russianTask(
            id = "rus1-${(55 + i).toString().padStart(3, '0')}",
            topic = "Чередующиеся Е и И в корне",
            text = "В каком слове на месте пропуска пишется буква И?",
            correct = correct.gap,
            wrongs = wrongs.map { it.gap },
            hint = "В корнях с чередованием -бер-/-бир-, -мер-/-мир-, -пер-/-пир-, -тер-/-тир-, -блест-/-блист-, -жег-/-жиг-, -стел-/-стил-, -чет-/-чит- буква И пишется, если после корня есть суффикс -а-.",
            explanation = "Верно: ${correct.gap} → ${correct.full}: пишется И, так как после корня есть суффикс -а-. В остальных словах пишется Е: ${wrongs.joinToString(", ") { "${it.gap} → ${it.full}" }}."
        )
    }

    return buildCollection(
        id = "rus-collection-1",
        exam = "ЕГЭ",
        subject = "Русский язык",
        title = "Орфография и ударения",
        description = "Сборник 1 · 62 задания: орфоэпия, Н и НН, чередующиеся гласные, приставки ПРЕ-/ПРИ-, Ъ и Ь.",
        icon = "📖",
        tasks = tasks
    )
}
