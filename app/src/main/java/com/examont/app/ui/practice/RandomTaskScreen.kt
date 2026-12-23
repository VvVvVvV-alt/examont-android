package com.examont.app.ui.practice

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.examont.core.game.PracticeOutcome
import com.examont.core.model.Task

/**
 * «Случайное задание»: нажал — получил случайное задание из любого сборника.
 * Без дневных лимитов; XP, серия, цель дня и разбор ошибок работают как в сборниках.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RandomTaskScreen(
    onBack: () -> Unit,
    viewModel: RandomTaskViewModel = hiltViewModel()
) {
    val ui by viewModel.ui.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val checked = ui.checked

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Случайное задание",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "🎲 Из любого сборника · без лимитов",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Живой маскот с репликой.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BobrsvetMascot(
                    modifier = Modifier.size(86.dp),
                    mood = when {
                        checked == null -> MascotMood.THINKING
                        checked.outcome.isCorrect -> MascotMood.CELEBRATING
                        else -> MascotMood.HAPPY
                    }
                )
                MascotBubble(
                    text = when {
                        checked == null -> "Проверь себя: одно случайное задание из любого сборника!"
                        checked.outcome.isCorrect -> "Верно! +${checked.outcome.totalXp} XP. Ещё одно?"
                        else -> "Не беда! Правильный ответ и разбор — ниже."
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniChip(text = "🎲 Решено случайных: ${progress.randomSolved}", modifier = Modifier.weight(1f))
                MiniChip(text = "🔥 Серия: ${progress.combo}", modifier = Modifier.weight(1f))
            }

            AnimatedContent(
                targetState = ui.task,
                transitionSpec = {
                    (fadeIn(tween(280)) + slideInHorizontally(tween(300)) { it / 5 }) togetherWith fadeOut(tween(140))
                },
                label = "randomTaskContent"
            ) { task ->
                if (task == null) {
                    Text(
                        text = "Не удалось выбрать задание — попробуйте ещё раз.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    val activeChecked = ui.checked?.takeIf { it.task.id == task.id }
                    RandomTaskBody(
                        task = task,
                        collectionTitle = ui.collectionTitle,
                        selectedVariantId = if (activeChecked != null) activeChecked.selectedVariantId else ui.selectedVariantId,
                        checked = activeChecked,
                        progress = progress,
                        onSelectVariant = viewModel::selectVariant,
                        onCheck = viewModel::checkAnswer,
                        onNext = viewModel::nextTask
                    )
                }
            }
        }
    }
}

@Composable
private fun RandomTaskBody(
    task: Task,
    collectionTitle: String,
    selectedVariantId: String?,
    checked: PracticeChecked?,
    progress: GameProgress,
    onSelectVariant: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Карточка задания с градиентной «шапкой».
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
                        text = "${task.subject} · ${task.topic}",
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
                        text = task.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ExamontColor.OnSurface
                    )
                    Text(
                        text = "Источник: ${task.source} (${task.license}) · ${task.exam} · ${task.year}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExamontColor.OnSurfaceVariant
                    )
                    Text(
                        text = "Из сборника «$collectionTitle»",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExamontColor.Primary
                    )
                }
            }
        }

        Text(
            text = "Выберите ответ:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        task.variants.forEachIndexed { index, variant ->
            val state = when {
                checked == null -> OptionState.IDLE
                variant.id == task.correctVariantId -> OptionState.CORRECT
                variant.id == checked.selectedVariantId -> OptionState.WRONG
                else -> OptionState.IDLE
            }
            AnswerOption(
                letter = optionLetter(index),
                text = variant.text,
                selected = selectedVariantId == variant.id,
                state = state,
                enabled = checked == null,
                onClick = { onSelectVariant(variant.id) }
            )
        }

        if (checked == null) {
            Button(
                onClick = onCheck,
                enabled = selectedVariantId != null,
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
        } else {
            AnimatedAppear(delayMillis = 40) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PracticeResultCard(task = task, outcome = checked.outcome)
                    Button(
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExamontColor.Primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Следующее случайное 🎲", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (checked == null) {
            OutlinedButton(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = "Другое задание 🎲")
            }
        }

        Text(
            text = "Случайные задания не тратят дневной лимит сборников. Сегодня решено: " +
                "${progress.daily.tasksSolvedToday} заданий.",
            style = MaterialTheme.typography.labelMedium,
            color = ExamontColor.OnSurfaceVariant
        )
    }
}

@Composable
private fun MiniChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ExamontColor.PrimaryContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = ExamontColor.Primary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/** Карточка результата для свободных режимов (случайное задание и блиц). */
@Composable
fun PracticeResultCard(
    task: Task,
    outcome: PracticeOutcome,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val correctText = task.variants.firstOrNull { it.id == task.correctVariantId }?.text
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                fontWeight = FontWeight.Bold
            )
            if (!outcome.isCorrect && correctText != null) {
                Text(
                    text = "Правильный ответ: $correctText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!compact) {
                task.explanation?.let { explanation ->
                    Text(text = explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
            val parts = buildList {
                add("база +${outcome.baseXp}")
                if (outcome.comboBonus > 0) add("серия ×${outcome.combo} +${outcome.comboBonus}")
                if (outcome.goalBonus > 0) add("цель дня +${outcome.goalBonus}")
            }
            Text(
                text = "XP: ${parts.joinToString(" · ")}",
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.OnSurfaceVariant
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
                    color = ExamontColor.Primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
