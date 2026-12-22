package com.examont.core.content

import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.model.Variant
import java.time.LocalDate
import kotlin.random.Random

internal const val DEMO_SOURCE = "Экзамент · оригинальные демо-задания"
internal const val DEMO_LICENSE = "Оригинальный контент Экзамент (демо)"
internal val DEMO_DATE: LocalDate = LocalDate.of(2026, 1, 1)

/** Собирает сборник; метаданные источника/лицензии/года берутся у заданий. */
internal fun buildCollection(
    id: String,
    exam: String,
    subject: String,
    title: String,
    description: String,
    icon: String,
    tasks: List<Task>
): TaskCollection = TaskCollection(
    id = id,
    exam = exam,
    subject = subject,
    title = title,
    description = description,
    icon = icon,
    year = tasks.maxOfOrNull { it.year } ?: 2026,
    source = tasks.firstOrNull()?.source ?: DEMO_SOURCE,
    license = tasks.firstOrNull()?.license ?: DEMO_LICENSE,
    tasks = tasks
)

/** Задание с вариантами ответа; правильный вариант перемешивается детерминированно. */
internal fun choiceTask(
    id: String,
    exam: String,
    subject: String,
    topic: String,
    text: String,
    correct: String,
    wrongs: List<String>,
    hint: String,
    explanation: String,
    year: Int = 2026,
    source: String = DEMO_SOURCE,
    license: String = DEMO_LICENSE,
    createdAt: LocalDate = DEMO_DATE
): Task {
    val options = mutableListOf(correct)
    wrongs.forEach { w ->
        if (w != correct && options.size < 4 && w !in options) options.add(w)
    }
    var filler = 1
    while (options.size < 4) {
        val candidate = (correct.toIntOrNull()?.let { (it + filler).toString() }) ?: "$correct ($filler)"
        if (candidate !in options) options.add(candidate)
        filler++
    }
    val shuffled = options.shuffled(Random(id.hashCode()))
    val variants = shuffled.mapIndexed { index, value -> Variant(id = "v${index + 1}", text = value) }
    val correctId = variants.first { it.text == correct }.id
    return Task(
        id = id,
        exam = exam,
        subject = subject,
        year = year,
        topic = topic,
        text = text,
        variants = variants,
        correctVariantId = correctId,
        staticHint = hint,
        explanation = explanation,
        source = source,
        license = license,
        createdAt = createdAt,
        updatedAt = createdAt
    )
}

internal fun numericTask(
    id: String,
    exam: String,
    subject: String,
    topic: String,
    text: String,
    correct: Int,
    wrongCandidates: List<Int>,
    hint: String,
    explanation: String
): Task {
    val wrongs = mutableListOf<String>()
    wrongCandidates.forEach { w ->
        if (w != correct && wrongs.size < 3 && w.toString() !in wrongs) wrongs.add(w.toString())
    }
    var delta = 1
    while (wrongs.size < 3) {
        val candidate = if (delta % 2 == 1) correct + delta else correct - delta
        if (candidate != correct && candidate.toString() !in wrongs) wrongs.add(candidate.toString())
        delta++
    }
    return choiceTask(
        id = id,
        exam = exam,
        subject = subject,
        topic = topic,
        text = text,
        correct = correct.toString(),
        wrongs = wrongs,
        hint = hint,
        explanation = explanation
    )
}

/** Оставляет 3 уникальных неправильных варианта, добивая числовыми соседями при нехватке. */
internal fun distinctWrongs(correct: String, candidates: List<String>): List<String> {
    val result = mutableListOf<String>()
    for (c in candidates) {
        if (c != correct && c !in result && result.size < 3) result.add(c)
    }
    var filler = 1
    while (result.size < 3) {
        val numeric = correct.toIntOrNull()
        val candidate = if (numeric != null) (numeric + filler).toString() else "$correct ($filler)"
        if (candidate != correct && candidate !in result) result.add(candidate)
        filler++
    }
    return result
}

/** Варианты-числа для русского языка (дробные ответы в формате «3/20»). */
internal fun gcd(a: Int, b: Int): Int {
    var x = a
    var y = b
    while (y != 0) {
        val t = x % y
        x = y
        y = t
    }
    return x
}

internal fun fraction(num: Int, den: Int): String {
    val g = gcd(num, den)
    return "${num / g}/${den / g}"
}

/** Форматирует вероятность в сотых: 95 -> «0,95». */
internal fun hundredths(value: Int): String {
    val whole = value / 100
    val frac = value % 100
    return "$whole,${frac.toString().padStart(2, '0')}"
}
