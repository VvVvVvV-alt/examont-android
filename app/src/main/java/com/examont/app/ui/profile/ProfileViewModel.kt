package com.examont.app.ui.profile

import androidx.lifecycle.ViewModel
import com.examont.app.data.GameRepository
import com.examont.core.game.GameProgress
import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val collectionRepository: CollectionRepository
) : ViewModel() {
    val progress: StateFlow<GameProgress> = gameRepository.progress

    /** Задания из «разбора ошибок» в порядке появления. */
    fun mistakes(p: GameProgress): List<Task> =
        p.mistakeTaskIds.mapNotNull { collectionRepository.findTask(it) }

    fun collectionOf(taskId: String): TaskCollection? =
        collectionRepository.collectionOfTask(taskId)

    fun resetProgress() {
        gameRepository.reset()
    }
}
