package com.examont.app.ui.practice

import androidx.lifecycle.ViewModel
import com.examont.app.data.GameRepository
import com.examont.core.game.GameProgress
import com.examont.core.game.PracticeOutcome
import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.random.Random

data class PracticeChecked(
    val task: Task,
    val outcome: PracticeOutcome,
    val selectedVariantId: String?,
    val timedOut: Boolean = false
)

data class RandomUiState(
    val task: Task? = null,
    val collectionId: String = "",
    val collectionTitle: String = "",
    val selectedVariantId: String? = null,
    val checked: PracticeChecked? = null
)

/** Режим «Случайное задание»: одно случайное задание из любого сборника, без лимитов. */
@HiltViewModel
class RandomTaskViewModel @Inject constructor(
    collectionRepository: CollectionRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val all: List<Pair<TaskCollection, Task>> = collectionRepository.listCollections()
        .flatMap { collection -> collection.tasks.map { collection to it } }

    private val random = Random(System.currentTimeMillis())

    val progress: StateFlow<GameProgress> = gameRepository.progress

    private val _ui = MutableStateFlow(RandomUiState())
    val ui: StateFlow<RandomUiState> = _ui.asStateFlow()

    init {
        nextTask()
    }

    fun nextTask() {
        if (all.isEmpty()) return
        val previousId = _ui.value.task?.id
        var pick = all[random.nextInt(all.size)]
        var guard = 0
        while (pick.second.id == previousId && all.size > 1 && guard < 8) {
            pick = all[random.nextInt(all.size)]
            guard++
        }
        _ui.value = RandomUiState(
            task = pick.second,
            collectionId = pick.first.id,
            collectionTitle = pick.first.title
        )
    }

    fun selectVariant(variantId: String) {
        val state = _ui.value
        if (state.checked != null) return
        _ui.value = state.copy(selectedVariantId = variantId)
    }

    fun checkAnswer() {
        val state = _ui.value
        val task = state.task ?: return
        if (state.checked != null) return
        val variantId = state.selectedVariantId ?: return
        val isCorrect = variantId == task.correctVariantId
        val outcome = gameRepository.practiceAnswer(
            isCorrect = isCorrect,
            taskId = task.id,
            countRandom = true
        )
        _ui.value = state.copy(
            checked = PracticeChecked(task = task, outcome = outcome, selectedVariantId = variantId)
        )
    }
}
