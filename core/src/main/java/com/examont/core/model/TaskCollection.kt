package com.examont.core.model

/**
 * Сборник заданий (например, «Математика · ЕГЭ · Сборник 1»).
 * Один сборник содержит 60–70 заданий, которые проходятся последовательно.
 */
data class TaskCollection(
    val id: String,
    val exam: String, // "ЕГЭ" | "ОГЭ"
    val subject: String,
    val title: String,
    val description: String,
    val icon: String, // эмодзи для карточки
    val year: Int,
    val source: String,
    val license: String,
    val tasks: List<Task>
) {
    val size: Int get() = tasks.size
}
