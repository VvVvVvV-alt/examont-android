package com.examont.app.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.theme.ExamontTheme
import com.examont.app.ui.common.LoadingScreen
import com.examont.app.ui.common.ErrorScreen
import com.examont.app.ui.common.TaskCard

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()

    ExamontTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (uiState) {
                is HomeUiState.Loading -> LoadingScreen()
                is HomeUiState.Error -> ErrorScreen(uiState.message, { homeViewModel.loadTasks() })
                is HomeUiState.Success -> {
                    Text(
                        text = "Сегодняшняя цель",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                    )
                    TaskCard(task = uiState.task, onTaskClick = {})
                    Button(
                        onClick = { homeViewModel.loadTasks() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Обновить задания")
                    }
                }
            }
        }
    }
}
