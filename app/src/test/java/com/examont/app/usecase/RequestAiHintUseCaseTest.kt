package com.examont.app.usecase

import com.examont.core.model.*
import com.examont.core.repository.AiHintRepository
import com.examont.core.repository.HintLimitExceeded
import com.examont.core.repository.TaskRepository
import com.examont.core.usecase.RequestAiHintUseCase
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.*
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

@RunWith(org.mockito.junit.MockitoJUnitRunner::class)
class RequestAiHintUseCaseTest {

    private val task = Task(
        id = "task-math-001",
        exam = "ЕГЭ",
        subject = "Математика",
        year = 2025,
        topic = "Производная",
        text = "Найдите производную f(x)=x^3",
        variants = listOf(Variant(id = "v1", text = "3x^2")),
        staticHint = "Статическая подсказка: правило степени.",
        source = "Открытый банк заданий ФИПИ",
        license = "ФИПИ — открытый доступ",
        createdAt = LocalDate.of(2025, 1, 1),
        updatedAt = LocalDate.of(2025, 1, 1)
    )

    @Test
    fun hint_is_cached_and_returned_with_source_llm_cache() = runBlocking {
        val repo = mockk<AiHintRepository>()
        val taskRepo = mockk<TaskRepository>()
        val useCase = RequestAiHintUseCase(repo, taskRepo)

        val expected = Hint("task-math-001", HintType.AI, "Подсказка ИИ", "llm_cache")
        every { repo.getHint(any()) } returns Result.success(expected)

        val result = useCase.execute(task, "v1")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().text).isEqualTo("Подсказка ИИ")
        assertThat(result.getOrThrow().source).isEqualTo("llm_cache")
        verify(exactly = 1) { repo.getHint(any()) }
    }

    @Test
    fun hint_falls_back_to_static_when_repo_fails() = runBlocking {
        val repo = mockk<AiHintRepository>()
        val taskRepo = mockk<TaskRepository>()
        val useCase = RequestAiHintUseCase(repo, taskRepo)

        every { repo.getHint(any()) } returns Result.failure(Exception("LLM down"))

        val result = useCase.execute(task, "v1")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().type).isEqualTo(HintType.STATIC)
        assertThat(result.getOrThrow().text).isEqualTo(task.staticHint)
        assertThat(result.getOrThrow().source).isEqualTo("static_fallback")
    }

    @Test
    fun hint_reports_limit_exceeded() = runBlocking {
        val repo = mockk<AiHintRepository>()
        val taskRepo = mockk<TaskRepository>()
        val useCase = RequestAiHintUseCase(repo, taskRepo)

        every { repo.getHint(any()) } returns Result.failure(HintLimitExceeded(3, 3))

        val result = useCase.execute(task, "v1")

        assertThat(result.isFailure).isTrue()
        val ex = (result as Result.Failure<*>).exception as HintLimitExceeded
        assertThat(ex.used).isEqualTo(3)
        assertThat(ex.limit).isEqualTo(3)
    }

    @Test
    fun task_keeps_source_license_year() {
        assertThat(task.source).isNotEmpty()
        assertThat(task.license).isNotEmpty()
        assertThat(task.year).isEqualTo(2025)
    }
}
