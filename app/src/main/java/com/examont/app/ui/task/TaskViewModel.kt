package com.examont.app.ui.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examont.core.model.Hint
import com.examont.core.model.Task
import com.examont.core.repository.HintLimitExceeded
import com.examont.core.repository.TaskRepository
import com.examont.core.usecase.RequestAiHintUseCase
import com.examont.core.usecase.SubmitAttemptUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val requestAiHintUseCase: RequestAiHintUseCase,
    private val submitAttemptUseCase: SubmitAttemptUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState.Loading)
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    private val _hintState = MutableStateFlow<HintUiState>(HintUiState.Idle)
    val hintState: StateFlow<HintUiState> = _hintState.asStateFlow()

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            _uiState.value = TaskUiState.Loading
            runCatching {
                taskRepository.getTask(taskId).first()
            }.onSuccess { task ->
                _uiState.value = if (task != null) {
                    TaskUiState.Success(task)
                } else {
                    TaskUiState.Error("Задание не найдено")
                }
            }.onFailure { error ->
                _uiState.value = TaskUiState.Error(error.message ?: "Не удалось загрузить задание")
            }
        }
    }

    fun selectVariant(variantId: String) {
        val current = _uiState.value
        if (current is TaskUiState.Success) {
            _uiState.value = current.copy(selectedVariantId = variantId)
        }
    }

    fun checkAnswer() {
        val current = _uiState.value
        if (current !is TaskUiState.Success) return
        val variantId = current.selectedVariantId ?: return

        viewModelScope.launch {
            _uiState.value = current.copy(isChecking = true)
            val result = submitAttemptUseCase.execute(current.task.id, variantId)
            _uiState.value = result.fold(
                onSuccess = { answer ->
                    current.copy(
                        isChecking = false,
                        isCorrect = answer.isCorrect,
                        correctVariantId = answer.correctVariantId,
                        explanation = answer.explanation,
                        xpAwarded = answer.xpAwarded
                    )
                },
                onFailure = { error ->
                    current.copy(
                        isChecking = false,
                        error = error.message ?: "Ошибка проверки"
                    )
                }
            )
        }
    }

    fun requestHint() {
        val current = _uiState.value
        if (current !is TaskUiState.Success) return

        _hintState.value = HintUiState.Loading
        viewModelScope.launch {
            val result = requestAiHintUseCase.execute(current.task, current.selectedVariantId)
            _hintState.value = result.fold(
                onSuccess = { hint -> HintUiState.Success(hint) },
                onFailure = { error ->
                    if (error is HintLimitExceeded) {
                        HintUiState.LimitExceeded(error.used, error.limit)
                    } else {
                        HintUiState.Error(error.message ?: "Не удалось получить подсказку")
                    }
                }
            )
        }
    }
}

sealed class HintUiState {
    object Idle : HintUiState()
    object Loading : HintUiState()
    data class Success(val hint: Hint) : HintUiState()
    data class LimitExceeded(val used: Int, val limit: Int) : HintUiState()
    data class Error(val message: String) : HintUiState()
}

sealed class TaskUiState {
    object Loading : TaskUiState()
    data class Error(val message: String) : TaskUiState()
    data class Success(
        val task: Task,
        val selectedVariantId: String? = null,
        val isCorrect: Boolean? = null,
        val correctVariantId: String? = null,
        val explanation: String? = null,
        val xpAwarded: Int = 0,
        val isChecking: Boolean = false,
        val error: String? = null
    ) : TaskUiState()
}
