package com.examont.core.repository

import com.examont.core.content.DemoContent
import com.examont.core.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Репозиторий заданий.
 * Реализация Room + сеть подключается позже (см. задачу по БД).
 * Сейчас — заглушка поверх демо-сборников, позволяющая собрать и протестировать UI без БД.
 */
interface TaskRepository {
    fun getTask(taskId: String): Flow<Task?>
    fun listTasks(subject: String?, exam: String?, year: Int?): Flow<List<Task>>
    suspend fun refreshTasks(subject: String, exam: String, year: Int): Result<List<Task>>
}

/**
 * Заглушка репозитория задач (без БД).
 * Отдаёт задания из демо-сборников [DemoContent].
 */
class TaskRepositoryStub : TaskRepository {
    override fun getTask(taskId: String): Flow<Task?> =
        flowOf(DemoContent.tasksById[taskId])

    override fun listTasks(subject: String?, exam: String?, year: Int?): Flow<List<Task>> =
        flowOf(filter(DemoContent.collections.flatMap { it.tasks }, subject, exam, year))

    override suspend fun refreshTasks(subject: String, exam: String, year: Int): Result<List<Task>> =
        Result.success(filter(DemoContent.collections.flatMap { it.tasks }, subject, exam, year))

    private fun filter(tasks: List<Task>, subject: String?, exam: String?, year: Int?): List<Task> =
        tasks.filter { task ->
            (subject == null || task.subject == subject) &&
                (exam == null || task.exam == exam) &&
                (year == null || task.year == year)
        }
}
