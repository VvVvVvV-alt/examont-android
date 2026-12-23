package com.examont.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.examont.app.theme.ExamontTheme
import com.examont.app.ui.collection.CollectionScreen
import com.examont.app.ui.home.HomeScreen
import com.examont.app.ui.onboarding.OnboardingScreen
import com.examont.app.ui.practice.BlitzScreen
import com.examont.app.ui.practice.RandomTaskScreen
import com.examont.app.ui.profile.ProfileScreen
import com.examont.app.ui.task.TaskScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("examont_ui", MODE_PRIVATE)
        val startDestination = if (prefs.getBoolean(KEY_ONBOARDING_DONE, false)) "home" else "onboarding"

        setContent {
            ExamontTheme {
                ExamontApp(
                    startDestination = startDestination,
                    onOnboardingDone = {
                        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
                    }
                )
            }
        }
    }

    companion object {
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
    }
}

@Composable
fun ExamontApp(
    startDestination: String = "onboarding",
    onOnboardingDone: () -> Unit = {}
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable("onboarding") {
            OnboardingScreen(
                onFinish = {
                    onOnboardingDone()
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                onOpenCollection = { collectionId -> navController.navigate("collection/$collectionId") },
                onOpenProfile = { navController.navigate("profile") },
                onOpenRandom = { navController.navigate("random") },
                onOpenBlitz = { navController.navigate("blitz") }
            )
        }
        composable("random") {
            RandomTaskScreen(onBack = { navController.popBackStack() })
        }
        composable("blitz") {
            BlitzScreen(onBack = { navController.popBackStack() })
        }
        composable("collection/{collectionId}") { entry ->
            val collectionId = entry.arguments?.getString("collectionId").orEmpty()
            CollectionScreen(
                collectionId = collectionId,
                onBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) }
            )
        }
        // Старый маршрут одного задания оставлен для обратной совместимости.
        composable("task/{taskId}") { entry ->
            val taskId = entry.arguments?.getString("taskId").orEmpty()
            TaskScreen(taskId = taskId, navController = navController)
        }
        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onOpenCollection = { collectionId -> navController.navigate("collection/$collectionId") }
            )
        }
    }
}
