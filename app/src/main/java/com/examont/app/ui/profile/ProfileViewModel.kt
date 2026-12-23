package com.examont.app.ui.profile

import androidx.lifecycle.ViewModel
import com.examont.app.data.GameRepository
import com.examont.app.reminders.ReminderScheduler
import com.examont.core.game.GameProgress
import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val collectionRepository: CollectionRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {
    val progress: StateFlow<GameProgress> = gameRepository.progress

    private val _remindersEnabled = MutableStateFlow(reminderScheduler.enabled)
    val remindersEnabled: StateFlow<Boolean> = _remindersEnabled.asStateFlow()

    /** Задания из «разбора ошибок» в порядке появления. */
    fun mistakes(p: GameProgress): List<Task> =
        p.mistakeTaskIds.mapNotNull { collectionRepository.findTask(it) }

    fun collectionOf(taskId: String): TaskCollection? =
        collectionRepository.collectionOfTask(taskId)

    fun resetProgress() {
        gameRepository.reset()
    }

    fun setRemindersEnabled(enabled: Boolean) {
        reminderScheduler.enabled = enabled
        _remindersEnabled.value = enabled
    }

    /** Отправляет немедленное пробное уведомление (для проверки напоминаний). */
    fun sendTestReminder() {
        if (!_remindersEnabled.value) {
            reminderScheduler.enabled = true
            _remindersEnabled.value = true
        }
        reminderScheduler.showTestReminder()
    }
}
