package com.examont.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.examont.app.theme.ExamontColor
import com.examont.core.game.GameRules
import kotlinx.coroutines.delay

/**
 * Демонстрационный rewarded-диалог: имитирует просмотр рекламы (3 секунды)
 * и выдаёт награду. В продакшене заменяется на AdMob / Яндекс.Рекламу:
 * показывайте этот же диалог только как fallback, если SDK не загрузил ролик.
 */
@Composable
fun RewardedAdDialog(
    onClose: () -> Unit,
    onReward: () -> Unit
) {
    var secondsLeft by remember { mutableStateOf(3) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    Dialog(onDismissRequest = onClose) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "РЕКЛАМА · ДЕМО",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExamontColor.Primary,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(ExamontColor.PrimaryContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🎬", fontSize = 42.sp)
                        Text(
                            text = "Здесь будет rewarded-видео\n(AdMob / Яндекс.Реклама)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ExamontColor.OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Text(
                    text = "Досмотрите ролик до конца и получите +${GameRules.AD_PACK_MIN}–${GameRules.AD_PACK_MAX} заданий",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onReward,
                    enabled = secondsLeft == 0,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExamontColor.Primary,
                        disabledContainerColor = ExamontColor.SurfaceVariant,
                        disabledContentColor = ExamontColor.OnSurfaceVariant
                    )
                ) {
                    Text(
                        text = if (secondsLeft > 0) "Подождите $secondsLeft с…" else "Получить награду",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(onClick = onClose) {
                    Text(text = "Закрыть без награды")
                }
            }
        }
    }
}
