package com.example.eibunsaku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eibunsaku.tts.SpeechManager
import com.example.eibunsaku.ui.AppViewModel
import com.example.eibunsaku.ui.QuizNav
import com.example.eibunsaku.ui.history.HistoryScreen
import com.example.eibunsaku.ui.home.HomeScreen
import com.example.eibunsaku.ui.quiz.QuizScreen
import com.example.eibunsaku.ui.summary.SummaryScreen

object Routes {
    const val HOME = "home"
    const val QUIZ = "quiz"
    const val SUMMARY = "summary"
    const val HISTORY = "history"
}

@Composable
fun AppNavigation(
    appViewModel: AppViewModel,
    speechManager: SpeechManager,
) {
    val navController = rememberNavController()

    // One-shot navigation when a session finishes.
    LaunchedEffect(Unit) {
        appViewModel.navEvents.collect { event ->
            when (event) {
                QuizNav.Summary -> navController.navigate(Routes.SUMMARY) {
                    popUpTo(Routes.HOME)
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                appViewModel = appViewModel,
                onStartQuiz = { navController.navigate(Routes.QUIZ) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
            )
        }
        composable(Routes.QUIZ) {
            QuizScreen(
                appViewModel = appViewModel,
                speechManager = speechManager,
            )
        }
        composable(Routes.SUMMARY) {
            SummaryScreen(
                appViewModel = appViewModel,
                onRetry = {
                    navController.navigate(Routes.QUIZ) {
                        popUpTo(Routes.HOME)
                    }
                },
                onHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                appViewModel = appViewModel,
                onBack = { navController.popBackStack() },
                onStartQuiz = {
                    navController.navigate(Routes.QUIZ) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }
    }
}
