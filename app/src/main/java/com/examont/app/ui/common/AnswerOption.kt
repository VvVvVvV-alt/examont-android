package com.examont.app.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examont.app.theme.ExamontColor

/** Состояние варианта ответа после проверки. */
enum class OptionState { IDLE, CORRECT, WRONG }

/**
 * Вариант ответа в едином стиле редизайна 1.3.0: плавно меняет цвет,
 * слегка пружинит при нажатии, показывает букву и значок ✓ / ✕.
 */
@Composable
fun AnswerOption(
    letter: String,
    text: String,
    selected: Boolean,
    state: OptionState,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val container by animateColorAsState(
        targetValue = when (state) {
            OptionState.CORRECT -> ExamontColor.SuccessContainer
            OptionState.WRONG -> ExamontColor.ErrorContainer
            OptionState.IDLE -> if (selected) ExamontColor.Primary else ExamontColor.Surface
        },
        animationSpec = tween(220),
        label = "optionContainer"
    )
    val content by animateColorAsState(
        targetValue = when (state) {
            OptionState.CORRECT -> ExamontColor.Success
            OptionState.WRONG -> ExamontColor.Error
            OptionState.IDLE -> if (selected) Color.White else ExamontColor.OnSurface
        },
        animationSpec = tween(220),
        label = "optionContent"
    )
    val borderColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.CORRECT -> ExamontColor.Success
            OptionState.WRONG -> ExamontColor.Error
            OptionState.IDLE -> if (selected) ExamontColor.Primary else ExamontColor.Stroke
        },
        animationSpec = tween(220),
        label = "optionBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected || state != OptionState.IDLE) 2.dp else 1.dp,
        animationSpec = tween(220),
        label = "optionBorderWidth"
    )
    val badgeBg by animateColorAsState(
        targetValue = when (state) {
            OptionState.CORRECT, OptionState.WRONG -> Color.White
            OptionState.IDLE -> if (selected) Color.White else ExamontColor.SurfaceVariant
        },
        animationSpec = tween(220),
        label = "optionBadgeBg"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(enabled = enabled, pressedScale = 0.98f, onClick = onClick)
            .clip(shape)
            .background(container)
            .border(borderWidth, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            if (state == OptionState.CORRECT) {
                Text(text = "✓", color = ExamontColor.Success, fontWeight = FontWeight.Bold)
            } else if (state == OptionState.WRONG) {
                Text(text = "✕", color = ExamontColor.Error, fontWeight = FontWeight.Bold)
            } else {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) ExamontColor.Primary else ExamontColor.OnSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = content,
            fontWeight = if (selected || state != OptionState.IDLE) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (state == OptionState.IDLE && selected) {
            Text(text = "●", color = Color.White, fontSize = 12.sp)
        }
    }
}

/** Буква варианта по индексу: А, Б, В, Г. */
fun optionLetter(index: Int): String = listOf("А", "Б", "В", "Г", "Д", "Е").getOrElse(index) { "•" }
