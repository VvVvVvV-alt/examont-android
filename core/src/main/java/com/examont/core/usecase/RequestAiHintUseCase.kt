package com.examont.core.usecase

import com.examont.core.model.*
import com.examont.core.repository.AiHintRepository
import kotlinx.coroutines.flow.*

/**
 * Вариант «Не понял»: формирует запрос на бэкенд, соблюдает лимиты,
 * кэширует ответ и делает fallback на статическую подсказку.
 */
class RequestAiHintUseCase(
    private val aiHintRepository: AiHintRepository,
    private val taskRepository: TaskRepository
) {

    /**
     * Выполнить запрос подсказки для задания.
     * Результат: Hint с подсказкой ≤ 4 предложений (ограничение на стороне бэкенда).
     */
    suspend fun execute(task: Task, selectedVariantId: String?): Result<Hint> {
        val request = AiHintRequest(
            taskId = task.id,
            taskText = task.text,
            selectedVariantId = selectedVariantId
        )

        return aiHintRepository.getHint(request).recover { failure ->
            // Fallback: статическая подсказка из задания, если LLM/сеть недоступны
            task.staticHint?.let {
                Result.success(
                    Hint(
                        taskId = task.id,
                        type = HintType.STATIC,
                        text = it,
                        source = "static_fallback"
                    )
                )
            } ?: Result.failure(failure)
        }
    }

    fun hintsUsedToday(): Flow<Int> = flow {
        emit(aiHintRepository.getHintsUsedToday())
    }.conflate()

    fun hintsLimitPerDay(): Flow<Int> = flow {
        emit(aiHintRepository.hintsLimitPerDay())
    }.conflate()

    fun isSubscribed(): Flow<Boolean> = flow {
        emit(aiHintRepository.isSubscribed())
    }.conflate()
}
