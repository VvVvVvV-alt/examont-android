package com.examont.app.ui.common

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.window.Dialog
import com.examont.app.theme.ExamontColor
import com.examont.core.game.GameRules
import kotlinx.coroutines.delay
import kotlin.math.ceil

/**
 * Макет rewarded-рекламы (демо): показывает, как должен выглядеть ролик
 * в продакшене — баннер спонсора, таймер, прогресс-бар и награда после просмотра.
 *
 * Спонсор «Онлайн-школа «Сфера» — вымышленный, как и весь демо-контент.
 * В продакшене этот диалог заменяется реальным rewarded-видео Рекламной сети Яндекса
 * (Yandex Mobile Ads SDK; см. README, раздел про рекламу).
 */
@Composable
fun RewardedAdDialog(
    onClose: () -> Unit,
    onReward: () -> Unit
) {
    val totalSeconds = 3
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val steps = totalSeconds * 10
        repeat(steps) { i ->
            delay(100)
            progress = (i + 1).toFloat() / steps
        }
        progress = 1f
    }

    val ready = progress >= 1f
    val remaining = ceil((1f - progress) * totalSeconds - 0.001f).toInt().coerceAtLeast(0)

    Dialog(onDismissRequest = onClose) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface),
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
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
                        text = "РЕКЛАМА · ДЕМО",
                        style = MaterialTheme.typography.labelMedium,
                        color = ExamontColor.Primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ExamontColor.PrimaryContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Text(
                        text = if (ready) "ГОТОВО ✓" else "0:0$remaining",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ready) ExamontColor.Success else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (ready) ExamontColor.SuccessContainer else ExamontColor.SurfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // «Видео»-баннер вымышленного спонсора.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2E22C9), Color(0xFF6C56FF), Color(0xFFFFA800))
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "ОНЛАЙН-ШКОЛА «СФЕРА» · ПАРТНЁР",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Подготовка к ЕГЭ\nбез зубрёжки",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Разборы, тренажёры и пробники\nв одном приложении",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🎓", fontSize = 30.sp)
                            Text(
                                text = "Узнать больше →",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF2E22C9),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ExamontColor.Primary,
                    trackColor = ExamontColor.SurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (ready) "Ролик завершён" else "Досмотрите ролик до конца",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (ready) "Награда готова ✓" else "Осталось $remaining с",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ready) ExamontColor.Success else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (ready) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ExamontColor.SecondaryContainer)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(text = "🎁", fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Награда: +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "и +${GameRules.AD_XP} XP · до ${GameRules.MAX_ADS_PER_DAY} роликов в день",
                            style = MaterialTheme.typography.labelMedium,
                            color = ExamontColor.SecondaryDark
                        )
                    }
                }

                Button(
                    onClick = onReward,
                    enabled = ready,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExamontColor.Primary,
                        contentColor = Color.White,
                        disabledContainerColor = ExamontColor.SurfaceVariant,
                        disabledContentColor = ExamontColor.OnSurfaceVariant
                    )
                ) {
                    Text(
                        text = if (ready) {
                            "Получить награду +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий"
                        } else {
                            "Награда через $remaining с…"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onClose) {
                        Text(text = "Закрыть без награды")
                    }
                    Text(
                        text = "Демо-макет · Яндекс РСЯ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = "Демо-макет: в продакшене здесь будет настоящий rewarded-ролик, " +
                        "а награду подтвердит сервер.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
