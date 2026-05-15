package com.sjc.kaushalyakarnataka.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sjc.kaushalyakarnataka.KaushalyaApp
import com.sjc.kaushalyakarnataka.ui.screens.*
import com.sjc.kaushalyakarnataka.viewmodel.*

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Admin : Screen("admin")
    data object Settings : Screen("settings")
    data object Leaderboard : Screen("leaderboard")
    data object WorkerDetail : Screen("workerDetail/{workerId}") {
        fun createRoute(workerId: String) = "workerDetail/$workerId"
    }
    data object WorkerEdit : Screen("workerEdit?workerId={workerId}") {
        fun createRoute(workerId: String?) = if (workerId != null) "workerEdit?workerId=$workerId" else "workerEdit"
    }
}

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as KaushalyaApp
    val repository = app.repository

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
            val state by viewModel.uiState.collectAsState()
            HomeScreen(
                state = state,
                onSearch = viewModel::setSearch,
                onCategory = viewModel::setCategory,
                onWorkerClick = { id -> navController.navigate(Screen.WorkerDetail.createRoute(id)) },
                onRegister = { navController.navigate(Screen.WorkerEdit.createRoute(null)) },
                onAdmin = { navController.navigate(Screen.Admin.route) },
                onLeaderboard = { navController.navigate(Screen.Leaderboard.route) },
                onSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Admin.route) {
            val viewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory(repository))
            val workers by viewModel.workers.collectAsState()
            AdminScreen(
                workers = workers,
                onToggleVerified = viewModel::setVerified,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Leaderboard.route) {
            LeaderboardScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onWorkerClick = { id -> navController.navigate(Screen.WorkerDetail.createRoute(id)) }
            )
        }

        composable(
            route = Screen.WorkerDetail.route,
            arguments = listOf(navArgument("workerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getString("workerId") ?: ""
            val viewModel: WorkerDetailViewModel = viewModel(
                factory = WorkerDetailViewModel.Factory(workerId, repository, app.bioGenerator)
            )
            val state by viewModel.uiState.collectAsState()
            WorkerDetailScreen(
                state = state,
                onHire = { note -> viewModel.hireMe(context, note) },
                onReview = viewModel::submitReview,
                onGenerateBio = viewModel::generateBio,
                onEdit = { navController.navigate(Screen.WorkerEdit.createRoute(workerId)) },
                onShare = { /* Handled in screen */ },
                onBack = { navController.popBackStack() },
                onDismissMessage = viewModel::clearMessage
            )
        }

        composable(
            route = Screen.WorkerEdit.route,
            arguments = listOf(navArgument("workerId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getString("workerId")
            val viewModel: WorkerEditViewModel = viewModel(
                factory = WorkerEditViewModel.Factory(workerId, repository)
            )
            val profile by viewModel.profile.collectAsState()
            val saved by viewModel.saved.collectAsState()
            WorkerEditScreen(
                profile = profile,
                saved = saved,
                onUpdate = viewModel::update,
                onAddService = viewModel::addServiceCard,
                onRemoveService = viewModel::removeServiceCard,
                onAddPhoto = viewModel::addPortfolioPhoto,
                onSave = viewModel::save,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
