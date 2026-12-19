package com.examont.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    ExamontTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_bobrsvet),
                contentDescription = "Бобрсвет — маскот приложения Экзамент",
                modifier = Modifier.size(96.dp)
            )
            Text(
                text = "Готовимся к экзаменам без стресса",
                style = androidx.compose.material3.MaterialTheme.typography.h2
            )
            Text(
                text = "Короткие сессии, XP, серии дней и подсказки, когда что-то непонятно.",
                style = androidx.compose.material3.MaterialTheme.typography.body1,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Начать")
            }
            TextButton(onClick = onFinish) {
                Text(text = "Пропустить")
            }
        }
    }
}

@Composable
private fun TextButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) { content() }
}
