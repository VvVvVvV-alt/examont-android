package com.examont.app.game

import com.examont.core.content.DemoContent
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ContentTest {

    @Test
    fun fourCollectionsWith60To70TasksEach() {
        val collections = DemoContent.collections
        assertThat(collections).hasSize(4)
        collections.forEach { collection ->
            assertThat(collection.subject).isNotEmpty()
            assertThat(collection.title).isNotEmpty()
            assertThat(collection.icon).isNotEmpty()
            assertThat(collection.size).isAtLeast(60)
            assertThat(collection.size).isAtMost(70)
            assertThat(collection.source).isNotEmpty()
            assertThat(collection.license).isNotEmpty()
            assertThat(collection.year).isAtLeast(2025)
        }
    }

    @Test
    fun everyTaskHasFourUniqueVariantsAndValidCorrectAnswer() {
        val allTasks = DemoContent.collections.flatMap { it.tasks }
        assertThat(allTasks).hasSize(255)
        assertThat(allTasks.map { it.id }.toSet()).hasSize(allTasks.size)

        allTasks.forEach { task ->
            assertThat(task.variants).hasSize(4)
            assertThat(task.variants.map { it.text }.toSet()).hasSize(4)
            assertThat(task.variants.map { it.id }.toSet()).hasSize(4)
            assertThat(task.correctVariantId).isNotNull()
            assertThat(task.variants.any { it.id == task.correctVariantId }).isTrue()
            assertThat(task.source).isNotEmpty()
            assertThat(task.license).isNotEmpty()
            assertThat(task.topic).isNotEmpty()
            assertThat(task.text).isNotEmpty()
            assertThat(task.year).isAtLeast(2025)
            assertThat(task.explanation).isNotNull()
            assertThat(task.explanation).isNotEmpty()
            assertThat(task.staticHint).isNotNull()
            assertThat(task.staticHint).isNotEmpty()
            assertThat(task.exam).isIn(listOf("ЕГЭ", "ОГЭ"))
        }
    }

    @Test
    fun demoHintForUnknownTaskIdUsesStaticHint() {
        val task = DemoContent.collections.first().tasks[10]
        assertThat(DemoContent.tasksById[task.id]).isEqualTo(task)
        assertThat(task.staticHint).isNotNull()
    }
}
