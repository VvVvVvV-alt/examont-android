package com.examont.core.usecase

import com.examont.core.content.DemoContent
import com.examont.core.model.AnswerResult

/**
 * Проверка ответа.
 *
 * В продакшене выполняется ТОЛЬКО на бэкенде (античит): клиент не знает
 * correctVariantId. Здесь — демо-реализация по локальному демо-контенту,
 * чтобы приложение можно было запустить и «пощупать» без сервера.
 */
class SubmitAttemptUseCase {

    suspend fun execute(taskId: String, variantId: String): Result<AnswerResult> {
        val task = DemoContent.tasksById[taskId]
        val correctId = task?.correctVariantId ?: "v1"
        val isCorrect = variantId == correctId
        return Result.success(
            AnswerResult(
                taskId = taskId,
                isCorrect = isCorrect,
                correctVariantId = correctId,
                xpAwarded = if (isCorrect) 10 else 0,
                explanation = task?.explanation ?: "Внимательно разберите условие и проверьте каждый шаг решения.",
                userXp = 0,
                userLevel = 1,
                streak = 0,
                goalDone = false
            )
        )
    }
}
