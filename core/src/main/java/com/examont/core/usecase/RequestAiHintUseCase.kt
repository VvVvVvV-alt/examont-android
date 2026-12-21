package com.examont.core.usecase

import com.examont.core.model.AiHintRequest
import com.examont.core.model.Hint
import com.examont.core.model.HintType
import com.examont.core.model.Task
import com.examont.core.repository.AiHintRepository
import com.examont.core.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow

/**
 * Вариант «Не понял»: формирует запрос на бэкенд, соблюдает лимиты,
 * кэширует ответ и делает fallback на статическую подсказку.
 */
class RequestAiHintUseCase(
    private val aiHintRepository: AiHintRepository,
    private val taskRepository: TaskRepository
) {

    suspend fun execute(task: Task, selectedVariantId: String?): Result<Hint> {
        val request = AiHintRequest(
            taskId = task.id,
            taskText = task.text,
            selectedVariantId = selectedVariantId
        )

        return aiHintRepository.getHint(request).fold(
            onSuccess = { hint -> Result.success(hint) },
            onFailure = { failure ->
                val staticHint = task.staticHint
                if (staticHint != null) {
                    Result.success(
                        Hint(
                            taskId = task.id,
                            type = HintType.STATIC,
                            text = staticHint,
                            source = "static_fallback"
                        )
                    )
                } else {
                    Result.failure(failure)
                }
            }
        )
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
