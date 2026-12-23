package com.examont.app.ui.collection

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examont.app.ads.AdsManager
import com.examont.app.data.GameRepository
import com.examont.app.ui.task.HintUiState
import com.examont.core.game.AnswerOutcome
import com.examont.core.game.GameEngine
import com.examont.core.game.GameProgress
import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.repository.CollectionRepository
import com.examont.core.repository.HintLimitExceeded
import com.examont.core.usecase.RequestAiHintUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckedAnswer(
    val task: Task,
    val outcome: AnswerOutcome
)

data class CollectionUiState(
    val collectionId: String = "",
    val currentIndex: Int = 0,
    val selectedVariantId: String? = null,
    val checked: CheckedAnswer? = null,
    val hint: HintUiState = HintUiState.Idle
)

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val gameRepository: GameRepository,
    private val requestAiHintUseCase: RequestAiHintUseCase,
    private val adsManager: AdsManager
) : ViewModel() {

    val progress: StateFlow<GameProgress> = gameRepository.progress

    private val _ui = MutableStateFlow(CollectionUiState())
    val ui: StateFlow<CollectionUiState> = _ui.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /** Вызывается один раз при входе на экран: продолжает сборник с сохранённого места. */
    fun bind(collectionId: String) {
        if (_ui.value.collectionId == collectionId) return
        val collection = collectionRepository.getCollection(collectionId)
        val size = collection?.size ?: 0
        val cp = GameEngine.collectionProgress(gameRepository.progress.value, collectionId)
        val index = if (size == 0) 0 else cp.nextIndex.coerceIn(0, size - 1)
        _ui.value = CollectionUiState(collectionId = collectionId, currentIndex = index)
    }

    fun collection(): TaskCollection? =
        collectionRepository.getCollection(_ui.value.collectionId)

    fun selectVariant(variantId: String) {
        val s = _ui.value
        if (s.checked != null) return
        _ui.value = s.copy(selectedVariantId = variantId)
    }

    fun checkAnswer() {
        val collection = collection() ?: return
        val s = _ui.value
        if (s.checked != null) return
        val variantId = s.selectedVariantId ?: return
        val task = collection.tasks.getOrNull(s.currentIndex) ?: return

        val isCorrect = variantId == task.correctVariantId
        val outcome = gameRepository.answer(collection.id, collection.size, isCorrect, task.id)
        if (outcome == null) {
            _message.value = "Лимит на сегодня исчерпан: посмотрите рекламу или заберите бонус"
            return
        }
        _ui.value = s.copy(checked = CheckedAnswer(task = task, outcome = outcome))
    }

    fun nextTask() {
        val collection = collection() ?: return
        val s = _ui.value
        val next = s.currentIndex + 1
        _ui.value = s.copy(
            currentIndex = next.coerceAtMost(collection.size - 1),
            selectedVariantId = null,
            checked = null,
            hint = HintUiState.Idle
        )
    }

    fun requestHint() {
        val collection = collection() ?: return
        val s = _ui.value
        val task = collection.tasks.getOrNull(s.currentIndex) ?: return
        if (s.hint is HintUiState.Loading || s.hint is HintUiState.Success) return
        _ui.value = s.copy(hint = HintUiState.Loading)

        viewModelScope.launch {
            val result = requestAiHintUseCase.execute(task, s.selectedVariantId)
            val newHint = result.fold(
                onSuccess = { HintUiState.Success(it) },
                onFailure = { error ->
                    if (error is HintLimitExceeded) {
                        HintUiState.LimitExceeded(error.used, error.limit)
                    } else {
                        HintUiState.Error(error.message ?: "Не удалось получить подсказку")
                    }
                }
            )
            _ui.value = _ui.value.copy(hint = newHint)
        }
    }

    fun claimDailyBonus() {
        val outcome = gameRepository.claimDailyBonus()
        _message.value = if (outcome.granted) {
            "Бонус получен: +${outcome.xp} XP и пропуск в сборник!"
        } else {
            "Бонус уже получен сегодня"
        }
    }

    fun grantAdReward() {
        val outcome = gameRepository.watchAd()
        _message.value = if (outcome.granted) {
            "Начислено +${outcome.tasks} заданий! Рекламы осталось: ${outcome.adsLeftToday}"
        } else {
            "Лимит рекламы на сегодня исчерпан"
        }
    }

    /** Показывает реальный rewarded-ролик РСЯ (Яндекс); если он недоступен — вызывает [onUnavailable]. */
    fun showRewardedAd(activity: Activity, onUnavailable: () -> Unit) {
        adsManager.show(
            activity = activity,
            onReward = { grantAdReward() },
            onDismiss = {},
            onUnavailable = onUnavailable
        )
    }

    fun consumeMessage() {
        _message.value = null
    }
}
