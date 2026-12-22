package com.examont.core.repository

import com.examont.core.content.DemoContent
import com.examont.core.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Репозиторий ИИ-подсказок «Не понял».
 *
 * Правила безопасности:
 * - Ключ LLM НЕ хранится в APK — только на бэкенде.
 * - Ответ кэшируется по taskId + тип подсказки (ai_hint_cache).
 * - Лимит бесплатных подсказок в день (N). Дальше — подписка/реклама.
 * - Fallback на статическую подсказку, если LLM недоступен.
 * - Логирование без PII.
 */
interface AiHintRepository {
    /**
     * Запросить подсказку. Возвращает кэшированное или полученное с сервера значение.
     * Выбрасывает HintLimitExceeded, если дневной лимит исчерпан и нет подписки.
     */
    suspend fun getHint(request: AiHintRequest): Result<Hint>

    fun hintStream(taskId: String): Flow<Hint?>

    suspend fun getHintsUsedToday(): Int
    suspend fun hintsLimitPerDay(): Int
    suspend fun isSubscribed(): Boolean
}

/**
 * Ошибка лимита подсказок.
 */
class HintLimitExceeded(val used: Int, val limit: Int) : Exception("Лимит подсказок исчерпан: $used/$limit")

/**
 * Заглушка репозитория ИИ-подсказок (без бэкенда и БД).
 * Демонстрирует логику лимита, кэша и fallback-а.
 */
class AiHintRepositoryStub : AiHintRepository {

    private val cache = mutableMapOf<String, Hint>() // taskId -> Hint (упрощено)
    private var usedToday = 0
    private val limit = 3
    private val subscribed = false

    override suspend fun getHint(request: AiHintRequest): Result<Hint> {
        // 1. кэш
        cache[request.taskId]?.let { return Result.success(it) }

        // 2. лимит
        if (usedToday >= limit && !subscribed) {
            return Result.failure(HintLimitExceeded(usedToday, limit))
        }

        // 3. запрос к бэкенду (заглушка — в реальности Retrofit-запрос)
        // Имитация задержки сети
        val hintText = buildAiHint(request)
        usedToday++

        val hint = Hint(
            taskId = request.taskId,
            type = HintType.AI,
            text = hintText,
            source = "llm_cache"
        )
        cache[request.taskId] = hint
        return Result.success(hint)
    }

    override fun hintStream(taskId: String): Flow<Hint?> =
        kotlinx.coroutines.flow.flowOf(cache[taskId])

    override suspend fun getHintsUsedToday(): Int = usedToday
    override suspend fun hintsLimitPerDay(): Int = limit
    override suspend fun isSubscribed(): Boolean = subscribed

    private fun buildAiHint(request: AiHintRequest): String {
        if (request.taskId == "task-math-001") {
            return "Примените правило производной степени: производная x^n — это n·x^(n−1). " +
                "Для x^3 производная будет 3x^2, а для 2x — константа 2. " +
                "Подставьте x = 2 в полученное выражение и вычислите результат."
        }
        val staticHint = DemoContent.tasksById[request.taskId]?.staticHint
        return staticHint
            ?: "Внимательно прочитайте условие задания и определите, какое правило или формула применимы. " +
            "Выполните шаг за шагом, проверяя промежуточные вычисления. " +
            "Сравните результат с вариантами ответа."
    }
}
