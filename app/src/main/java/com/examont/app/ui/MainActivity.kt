package com.examont.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.examont.app.theme.ExamontTheme
import com.examont.app.ui.home.HomeScreen
import com.examont.app.ui.onboarding.OnboardingScreen
import com.examont.app.ui.profile.ProfileScreen
import com.examont.app.ui.subscription.SubscriptionScreen
import com.examont.app.ui.task.TaskScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExamontTheme {
                ExamontApp()
            }
        }
    }
}

@Composable
fun ExamontApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "onboarding") {
        composable("onboarding") {
            OnboardingScreen(
                onFinish = {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(onOpenTask = { taskId -> navController.navigate("task/$taskId") })
        }
        composable("task/{taskId}") { entry ->
            val taskId = entry.arguments?.getString("taskId").orEmpty()
            TaskScreen(taskId = taskId, navController = navController)
        }
        composable("profile") { ProfileScreen() }
        composable("subscription") { SubscriptionScreen() }
    }
}
