package com.examont.app.usecase

import com.examont.core.repository.TaskRepositoryStub
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class TaskRepositoryStubTest {

    @Test
    fun stub_returns_task_with_source_license_year() = runBlocking {
        val repo = TaskRepositoryStub()
        val task = repo.getTask("task-math-001").first()

        assertThat(task).isNotNull()
        assertThat(task.source).isNotEmpty()
        assertThat(task.license).isNotEmpty()
        assertThat(task.year).isGreaterThanOrEqualTo(2024)
    }
}
