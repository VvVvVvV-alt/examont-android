package com.examont.app.usecase

import com.examont.core.repository.TaskRepositoryStub
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class TaskRepositoryStubTest {

    @Test
    fun stub_returns_task_with_source_license_year() = runBlocking {
        val repo = TaskRepositoryStub()
        val task = repo.getTask("task-math-001").first()

        assertThat(task).isNotNull()
        assertThat(task!!.source).isNotEmpty()
        assertThat(task.license).isNotEmpty()
        assertThat(task.year).isAtLeast(2024)
    }
}
