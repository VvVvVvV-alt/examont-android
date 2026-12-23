package com.examont.app.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examont.app.theme.ExamontColor
import com.examont.app.ui.common.BobrsvetMascot
import com.examont.app.ui.common.MascotBubble
import com.examont.app.ui.common.MascotMood
import kotlinx.coroutines.launch

/**
 * Онбординг 1.3.0: три страницы с живым Бобрсветом.
 * Знакомство → что внутри → старт.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFEDE8FF), ExamontColor.Background, ExamontColor.Background)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(top = 20.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "БОБРТЕСТ",
                    style = MaterialTheme.typography.labelLarge,
                    color = ExamontColor.Primary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                TextButton(onClick = onFinish) {
                    Text(text = "Пропустить", color = ExamontColor.OnSurfaceVariant)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> OnboardingIntroPage()
                    1 -> OnboardingFeaturesPage()
                    else -> OnboardingStartPage()
                }
            }

            // Точки-индикаторы.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 28.dp else 9.dp,
                        animationSpec = tween(250),
                        label = "dotWidth"
                    )
                    val color by animateColorAsState(
                        targetValue = if (selected) ExamontColor.Primary else ExamontColor.Stroke,
                        animationSpec = tween(250),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(width)
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(color)
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < 2) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onFinish()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 18.dp, bottom = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExamontColor.Primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (pagerState.currentPage < 2) "Далее →" else "Начать 🚀",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun OnboardingIntroPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFDCD4FF), Color(0xFFF3EEFF), Color.Transparent)
                    )
                )
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            BobrsvetMascot(modifier = Modifier.size(220.dp), mood = MascotMood.WAVING)
        }
        MascotBubble(
            text = "Привет! Я Бобрсвет — помогу подготовиться к ЕГЭ и ОГЭ без стресса.",
            alignEnd = true
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Готовимся к экзаменам\nбез зубрёжки",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            color = ExamontColor.OnSurface,
            lineHeight = 32.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Короткие сессии, XP, серии дней, блиц-опрос и подсказки, когда что-то непонятно.",
            style = MaterialTheme.typography.bodyLarge,
            color = ExamontColor.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OnboardingFeaturesPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BobrsvetMascot(modifier = Modifier.size(96.dp), mood = MascotMood.HAPPY)
            MascotBubble(text = "Смотри, что у меня внутри!", alignEnd = true)
        }
        Text(
            text = "Всё для подготовки в одном месте",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        FeatureCard(
            icon = "📚",
            title = "4 сборника · 255 заданий",
            text = "Математика, информатика и русский язык. Последовательно, с объяснением после каждого ответа."
        )
        FeatureCard(
            icon = "⚡",
            title = "Блиц-опрос и случайное задание",
            text = "15 секунд на вопрос в блице или одно случайное задание из любого сборника — без дневных лимитов."
        )
        FeatureCard(
            icon = "🎯",
            title = "XP, серии и разбор ошибок",
            text = "Цель дня, достижения, живой маскот и напоминания. Ошибки не теряются — возвращайтесь к ним."
        )
    }
}

@Composable
private fun OnboardingStartPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BobrsvetMascot(modifier = Modifier.size(190.dp), mood = MascotMood.CELEBRATING)
        Spacer(modifier = Modifier.height(8.dp))
        MascotBubble(text = "Я готов! Нажми «Начать» — и вперёд к сотке!", alignEnd = true)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Всё готово к первому рывку!",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        StartBullet("🎁 2 сборника в день бесплатно + ежедневный бонус")
        StartBullet("📺 Реклама даёт +5–10 заданий, до 3 роликов в день")
        StartBullet("🔔 Напоминания можно настроить в профиле")
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ExamontColor.PrimaryContainer)
        ) {
            Text(
                text = "Демо-контент создан для проекта «БобрТест»: 1 пример ФИПИ и 254 оригинальных задания.",
                style = MaterialTheme.typography.labelMedium,
                color = ExamontColor.Primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun FeatureCard(icon: String, title: String, text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ExamontColor.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(ExamontColor.PrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExamontColor.OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StartBullet(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ExamontColor.OnSurface
        )
    }
}
