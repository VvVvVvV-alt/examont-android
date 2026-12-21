package com.examont.app.ui.subscription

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
fun SubscriptionScreen() {
    ExamontTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(text = "Подписка", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Text(text = "Бесплатные подсказки в день, дальше — подписка.", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
        }
    }
}
