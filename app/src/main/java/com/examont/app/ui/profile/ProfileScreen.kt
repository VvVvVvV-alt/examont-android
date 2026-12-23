package com.examont.app.ui.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.AnimatedAppear
import com.examont.app.ui.common.BobrsvetMascot
import com.examont.app.ui.common.MascotMood
import com.examont.app.ui.common.SectionTitle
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
    val remindersEnabled by viewModel.remindersEnabled.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }
    var testSent by remember { mutableStateOf(false) }
    var pendingTest by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setRemindersEnabled(granted)
        if (granted && pendingTest) {
            viewModel.sendTestReminder()
            testSent = true
        }
        pendingTest = false
    }

    // Запускает запрос разрешения на уведомления (Android 13+), если его ещё нет.
    val ensureNotificationPermission: (isTest: Boolean, onGranted: () -> Unit) -> Unit = { isTest, onGranted ->
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingTest = isTest
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onGranted()
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сбросить прогресс?") },
            text = {
                Text(
                    "XP, серия, достижения, прогресс сборников, разбор ошибок, рекорд блица и дневные лимиты будут удалены. " +
                        "Настройка напоминаний сохранится."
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
                title = {
                    Text(
                        text = "Профиль",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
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
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedAppear {
                ProfileHero(progress = progress)
            }
            AnimatedAppear(delayMillis = 80) {
                StatsGrid(progress = progress)
            }
            AnimatedAppear(delayMillis = 130) {
                MistakesHeader(progress = progress, mistakesCount = viewModel.mistakes(progress).size)
            }
            val mistakes = viewModel.mistakes(progress)
            if (mistakes.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
                ) {
                    Text(
                        text = "Ошибок пока нет. Если ошибётесь в задании (в сборнике, блице или случайном задании), " +
                            "оно попадёт сюда с правильным ответом и объяснением — верный ответ уберёт его из разбора.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExamontColor.OnSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                mistakes.forEachIndexed { index, task ->
                    AnimatedAppear(delayMillis = 60 + index * 50) {
                        MistakeCard(
                            task = task,
                            collectionTitle = viewModel.collectionOf(task.id)?.title,
                            onRepeat = viewModel.collectionOf(task.id)?.let { collection ->
                                { onOpenCollection(collection.id) }
                            }
                        )
                    }
                }
            }

            AnimatedAppear(delayMillis = 160) {
                RemindersCard(
                    enabled = remindersEnabled,
                    testSent = testSent,
                    onToggle = { checked ->
                        testSent = false
                        if (checked) {
                            ensureNotificationPermission(false) { viewModel.setRemindersEnabled(true) }
                        } else {
                            viewModel.setRemindersEnabled(false)
                        }
                    },
                    onTest = {
                        ensureNotificationPermission(true) {
                            viewModel.sendTestReminder()
                            testSent = true
                        }
                    }
                )
            }

            Text(
                text = "Достижения · ${achievements(progress).count { it.unlocked }} из ${achievements(progress).size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            achievements(progress).forEachIndexed { index, achievement ->
                AnimatedAppear(delayMillis = 50 + index * 35) {
                    AchievementCard(achievement)
                }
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
            OutlinedButton(
                onClick = {
                    // TODO: открыть страницу политики конфиденциальности
                    // uri Intent::parse("http://example.com/privacy") let { intent ->
                    //     requireContext().startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Политика конфиденциальности",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProfileHero(progress: GameProgress) {
    val fraction by animateFloatAsState(
        targetValue = (progress.xpInLevel.toFloat() / GameRules.XP_PER_LEVEL).coerceIn(0f, 1f),
        animationSpec = tween(650),
        label = "profileLevel"
    )
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF4B3AE0), Color(0xFF6C56FF), Color(0xFF9A86FF)))
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BobrsvetMascot(
                    modifier = Modifier.size(104.dp),
                    mood = if (progress.totalSolved > 0) MascotMood.WAVING else MascotMood.HAPPY
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Уровень ${progress.level}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${progress.xp} XP всего",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Text(
                        text = "До следующего уровня: ${GameRules.XP_PER_LEVEL - progress.xpInLevel} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = ExamontColor.Secondary,
                trackColor = Color.White.copy(alpha = 0.22f)
            )
        }
    }
}

@Composable
private fun StatsGrid(progress: GameProgress) {
    val finished = progress.collections.values.count { it.finished }
    val totalCollections = 4
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("🔥 Серия", "${progress.streak} дн.", "Лучшая: ${progress.bestStreak}", Modifier.weight(1f))
            ProfileStat("🎯 Точность", "${progress.accuracyPercent}%", "Верных: ${progress.totalCorrect}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("✅ Решено", "${progress.totalSolved}", "Заданий всего", Modifier.weight(1f))
            ProfileStat("⚡ Блиц", "${progress.bestBlitzScore}/${GameRules.BLITZ_QUESTIONS}", "Запусков: ${progress.blitzRuns}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("🎲 Случайные", "${progress.randomSolved}", "Решено в режиме", Modifier.weight(1f))
            ProfileStat("📚 Сборники", "$finished из $totalCollections", "Пройдено полностью", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStat("📅 Сегодня", "${progress.daily.tasksSolvedToday}", "Заданий за день", Modifier.weight(1f))
            ProfileStat("📺 Реклама", "${progress.adsWatchedTotal}", "Просмотров всего", Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProfileStat(title: String, value: String, caption: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.OnSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = ExamontColor.Primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = ExamontColor.OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun MistakesHeader(progress: GameProgress, mistakesCount: Int) {
    SectionTitle(
        title = if (mistakesCount == 0) "Разбор ошибок" else "Разбор ошибок · $mistakesCount",
        subtitle = if (mistakesCount == 0) {
            "Здесь появятся задания, в которых вы ошиблись"
        } else {
            "Верный ответ убирает задание из разбора"
        }
    )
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.ErrorContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "🔁 ${task.subject} · ${task.topic}" + (collectionTitle?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.Error,
                fontWeight = FontWeight.Bold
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
                    color = ExamontColor.OnSurfaceVariant
                )
            }
            if (onRepeat != null) {
                TextButton(
                    onClick = onRepeat,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Text("Повторить в сборнике →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RemindersCard(
    enabled: Boolean,
    testSent: Boolean,
    onToggle: (Boolean) -> Unit,
    onTest: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BobrsvetMascot(modifier = Modifier.size(46.dp), mood = MascotMood.HAPPY)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🔔 Напоминания",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Каждый день в 19:00 Бобрсвет напомнит позаниматься 5–10 минут",
                        style = MaterialTheme.typography.bodySmall,
                        color = ExamontColor.OnSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ExamontColor.Primary
                    )
                )
            }
            TextButton(
                onClick = onTest,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
            ) {
                Text(
                    text = if (testSent) "✅ Уведомление отправлено — проверьте шторку" else "Показать пример уведомления",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AchievementCard(achievement: Achievement) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.unlocked) ExamontColor.SuccessContainer else ExamontColor.Surface
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (achievement.unlocked) Color.White else ExamontColor.SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (achievement.unlocked) achievement.icon else "🔒", fontSize = 21.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (achievement.unlocked) ExamontColor.Success else ExamontColor.OnSurfaceVariant
                )
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExamontColor.OnSurfaceVariant
                )
            }
            Text(
                text = if (achievement.unlocked) "Получено" else "Закрыто",
                style = MaterialTheme.typography.labelSmall,
                color = if (achievement.unlocked) ExamontColor.Success else ExamontColor.OnSurfaceVariant,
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
    ),
    Achievement(
        icon = "⚡",
        title = "Блиц-мастер",
        description = "Ответить верно на все ${GameRules.BLITZ_QUESTIONS} вопросов блица",
        unlocked = p.bestBlitzScore >= GameRules.BLITZ_QUESTIONS
    ),
    Achievement(
        icon = "🎲",
        title = "Джокер",
        description = "Решить 10 случайных заданий",
        unlocked = p.randomSolved >= 10
    )
)
