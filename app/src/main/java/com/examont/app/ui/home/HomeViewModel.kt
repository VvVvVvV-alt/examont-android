package com.examont.app.ui.home

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.examont.app.ads.AdsManager
import com.examont.app.data.GameRepository
import com.examont.core.game.GameProgress
import com.examont.core.model.TaskCollection
import com.examont.core.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    collectionRepository: CollectionRepository,
    private val adsManager: AdsManager
) : ViewModel() {

    val progress: StateFlow<GameProgress> = gameRepository.progress
    val collections: List<TaskCollection> = collectionRepository.listCollections()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun refresh() = gameRepository.refresh()

    fun claimDailyBonus() {
        val outcome = gameRepository.claimDailyBonus()
        _message.value = if (outcome.granted) {
            "Бонус получен: +${outcome.xp} XP и пропуск в сборник!"
        } else {
            "Бонус уже получен сегодня — возвращайтесь завтра"
        }
    }

    fun grantAdReward() {
        val outcome = gameRepository.watchAd()
        _message.value = if (outcome.granted) {
            "Начислено +${outcome.tasks} заданий! Рекламы осталось сегодня: ${outcome.adsLeftToday}"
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
