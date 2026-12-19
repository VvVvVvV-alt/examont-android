package com.examont.core.repository

import com.examont.core.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Репозиторий заданий.
 * Реализация Room + сеть подключается позже (см. задачу по БД).
 * Сейчас — заглушка, позволяющая собрать и протестировать UI без БД.
 */
interface TaskRepository {
    fun getTask(taskId: String): Flow<Task?>
    fun listTasks(subject: String?, exam: String?, year: Int?): Flow<List<Task>>
    suspend fun refreshTasks(subject: String, exam: String, year: Int): Result<List<Task>>
}

/**
 * Заглушка репозитория задач (без БД).
 * Возвращает фиктивное задание для демонстрации экрана и кнопки «Не понял».
 */
class TaskRepositoryStub : TaskRepository {
    override fun getTask(taskId: String): Flow<Task?> =
        kotlinx.coroutines.flow.flowOf(taskStub)

    override fun listTasks(subject: String?, exam: String?, year: Int?): Flow<List<Task>> =
        kotlinx.coroutines.flow.flowOf(listOf(taskStub))

    override suspend fun refreshTasks(subject: String, exam: String, year: Int): Result<List<Task>> =
        Result.success(listOf(taskStub))

    private val taskStub = Task(
        id = "task-math-001",
        exam = "ЕГЭ",
        subject = "Математика",
        year = 2025,
        topic = "Производная функции",
        text = "Найдите производную функции f(x) = x^3 + 2x в точке x = 2.",
        variants = listOf(
            Variant(id = "v1", text = "14"),
            Variant(id = "v2", text = "10"),
            Variant(id = "v3", text = "8"),
            Variant(id = "v4", text = "16")
        ),
        correctVariantId = null, // клиент не знает правильный ответ
        staticHint = "Производная x^n равна n·x^(n−1). Производная 2x равна 2. Подставьте x = 2.",
        source = "Открытый банк заданий ФИПИ (демонстрационный пример)",
        license = "ФИПИ — открытый доступ для образовательных целей",
        createdAt = java.time.LocalDate.of(2025, 1, 15),
        updatedAt = java.time.LocalDate.of(2025, 1, 15)
    )
}
