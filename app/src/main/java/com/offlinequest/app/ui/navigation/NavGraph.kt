package com.offlinequest.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.offlinequest.app.core.database.QuestEntity
import com.offlinequest.app.core.theme.ThemeMode
import com.offlinequest.app.ui.MainViewModel
import com.offlinequest.app.ui.companion.CompanionScreen
import com.offlinequest.app.ui.focus.FocusRootScreen
import com.offlinequest.app.ui.home.HomeDashboardScreen
import com.offlinequest.app.ui.onboarding.OnboardingFlow
import com.offlinequest.app.ui.quests.CameraPhotoProofModal
import com.offlinequest.app.ui.quests.QuestsScreen
import com.offlinequest.app.ui.schedules.SchedulesScreen
import com.offlinequest.app.ui.settings.PrivacyDetailsScreen
import com.offlinequest.app.ui.settings.ProPreviewScreen
import com.offlinequest.app.ui.settings.SettingsScreen
import com.offlinequest.app.ui.stats.AnalyticsScreen

private sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    data object Home : BottomTab("home", "Home", Icons.Rounded.Home)
    data object Focus : BottomTab("focus", "Focus", Icons.Rounded.Timer)
    data object Quests : BottomTab("quests", "Quests", Icons.Rounded.EmojiEvents)
    data object Pet : BottomTab("pet", "Pet", Icons.Rounded.Pets)
    data object Stats : BottomTab("stats", "Stats", Icons.Rounded.BarChart)
}

@Composable
fun OfflineQuestRoot(viewModel: MainViewModel) {
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()

    if (!prefs.onboardingCompleted) {
        OnboardingFlow(
            permissions = permissions,
            onRefreshPermissions = { viewModel.refreshPermissionsAndUsage() },
            onComplete = { userName, userAge, goals, feelings, preferredTime, goalHours, companion ->
                viewModel.completeOnboarding(
                    userName = userName,
                    userAge = userAge,
                    goals = goals,
                    feelings = feelings,
                    preferredTime = preferredTime,
                    dailyGoalHours = goalHours,
                    companion = companion
                )
            }
        )
        return
    }

    val quests by viewModel.quests.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val blockedWebsites by viewModel.blockedWebsites.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val photoProofs by viewModel.photoProofs.collectAsStateWithLifecycle()
    val habitatItems by viewModel.habitatItems.collectAsStateWithLifecycle()
    val appBudgets by viewModel.appBudgets.collectAsStateWithLifecycle()
    val activeFocusState by viewModel.activeFocusState.collectAsStateWithLifecycle()
    val todaySteps by viewModel.todaySteps.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val currentSoundscape by viewModel.currentSoundscape.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    // Auto-complete Park Walk quests when step target is reached
    LaunchedEffect(todaySteps, quests) {
        quests.filter {
            !it.isCompleted && it.verificationType == com.offlinequest.app.core.database.QuestVerificationType.STEPS
        }.forEach { stepQuest ->
            if (todaySteps >= stepQuest.targetValue) {
                viewModel.completeStepQuestIfReached(stepQuest, todaySteps)
            }
        }
    }

    var cameraQuest by remember { mutableStateOf<QuestEntity?>(null) }

    val navController = rememberNavController()
    val tabs = listOf(BottomTab.Home, BottomTab.Focus, BottomTab.Quests, BottomTab.Pet, BottomTab.Stats)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabs.map { it.route } && !activeFocusState.isActive && !activeFocusState.isCompleted

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    val strings = com.offlinequest.app.core.i18n.LocalAppStrings.current
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            val localizedLabel = when (tab) {
                                BottomTab.Home -> strings.navHome
                                BottomTab.Focus -> strings.navFocus
                                BottomTab.Quests -> strings.navQuests
                                BottomTab.Pet -> strings.navPet
                                BottomTab.Stats -> strings.navStats
                            }
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = localizedLabel) },
                                label = { Text(localizedLabel) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BottomTab.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomTab.Home.route) {
                    HomeDashboardScreen(
                        prefs = prefs,
                        analytics = analytics,
                        permissions = permissions,
                        featuredQuest = quests.firstOrNull { !it.isCompleted } ?: quests.firstOrNull(),
                        onStartFocusClick = { navController.navigate(BottomTab.Focus.route) },
                        onQuestClick = { navController.navigate(BottomTab.Quests.route) },
                        onPlannerClick = { navController.navigate("planner") },
                        onChatClick = { navController.navigate("chat") },
                        onCompanionClick = { navController.navigate(BottomTab.Pet.route) },
                        onStatsClick = { navController.navigate(BottomTab.Stats.route) },
                        onSettingsClick = { navController.navigate("settings") },
                        onToggleTheme = {
                            val next = if (prefs.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                            viewModel.setThemeMode(next)
                        }
                    )
                }

                composable(BottomTab.Focus.route) {
                    FocusRootScreen(
                        activeState = activeFocusState,
                        prefs = prefs,
                        installedApps = installedApps,
                        currentSoundscape = currentSoundscape,
                        onStartSession = viewModel::startFocusSession,
                        onTogglePause = viewModel::toggleFocusPause,
                        onEndEarly = viewModel::endFocusEarly,
                        onSelectSoundscape = viewModel::selectSoundscape,
                        onAcknowledgeComplete = viewModel::acknowledgeFocusCompletion,
                        onOpenSchedules = { navController.navigate("schedules") },
                        onOpenBlockerHub = { navController.navigate("blocker") }
                    )
                }

                composable(BottomTab.Quests.route) {
                    QuestsScreen(
                        quests = quests,
                        photoProofs = photoProofs,
                        todaySteps = todaySteps,
                        onQuestAction = viewModel::incrementOrCompleteQuest,
                        onOpenCameraForQuest = { cameraQuest = it },
                        onAddSimulatedSteps = { viewModel.addSimulatedSteps(500) },
                        onOpenAiCoach = { navController.navigate("chat") },
                        onCreateCustomQuest = viewModel::createCustomQuest
                    )
                }

                composable(BottomTab.Pet.route) {
                    CompanionScreen(
                        prefs = prefs,
                        habitatItems = habitatItems,
                        onBuyOrToggleItem = viewModel::buyOrToggleHabitatItem
                    )
                }

                composable(BottomTab.Stats.route) {
                    AnalyticsScreen(
                        prefs = prefs,
                        analytics = analytics,
                        budgets = appBudgets,
                        onChangeRangeDays = { days -> viewModel.refreshPermissionsAndUsage(days) },
                        onSetAppBudget = viewModel::setAppDailyBudget
                    )
                }

                composable("schedules") {
                    SchedulesScreen(
                        schedules = schedules,
                        onBack = { navController.popBackStack() },
                        onToggleSchedule = viewModel::toggleSchedule,
                        onAddSchedule = { name, sh, sm, eh, em, mask, prof ->
                            viewModel.addSchedule(name, sh, sm, eh, em, mask, prof, emptySet())
                        },
                        onDeleteSchedule = viewModel::deleteSchedule
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        prefs = prefs,
                        permissions = permissions,
                        onBack = { navController.popBackStack() },
                        onSetUserName = viewModel::setUserName,
                        onSetLanguage = viewModel::setAppLanguage,
                        onSetGoalHours = viewModel::setDailyGoalHours,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetNotifications = viewModel::setNotificationsEnabled,
                        onSetAiEnabled = viewModel::setAiEnabled,
                        onSetAiProvider = viewModel::setAiProvider,
                        onSaveGeminiKey = viewModel::setGeminiApiKey,
                        onSaveOpenAiKey = viewModel::setOpenAiApiKey,
                        onTestAiConnection = viewModel::testAiConnection,
                        onOpenSchedules = { navController.navigate("schedules") },
                        onOpenPrivacyDetails = { navController.navigate("privacy") },
                        onOpenProPreview = { navController.navigate("pro") },
                        onRefreshPermissions = { viewModel.refreshPermissionsAndUsage() },
                        onExportData = viewModel::exportBackup,
                        onShareApk = viewModel::shareApk,
                        onDeleteAllData = viewModel::deleteAllData,
                        onSimulateSteps = { viewModel.addSimulatedSteps(500) }
                    )
                }

                composable("privacy") {
                    PrivacyDetailsScreen(onBack = { navController.popBackStack() })
                }

                composable("pro") {
                    ProPreviewScreen(
                        isProUnlocked = prefs.isProUnlocked,
                        onTogglePro = viewModel::setProUnlocked,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("planner") {
                    com.offlinequest.app.ui.planner.NotesAndRoutineScreen(
                        routines = routines,
                        notes = notes,
                        onBack = { navController.popBackStack() },
                        onToggleRoutineDone = viewModel::toggleRoutineCompleted,
                        onToggleRoutineBot = viewModel::toggleRoutineBotNotify,
                        onDeleteRoutine = viewModel::deleteRoutine,
                        onAddRoutine = viewModel::saveRoutine,
                        onSaveNote = viewModel::saveNote,
                        onTogglePinNote = viewModel::togglePinNote,
                        onDeleteNote = viewModel::deleteNote
                    )
                }

                composable("chat") {
                    com.offlinequest.app.ui.chat.LeafyChatScreen(
                        prefs = prefs,
                        messages = chatMessages,
                        isLoading = isAiLoading,
                        onBack = { navController.popBackStack() },
                        onSendMessage = viewModel::sendAiChatMessage,
                        onSaveToNotes = { title, content ->
                            viewModel.saveNote(
                                title = title,
                                content = content,
                                colorTag = "HONEY",
                                isPinned = false
                            )
                        },
                        onAddAsQuest = { title ->
                            viewModel.createCustomQuest(
                                title = title,
                                subtitle = "Suggested by Leafy AI",
                                category = com.offlinequest.app.core.database.QuestCategory.CUSTOM,
                                verificationType = com.offlinequest.app.core.database.QuestVerificationType.CHECK,
                                targetValue = 1,
                                frequency = com.offlinequest.app.core.database.QuestFrequency.DAILY
                            )
                        },
                        onClearChat = viewModel::clearAiChat,
                        onOpenSettings = { navController.navigate("settings") }
                    )
                }

                composable("blocker") {
                    com.offlinequest.app.ui.blocker.BlockerHubScreen(
                        websites = blockedWebsites,
                        appBudgets = appBudgets,
                        blockShortsReels = prefs.blockShortsReels,
                        onBack = { navController.popBackStack() },
                        onToggleShortsReels = viewModel::toggleShortsReels,
                        onToggleWebsite = viewModel::toggleWebsite,
                        onToggleWebsiteMode = viewModel::toggleWebsiteMode,
                        onAddWebsite = viewModel::addWebsite,
                        onDeleteWebsite = viewModel::deleteWebsite,
                        onDeleteBudget = viewModel::deleteAppBudget
                    )
                }
            }
        }

        cameraQuest?.let { quest ->
            CameraPhotoProofModal(
                questTitle = quest.title,
                onPhotoCaptured = { path, caption ->
                    viewModel.completeQuestWithPhoto(quest, path, caption)
                    cameraQuest = null
                },
                onDismiss = { cameraQuest = null }
            )
        }
    }
}
