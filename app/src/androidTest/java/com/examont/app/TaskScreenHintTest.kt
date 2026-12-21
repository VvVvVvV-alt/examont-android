package com.examont.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.examont.app.theme.ExamontTheme
import com.examont.app.ui.common.TaskCard
import com.examont.core.model.Task
import com.examont.core.model.Variant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun taskCard_showsSubjectAndTopic() {
        val task = Task(
            id = "task-math-001",
            exam = "ЕГЭ",
            subject = "Математика",
            year = 2025,
            topic = "Производная",
            text = "Найдите производную f(x)=x^3",
            variants = listOf(Variant(id = "v1", text = "14")),
            source = "Открытый банк заданий ФИПИ",
            license = "ФИПИ — открытый доступ"
        )

        composeRule.setContent {
            ExamontTheme {
                TaskCard(task = task, onTaskClick = {})
            }
        }

        composeRule.onNodeWithText("Математика · Производная").assertExists()
    }
}
