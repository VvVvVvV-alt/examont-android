package com.examont.app.ui.collection

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.AnimatedAppear
import com.examont.app.ui.common.AnswerOption
import com.examont.app.ui.common.BobrsvetMascot
import com.examont.app.ui.common.ErrorScreen
import com.examont.app.ui.common.MascotMood
import com.examont.app.ui.common.OptionState
import com.examont.app.ui.common.RewardedAdDialog
import com.examont.app.ui.common.findActivity
import com.examont.app.ui.common.optionLetter
import com.examont.app.ui.task.HintUiState
import com.examont.core.game.AccessState
import com.examont.core.game.CollectionProgress
import com.examont.core.game.GameRules
import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.model.Variant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    collectionId: String,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    viewModel: CollectionViewModel = hiltViewModel()
) {
    LaunchedEffect(collectionId) {
        viewModel.bind(collectionId)
    }

    val ui by viewModel.ui.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAd by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.consumeMessage()
        }
    }

    if (showAd) {
        RewardedAdDialog(
            onClose = { showAd = false },
            onReward = {
                showAd = false
                viewModel.grantAdReward()
            }
        )
    }

    val onWatchAd: () -> Unit = {
        val act = activity
        if (act != null) {
            viewModel.showRewardedAd(act) { showAd = true }
        } else {
            showAd = true
        }
    }

    val collection = viewModel.collection()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (collection != null) {
                        Column {
                            Text(
                                text = collection.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1
                            )
                            Text(
                                text = "${collection.subject} · ${collection.exam} · ${collection.size} заданий",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(text = "Сборник", style = MaterialTheme.typography.titleMedium)
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Назад") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (collection == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                ErrorScreen(message = "Сборник не найден") { onBack() }
            }
            return@Scaffold
        }

        val cp = progress.collections[collection.id] ?: CollectionProgress()
        val access = com.examont.core.game.GameEngine.accessFor(progress, collection.id)
        val currentTask = collection.tasks.getOrNull(ui.currentIndex)
        val checked = ui.checked
        val daily = progress.daily

        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                checked != null && currentTask != null -> TaskContent(
                    collection = collection,
                    cp = cp,
                    ui = ui,
                    access = access,
                    currentTask = currentTask,
                    checked = checked,
                    onSelectVariant = viewModel::selectVariant,
                    onCheck = viewModel::checkAnswer,
                    onHint = viewModel::requestHint,
                    onNext = viewModel::nextTask
                )
                cp.finished -> CompletionContent(
                    collection = collection,
                    cp = cp,
                    onGoHome = onGoHome
                )
                access is AccessState.Locked -> PaywallContent(
                    daily = daily,
                    onClaimBonus = viewModel::claimDailyBonus,
                    onWatchAd = onWatchAd,
                    onGoHome = onGoHome
                )
                currentTask != null -> TaskContent(
                    collection = collection,
                    cp = cp,
                    ui = ui,
                    access = access,
                    currentTask = currentTask,
                    checked = null,
                    onSelectVariant = viewModel::selectVariant,
                    onCheck = viewModel::checkAnswer,
                    onHint = viewModel::requestHint,
                    onNext = viewModel::nextTask
                )
                else -> ErrorScreen(message = "Задание не найдено") { onBack() }
            }
        }
    }
}

@Composable
private fun TaskContent(
    collection: TaskCollection,
    cp: CollectionProgress,
    ui: CollectionUiState,
    access: AccessState,
    currentTask: Task,
    checked: CheckedAnswer?,
    onSelectVariant: (String) -> Unit,
    onCheck: () -> Unit,
    onHint: () -> Unit,
    onNext: () -> Unit
) {
    val answeredCount = ui.currentIndex + if (checked != null) 1 else 0
    val fraction by animateFloatAsState(
        targetValue = (answeredCount.toFloat() / collection.size).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "collectionTaskProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Задание ${ui.currentIndex + 1} из ${collection.size}",
                style = MaterialTheme.typography.labelLarge,
                color = ExamontColor.Primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Верно: ${cp.correct} · Ошибок: ${cp.wrong}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
            color = ExamontColor.Primary,
            trackColor = ExamontColor.SurfaceVariant
        )

        if (checked == null) {
            AccessNote(access = access)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(ExamontColor.Primary, Color(0xFF7B6CFF)))
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${currentTask.subject} · ${currentTask.topic} · ${currentTask.year}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentTask.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ExamontColor.OnSurface
                    )
                    Text(
                        text = "Источник: ${currentTask.source} (${currentTask.license})",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExamontColor.OnSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = "Выберите ответ:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        currentTask.variants.forEachIndexed { index, variant ->
            val state = when {
                checked == null -> OptionState.IDLE
                variant.id == checked.task.correctVariantId -> OptionState.CORRECT
                variant.id == ui.selectedVariantId -> OptionState.WRONG
                else -> OptionState.IDLE
            }
            AnswerOption(
                letter = optionLetter(index),
                text = variant.text,
                selected = ui.selectedVariantId == variant.id,
                state = state,
                enabled = checked == null,
                onClick = { onSelectVariant(variant.id) }
            )
        }

        if (checked == null) {
            Button(
                onClick = onCheck,
                enabled = ui.selectedVariantId != null,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamontColor.Primary,
                    contentColor = Color.White,
                    disabledContainerColor = ExamontColor.SurfaceVariant,
                    disabledContentColor = ExamontColor.OnSurfaceVariant
                )
            ) {
                Text(text = "Проверить", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onHint,
                enabled = ui.hint !is HintUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamontColor.Secondary,
                    contentColor = ExamontColor.OnSecondary,
                    disabledContainerColor = ExamontColor.SecondaryContainer,
                    disabledContentColor = ExamontColor.SecondaryDark
                )
            ) {
                Text(
                    text = if (ui.hint is HintUiState.Loading) "Формирую подсказку…" else "Не понял · подсказка",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HintSection(hint = ui.hint)

        if (checked != null) {
            AnimatedAppear(delayMillis = 30) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ResultCard(checked = checked)
                    Button(
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExamontColor.Primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (checked.outcome.finishedCollection) "Завершить сборник 🎉" else "Далее →",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccessNote(access: AccessState) {
    val text = when (access) {
        is AccessState.WillUseFree ->
            "Бесплатный сборник · после начала останется ${access.freeLeftAfter} из ${GameRules.FREE_COLLECTIONS_PER_DAY} на сегодня"
        is AccessState.WillUseBonusPass ->
            "Используется бонусный пропуск · останется ${access.passesLeftAfter}"
        is AccessState.WillUseBonusTasks ->
            "Задание за рекламу · осталось бонусных заданий: ${access.bonusTasks}"
        AccessState.AlreadyOpen -> return
        AccessState.Locked -> return
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun HintSection(hint: HintUiState) {
    when (hint) {
        HintUiState.Idle -> Unit
        HintUiState.Loading -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text(
                    text = "Бобрсвет готовит подсказку…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        is HintUiState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ExamontColor.SecondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Подсказка · без готового ответа",
                        style = MaterialTheme.typography.labelLarge,
                        color = ExamontColor.SecondaryDark,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = hint.hint.text,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Источник: ${hint.hint.source}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        is HintUiState.LimitExceeded -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ExamontColor.ErrorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Лимит подсказок исчерпан (${hint.used}/${hint.limit})",
                        style = MaterialTheme.typography.titleMedium,
                        color = ExamontColor.Error
                    )
                    Text(
                        text = "Подсказки обновятся завтра.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        is HintUiState.Error -> {
            Text(
                text = hint.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun ResultCard(checked: CheckedAnswer) {
    val outcome = checked.outcome
    val task = checked.task
    val correctText = task.variants.firstOrNull { it.id == task.correctVariantId }?.text
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (outcome.isCorrect) ExamontColor.SuccessContainer else ExamontColor.ErrorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (outcome.isCorrect) "Верно! +${outcome.totalXp} XP" else "Неверно · +${outcome.totalXp} XP за старание",
                style = MaterialTheme.typography.titleMedium,
                color = if (outcome.isCorrect) ExamontColor.Success else ExamontColor.Error,
                fontWeight = FontWeight.SemiBold
            )
            if (!outcome.isCorrect && correctText != null) {
                Text(
                    text = "Правильный ответ: $correctText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            task.explanation?.let { explanation ->
                Text(text = explanation, style = MaterialTheme.typography.bodyMedium)
            }
            val parts = buildList {
                add("база +${outcome.baseXp}")
                if (outcome.comboBonus > 0) add("серия ×${outcome.combo} +${outcome.comboBonus}")
                if (outcome.completionBonus > 0) add("сборник пройден +${outcome.completionBonus}")
                if (outcome.goalBonus > 0) add("цель дня +${outcome.goalBonus}")
            }
            Text(
                text = "XP: ${parts.joinToString(" · ")}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (outcome.isCorrect && outcome.combo >= 2) {
                Text(
                    text = "🔥 Серия верных ответов: ${outcome.combo}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ExamontColor.SecondaryDark
                )
            }
            if (outcome.levelUp) {
                Text(
                    text = "🎉 Новый уровень: ${outcome.newLevel}!",
                    style = MaterialTheme.typography.labelLarge,
                    color = ExamontColor.Primary
                )
            }
        }
    }
}

@Composable
private fun PaywallContent(
    daily: com.examont.core.game.DailyState,
    onClaimBonus: () -> Unit,
    onWatchAd: () -> Unit,
    onGoHome: () -> Unit
) {
    val adsLeft = (GameRules.MAX_ADS_PER_DAY - daily.adsWatchedToday).coerceAtLeast(0)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BobrsvetMascot(modifier = Modifier.size(132.dp), mood = MascotMood.THINKING)
        Text(
            text = "Бесплатные сборники на сегодня закончились",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Вы уже открыли ${daily.freeCollectionsUsed} из ${GameRules.FREE_COLLECTIONS_PER_DAY} бесплатных сборников. " +
                "Можно посмотреть рекламу и получить +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий " +
                "или воспользоваться бонусом.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (daily.bonusTasks > 0) {
            Text(
                text = "📺 У вас есть бонусные задания: ${daily.bonusTasks}",
                style = MaterialTheme.typography.labelLarge,
                color = ExamontColor.SecondaryDark
            )
        }
        if (!daily.bonusClaimed) {
            Button(
                onClick = onClaimBonus,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamontColor.Secondary,
                    contentColor = ExamontColor.OnSecondary
                )
            ) {
                Text(
                    text = "🎁 Забрать бонус: +${GameRules.DAILY_BONUS_XP} XP и пропуск в сборник",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Button(
            onClick = onWatchAd,
            enabled = adsLeft > 0,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ExamontColor.Primary,
                contentColor = Color.White,
                disabledContainerColor = ExamontColor.SurfaceVariant,
                disabledContentColor = ExamontColor.OnSurfaceVariant
            )
        ) {
            Text(
                text = if (adsLeft > 0) {
                    "📺 Смотреть рекламу: +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий (осталось $adsLeft)"
                } else {
                    "Реклама на сегодня недоступна"
                },
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
        if (adsLeft == 0) {
            Text(
                text = "Лимит рекламы на сегодня исчерпан — возвращайтесь завтра.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        TextButton(onClick = onGoHome) {
            Text("← Вернуться к сборникам")
        }
    }
}

@Composable
private fun CompletionContent(
    collection: TaskCollection,
    cp: CollectionProgress,
    onGoHome: () -> Unit
) {
    val total = cp.correct + cp.wrong
    val accuracy = if (total == 0) 0 else cp.correct * 100 / total
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BobrsvetMascot(modifier = Modifier.size(146.dp), mood = MascotMood.CELEBRATING)
        Text(
            text = "Сборник пройден!",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = collection.title,
            style = MaterialTheme.typography.titleMedium,
            color = ExamontColor.Primary,
            textAlign = TextAlign.Center
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${cp.correct} верных · ${cp.wrong} ошибок",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Точность: $accuracy%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Бонус за завершение: +${GameRules.COLLECTION_BONUS_XP} XP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExamontColor.Success,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Заданий в сборнике: ${collection.size} · ${collection.subject} · ${collection.exam}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (cp.wrong > 0) {
            Text(
                text = "Задания с ошибками добавились в «Разбор ошибок» — загляните в профиль, чтобы повторить их.",
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.OnSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onGoHome,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ExamontColor.Primary,
                contentColor = Color.White
            )
        ) {
            Text(text = "К другим сборникам", fontWeight = FontWeight.Bold)
        }
    }
}
