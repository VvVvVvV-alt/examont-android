package com.examont.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Бренд «Экзамент» использует светлую кремовую тему на всех устройствах,
// чтобы палитра и контраст текста выглядели одинаково.
private val ExamontColorScheme = lightColorScheme(
    primary = ExamontColor.Primary,
    onPrimary = ExamontColor.OnPrimary,
    primaryContainer = ExamontColor.PrimaryContainer,
    secondary = ExamontColor.Secondary,
    onSecondary = ExamontColor.OnSecondary,
    secondaryContainer = ExamontColor.SecondaryContainer,
    background = ExamontColor.Background,
    onBackground = ExamontColor.OnBackground,
    surface = ExamontColor.Surface,
    onSurface = ExamontColor.OnSurface,
    surfaceVariant = ExamontColor.SurfaceVariant,
    onSurfaceVariant = ExamontColor.OnSurfaceVariant,
    error = ExamontColor.Error,
    onError = ExamontColor.OnError,
    errorContainer = ExamontColor.ErrorContainer
)

@Composable
fun ExamontTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ExamontColorScheme,
        typography = ExamontTypography,
        content = content
    )
}
