package com.examont.app.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.R
import com.examont.app.theme.ExamontColor
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import com.examont.core.model.Task

private data class Achievement(
    val icon: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit = {},
    onOpenCollection: (String) -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val progress by viewModel.progress.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сбросить прогресс?") },
            text = {
                Text(
                    "XP, серия, достижения, прогресс сборников и разбор ошибок будут удалены. " +
                        "Дневные лимиты и реклама тоже обнулятся."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.resetProgress()
                    }
                ) { Text("Сбросить", color = ExamontColor.Error, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Профиль", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Назад") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LevelCard(progress = progress)
            StatsGrid(progress = progress)
            MistakesSection(
                progress = progress,
                mistakes = viewModel.mistakes(progress),
                collectionTitle = { taskId -> viewModel.collectionOf(taskId)?.title },
                collectionId = { taskId -> viewModel.collectionOf(taskId)?.id },
                onOpenCollection = onOpenCollection
            )
            Text(text = "Достижения", style = MaterialTheme.typography.titleMedium)
            achievements(progress).forEach { achievement ->
                AchievementCard(achievement)
            }
            TextButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Сбросить прогресс",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LevelCard(progress: GameProgress) {
    val fraction = progress.xpInLevel.toFloat() / GameRules.XP_PER_LEVEL
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.PrimaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Уровень ${progress.level}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${progress.xp} XP всего · до следующего уровня ${GameRules.XP_PER_LEVEL - progress.xpInLevel} XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = ExamontColor.Primary,
                trackColor = Color.White
            )
        }
    }
}

@Composable
private fun StatsGrid(progress: GameProgress) {
    val finished = progress.collections.values.count { it.finished }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("🔥 Серия", "${progress.streak} дн.", "Лучшая: ${progress.bestStreak}", Modifier.weight(1f))
            ProfileStat("🎯 Точность", "${progress.accuracyPercent}%", "Верных: ${progress.totalCorrect}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("✅ Решено", "${progress.totalSolved}", "Заданий всего", Modifier.weight(1f))
            ProfileStat("📚 Сборники", "$finished из 4", "Пройдено полностью", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("📅 Сегодня", "${progress.daily.tasksSolvedToday}", "Заданий за день", Modifier.weight(1f))
            ProfileStat("📺 Реклама", "${progress.adsWatchedTotal}", "Просмотров всего", Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProfileStat(title: String, value: String, caption: String, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = ExamontColor.Primary
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MistakesSection(
    progress: GameProgress,
    mistakes: List<Task>,
    collectionTitle: (String) -> String?,
    collectionId: (String) -> String?,
    onOpenCollection: (String) -> Unit
) {
    Text(
        text = if (mistakes.isEmpty()) "Разбор ошибок" else "Разбор ошибок · ${mistakes.size}",
        style = MaterialTheme.typography.titleMedium
    )
    if (mistakes.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
        ) {
            Text(
                text = "Ошибок пока нет. Если ошибётесь в задании, оно попадёт сюда " +
                    "с правильным ответом и объяснением — верный ответ в сборнике уберёт его из разбора.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
        return
    }
    mistakes.forEach { task ->
        MistakeCard(
            task = task,
            collectionTitle = collectionTitle(task.id),
            onRepeat = collectionId(task.id)?.let { id -> { onOpenCollection(id) } }
        )
    }
}

@Composable
private fun MistakeCard(
    task: Task,
    collectionTitle: String?,
    onRepeat: (() -> Unit)?
) {
    val correctText = task.variants.firstOrNull { it.id == task.correctVariantId }?.text
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.ErrorContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${task.subject} · ${task.topic}" + (collectionTitle?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.Error,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = task.text, style = MaterialTheme.typography.bodyLarge)
            if (correctText != null) {
                Text(
                    text = "Правильный ответ: $correctText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            task.explanation?.let { explanation ->
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onRepeat != null) {
                TextButton(onClick = onRepeat, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text("Повторить в сборнике →")
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(achievement: Achievement) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.unlocked) ExamontColor.SuccessContainer else ExamontColor.SurfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (achievement.unlocked) Color.White else ExamontColor.Surface),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (achievement.unlocked) achievement.icon else "🔒", fontSize = 20.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (achievement.unlocked) ExamontColor.Success else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (achievement.unlocked) "Получено" else "Закрыто",
                style = MaterialTheme.typography.labelSmall,
                color = if (achievement.unlocked) ExamontColor.Success else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End
            )
        }
    }
}

private fun achievements(p: GameProgress): List<Achievement> = listOf(
    Achievement(
        icon = "🌱",
        title = "Первый шаг",
        description = "Решить первое задание",
        unlocked = p.totalSolved >= 1
    ),
    Achievement(
        icon = "🔥",
        title = "В ударе",
        description = "Серия из 3 дней подряд",
        unlocked = p.bestStreak >= 3
    ),
    Achievement(
        icon = "💯",
        title = "Сотня",
        description = "Решить 100 заданий",
        unlocked = p.totalSolved >= 100
    ),
    Achievement(
        icon = "📚",
        title = "Сборник пройден",
        description = "Завершить хотя бы один сборник целиком",
        unlocked = p.collections.values.any { it.finished }
    ),
    Achievement(
        icon = "🎯",
        title = "Точный расчёт",
        description = "Точность 80%+ при 20 и более решённых заданиях",
        unlocked = p.totalSolved >= 20 && p.accuracyPercent >= 80
    ),
    Achievement(
        icon = "📺",
        title = "Второй шанс",
        description = "Получить дополнительные задания за рекламу",
        unlocked = p.adsWatchedTotal >= 1
    )
)
