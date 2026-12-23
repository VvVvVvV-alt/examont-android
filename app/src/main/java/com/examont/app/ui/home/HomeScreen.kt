package com.examont.app.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.AnimatedAppear
import com.examont.app.ui.common.BobrsvetMascot
import com.examont.app.ui.common.MascotBubble
import com.examont.app.ui.common.MascotMood
import com.examont.app.ui.common.MascotPhrases
import com.examont.app.ui.common.MascotTips
import com.examont.app.ui.common.RewardedAdDialog
import com.examont.app.ui.common.SectionTitle
import com.examont.app.ui.common.bounceClick
import com.examont.app.ui.common.findActivity
import com.examont.core.game.AccessState
import com.examont.core.game.CollectionProgress
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import com.examont.core.model.TaskCollection
import java.time.LocalDate
import kotlin.random.Random

/**
 * Главная экран 1.3.0: живой Бобрсвет, быстрые режимы «Случайное задание» и «Блиц-опрос»,
 * цель дня, энергия на сегодня (лимиты, бонус, реклама) и сборники.
 */
@Composable
fun HomeScreen(
    onOpenCollection: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenRandom: () -> Unit,
    onOpenBlitz: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val progress by homeViewModel.progress.collectAsState()
    val message by homeViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDemoAd by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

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

    if (showDemoAd) {
        RewardedAdDialog(
            onClose = { showDemoAd = false },
            onReward = {
                showDemoAd = false
                homeViewModel.grantAdReward()
            }
        )
    }

    val onWatchAd: () -> Unit = {
        val act = activity
        if (act != null) {
            homeViewModel.showRewardedAd(act) { showDemoAd = true }
        } else {
            showDemoAd = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AnimatedAppear {
                    HomeHero(progress = progress, onOpenProfile = onOpenProfile)
                }
            }
            item {
                AnimatedAppear(delayMillis = 70) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = "🎲",
                            title = "Случайное задание",
                            subtitle = "Любой предмет\nбез лимитов",
                            gradient = listOf(Color(0xFF5B4AEC), Color(0xFF8E7BFF)),
                            modifier = Modifier.weight(1f),
                            onClick = onOpenRandom
                        )
                        QuickActionCard(
                            icon = "⚡",
                            title = "Блиц-опрос",
                            subtitle = "${GameRules.BLITZ_SECONDS} секунд\nна вопрос",
                            gradient = listOf(Color(0xFFF6A700), Color(0xFFFF7A45)),
                            modifier = Modifier.weight(1f),
                            onClick = onOpenBlitz
                        )
                    }
                }
            }
            if (progress.mistakeTaskIds.isNotEmpty()) {
                item {
                    AnimatedAppear(delayMillis = 120) {
                        MistakesCard(
                            count = progress.mistakeTaskIds.size,
                            onClick = onOpenProfile
                        )
                    }
                }
            }
            item {
                AnimatedAppear(delayMillis = 140) {
                    TipOfTheDayCard()
                }
            }
            item {
                AnimatedAppear(delayMillis = 170) {
                    DailyGoalCard(progress = progress)
                }
            }
            item {
                AnimatedAppear(delayMillis = 200) {
                    EnergyCard(
                        progress = progress,
                        onClaimBonus = { homeViewModel.claimDailyBonus() },
                        onWatchAd = onWatchAd
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(2.dp))
                SectionTitle(
                    title = "Сборники",
                    subtitle = "${homeViewModel.collections.size} сборника · ${homeViewModel.collections.sumOf { it.size }} заданий"
                )
            }
            itemsIndexed(homeViewModel.collections, key = { _, c -> c.id }) { index, collection ->
                val cp = progress.collections[collection.id] ?: CollectionProgress()
                val access = com.examont.core.game.GameEngine.accessFor(progress, collection.id)
                AnimatedAppear(delayMillis = 60 + index * 45) {
                    CollectionCard(
                        collection = collection,
                        cp = cp,
                        access = access,
                        onClick = { onOpenCollection(collection.id) }
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("👤 Профиль") }
                }
            }
        }
    }
}

@Composable
private fun HomeHero(progress: GameProgress, onOpenProfile: () -> Unit) {
    var phraseIndex by remember { mutableIntStateOf(Random.nextInt(MascotPhrases.size)) }
    val xpFraction by animateFloatAsState(
        targetValue = (progress.xpInLevel.toFloat() / GameRules.XP_PER_LEVEL).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "heroXp"
    )
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF4B3AE0), Color(0xFF6C56FF), Color(0xFF9A86FF))
                )
            )
    ) {
        // Декоративные круги на фоне.
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.95f, size.height * 0.1f)
            )
            drawCircle(
                color = ExamontColor.Secondary.copy(alpha = 0.16f),
                radius = size.minDimension * 0.3f,
                center = Offset(size.width * 0.08f, size.height * 0.95f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "БОБРТЕСТ · ЕГЭ И ОГЭ",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.82f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f))
                        .bounceClick(pressedScale = 0.95f, onClick = onOpenProfile)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Профиль →",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Привет! 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    MascotBubble(text = MascotPhrases[phraseIndex % MascotPhrases.size])
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroChip(text = "🔥 ${progress.streak} дн.")
                        HeroChip(text = "⚡ ${progress.xp} XP")
                    }
                }
                BobrsvetMascot(
                    modifier = Modifier.size(118.dp),
                    mood = MascotMood.WAVING,
                    onClick = { phraseIndex = (phraseIndex + 1) % MascotPhrases.size }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Уровень ${progress.level}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${progress.xpInLevel} / ${GameRules.XP_PER_LEVEL} XP до следующего",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                LinearProgressIndicator(
                    progress = { xpFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = ExamontColor.Secondary,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
            }
        }
    }
}

@Composable
private fun HeroChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun QuickActionCard(
    icon: String,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(146.dp)
            .bounceClick(pressedScale = 0.95f, onClick = onClick)
            .clip(shape)
            .background(Brush.linearGradient(gradient))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.98f, size.height * 0.02f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.1f, size.height * 1.02f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = icon, fontSize = 26.sp, lineHeight = 30.sp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 19.sp
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun MistakesCard(count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressedScale = 0.97f, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.ErrorContainer)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🔁", fontSize = 22.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Разбор ошибок · $count",
                    style = MaterialTheme.typography.titleMedium,
                    color = ExamontColor.Error,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Повторите задания, где ошиблись, — с правильным ответом и объяснением",
                    style = MaterialTheme.typography.bodySmall,
                    color = ExamontColor.OnSurfaceVariant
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
private fun TipOfTheDayCard() {
    val tip = remember {
        MascotTips[(LocalDate.now().dayOfYear - 1).mod(MascotTips.size)]
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BobrsvetMascot(modifier = Modifier.size(54.dp), mood = MascotMood.HAPPY)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Совет дня от Бобрсвета",
                    style = MaterialTheme.typography.labelLarge,
                    color = ExamontColor.Primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExamontColor.OnSurface
                )
            }
        }
    }
}

@Composable
private fun DailyGoalCard(progress: GameProgress) {
    val solved = progress.daily.tasksSolvedToday
    val fraction by animateFloatAsState(
        targetValue = (solved.toFloat() / GameRules.DAILY_GOAL_TASKS).coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "dailyGoal"
    )
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.PrimaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (progress.daily.dailyGoalRewarded) "🎯 Цель дня выполнена!" else "🎯 Цель дня",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$solved из ${GameRules.DAILY_GOAL_TASKS} заданий",
                    style = MaterialTheme.typography.labelLarge,
                    color = ExamontColor.Primary,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (progress.daily.dailyGoalRewarded) ExamontColor.Success else ExamontColor.Primary,
                trackColor = Color.White
            )
            Text(
                text = if (progress.daily.dailyGoalRewarded) {
                    "Цель выполнена! +${GameRules.DAILY_GOAL_BONUS_XP} XP уже начислено. Можно решать дальше 💪"
                } else {
                    "Решите ${GameRules.DAILY_GOAL_TASKS} заданий за день (подойдут сборники, случайные задания и блиц) и получите +${GameRules.DAILY_GOAL_BONUS_XP} XP"
                },
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun EnergyCard(
    progress: GameProgress,
    onClaimBonus: () -> Unit,
    onWatchAd: () -> Unit
) {
    val d = progress.daily
    val freeLeft = (GameRules.FREE_COLLECTIONS_PER_DAY - d.freeCollectionsUsed).coerceAtLeast(0)
    val adsLeft = (GameRules.MAX_ADS_PER_DAY - d.adsWatchedToday).coerceAtLeast(0)
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle(
                title = "Энергия на сегодня",
                subtitle = "Бесплатные сборники, бонус и реклама"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnergyCounter(icon = "📚", value = "$freeLeft/${GameRules.FREE_COLLECTIONS_PER_DAY}", label = "сборники", modifier = Modifier.weight(1f))
                EnergyCounter(icon = "🎁", value = "${d.bonusPasses}", label = "пропуска", modifier = Modifier.weight(1f))
                EnergyCounter(icon = "📺", value = "${d.bonusTasks}", label = "задания", modifier = Modifier.weight(1f))
            }
            if (freeLeft == 0 && d.bonusPasses == 0 && d.bonusTasks == 0) {
                Text(
                    text = "Бесплатные сборники закончились — заберите бонус или посмотрите рекламу, чтобы продолжить.",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExamontColor.Error
                )
            }

            // Ежедневный бонус.
            if (!d.bonusClaimed) {
                Button(
                    onClick = onClaimBonus,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExamontColor.Secondary,
                        contentColor = ExamontColor.OnSecondary
                    )
                ) {
                    Text(
                        text = "🎁 Забрать бонус: +${GameRules.DAILY_BONUS_XP} XP и пропуск в сборник",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "✅", fontSize = 18.sp)
                    Text(
                        text = "Ежедневный бонус получен. Возвращайтесь завтра!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExamontColor.OnSurfaceVariant
                    )
                }
            }

            // Rewarded-реклама.
            Button(
                onClick = onWatchAd,
                enabled = adsLeft > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamontColor.Primary,
                    contentColor = Color.White,
                    disabledContainerColor = ExamontColor.SurfaceVariant,
                    disabledContentColor = ExamontColor.OnSurfaceVariant
                )
            ) {
                Text(
                    text = if (adsLeft > 0) {
                        "📺 Смотреть рекламу: +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий"
                    } else {
                        "Реклама на сегодня недоступна"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (adsLeft > 0) {
                    "Роликов сегодня осталось: $adsLeft из ${GameRules.MAX_ADS_PER_DAY} · реклама Рекламной сети Яндекса, при недоступности — демо-макет"
                } else {
                    "Лимит рекламы на сегодня исчерпан — возвращайтесь завтра"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ExamontColor.OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun EnergyCounter(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ExamontColor.SurfaceVariant)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = icon, fontSize = 18.sp)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = ExamontColor.Primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ExamontColor.OnSurfaceVariant
        )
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
    val fraction by animateFloatAsState(
        targetValue = if (collection.size == 0) 0f else (cp.nextIndex.toFloat() / collection.size).coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "collectionProgress"
    )
    val gradient = when {
        collection.subject.startsWith("Матем") -> listOf(Color(0xFF5B4AEC), Color(0xFF8E7BFF))
        collection.subject.startsWith("Информ") -> listOf(Color(0xFF0EA5E9), Color(0xFF2563EB))
        collection.subject.startsWith("Русск") -> listOf(Color(0xFFF6A700), Color(0xFFFF7A45))
        else -> listOf(Color(0xFF10B981), Color(0xFF059669))
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressedScale = 0.975f, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (locked) 0.dp else 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (locked) ExamontColor.SurfaceVariant else ExamontColor.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(if (locked) listOf(Color(0xFFB9B3CC), Color(0xFF9E97B8)) else gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = collection.icon, fontSize = 25.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = collection.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${collection.subject} · ${collection.exam} · ${collection.size} заданий",
                        style = MaterialTheme.typography.labelMedium,
                        color = ExamontColor.OnSurfaceVariant
                    )
                }
                StatusBadge(cp = cp, access = access)
            }

            if (cp.nextIndex > 0 || cp.finished) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (cp.finished) ExamontColor.Success else ExamontColor.Primary,
                        trackColor = ExamontColor.SurfaceVariant
                    )
                    Text(
                        text = "Пройдено ${cp.nextIndex} из ${collection.size} · верно ${cp.correct} · ошибок ${cp.wrong}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExamontColor.OnSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = collection.description,
                    style = MaterialTheme.typography.labelMedium,
                    color = ExamontColor.OnSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}
