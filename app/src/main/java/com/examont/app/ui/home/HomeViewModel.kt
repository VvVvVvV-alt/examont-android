package com.examont.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.hilt.lifecycle.HiltViewModel
import com.examont.core.model.Task
import com.examont.core.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadTasks(subject: String = "Математика") {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                val tasks = taskRepository.listTasks(subject, "ЕГЭ", 2025)
                // collectFirst для прототипа; позже — combine с состоянием БД
                val first = tasks.first()
                _uiState.value = HomeUiState.Success(first)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Не удалось загрузить задания")
            }
        }
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val task: Task) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
