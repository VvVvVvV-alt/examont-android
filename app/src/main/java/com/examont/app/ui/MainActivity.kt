package com.examont.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.examont.app.di.ExamontApplication
import com.examont.app.theme.ExamontTheme
import com.examont.app.ui.onboarding.OnboardingScreen
import com.examont.app.ui.home.HomeScreen
import com.examont.app.ui.task.TaskScreen
import com.examont.app.ui.profile.ProfileScreen
import com.examont.app.ui.subscription.SubscriptionScreen
import com.examont.app.ui.common.LoadingScreen
import com.examont.app.ui.common.ErrorScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        application as ExamontApplication // Hilt init
        setContent {
            ExamontTheme {
                ExamontApp()
            }
        }
    }
}

@composable
fun ExamontApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "onboarding") {
        composable("onboarding") { OnboardingScreen(onFinish = { navController.navigate("home") { popUpTo("onboarding") { inclusive = true } } }) }
        composable("home") { HomeScreen() }
        composable("task/{taskId}") { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            TaskScreen(taskId = taskId)
        }
        composable("profile") { ProfileScreen() }
        composable("subscription") { SubscriptionScreen() }
    }
}
