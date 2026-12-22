package com.examont.core.model

import java.time.LocalDate

/**
 * Задание экзамена (ЕГЭ / ОГЭ).
 *
 * Поля source / license / year обязательны — контент попадает в приложение
 * только с подтверждённой лицензией (см. docs/android-license-registry.md).
 * БД (Room) подключается позже — пока это чистые данные без аннотаций Room.
 */
data class Task(
    val id: String,
    val exam: String, // "ЕГЭ" | "ОГЭ"
    val subject: String,
    val year: Int,
    val topic: String,
    val text: String,
    val imageUrl: String? = null,
    val variants: List<Variant> = emptyList(),
    val correctVariantId: String? = null, // в продакшене ключ ответа хранится на сервере; в демо-контенте используется локально
    val staticHint: String? = null, // статическая подсказка на случай недоступности LLM
    val explanation: String? = null, // разбор ответа (показывается после проверки)
    val source: String, // «Открытый банк заданий ФИПИ» / «Демоверсия» / «Авторский договор» и т.п.
    val license: String, // «ФИПИ (открытый доступ)» / «CC-BY» / «Договор с автором» и т.п.
    val createdAt: LocalDate = LocalDate.now(),
    val updatedAt: LocalDate = LocalDate.now()
)

data class Variant(
    val id: String,
    val text: String,
    // isCorrect НЕ передаётся клиенту — проверяется на сервере (античит)
)

data class Subject(
    val id: String,
    val title: String,
    val slug: String,
    val iconRes: Int = 0,
    val color: Int = 0
)

data class Exam(
    val id: String,
    val title: String,
    val slug: String // "ege" | "oge"
)

/**
 * Результат проверки ответа (приходит с сервера).
 */
data class AnswerResult(
    val taskId: String,
    val isCorrect: Boolean,
    val correctVariantId: String,
    val xpAwarded: Int,
    val explanation: String?,
    val userXp: Int,
    val userLevel: Int,
    val streak: Int,
    val goalDone: Boolean
)

/**
 * Подсказка (статическая или кэшированная от ИИ).
 */
data class Hint(
    val taskId: String,
    val type: HintType, // "ai" | "static"
    val text: String,
    val source: String, // "llm_cache" | "static"
    val createdAt: LocalDate = LocalDate.now()
)

enum class HintType { AI, STATIC }

data class UserProfile(
    val id: String,
    val name: String,
    val email: String?,
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val dailyGoal: Int = 10,
    val hintsUsedToday: Int = 0,
    val hintsLimitPerDay: Int = 3,
    val isSubscribed: Boolean = false
)

data class AiHintRequest(
    val taskId: String,
    val taskText: String,
    val selectedVariantId: String?,
    val userLocale: String = "ru"
)

data class AiHintResponse(
    val hint: String, // уже сокращено до 2–4 предложений сервером
    val cached: Boolean
)
