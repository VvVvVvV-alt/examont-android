package com.examont.app.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.examont.app.theme.ExamontColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Настроение живого маскота Бобрсвета. */
enum class MascotMood {
    HAPPY, WAVING, CELEBRATING, THINKING
}

private val Fur = Color(0xFF8A6D3B)
private val FurLight = Color(0xFFD9B77E)
private val FurDark = Color(0xFF7A5E30)
private val FurHoop = Color(0xFFB08A55)
private val Ink = Color(0xFF2B2A33)

/**
 * Живой маскот «Экзамент» — Бобрсвет, нарисованный на Canvas.
 * Дышит, покачивается, моргает, шевелит ушами и машет лапой; на нажатие
 * подпрыгивает и машет активнее. Полностью оригинальный рисунок.
 */
@Composable
fun BobrsvetMascot(
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.HAPPY,
    animated: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "bobrsvet")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val blink by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4200
                0f at 0
                0f at 3700
                1f at 3820
                0f at 3960
                0f at 4200
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )
    val earWiggle by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ears"
    )
    val tasselSway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tassel"
    )
    val wave by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 380, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    var tappedWave by remember { mutableStateOf(false) }
    val bounce = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }

    val bobbing = if (animated) bob else 0.5f
    val breathing = 1f + (bobbing - 0.5f) * 0.02f + bounce.value * 0.09f
    val tilt = if (animated) (bobbing - 0.5f) * 3.2f else 0f
    val floatY = if (animated) (bobbing - 0.5f) * -1.4f else 0f
    val eyeOpen = (1f - blink * 0.9f).coerceIn(0.08f, 1f)
    val waving = mood == MascotMood.WAVING || tappedWave
    val waveAngle = when {
        waving -> wave * 22f
        mood == MascotMood.CELEBRATING -> wave * 12f
        else -> wave * 4f
    }
    val earAngle = if (animated) earWiggle * if (waving || mood == MascotMood.CELEBRATING) 14f else 7f else 0f
    val celebrating = mood == MascotMood.CELEBRATING
    val eyeShift = if (mood == MascotMood.THINKING) -1.6f else 0f
    val browLift = if (celebrating || waving) -2.2f else 0f

    val tap: () -> Unit = {
        tappedWave = true
        scope.launch {
            bounce.snapTo(0f)
            bounce.animateTo(1f, tween(140))
            bounce.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        scope.launch {
            delay(1400)
            tappedWave = false
        }
        onClick?.invoke()
    }

    Canvas(
        modifier = modifier
            .semantics { contentDescription = "Бобрсвет — маскот БобрТест" }
            .graphicsLayer {
                scaleX = breathing
                scaleY = breathing
                rotationZ = tilt
                translationY = floatY.dp.toPx()
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = tap
            )
    ) {
        // Небольшой запас по краям, чтобы шапка и лапа не обрезались при покачивании и подпрыгивании.
        val unit = size.minDimension / 132f
        val left = (size.width - 120f * unit) / 2f
        val top = (size.height - 120f * unit) / 2f
        translate(left, top) {
            scale(unit, unit, pivot = Offset.Zero) {
                // Хвост-лопата за спиной.
                rotate(degrees = 28f + (bobbing - 0.5f) * 6f, pivot = Offset(92f, 104f)) {
                    drawRoundRect(
                        color = Color(0xFF6B4F26),
                        topLeft = Offset(95f, 91f),
                        size = Size(22f, 33f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color(0xFF8A6D3B),
                        topLeft = Offset(99f, 97f),
                        size = Size(14f, 21f),
                        cornerRadius = CornerRadius(7f, 7f)
                    )
                }

                // Тело в индиго-худи.
                drawOval(
                    color = ExamontColor.Primary,
                    topLeft = Offset(23f, 86f),
                    size = Size(74f, 48f)
                )
                drawLine(
                    color = Color(0xFFE8EDFF),
                    start = Offset(51f, 93f),
                    end = Offset(51f, 108f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFE8EDFF),
                    start = Offset(69f, 93f),
                    end = Offset(69f, 108f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
                drawCircle(Color(0xFFE8EDFF), radius = 2f, center = Offset(51f, 109f))
                drawCircle(Color(0xFFE8EDFF), radius = 2f, center = Offset(69f, 109f))

                // Уши.
                rotate(degrees = -earAngle, pivot = Offset(32f, 38f)) {
                    drawCircle(color = FurDark, radius = 11.5f, center = Offset(29f, 29f))
                    drawCircle(color = FurHoop, radius = 6f, center = Offset(29f, 29f))
                }
                rotate(degrees = earAngle, pivot = Offset(88f, 38f)) {
                    drawCircle(color = FurDark, radius = 11.5f, center = Offset(91f, 29f))
                    drawCircle(color = FurHoop, radius = 6f, center = Offset(91f, 29f))
                }

                // Голова.
                drawOval(color = Fur, topLeft = Offset(17f, 26f), size = Size(86f, 78f))
                drawOval(
                    color = Color(0xFF967742),
                    topLeft = Offset(33f, 30f),
                    size = Size(54f, 24f)
                )

                // Мордочка и щёчки.
                drawOval(color = FurLight, topLeft = Offset(35f, 63f), size = Size(50f, 32f))
                drawCircle(color = Color(0xFFF2A7A0).copy(alpha = 0.55f), radius = 6f, center = Offset(28f, 76f))
                drawCircle(color = Color(0xFFF2A7A0).copy(alpha = 0.55f), radius = 6f, center = Offset(92f, 76f))

                // Глаза (моргают).
                val leftEye = Offset(44f + eyeShift, 55f)
                val rightEye = Offset(76f + eyeShift, 55f)
                drawOval(
                    color = Ink,
                    topLeft = Offset(leftEye.x - 6f, leftEye.y - 6.4f * eyeOpen),
                    size = Size(12f, 12.8f * eyeOpen)
                )
                drawOval(
                    color = Ink,
                    topLeft = Offset(rightEye.x - 6f, rightEye.y - 6.4f * eyeOpen),
                    size = Size(12f, 12.8f * eyeOpen)
                )
                if (eyeOpen > 0.45f) {
                    drawCircle(Color.White, radius = 2.3f, center = Offset(leftEye.x + 2.2f, leftEye.y - 2f))
                    drawCircle(Color.White, radius = 2.3f, center = Offset(rightEye.x + 2.2f, rightEye.y - 2f))
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = 1f, center = Offset(leftEye.x - 2.4f, leftEye.y + 2.4f))
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = 1f, center = Offset(rightEye.x - 2.4f, rightEye.y + 2.4f))
                }

                // Очки в золотой оправе.
                val lens = Stroke(width = 2.4f)
                drawCircle(color = ExamontColor.Secondary, radius = 10.4f, center = leftEye, style = lens)
                drawCircle(color = ExamontColor.Secondary, radius = 10.4f, center = rightEye, style = lens)
                drawLine(
                    color = ExamontColor.Secondary,
                    start = Offset(leftEye.x + 10.4f, leftEye.y),
                    end = Offset(rightEye.x - 10.4f, rightEye.y),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = ExamontColor.Secondary,
                    start = Offset(leftEye.x - 10.4f, leftEye.y),
                    end = Offset(23f, leftEye.y - 4f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = ExamontColor.Secondary,
                    start = Offset(rightEye.x + 10.4f, rightEye.y),
                    end = Offset(97f, rightEye.y - 4f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )

                // Брови.
                drawLine(
                    color = Color(0xFF4A3520),
                    start = Offset(37f, 41f + browLift),
                    end = Offset(50f, 39f + browLift * 0.5f),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF4A3520),
                    start = Offset(70f, 39f + browLift * 0.5f),
                    end = Offset(83f, 41f + browLift),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )

                // Нос.
                drawOval(color = Color(0xFF3A2A1A), topLeft = Offset(52.5f, 67.5f), size = Size(15f, 10.5f))
                drawCircle(Color(0xFF6B5440), radius = 1.6f, center = Offset(56.5f, 70.5f))

                // Рот и зубы.
                if (celebrating) {
                    drawOval(color = Color(0xFF6E2B2B), topLeft = Offset(49f, 76f), size = Size(22f, 13f))
                    drawOval(color = Color(0xFFE58A8A), topLeft = Offset(55f, 83f), size = Size(10f, 5f))
                    drawRoundRect(
                        color = Color(0xFFFFFDF5),
                        topLeft = Offset(55.6f, 76f),
                        size = Size(4.2f, 6.4f),
                        cornerRadius = CornerRadius(1.4f, 1.4f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFFFDF5),
                        topLeft = Offset(60.2f, 76f),
                        size = Size(4.2f, 6.4f),
                        cornerRadius = CornerRadius(1.4f, 1.4f)
                    )
                } else {
                    drawRoundRect(
                        color = Color(0xFFFFFDF5),
                        topLeft = Offset(55.5f, 76.5f),
                        size = Size(4.2f, 8f),
                        cornerRadius = CornerRadius(1.4f, 1.4f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFFFDF5),
                        topLeft = Offset(60.3f, 76.5f),
                        size = Size(4.2f, 8f),
                        cornerRadius = CornerRadius(1.4f, 1.4f)
                    )
                    drawLine(
                        color = Color(0xFFD8CCB2),
                        start = Offset(60f, 77f),
                        end = Offset(60f, 84f),
                        strokeWidth = 0.9f
                    )
                    val smile = Path().apply {
                        moveTo(56f, 79f)
                        quadraticBezierTo(49f, 85f, 41f, 79f)
                        moveTo(64f, 79f)
                        quadraticBezierTo(71f, 85f, 79f, 79f)
                    }
                    drawPath(smile, color = Ink, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
                }

                // Выпускная шапка с кисточкой.
                rotate(degrees = tasselSway * 2.5f, pivot = Offset(60f, 21f)) {
                    val cap = Path().apply {
                        moveTo(60f, 2f)
                        lineTo(104f, 19f)
                        lineTo(60f, 35f)
                        lineTo(16f, 19f)
                        close()
                    }
                    drawPath(cap, color = Ink)
                    drawRoundRect(
                        color = Color(0xFF23222B),
                        topLeft = Offset(41f, 21f),
                        size = Size(38f, 11f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawLine(
                        color = ExamontColor.Secondary,
                        start = Offset(60f, 19f),
                        end = Offset(91f, 24f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = ExamontColor.Secondary,
                        start = Offset(91f, 24f),
                        end = Offset(92.5f, 41f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = ExamontColor.Secondary, radius = 3.6f, center = Offset(92.5f, 43.5f))
                }

                // Машущая лапа.
                rotate(degrees = waveAngle, pivot = Offset(92f, 96f)) {
                    drawCircle(color = Fur, radius = 10.5f, center = Offset(102f, 86f))
                    drawOval(color = FurLight, topLeft = Offset(98.5f, 81.5f), size = Size(9.5f, 8.5f))
                    drawLine(
                        color = Color(0xFF4A3520).copy(alpha = 0.5f),
                        start = Offset(101f, 83f),
                        end = Offset(101f, 87f),
                        strokeWidth = 1.3f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF4A3520).copy(alpha = 0.5f),
                        start = Offset(104.5f, 82.5f),
                        end = Offset(104f, 86.5f),
                        strokeWidth = 1.3f,
                        cap = StrokeCap.Round
                    )
                }

                // Искры при праздновании.
                if (celebrating) {
                    val sparkle = 2.2f + bob * 2f
                    val spots = listOf(
                        Offset(12f, 22f) to ExamontColor.Secondary,
                        Offset(108f, 14f) to Color.White,
                        Offset(9f, 58f) to Color(0xFFFFD166),
                        Offset(112f, 54f) to ExamontColor.Secondary
                    )
                    spots.forEach { (spot, color) ->
                        drawCircle(color = color, radius = sparkle, center = spot)
                    }
                }
            }
        }
    }
}

/** Короткие фразы Бобрсвета для «живых» подсказок на экранах. */
val MascotPhrases: List<String> = listOf(
    "Ты справишься!",
    "Ещё один шаг к сотке!",
    "Ошибки — это тоже опыт",
    "5 минут в день лучше, чем ничего",
    "Нажми на меня ещё раз 🙂",
    "Сегодня отличный день для блица!"
)

/** Совет дня от Бобрсвета — выбирается детерминированно по дню года. */
val MascotTips: List<String> = listOf(
    "Начни с самого лёгкого задания — мозг разогреется и дальше пойдёт быстрее.",
    "Ошибся? Загляни в «Разбор ошибок»: повторение — мать учения.",
    "15 минут блица в день тренируют скорость и внимание к деталям.",
    "Перед сложным заданием сделай глубокий вдох и выдох — это правда помогает сосредоточиться.",
    "Не зубри всё сразу: короткие сессии по 10 заданий запоминаются лучше.",
    "Случайное задание — лучший способ проверить себя без подсказок.",
    "Запиши ошибку своими словами — так она запомнится быстрее.",
    "Лучше решить 10 заданий сегодня, чем 100 в ночь перед экзаменом."
)

/** Реплика-пузырь для маскота. */
@Composable
fun MascotBubble(
    text: String,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(
                RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (alignEnd) 18.dp else 4.dp,
                    bottomEnd = if (alignEnd) 4.dp else 18.dp
                )
            )
            .background(ExamontColor.Surface)
            .border(
                width = 1.5.dp,
                color = ExamontColor.Stroke,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (alignEnd) 18.dp else 4.dp,
                    bottomEnd = if (alignEnd) 4.dp else 18.dp
                )
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = ExamontColor.OnSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Start
        )
    }
}
