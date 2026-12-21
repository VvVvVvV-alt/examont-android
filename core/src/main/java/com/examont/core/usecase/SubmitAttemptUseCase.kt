package com.examont.core.usecase

import com.examont.core.model.AnswerResult

/**
 * Проверка ответа.
 *
 * В продакшене выполняется ТОЛЬКО на бэкенде (античит): клиент не знает
 * correctVariantId. Здесь — демо-заглушка, чтобы приложение можно было
 * запустить и «пощупать» без сервера.
 */
class SubmitAttemptUseCase {

    suspend fun execute(taskId: String, variantId: String): Result<AnswerResult> {
        // Демо: правильный вариант для task-math-001 — "v1" (ответ 14).
        val demoCorrectId = "v1"
        val isCorrect = variantId == demoCorrectId
        return Result.success(
            AnswerResult(
                taskId = taskId,
                isCorrect = isCorrect,
                correctVariantId = demoCorrectId,
                xpAwarded = if (isCorrect) 10 else 0,
                explanation = "Производная степени: (x^n)' = n·x^(n−1). Для x^3 это 3x^2, для 2x — 2. При x = 2 получаем 12 + 2 = 14.",
                userXp = 120,
                userLevel = 2,
                streak = 5,
                goalDone = true
            )
        )
    }
}
