package com.examont.app.ui.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.hilt.lifecycle.HiltViewModel
import com.examont.core.model.Task
import com.examont.core.model.Hint
import com.examont.core.model.AnswerResult
import com.examont.core.repository.TaskRepository
import com.examont.core.repository.AiHintRepository
import com.examont.core.repository.HintLimitExceeded
import com.examont.core.usecase.RequestAiHintUseCase
import com.examont.core.usecase.SubmitAttemptUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val aiHintRepository: AiHintRepository,
    private val requestAiHintUseCase: RequestAiHintUseCase,
    private val submitAttemptUseCase: SubmitAttemptUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState.Loading)
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    private val _hintState = MutableStateFlow(HintUiState.Idle)
    val hintState: StateFlow<HintUiState> = _hintState.asStateFlow()

    private var currentTaskId: String = ""

    fun loadTask(taskId: String) {
        currentTaskId = taskId
        viewModelScope.launch {
            _uiState.value = TaskUiState.Loading
            try {
                val task = taskRepository.getTask(taskId).first()
                if (task == null) {
                    _uiState.value = TaskUiState.Error("Задание не найдено")
                } else {
                    _uiState.value = TaskUiState.Success(task)
                }
            } catch (e: Exception) {
                _uiState.value = TaskUiState.Error(e.message ?: "Не удалось загрузить задание")
            }
        }
    }

    fun selectVariant(variantId: String) {
        val current = _uiState.value
        if (current !is TaskUiState.Success) return
        _uiState.value = current.copy(selectedVariantId = variantId)
    }

    fun checkAnswer() {
        val current = _uiState.value
        if (current !is TaskUiState.Success || current.selectedVariantId.isNullOrEmpty()) return
        viewModelScope.launch {
            _uiState.value = current.copy(isChecking = true)
            try {
                val result = submitAttemptUseCase.execute(current.task.id, current.selectedVariantId!!)
                if (result is Result.Failure) {
                    _uiState.value = current.copy(
                        isChecking = false,
                        error = result.exceptionOrNull()?.message ?: "Ошибка проверки"
                    )
                } else {
                    val r = result.getOrThrow()
                    _uiState.value = current.copy(
                        isChecking = false,
                        isCorrect = r.isCorrect,
                        correctVariantId = r.correctVariantId,
                        explanation = r.explanation,
                        xpAwarded = r.xpAwarded
                    )
                }
            } catch (e: Exception) {
                _uiState.value = current.copy(isChecking = false, error = e.message ?: "Ошибка проверки")
            }
        }
    }

    fun requestHint() {
        val current = _uiState.value
        if (current !is TaskUiState.Success) return
        if (current.isChecking) return

        _hintState.value = HintUiState.Loading
        viewModelScope.launch {
            val result = requestAiHintUseCase.execute(current.task, current.selectedVariantId)
            _hintState.value = when (result) {
                is Result.Success -> HintUiState.Success(result.getOrThrow())
                is Result.Failure -> {
                    val ex = result.exceptionOrNull()
                    if (ex is HintLimitExceeded) {
                        HintUiState.LimitExceeded(ex.used, ex.limit)
                    } else {
                        HintUiState.Error(ex?.message ?: "Не удалось получить подсказку")
                    }
                }
            }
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
