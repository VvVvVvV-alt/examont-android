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
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val progress by viewModel.progress.collectAsState()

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
            Text(text = "Достижения", style = MaterialTheme.typography.titleMedium)
            achievements(progress).forEach { achievement ->
                AchievementCard(achievement)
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
