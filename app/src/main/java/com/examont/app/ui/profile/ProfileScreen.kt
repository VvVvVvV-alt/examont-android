package com.examont.app.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.examont.app.theme.ExamontTheme

@Composable
fun ProfileScreen() {
    ExamontTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(text = "Профиль", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Text(text = "XP, серия, уровень — скоро с бэкендом.", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
        }
    }
}
