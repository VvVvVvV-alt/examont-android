package com.examont.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.R
import com.examont.app.ui.common.ErrorScreen
import com.examont.app.ui.common.LoadingScreen
import com.examont.app.ui.common.TaskCard

@Composable
fun HomeScreen(
    onOpenTask: (String) -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_bobrsvet),
                contentDescription = "Бобрсвет",
                modifier = Modifier.size(56.dp)
            )
            Column {
                Text(text = "Добрый день!", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Готов к короткой сессии?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatCard(label = "XP", value = "120", modifier = Modifier.weight(1f))
            StatCard(label = "Серия", value = "5 дн.", modifier = Modifier.weight(1f))
            StatCard(label = "Цель", value = "3/10", modifier = Modifier.weight(1f))
        }

        when (val state = uiState) {
            is HomeUiState.Loading -> LoadingScreen()
            is HomeUiState.Error -> ErrorScreen(state.message) { homeViewModel.loadTasks() }
            is HomeUiState.Success -> {
                Text(text = "Сегодняшняя цель", style = MaterialTheme.typography.titleMedium)
                TaskCard(task = state.task, onTaskClick = { onOpenTask(state.task.id) })
                Button(
                    onClick = { onOpenTask(state.task.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Начать тренировку")
                }
            }
        }

        Text(text = "Предметы", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            SubjectChip("Математика", "🧮", Modifier.weight(1f))
            SubjectChip("Русский", "📖", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            SubjectChip("Информатика", "💻", Modifier.weight(1f))
            SubjectChip("Физика", "🔬", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SubjectChip(title: String, emoji: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = emoji)
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
