package com.examont.app.data

import com.examont.core.game.AccessState
import com.examont.core.game.AdRewardOutcome
import com.examont.core.game.AnswerOutcome
import com.examont.core.game.DailyBonusOutcome
import com.examont.core.game.GameEngine
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import com.examont.core.game.PracticeOutcome
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Фасад над [ProgressStore] и чистыми правилами [GameEngine].
 */
@Singleton
class GameRepository @Inject constructor(
    private val store: ProgressStore
) {
    val progress: StateFlow<GameProgress> = store.state

    fun refresh() {
        val current = store.state.value
        val normalized = GameEngine.normalize(current, LocalDate.now())
        if (normalized != current) store.set(normalized)
    }

    fun accessFor(collectionId: String): AccessState =
        GameEngine.accessFor(store.state.value, collectionId)

    fun claimDailyBonus(): DailyBonusOutcome {
        val outcome = GameEngine.claimDailyBonus(store.state.value, LocalDate.now())
        if (outcome.granted) store.set(outcome.progress)
        return outcome
    }

    fun watchAd(): AdRewardOutcome {
        val outcome = GameEngine.watchAd(store.state.value, LocalDate.now())
        if (outcome.granted) store.set(outcome.progress)
        return outcome
    }

    fun answer(
        collectionId: String,
        collectionSize: Int,
        isCorrect: Boolean,
        taskId: String? = null
    ): AnswerOutcome? {
        val outcome = GameEngine.answer(
            progress = store.state.value,
            today = LocalDate.now(),
            collectionId = collectionId,
            collectionSize = collectionSize,
            isCorrect = isCorrect,
            taskId = taskId
        )
        if (outcome != null) store.set(outcome.progress)
        return outcome
    }

    /** Ответ в свободном режиме: «Случайное задание» или «Блиц-опрос». */
    fun practiceAnswer(
        isCorrect: Boolean,
        taskId: String? = null,
        countRandom: Boolean = false
    ): PracticeOutcome {
        val outcome = GameEngine.practiceAnswer(
            progress = store.state.value,
            today = LocalDate.now(),
            isCorrect = isCorrect,
            taskId = taskId,
            countRandom = countRandom
        )
        store.set(outcome.progress)
        return outcome
    }

    /** Фиксирует завершённый блиц-опрос. */
    fun recordBlitz(correct: Int, total: Int = GameRules.BLITZ_QUESTIONS) {
        val current = store.state.value
        store.set(GameEngine.recordBlitz(current, correct, total))
    }

    /** Полный сброс прогресса (для настроек профиля). */
    fun reset() {
        store.set(GameProgress())
    }
}
