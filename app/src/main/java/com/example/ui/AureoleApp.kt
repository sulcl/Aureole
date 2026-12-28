package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.domain.model.SessionUiState
import com.example.ui.screens.BlackoutSessionScreen
import com.example.ui.screens.CountdownScreen
import com.example.ui.screens.PrepSheetScreen
import com.example.ui.screens.ProgramDetailScreen
import com.example.ui.screens.SafetyGateScreen
import com.example.ui.screens.SanctuaryHomeScreen
import com.example.ui.screens.ScienceScreen
import com.example.ui.screens.SessionCompleteScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid

private object AureoleRoutes {
    const val SANCTUARY = "sanctuary"
    const val SCIENCE = "science"
    const val SETTINGS = "settings"
    const val DETAIL = "detail"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topLevelTabs = listOf(
    NavTab(
        route = AureoleRoutes.SANCTUARY,
        labelRes = R.string.nav_sanctuary,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_sanctuary",
    ),
    NavTab(
        route = AureoleRoutes.SCIENCE,
        labelRes = R.string.nav_science,
        selectedIcon = Icons.Rounded.Psychology,
        unselectedIcon = Icons.Outlined.Psychology,
        testTag = "nav_tab_science",
    ),
    NavTab(
        route = AureoleRoutes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_tab_settings",
    ),
)

@Composable
fun AureoleApp(viewModel: MainViewModel) {
    val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val filteredPrograms by viewModel.filteredPrograms.collectAsStateWithLifecycle()
    val selectedProgram by viewModel.selectedProgram.collectAsStateWithLifecycle()
    val selectedDuration by viewModel.selectedDurationMinutes.collectAsStateWithLifecycle()
    val showSafetyReview by viewModel.showSafetyReviewSheet.collectAsStateWithLifecycle()

    if (!prefsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid),
        )
        return
    }

    // Full-screen safety gate before entering app
    if (!preferences.hasAcceptedSafety) {
        SafetyGateScreen(onConfirm = viewModel::acceptSafetyScreening)
        return
    }

    if (showSafetyReview) {
        SafetyGateScreen(
            onConfirm = viewModel::acceptSafetyScreening,
            isReviewMode = true,
            onDismiss = viewModel::dismissSafetyReview,
        )
        return
    }

    // Full-screen session overlays hide navigation chrome completely
    when (val s = sessionState) {
        is SessionUiState.Preparing -> {
            PrepSheetScreen(
                state = s,
                maxTorchIntensity = preferences.maxTorchIntensity,
                onTorchIntensityChange = viewModel::updateMaxTorchIntensity,
                onTestPulse = viewModel::runTestPulse,
                onStartSession = viewModel::startActiveSession,
                onCancel = viewModel::endSession,
            )
            return
        }

        is SessionUiState.Countdown -> {
            CountdownScreen(
                state = s,
                onCancel = viewModel::endSession,
            )
            return
        }

        is SessionUiState.Active -> {
            BlackoutSessionScreen(
                state = s,
                droneVolume = preferences.droneVolume,
                binauralVolume = preferences.binauralVolume,
                onWakeHud = viewModel::wakeSessionHud,
                onTogglePause = viewModel::togglePauseSession,
                onEndSession = viewModel::endSession,
                onDroneVolumeChange = viewModel::updateDroneVolume,
                onBinauralVolumeChange = viewModel::updateBinauralVolume,
            )
            return
        }

        is SessionUiState.Completed -> {
            SessionCompleteScreen(
                state = s,
                onReturnToSanctuary = viewModel::endSession,
            )
            return
        }

        SessionUiState.Idle -> Unit
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val isTopLevel = currentDest?.route != AureoleRoutes.DETAIL

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        val useNavRail = maxWidth >= 840.dp

        val navigateTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            containerColor = ObsidianVoid,
            contentWindowInsets = if (isTopLevel) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AmberHighlight,
                                    selectedTextColor = AmberHighlight,
                                    indicatorColor = AmberContainer,
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AmberHighlight,
                                    selectedTextColor = AmberHighlight,
                                    indicatorColor = AmberContainer,
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AureoleRoutes.SANCTUARY,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(AureoleRoutes.SANCTUARY) {
                        SanctuaryHomeScreen(
                            featuredProgram = viewModel.featuredProgram,
                            programs = filteredPrograms,
                            selectedFilter = selectedFilter,
                            hasTorchHardware = viewModel.hasTorchHardware,
                            onSelectFilter = viewModel::selectFilter,
                            onSelectProgram = { program ->
                                viewModel.selectProgram(program)
                                navController.navigate(AureoleRoutes.DETAIL)
                            },
                        )
                    }
                    composable(AureoleRoutes.SCIENCE) {
                        ScienceScreen()
                    }
                    composable(AureoleRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            hasTorchHardware = viewModel.hasTorchHardware,
                            supportsVariableBrightness = viewModel.supportsVariableBrightness,
                            onDroneVolumeChange = viewModel::updateDroneVolume,
                            onBinauralVolumeChange = viewModel::updateBinauralVolume,
                            onTorchIntensityChange = viewModel::updateMaxTorchIntensity,
                            onHapticsToggle = viewModel::updateHapticsEnabled,
                            onReviewSafety = viewModel::openSafetyReview,
                        )
                    }
                    composable(AureoleRoutes.DETAIL) {
                        ProgramDetailScreen(
                            program = selectedProgram,
                            selectedDurationMinutes = selectedDuration,
                            onSelectDuration = viewModel::selectDuration,
                            onBack = { navController.popBackStack() },
                            onPrepareSession = viewModel::openPreparation,
                        )
                    }
                }
            }
        }
    }
}
