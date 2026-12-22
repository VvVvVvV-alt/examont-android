package com.examont.app.ui.profile

import androidx.lifecycle.ViewModel
import com.examont.app.data.GameRepository
import com.examont.core.game.GameProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    gameRepository: GameRepository
) : ViewModel() {
    val progress: StateFlow<GameProgress> = gameRepository.progress
}
