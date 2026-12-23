package com.examont.app.ui.practice

import androidx.lifecycle.ViewModel
import com.examont.app.data.GameRepository
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import com.examont.core.game.PracticeOutcome
import com.examont.core.model.Task
import com.examont.core.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.random.Random

data class BlitzAnswer(
    val task: Task,
    val selectedVariantId: String?,
    val timedOut: Boolean,
    val outcome: PracticeOutcome
)

data class BlitzUiState(
    val tasks: List<Task> = emptyList(),
    val index: Int = 0,
    val selectedVariantId: String? = null,
    val lastAnswer: BlitzAnswer? = null,
    val finished: Boolean = false,
    val correctCount: Int = 0,
    val xpEarned: Int = 0
) {
    val currentTask: Task? get() = tasks.getOrNull(index)
    val total: Int get() = tasks.size
    val accuracyPercent: Int get() = if (tasks.isEmpty()) 0 else correctCount * 100 / tasks.size
}

/**
 * «Блиц-опрос»: 10 случайных заданий, на каждое — [GameRules.BLITZ_SECONDS] секунд.
 * Ответ выбирается сразу (без кнопки «Проверить»), после ответа или таймаута
 * показывается короткая обратная связь и автоматически открывается следующий вопрос.
 */
@HiltViewModel
class BlitzViewModel @Inject constructor(
    collectionRepository: CollectionRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val allTasks: List<Task> = collectionRepository.listCollections().flatMap { it.tasks }
    private val random = Random(System.currentTimeMillis())

    val progress: StateFlow<GameProgress> = gameRepository.progress

    private val _ui = MutableStateFlow(BlitzUiState(tasks = pickTasks()))
    val ui: StateFlow<BlitzUiState> = _ui.asStateFlow()

    private fun pickTasks(): List<Task> =
        allTasks.shuffled(random).take(GameRules.BLITZ_QUESTIONS)

    fun restart() {
        _ui.value = BlitzUiState(tasks = pickTasks())
    }

    fun selectVariant(variantId: String) {
        val state = _ui.value
        if (state.lastAnswer != null || state.finished) return
        _ui.value = state.copy(selectedVariantId = variantId)
    }

    /** Игрок выбрал вариант — сразу проверяем. */
    fun submit() {
        val state = _ui.value
        val task = state.currentTask ?: return
        if (state.lastAnswer != null || state.finished) return
        val variantId = state.selectedVariantId ?: return
        val isCorrect = variantId == task.correctVariantId
        val outcome = gameRepository.practiceAnswer(isCorrect = isCorrect, taskId = task.id)
        _ui.value = state.copy(
            lastAnswer = BlitzAnswer(
                task = task,
                selectedVariantId = variantId,
                timedOut = false,
                outcome = outcome
            ),
            correctCount = state.correctCount + if (isCorrect) 1 else 0,
            xpEarned = state.xpEarned + outcome.totalXp
        )
    }

    /** Время на вопрос вышло — засчитываем как ошибку (задание попадает в разбор). */
    fun timeout() {
        val state = _ui.value
        val task = state.currentTask ?: return
        if (state.lastAnswer != null || state.finished) return
        val outcome = gameRepository.practiceAnswer(isCorrect = false, taskId = task.id)
        _ui.value = state.copy(
            lastAnswer = BlitzAnswer(
                task = task,
                selectedVariantId = null,
                timedOut = true,
                outcome = outcome
            ),
            xpEarned = state.xpEarned + outcome.totalXp
        )
    }

    /** Переход к следующему вопросу или завершение блица. */
    fun next() {
        val state = _ui.value
        if (state.lastAnswer == null || state.finished) return
        if (state.index + 1 >= state.tasks.size) {
            gameRepository.recordBlitz(state.correctCount, state.tasks.size)
            _ui.value = state.copy(finished = true)
        } else {
            _ui.value = state.copy(
                index = state.index + 1,
                selectedVariantId = null,
                lastAnswer = null
            )
        }
    }
}
