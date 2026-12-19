package com.examont.core.usecase

import com.examont.core.model.*

/**
 * Проверка ответа выполняется ТОЛЬКО на бэкенде (античит).
 * Клиент не имеет доступа к correctVariantId.
 */
class SubmitAttemptUseCase {
    // Реализация через Retrofit в TaskRepositoryImpl (позже, с БД).
    // Сейчас заглушка.
    suspend fun execute(taskId: String, variantId: String): Result<AnswerResult> =
        Result.failure(IllegalStateException("Бэкенд не подключен — добавьте TaskRepositoryImpl"))
}
