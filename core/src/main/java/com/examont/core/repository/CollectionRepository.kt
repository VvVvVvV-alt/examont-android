package com.examont.core.repository

import com.examont.core.content.DemoContent
import com.examont.core.model.Task
import com.examont.core.model.TaskCollection

/**
 * Репозиторий сборников заданий. Пока — статический демо-контент.
 * Позже заменяется на Room/сеть без изменения экранов.
 */
interface CollectionRepository {
    fun listCollections(): List<TaskCollection>
    fun getCollection(collectionId: String): TaskCollection?
    fun findTask(taskId: String): Task?
    fun collectionOfTask(taskId: String): TaskCollection?
}

class CollectionRepositoryStub : CollectionRepository {
    override fun listCollections(): List<TaskCollection> = DemoContent.collections
    override fun getCollection(collectionId: String): TaskCollection? =
        DemoContent.collections.firstOrNull { it.id == collectionId }
    override fun findTask(taskId: String): Task? = DemoContent.tasksById[taskId]
    override fun collectionOfTask(taskId: String): TaskCollection? = DemoContent.collectionOfTask(taskId)
}
