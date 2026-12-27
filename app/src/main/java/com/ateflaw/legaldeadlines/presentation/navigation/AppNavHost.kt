package com.ateflaw.legaldeadlines.presentation.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ateflaw.legaldeadlines.presentation.screens.CalculatorScreen
import com.ateflaw.legaldeadlines.presentation.screens.HolidaysScreen
import com.ateflaw.legaldeadlines.presentation.screens.LandingScreen
import com.ateflaw.legaldeadlines.presentation.screens.SavedDeadlinesScreen
import com.ateflaw.legaldeadlines.presentation.screens.RulesCatalogScreen
import com.ateflaw.legaldeadlines.presentation.screens.BackupRestoreScreen
import com.ateflaw.legaldeadlines.presentation.screens.AboutScreen
import com.ateflaw.legaldeadlines.presentation.viewmodel.RuleCatalogViewModel
import com.ateflaw.legaldeadlines.presentation.viewmodel.CalculatorViewModel
import com.ateflaw.legaldeadlines.presentation.viewmodel.DeadlineListViewModel
import com.ateflaw.legaldeadlines.presentation.viewmodel.HolidaysViewModel
import com.ateflaw.legaldeadlines.presentation.viewmodel.UpdateViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    mainViewModel: CalculatorViewModel,
    deadlineListViewModel: () -> DeadlineListViewModel,
    holidaysViewModel: () -> HolidaysViewModel,
    ruleCatalogViewModel: () -> RuleCatalogViewModel,
    updateViewModel: UpdateViewModel,
    modifier: Modifier = Modifier,
    innerPadding: PaddingValues = PaddingValues(0.dp),
    startDestination: String = Screen.Landing.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
            slideInVertically(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) { 20 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)) +
            slideOutVertically(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)) { -20 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
            slideInVertically(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) { -20 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)) +
            slideOutVertically(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)) { 20 }
        }
    ) {
        composable(Screen.Landing.route) {
            val updateState by updateViewModel.state.collectAsStateWithLifecycle()
            // One quiet check per app process; a failure stays invisible.
            LaunchedEffect(Unit) { updateViewModel.checkOnLaunch() }
            LandingScreen(
                viewModel = mainViewModel,
                onNavigateToCalculator = {
                    navController.navigate(Screen.Calculator.route) {
                        popUpTo(Screen.Landing.route) { inclusive = true }
                    }
                },
                updateState = updateState,
                onOpenRelease = updateViewModel::onReleaseOpened,
                onDismissUpdate = updateViewModel::dismissPrompt
            )
        }
        composable(Screen.Calculator.route) {
            CalculatorScreen(
                viewModel = mainViewModel,
                modifier = Modifier.padding(innerPadding)
            )
        }
        composable(Screen.Holidays.route) {
            HolidaysScreen(
                viewModel = holidaysViewModel(),
                modifier = Modifier.padding(innerPadding)
            )
        }
        composable(Screen.SavedDeadlines.route) {
            SavedDeadlinesScreen(
                viewModel = deadlineListViewModel(),
                modifier = Modifier.padding(innerPadding)
            )
        }
        composable(Screen.RulesCatalog.route) {
            RulesCatalogScreen(
                viewModel = ruleCatalogViewModel(),
                innerPadding = innerPadding
            )
        }
        composable(Screen.BackupRestore.route) {
            BackupRestoreScreen(
                onBack = { navController.popBackStack() },
                modifier = Modifier.padding(innerPadding)
            )
        }
        composable(Screen.About.route) {
            val updateState by updateViewModel.state.collectAsStateWithLifecycle()
            AboutScreen(
                onBack = { navController.popBackStack() },
                updateState = updateState,
                onCheckForUpdate = updateViewModel::checkManually,
                onOpenRelease = updateViewModel::onReleaseOpened,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
