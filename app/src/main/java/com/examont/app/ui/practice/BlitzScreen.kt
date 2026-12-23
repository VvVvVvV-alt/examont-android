package com.examont.app.ui.practice

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.AnimatedAppear
import com.examont.app.ui.common.AnswerOption
import com.examont.app.ui.common.BobrsvetMascot
import com.examont.app.ui.common.MascotBubble
import com.examont.app.ui.common.MascotMood
import com.examont.app.ui.common.OptionState
import com.examont.app.ui.common.optionLetter
import com.examont.core.game.GameProgress
import com.examont.core.game.GameRules
import kotlinx.coroutines.delay
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlitzScreen(
    onBack: () -> Unit,
    viewModel: BlitzViewModel = hiltViewModel()
) {
    val ui by viewModel.ui.collectAsState()
    val progress by viewModel.progress.collectAsState()

    // Таймер на текущий вопрос: 15 секунд, обновление каждые 50 мс.
    var timeLeft by remember(ui.index, ui.finished) { mutableFloatStateOf(1f) }
    val lastAnswer = ui.lastAnswer

    LaunchedEffect(ui.index, lastAnswer, ui.finished) {
        if (ui.finished || lastAnswer != null) return@LaunchedEffect
        val totalMs = GameRules.BLITZ_SECONDS * 1000L
        val startedAt = System.currentTimeMillis()
        while (true) {
            val elapsed = System.currentTimeMillis() - startedAt
            val left = (1f - elapsed.toFloat() / totalMs).coerceAtLeast(0f)
            timeLeft = left
            if (left <= 0f) {
                viewModel.timeout()
                break
            }
            delay(50)
        }
    }

    // Автопереход после ответа или таймаута.
    LaunchedEffect(ui.index, lastAnswer, ui.finished) {
        if (lastAnswer != null && !ui.finished) {
            delay(1800)
            viewModel.next()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "⚡ Блиц-опрос",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${GameRules.BLITZ_QUESTIONS} вопросов · ${GameRules.BLITZ_SECONDS} секунд на раздумье",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val currentTask = ui.currentTask
            if (ui.finished) {
                BlitzResult(
                    ui = ui,
                    progress = progress,
                    onRestart = viewModel::restart,
                    onBack = onBack
                )
            } else if (currentTask != null) {
                BlitzQuestion(
                    ui = ui,
                    timeLeft = timeLeft,
                    onSelectVariant = { id ->
                        viewModel.selectVariant(id)
                        viewModel.submit()
                    },
                    onNext = viewModel::next
                )
            } else {
                Text(
                    text = "Не удалось загрузить вопросы. Попробуйте ещё раз.",
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }
}

@Composable
private fun BlitzQuestion(
    ui: BlitzUiState,
    timeLeft: Float,
    onSelectVariant: (String) -> Unit,
    onNext: () -> Unit
) {
    val lastAnswer = ui.lastAnswer
    val timerColor by animateColorAsState(
        targetValue = when {
            timeLeft > 0.5f -> ExamontColor.Success
            timeLeft > 0.25f -> ExamontColor.Secondary
            else -> ExamontColor.Error
        },
        animationSpec = tween(200),
        label = "blitzTimerColor"
    )
    val secondsLeft = ceil(timeLeft * GameRules.BLITZ_SECONDS).toInt().coerceIn(0, GameRules.BLITZ_SECONDS)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Вопрос ${ui.index + 1} из ${ui.total}",
                style = MaterialTheme.typography.labelLarge,
                color = ExamontColor.Primary,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BlitzChip(text = "✓ ${ui.correctCount}", bg = ExamontColor.SuccessContainer, fg = ExamontColor.Success)
                BlitzChip(text = "+${ui.xpEarned} XP", bg = ExamontColor.SecondaryContainer, fg = ExamontColor.SecondaryDark)
            }
        }

        // Таймер: полоса + крупные секунды.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinearProgressIndicator(
                progress = { timeLeft.coerceIn(0f, 1f) },
                modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = timerColor,
                trackColor = ExamontColor.SurfaceVariant
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(timerColor.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$secondsLeft с",
                    style = MaterialTheme.typography.titleMedium,
                    color = timerColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedContent(
            targetState = ui.index,
            transitionSpec = {
                (slideInHorizontally(tween(260)) { it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(200)) { -it / 3 } + fadeOut(tween(140)))
            },
            label = "blitzQuestion"
        ) { idx ->
            val task = ui.tasks.getOrNull(idx) ?: return@AnimatedContent
            val feedback = if (lastAnswer != null && lastAnswer.task.id == task.id) lastAnswer else null
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚡ БЛИЦ · ${task.subject} · ${task.topic}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ExamontColor.Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = task.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ExamontColor.OnSurface
                        )
                        Text(
                            text = "Источник: ${task.source} (${task.license})",
                            style = MaterialTheme.typography.labelSmall,
                            color = ExamontColor.OnSurfaceVariant
                        )
                    }
                }

                task.variants.forEachIndexed { index, variant ->
                    val state = when {
                        feedback == null -> OptionState.IDLE
                        variant.id == task.correctVariantId -> OptionState.CORRECT
                        variant.id == feedback.selectedVariantId -> OptionState.WRONG
                        else -> OptionState.IDLE
                    }
                    AnswerOption(
                        letter = optionLetter(index),
                        text = variant.text,
                        selected = feedback?.selectedVariantId == variant.id ||
                            (feedback == null && ui.selectedVariantId == variant.id),
                        state = state,
                        enabled = feedback == null,
                        onClick = { onSelectVariant(variant.id) }
                    )
                }

                if (feedback != null) {
                    BlitzFeedback(feedback = feedback, onNext = onNext)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BobrsvetMascot(modifier = Modifier.size(54.dp), mood = MascotMood.THINKING)
                        Text(
                            text = "  Выберите ответ — проверка сразу!",
                            style = MaterialTheme.typography.labelMedium,
                            color = ExamontColor.OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlitzFeedback(feedback: BlitzAnswer, onNext: () -> Unit) {
    val outcome = feedback.outcome
    val correctText = feedback.task.variants.firstOrNull { it.id == feedback.task.correctVariantId }?.text
    val container = if (outcome.isCorrect) ExamontColor.SuccessContainer else ExamontColor.ErrorContainer
    val accent = if (outcome.isCorrect) ExamontColor.Success else ExamontColor.Error
    AnimatedAppear(delayMillis = 20) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = container)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when {
                            feedback.timedOut -> "⏰ Время вышло! +${outcome.totalXp} XP за старание"
                            outcome.isCorrect -> "✓ Верно! +${outcome.totalXp} XP"
                            else -> "✕ Неверно · +${outcome.totalXp} XP за старание"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (!outcome.isCorrect && correctText != null) {
                        Text(
                            text = "Правильный ответ: $correctText",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    feedback.task.explanation?.let { explanation ->
                        Text(
                            text = explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = ExamontColor.OnSurface
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (outcome.isCorrect) "Так держать! Следующий вопрос…" else "Запомнили? Следующий вопрос…",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExamontColor.OnSurfaceVariant
                )
                TextButton(onClick = onNext) {
                    Text(text = "Далее →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BlitzChip(text: String, bg: Color, fg: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun BlitzResult(
    ui: BlitzUiState,
    progress: GameProgress,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    val mood = if (ui.accuracyPercent >= 60) MascotMood.CELEBRATING else MascotMood.HAPPY
    val phrase = when {
        ui.correctCount == ui.total -> "Идеально! ${ui.total} из ${ui.total} — ты машина! 🎉"
        ui.accuracyPercent >= 70 -> "Отличный блиц! Так держать!"
        ui.accuracyPercent >= 40 -> "Неплохо! Ещё немного тренировки — и будет огонь."
        else -> "Не сдавайся: ошибки попали в разбор, повтори их — и всё получится!"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(listOf(ExamontColor.PrimaryContainer, ExamontColor.Surface))
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BobrsvetMascot(modifier = Modifier.size(150.dp), mood = mood)
                MascotBubble(text = phrase, alignEnd = true)
            }
        }

        AnimatedAppear(delayMillis = 80) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Блиц завершён!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${ui.correctCount} из ${ui.total}",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ExamontColor.Primary
                )
                Text(
                    text = "Точность: ${ui.accuracyPercent}%",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ExamontColor.OnSurfaceVariant
                )
            }
        }

        AnimatedAppear(delayMillis = 160) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultStat("⚡ Заработано", "+${ui.xpEarned} XP", Modifier.weight(1f))
                ResultStat(
                    "🏆 Лучший блиц",
                    "${progress.bestBlitzScore}/${GameRules.BLITZ_QUESTIONS}",
                    Modifier.weight(1f)
                )
            }
        }
        AnimatedAppear(delayMillis = 220) {
            Text(
                text = if (progress.mistakeTaskIds.isEmpty()) {
                    "Ошибок в разборе нет — чисто! Запусков блица: ${progress.blitzRuns}"
                } else {
                    "Задания с ошибками добавлены в «Разбор ошибок» (${progress.mistakeTaskIds.size}). Запусков блица: ${progress.blitzRuns}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.OnSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ExamontColor.Primary,
                contentColor = Color.White
            )
        ) {
            Text(text = "Ещё раз ⚡", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "На главную")
        }
    }
}

@Composable
private fun ResultStat(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
        }
    }
}
