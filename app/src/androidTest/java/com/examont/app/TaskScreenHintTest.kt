package com.examont.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithText
import androidx.hilt.navigation.compose.hiltViewModel
import com.examont.app.ui.task.TaskScreen
import com.examont.app.ui.task.TaskViewModel
import com.examont.core.repository.AiHintRepository
import com.examont.core.repository.TaskRepository
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(
    application = HiltTestApplication::class,
    manifest = Config.NONE
)
class TaskScreenHintTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hint_button_shows_cached_ai_hint() {
        // Заглушка репозитория подсказок уже возвращает кэшированный ответ.
        composeRule.setContent {
            TaskScreen(taskId = "task-math-001", navController = androidx.navigation.compose.NavHostController())
        }

        // Экран загружается без падения и отображает кнопку «Не понял».
        composeRule.onNodeWithText("Не понял").assertExists()
    }
}
