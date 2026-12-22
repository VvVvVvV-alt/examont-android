package com.examont.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.R
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.RewardedAdDialog
import com.examont.core.game.AccessState
import com.examont.core.game.CollectionProgress
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import com.examont.core.model.TaskCollection

@Composable
fun HomeScreen(
    onOpenCollection: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSubscription: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val progress by homeViewModel.progress.collectAsState()
    val message by homeViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAd by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        homeViewModel.refresh()
    }
    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            homeViewModel.consumeMessage()
        }
    }

    if (showAd) {
        RewardedAdDialog(
            onClose = { showAd = false },
            onReward = {
                showAd = false
                homeViewModel.grantAdReward()
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HomeHeader(onOpenProfile = onOpenProfile) }
            item { StatsRow(progress = progress) }
            item { DailyGoalCard(progress = progress) }
            if (progress.mistakeTaskIds.isNotEmpty()) {
                item {
                    MistakesCard(
                        count = progress.mistakeTaskIds.size,
                        onClick = onOpenProfile
                    )
                }
            }
            item { DailyLimitCard(progress = progress) }
            item {
                DailyBonusCard(
                    progress = progress,
                    onClaim = { homeViewModel.claimDailyBonus() }
                )
            }
            item {
                AdCard(
                    progress = progress,
                    onWatch = { showAd = true }
                )
            }
            item {
                Text(
                    text = "Сборники",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(homeViewModel.collections, key = { it.id }) { collection ->
                val cp = progress.collections[collection.id] ?: CollectionProgress()
                val access = com.examont.core.game.GameEngine.accessFor(progress, collection.id)
                CollectionCard(
                    collection = collection,
                    cp = cp,
                    access = access,
                    onClick = { onOpenCollection(collection.id) }
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.weight(1f)
                    ) { Text("Профиль и достижения") }
                    TextButton(
                        onClick = onOpenSubscription,
                        modifier = Modifier.weight(1f)
                    ) { Text("Подписка Pro") }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(onOpenProfile: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_bobrsvet),
            contentDescription = "Бобрсвет",
            modifier = Modifier.size(52.dp)
        )
        Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp)
        ) {
            Text(text = "Добрый день!", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Сборники ЕГЭ и ОГЭ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onOpenProfile) { Text("Профиль") }
    }
}

@Composable
private fun StatsRow(progress: GameProgress) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            value = "${progress.xp}",
            label = "XP · ур. ${progress.level}",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            value = "${progress.streak} дн.",
            label = "Серия",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            value = "${progress.daily.tasksSolvedToday}/${GameRules.DAILY_GOAL_TASKS}",
            label = "Сегодня",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyGoalCard(progress: GameProgress) {
    val solved = progress.daily.tasksSolvedToday
    val fraction = (solved.toFloat() / GameRules.DAILY_GOAL_TASKS).coerceIn(0f, 1f)
    Card(
        colors = CardDefaults.cardColors(containerColor = ExamontColor.PrimaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Цель дня", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$solved из ${GameRules.DAILY_GOAL_TASKS} заданий",
                    style = MaterialTheme.typography.labelLarge,
                    color = ExamontColor.Primary
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = ExamontColor.Primary,
                trackColor = Color.White
            )
            Text(
                text = if (progress.daily.dailyGoalRewarded) {
                    "Цель выполнена! +${GameRules.DAILY_GOAL_BONUS_XP} XP уже начислено 🎉"
                } else {
                    "Решите ${GameRules.DAILY_GOAL_TASKS} заданий за день и получите +${GameRules.DAILY_GOAL_BONUS_XP} XP"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MistakesCard(count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.ErrorContainer)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "🔁", fontSize = 24.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Разбор ошибок · $count",
                    style = MaterialTheme.typography.titleMedium,
                    color = ExamontColor.Error
                )
                Text(
                    text = "Повторите задания, где ошиблись, — с правильным ответом и объяснением",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "→",
                style = MaterialTheme.typography.titleLarge,
                color = ExamontColor.Error
            )
        }
    }
}

@Composable
private fun DailyLimitCard(progress: GameProgress) {
    val d = progress.daily
    val freeLeft = (GameRules.FREE_COLLECTIONS_PER_DAY - d.freeCollectionsUsed).coerceAtLeast(0)
    Card(colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Дневной лимит сборников", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Бесплатно сегодня: ${d.freeCollectionsUsed} из ${GameRules.FREE_COLLECTIONS_PER_DAY} сборников" +
                    if (freeLeft > 0) " · осталось $freeLeft" else " · лимит исчерпан",
                style = MaterialTheme.typography.bodyMedium
            )
            if (d.bonusPasses > 0) {
                Text(
                    text = "🎁 Бонусных пропусков в сборник: ${d.bonusPasses}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExamontColor.Primary
                )
            }
            if (d.bonusTasks > 0) {
                Text(
                    text = "📺 Бонусных заданий за рекламу: ${d.bonusTasks}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExamontColor.SecondaryDark
                )
            }
            if (freeLeft == 0 && d.bonusPasses == 0 && d.bonusTasks == 0) {
                Text(
                    text = "Смотрите рекламу или заберите ежедневный бонус, чтобы продолжить",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExamontColor.Error
                )
            }
        }
    }
}

@Composable
private fun DailyBonusCard(progress: GameProgress, onClaim: () -> Unit) {
    val claimed = progress.daily.bonusClaimed
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (claimed) ExamontColor.SurfaceVariant else ExamontColor.SecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = if (claimed) "✅" else "🎁", fontSize = 28.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (claimed) "Ежедневный бонус получен" else "Ежедневный бонус",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (claimed) {
                            "+${GameRules.DAILY_BONUS_XP} XP и пропуск в сборник уже ваши. Возвращайтесь завтра!"
                        } else {
                            "+${GameRules.DAILY_BONUS_XP} XP и пропуск в сборник — итого 2–3 сборника в день"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!claimed) {
                Button(
                    onClick = onClaim,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExamontColor.Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Забрать бонус: +${GameRules.DAILY_BONUS_XP} XP и пропуск",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdCard(progress: GameProgress, onWatch: () -> Unit) {
    val adsLeft = (GameRules.MAX_ADS_PER_DAY - progress.daily.adsWatchedToday).coerceAtLeast(0)
    Card(colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "📺", fontSize = 26.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Нужно больше заданий?", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Посмотрите рекламу и получите +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onWatch,
                enabled = adsLeft > 0,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamontColor.Secondary,
                    contentColor = ExamontColor.OnSecondary,
                    disabledContainerColor = ExamontColor.SurfaceVariant,
                    disabledContentColor = ExamontColor.OnSurfaceVariant
                )
            ) {
                Text(
                    text = if (adsLeft > 0) {
                        "Смотреть рекламу · осталось $adsLeft из ${GameRules.MAX_ADS_PER_DAY}"
                    } else {
                        "Реклама на сегодня недоступна"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun CollectionCard(
    collection: TaskCollection,
    cp: CollectionProgress,
    access: AccessState,
    onClick: () -> Unit
) {
    val locked = access is AccessState.Locked && !cp.finished
    val fraction = if (collection.size == 0) 0f else cp.nextIndex.toFloat() / collection.size
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = if (locked) 0.dp else 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (locked) ExamontColor.SurfaceVariant else ExamontColor.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ExamontColor.PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = collection.icon, fontSize = 22.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = collection.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${collection.subject} · ${collection.exam} · ${collection.size} заданий",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (cp.nextIndex > 0 || cp.finished) {
                    Text(
                        text = "Пройдено ${cp.nextIndex} из ${collection.size} · верно ${cp.correct}, ошибок ${cp.wrong}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Text(
                        text = collection.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
                StatusBadge(cp = cp, access = access)
            }
            if (cp.nextIndex > 0 || cp.finished) {
                LinearProgressIndicator(
                    progress = { fraction.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = if (cp.finished) ExamontColor.Success else ExamontColor.Primary,
                    trackColor = ExamontColor.SurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(cp: CollectionProgress, access: AccessState) {
    val (text, bg, fg) = when {
        cp.finished -> Triple("Пройден ✓", ExamontColor.SuccessContainer, ExamontColor.Success)
        access is AccessState.Locked -> Triple("🔒 Закрыт", ExamontColor.ErrorContainer, ExamontColor.Error)
        cp.nextIndex > 0 -> Triple("Продолжить", ExamontColor.PrimaryContainer, ExamontColor.Primary)
        access is AccessState.WillUseBonusPass -> Triple("По пропуску", ExamontColor.SecondaryContainer, ExamontColor.SecondaryDark)
        access is AccessState.WillUseBonusTasks -> Triple("За рекламу", ExamontColor.SecondaryContainer, ExamontColor.SecondaryDark)
        else -> Triple("Начать", ExamontColor.SecondaryContainer, ExamontColor.SecondaryDark)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}
