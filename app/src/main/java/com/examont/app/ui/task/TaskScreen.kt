package com.examont.app.ui.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.ErrorScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    taskId: String,
    navController: NavHostController,
    taskViewModel: TaskViewModel = hiltViewModel()
) {
    val uiState by taskViewModel.uiState.collectAsState()
    val hintState by taskViewModel.hintState.collectAsState()

    LaunchedEffect(taskId) {
        taskViewModel.loadTask(taskId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Задание") },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text(text = "← Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        val state = uiState
        val hint = hintState

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state) {
                is TaskUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is TaskUiState.Error -> {
                    ErrorScreen(state.message) { taskViewModel.loadTask(taskId) }
                }
                is TaskUiState.Success -> {
                    val task = state.task

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${task.subject} · ${task.topic} · ${task.year}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = task.text,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Источник: ${task.source} (${task.license})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Выберите ответ:",
                        style = MaterialTheme.typography.titleMedium
                    )

                    task.variants.forEach { variant ->
                        val selected = state.selectedVariantId == variant.id
                        Button(
                            onClick = { taskViewModel.selectVariant(variant.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) ExamontColor.Primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text(text = variant.text)
                        }
                    }

                    if (state.selectedVariantId != null && state.isCorrect == null) {
                        Button(
                            onClick = { taskViewModel.checkAnswer() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isChecking,
                            colors = ButtonDefaults.buttonColors(containerColor = ExamontColor.Primary)
                        ) {
                            if (state.isChecking) {
                                CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                            } else {
                                Text(text = "Проверить")
                            }
                        }
                    }

                    if (state.selectedVariantId != null) {
                        Button(
                            onClick = { taskViewModel.requestHint() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = hint !is HintUiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = ExamontColor.Secondary)
                        ) {
                            Text(
                                text = if (hint is HintUiState.Loading) "Формирую подсказку…" else "Не понял"
                            )
                        }
                    }

                    if (hint is HintUiState.Success) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = ExamontColor.SecondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Подсказка",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ExamontColor.Secondary
                                )
                                Text(
                                    text = hint.hint.text,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Источник: ${hint.hint.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (hint is HintUiState.LimitExceeded) {
                        Text(
                            text = "Лимит подсказок исчерпан (${hint.used}/${hint.limit}). Подсказки обновятся завтра.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (hint is HintUiState.Error) {
                        Text(
                            text = hint.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (state.isCorrect != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (state.isCorrect == true) ExamontColor.SuccessContainer else ExamontColor.ErrorContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (state.isCorrect == true) "Верно! +${state.xpAwarded} XP" else "Неверно",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (state.isCorrect == true) ExamontColor.Success else ExamontColor.Error
                                )
                                state.explanation?.let {
                                    Text(text = it, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
