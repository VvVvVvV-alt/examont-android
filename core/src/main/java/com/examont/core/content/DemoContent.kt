package com.examont.core.content

import com.examont.core.model.Task
import com.examont.core.model.TaskCollection

/**
 * Демо-контент приложения: 4 сборника по 62–65 оригинальных заданий.
 * В продакшене заменяется данными с бэкенда/БД; метаданные source/license/year
 * обязательны для каждого задания.
 */
object DemoContent {

    val collections: List<TaskCollection> by lazy {
        listOf(
            buildMathCollection1(),
            buildMathCollection2(),
            buildInformaticsCollection1(),
            buildRussianCollection1()
        )
    }

    val tasksById: Map<String, Task> by lazy {
        collections.flatMap { it.tasks }.associateBy { it.id }
    }

    fun collectionOfTask(taskId: String): TaskCollection? =
        collections.firstOrNull { collection -> collection.tasks.any { it.id == taskId } }
}
