package com.examont.app.usecase

import com.examont.core.model.AiHintRequest
import com.examont.core.model.Hint
import com.examont.core.model.HintType
import com.examont.core.model.Task
import com.examont.core.model.Variant
import com.examont.core.repository.AiHintRepository
import com.examont.core.repository.HintLimitExceeded
import com.examont.core.repository.TaskRepository
import com.examont.core.usecase.RequestAiHintUseCase
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.time.LocalDate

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
    fun hint_is_returned_with_source_llm_cache() = runBlocking {
        val expected = Hint("task-math-001", HintType.AI, "Подсказка ИИ", "llm_cache")
        val useCase = RequestAiHintUseCase(
            FakeAiHintRepository(Result.success(expected)),
            FakeTaskRepository()
        )

        val result = useCase.execute(task, "v1")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().text).isEqualTo("Подсказка ИИ")
        assertThat(result.getOrThrow().source).isEqualTo("llm_cache")
    }

    @Test
    fun hint_falls_back_to_static_when_repo_fails() = runBlocking {
        val useCase = RequestAiHintUseCase(
            FakeAiHintRepository(Result.failure(Exception("LLM down"))),
            FakeTaskRepository()
        )

        val result = useCase.execute(task, "v1")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().type).isEqualTo(HintType.STATIC)
        assertThat(result.getOrThrow().text).isEqualTo(task.staticHint)
        assertThat(result.getOrThrow().source).isEqualTo("static_fallback")
    }

    @Test
    fun hint_reports_limit_exceeded_when_no_static_fallback() = runBlocking {
        val taskWithoutStatic = task.copy(staticHint = null)
        val useCase = RequestAiHintUseCase(
            FakeAiHintRepository(Result.failure(HintLimitExceeded(3, 3))),
            FakeTaskRepository()
        )

        val result = useCase.execute(taskWithoutStatic, "v1")

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(HintLimitExceeded::class.java)
    }

    @Test
    fun task_keeps_source_license_year() {
        assertThat(task.source).isNotEmpty()
        assertThat(task.license).isNotEmpty()
        assertThat(task.year).isEqualTo(2025)
    }
}

private class FakeAiHintRepository(
    private val result: Result<Hint>
) : AiHintRepository {
    override suspend fun getHint(request: AiHintRequest): Result<Hint> = result
    override fun hintStream(taskId: String): Flow<Hint?> = flowOf(null)
    override suspend fun getHintsUsedToday(): Int = 0
    override suspend fun hintsLimitPerDay(): Int = 3
    override suspend fun isSubscribed(): Boolean = false
}

private class FakeTaskRepository : TaskRepository {
    override fun getTask(taskId: String): Flow<Task?> = flowOf(null)
    override fun listTasks(subject: String?, exam: String?, year: Int?): Flow<List<Task>> = flowOf(emptyList())
    override suspend fun refreshTasks(subject: String, exam: String, year: Int): Result<List<Task>> = Result.success(emptyList())
}
