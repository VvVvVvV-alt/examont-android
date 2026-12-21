package com.examont.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examont.core.model.Task
import com.examont.core.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    fun loadTasks(subject: String = "Математика") {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            runCatching {
                taskRepository.listTasks(subject, "ЕГЭ", 2025).first().firstOrNull()
            }.onSuccess { task ->
                _uiState.value = if (task != null) {
                    HomeUiState.Success(task)
                } else {
                    HomeUiState.Error("Заданий пока нет")
                }
            }.onFailure { error ->
                _uiState.value = HomeUiState.Error(error.message ?: "Не удалось загрузить задания")
            }
        }
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val task: Task) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
