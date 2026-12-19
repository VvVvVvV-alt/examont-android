package com.examont.app.ui.task

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.theme.ExamontTheme
import com.examont.app.theme.ExamontColor

@Composable
fun TaskScreen(
    taskId: String,
    navController: androidx.navigation.compose.NavHostController,
    taskViewModel: TaskViewModel = hiltViewModel()
) {
    val uiState by taskViewModel.uiState.collectAsState()
    val hintState by taskViewModel.hintState.collectAsState()

    taskViewModel.loadTask(taskId)

    ExamontTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Задание") },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = ArrowBack,
                                contentDescription = "Назад"
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                when (uiState) {
                    is TaskUiState.Loading -> {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                    is TaskUiState.Error -> {
                        androidx.compose.material3.Text(text = uiState.message)
                    }
                    is TaskUiState.Success -> {
                        val task = uiState.task

                        Card(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "${task.subject} · ${task.topic} · ${task.year}",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = task.text,
                                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Источник: ${task.source} (${task.license})",
                                    style = androidx.compose.material3.MaterialTheme.typography.caption,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                        ) {
                            items(task.variants) { variant ->
                                Button(
                                    onClick = { taskViewModel.selectVariant(variant.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = if (uiState.selectedVariantId == variant.id)
                                            ExamontColor.PrimaryContainer
                                            else androidx.compose.material3.MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Text(text = variant.text)
                                }
                            }
                        }

                        if (uiState.selectedVariantId != null && uiState.isCorrect == null) {
                            Button(
                                onClick = { taskViewModel.checkAnswer() },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                enabled = !uiState.isChecking,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = ExamontColor.BrandPrimary
                                )
                            ) {
                                if (uiState.isChecking) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                } else {
                                    Text(text = "Проверить")
                                }
                            }
                        }

                        // Ключевая фича: кнопка «Не понял»
                        if (uiState.selectedVariantId != null) {
                            Button(
                                onClick = { taskViewModel.requestHint() },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                enabled = hintState !is HintUiState.Loading
                            ) {
                                when (hintState) {
                                    is HintUiState.Loading -> Text(text = "Формирую подсказку…")
                                    else -> Text(text = "Не понял")
                                }
                            }
                        }

                        // Подсказка (если есть)
                        if (hintState is HintUiState.Success) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                colors = androidx.compose.material3.CardDefaults.cardColors(
                                    containerColor = ExamontColor.SecondaryContainer
                                )
                            ) {
                                androidx.compose.foundation.layout.Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = "Подсказка",
                                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                                        color = ExamontColor.Secondary
                                    )
                                    Text(
                                        text = hintState.hint.text,
                                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Источник подсказки: ${hintState.hint.source}",
                                        style = androidx.compose.material3.MaterialTheme.typography.caption,
                                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (hintState is HintUiState.LimitExceeded) {
                            TextButton(
                                onClick = { /* открыть экран подписки */ },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = "Лимит подсказок исчерпан (${hintState.used}/${hintState.limit}). Оформите подписку."
                                )
                            }
                        }

                        if (uiState.isCorrect != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                colors = androidx.compose.material3.CardDefaults.cardColors(
                                    containerColor = if (uiState.isCorrect == true)
                                        ExamontColor.SuccessContainer
                                        else ExamontColor.ErrorContainer
                                )
                            ) {
                                androidx.compose.foundation.layout.Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = if (uiState.isCorrect == true) "Верно! +${uiState.xpAwarded} XP" else "Неверно",
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                        color = if (uiState.isCorrect == true) ExamontColor.Success else ExamontColor.Error
                                    )
                                    uiState.explanation?.let {
                                        Text(
                                            text = it,
                                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
