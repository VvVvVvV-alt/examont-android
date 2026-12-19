package com.examont.app.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.examont.app.R
import com.examont.app.theme.ExamontTheme
import com.examont.app.theme.BrandPrimary

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    ExamontTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(text = message, style = androidx.compose.material3.MaterialTheme.typography.body1)
            Button(onClick = onRetry, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandPrimary)) {
                Text(text = "Попробовать снова")
            }
        }
    }
}
