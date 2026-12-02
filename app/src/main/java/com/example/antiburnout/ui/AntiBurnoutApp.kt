package com.example.antiburnout.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.antiburnout.R
import com.example.antiburnout.ui.breaks.BreakTimerScreen
import com.example.antiburnout.ui.breaks.BreaksScreen
import com.example.antiburnout.ui.breaks.BreaksViewModel
import com.example.antiburnout.ui.home.HomeScreen
import com.example.antiburnout.ui.journal.JournalScreen
import com.example.antiburnout.ui.journal.JournalViewModel
import com.example.antiburnout.ui.journal.NewCheckInScreen
import com.example.antiburnout.ui.planner.PlannerScreen
import com.example.antiburnout.ui.sessions.SessionDetailScreen
import com.example.antiburnout.ui.sessions.SessionsScreen
import com.example.antiburnout.ui.sessions.SessionsUiState
import com.example.antiburnout.ui.sessions.SessionsViewModel
import com.example.antiburnout.ui.settings.SettingsScreen
import com.example.antiburnout.ui.settings.SettingsViewModel

enum class AntiBurnoutScreen(@StringRes val title: Int, val icon: ImageVector) {
    Home(title = R.string.home, icon = Icons.Filled.Home),
    Sessions(title = R.string.sessions, icon = Icons.Filled.History),
    Breaks(title = R.string.breaks, icon = Icons.Filled.SelfImprovement),
    Journal(title = R.string.journal, icon = Icons.Filled.EditNote),
    Planner(title = R.string.planner, icon = Icons.Filled.Schedule),
    Settings(title = R.string.settings, icon = Icons.Filled.Settings),
    BreakTimer(title = R.string.break_timer, icon = Icons.Filled.Timer),
    NewCheckIn(title = R.string.new_check_in, icon = Icons.Filled.Add),
    SessionDetail(title = R.string.session_details, icon = Icons.Filled.Info)
}

/** The five tabs. Phones show them in a bottom bar, tablets in a rail down the side. */
private val navigationTabs = listOf(
    AntiBurnoutScreen.Home,
    AntiBurnoutScreen.Sessions,
    AntiBurnoutScreen.Breaks,
    AntiBurnoutScreen.Journal,
    AntiBurnoutScreen.Planner
)

/** The tab to light up. Screens you open from a tab keep that tab lit. */
val AntiBurnoutScreen.tab: AntiBurnoutScreen
    get() = when (this) {
        AntiBurnoutScreen.SessionDetail -> AntiBurnoutScreen.Sessions
        AntiBurnoutScreen.BreakTimer -> AntiBurnoutScreen.Breaks
        AntiBurnoutScreen.NewCheckIn -> AntiBurnoutScreen.Journal
        else -> this
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AntiBurnoutAppBar(
    currentScreen: AntiBurnoutScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button)
                    )
                }
            }
        },
        actions = {
            if (currentScreen != AntiBurnoutScreen.Settings) {
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings)
                    )
                }
            }
        }
    )
}

@Composable
fun AntiBurnoutBottomBar(
    currentScreen: AntiBurnoutScreen,
    onTabSelected: (AntiBurnoutScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        navigationTabs.forEach { screen ->
            NavigationBarItem(
                selected = currentScreen.tab == screen,
                onClick = { onTabSelected(screen) },
                icon = { Icon(imageVector = screen.icon, contentDescription = null) },
                label = { Text(stringResource(screen.title)) }
            )
        }
    }
}

@Composable
fun AntiBurnoutNavigationRail(
    currentScreen: AntiBurnoutScreen,
    onTabSelected: (AntiBurnoutScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(modifier = modifier) {
        navigationTabs.forEach { screen ->
            NavigationRailItem(
                selected = currentScreen.tab == screen,
                onClick = { onTabSelected(screen) },
                icon = { Icon(imageVector = screen.icon, contentDescription = null) },
                label = { Text(stringResource(screen.title)) }
            )
        }
    }
}

@Composable
fun AntiBurnoutApp(
    windowSize: WindowWidthSizeClass,
    sessionsViewModel: SessionsViewModel = viewModel(factory = SessionsViewModel.Factory),
    breaksViewModel: BreaksViewModel = viewModel(factory = BreaksViewModel.Factory),
    journalViewModel: JournalViewModel = viewModel(factory = JournalViewModel.Factory),
    settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    // A route with an argument looks like "SessionDetail/{sessionId}", so keep the part before /
    val currentScreen = AntiBurnoutScreen.valueOf(
        backStackEntry?.destination?.route?.substringBefore("/") ?: AntiBurnoutScreen.Home.name
    )
    val useNavigationRail = windowSize != WindowWidthSizeClass.Compact
    val userPreferences by settingsViewModel.userPreferences.collectAsState()
    val journalUiState by journalViewModel.journalUiState.collectAsState()
    // Home and Session details both need the sessions once they've loaded
    val sessions = (sessionsViewModel.sessionsUiState as? SessionsUiState.Success)?.sessions.orEmpty()

    val navigateToTab: (AntiBurnoutScreen) -> Unit = { screen ->
        navController.navigate(screen.name) {
            // Keep only one copy of each tab, and remember how far you scrolled
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            AntiBurnoutAppBar(
                currentScreen = currentScreen,
                canNavigateBack = currentScreen !in navigationTabs,
                navigateUp = { navController.navigateUp() },
                onSettingsClick = { navController.navigate(AntiBurnoutScreen.Settings.name) }
            )
        },
        bottomBar = {
            if (!useNavigationRail) {
                AntiBurnoutBottomBar(currentScreen = currentScreen, onTabSelected = navigateToTab)
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavigationRail) {
                AntiBurnoutNavigationRail(currentScreen = currentScreen, onTabSelected = navigateToTab)
            }
            NavHost(
                navController = navController,
                startDestination = AntiBurnoutScreen.Home.name,
                modifier = Modifier.weight(1f)
            ) {
                composable(route = AntiBurnoutScreen.Home.name) {
                    HomeScreen(
                        name = userPreferences.name,
                        sessions = sessions,
                        dailyLimitMinutes = userPreferences.dailyLimitMinutes,
                        latestCheckIn = journalUiState.checkIns.firstOrNull(),
                        onTakeBreak = { navigateToTab(AntiBurnoutScreen.Breaks) },
                        onCheckIn = { navController.navigate(AntiBurnoutScreen.NewCheckIn.name) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(route = AntiBurnoutScreen.Sessions.name) {
                    SessionsScreen(
                        sessionsUiState = sessionsViewModel.sessionsUiState,
                        dailyLimitMinutes = userPreferences.dailyLimitMinutes,
                        onSessionClick = { session ->
                            navController.navigate("${AntiBurnoutScreen.SessionDetail.name}/${session.id}")
                        },
                        retryAction = sessionsViewModel::getSessions,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(
                    route = "${AntiBurnoutScreen.SessionDetail.name}/{sessionId}",
                    arguments = listOf(navArgument("sessionId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val sessionId = backStackEntry.arguments?.getInt("sessionId")
                    sessions.find { it.id == sessionId }?.let { session ->
                        SessionDetailScreen(
                            session = session,
                            daySessions = sessions.filter { it.day == session.day },
                            dailyLimitMinutes = userPreferences.dailyLimitMinutes,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                composable(route = AntiBurnoutScreen.Breaks.name) {
                    BreaksScreen(
                        breaksUiState = breaksViewModel.breaksUiState,
                        selectedCategory = breaksViewModel.selectedCategory,
                        onCategorySelected = breaksViewModel::selectCategory,
                        onBreakClick = { breakIdea ->
                            breaksViewModel.openBreak(breakIdea)
                            navController.navigate(AntiBurnoutScreen.BreakTimer.name)
                        },
                        retryAction = breaksViewModel::getBreakIdeas,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(route = AntiBurnoutScreen.BreakTimer.name) {
                    breaksViewModel.breakTimer?.let { breakTimer ->
                        BreakTimerScreen(
                            breakTimer = breakTimer,
                            isRunning = breaksViewModel.isTimerRunning,
                            onStart = breaksViewModel::startTimer,
                            onPause = breaksViewModel::pauseTimer,
                            onReset = breaksViewModel::resetTimer,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                composable(route = AntiBurnoutScreen.Journal.name) {
                    JournalScreen(
                        journalUiState = journalUiState,
                        onAddCheckIn = { navController.navigate(AntiBurnoutScreen.NewCheckIn.name) },
                        onDeleteCheckIn = journalViewModel::deleteCheckIn,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(route = AntiBurnoutScreen.NewCheckIn.name) {
                    NewCheckInScreen(
                        checkIn = journalViewModel.newCheckIn,
                        onCheckInChange = journalViewModel::updateNewCheckIn,
                        onSave = {
                            journalViewModel.saveCheckIn()
                            navController.navigateUp()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(route = AntiBurnoutScreen.Planner.name) {
                    PlannerScreen(userPreferences = userPreferences, modifier = Modifier.fillMaxSize())
                }
                composable(route = AntiBurnoutScreen.Settings.name) {
                    SettingsScreen(
                        userPreferences = userPreferences,
                        nameInput = settingsViewModel.nameInput,
                        onNameChange = settingsViewModel::updateName,
                        onFocusMinutesChange = settingsViewModel::updateFocusMinutes,
                        onBreakMinutesChange = settingsViewModel::updateBreakMinutes,
                        onDailyLimitChange = settingsViewModel::updateDailyLimitMinutes,
                        onDarkModeChange = settingsViewModel::updateDarkMode,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
