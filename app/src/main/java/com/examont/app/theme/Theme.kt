package com.examont.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ExamontColor.Primary,
    secondary = ExamontColor.Secondary,
    background = ExamontColor.Background,
    surface = ExamontColor.Surface,
    error = ExamontColor.Error
)

private val LightColorScheme = lightColorScheme(
    primary = ExamontColor.Primary,
    secondary = ExamontColor.Secondary,
    background = ExamontColor.Background,
    surface = ExamontColor.Surface,
    error = ExamontColor.Error
)

@Composable
fun ExamontTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ExamontTypography,
        content = content
    )
}
