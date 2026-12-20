package com.gmvp.parayan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gmvp.parayan.data.prefs.AppPreferences
import com.gmvp.parayan.ui.components.MandirBackground
import com.gmvp.parayan.ui.i18n.LocalGmvpStrings
import com.gmvp.parayan.ui.i18n.stringsFor
import com.gmvp.parayan.ui.navigation.GmvpRoute
import com.gmvp.parayan.ui.screens.AuthScreen
import com.gmvp.parayan.ui.screens.CalendarRemindersScreen
import com.gmvp.parayan.ui.screens.GranthReaderScreen
import com.gmvp.parayan.ui.screens.GroupDetailScreen
import com.gmvp.parayan.ui.screens.GroupsScreen
import com.gmvp.parayan.ui.screens.HomeScreen
import com.gmvp.parayan.ui.screens.LeaderboardScreen
import com.gmvp.parayan.ui.screens.MoreAboutCreditsScreen
import com.gmvp.parayan.ui.screens.OnboardingScreen
import com.gmvp.parayan.ui.screens.RecordingScreen
import com.gmvp.parayan.ui.theme.GmvpTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as GmvpApplication
        setContent {
            GmvpAppRoot(app)
        }
    }
}

private data class BottomNavItem(
    val route: GmvpRoute,
    val icon: ImageVector,
    val label: String
)

@Composable
private fun GmvpAppRoot(app: GmvpApplication) {
    val scope = rememberCoroutineScope()
    val language by app.preferences.languageFlow.collectAsState(initial = com.gmvp.parayan.ui.i18n.AppLanguage.ENGLISH)
    val onboardingDone by app.preferences.onboardingDoneFlow.collectAsState(initial = false)
    val audioEnabled by app.preferences.audioEnabledFlow.collectAsState(initial = true)
    val onePageMode by app.preferences.onePageModeFlow.collectAsState(initial = true)
    val reminders by app.preferences.remindersFlow.collectAsState(initial = AppPreferences.defaultReminders())

    val currentUser by app.repository.currentUser.collectAsState()
    val groups by app.repository.groups.collectAsState()
    val messagesByGroup by app.repository.messagesByGroup.collectAsState()
    val photosByGroup by app.repository.photosByGroup.collectAsState()
    val history by app.repository.history.collectAsState()
    val recordings by app.repository.recordings.collectAsState()
    val leaderboard by app.repository.leaderboard.collectAsState()

    val strings = stringsFor(language)

    GmvpTheme {
        CompositionLocalProvider(LocalGmvpStrings provides strings) {
            val navController = rememberNavController()
            val startDestination: GmvpRoute = when {
                !onboardingDone -> GmvpRoute.Onboarding
                currentUser == null -> GmvpRoute.Auth
                else -> GmvpRoute.Home
            }

            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            val showBottomBar = currentUser != null && listOf(
                GmvpRoute.Home::class,
                GmvpRoute.Granth::class,
                GmvpRoute.Groups::class,
                GmvpRoute.Calendar::class,
                GmvpRoute.More::class
            ).any { routeClass -> currentDestination?.hasRoute(routeClass) == true }

            val bottomItems = listOf(
                BottomNavItem(GmvpRoute.Home, Icons.Rounded.Home, strings.navHome),
                BottomNavItem(GmvpRoute.Granth(), Icons.Rounded.AutoStories, strings.navGranth),
                BottomNavItem(GmvpRoute.Groups, Icons.Rounded.Groups, strings.navGroups),
                BottomNavItem(GmvpRoute.Calendar, Icons.Rounded.CalendarMonth, strings.navCalendar),
                BottomNavItem(GmvpRoute.More, Icons.Rounded.MoreHoriz, strings.navMore)
            )

            MandirBackground {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                bottomItems.forEach { item ->
                                    val selected = when (item.route) {
                                        is GmvpRoute.Granth -> currentDestination?.hasRoute(GmvpRoute.Granth::class) == true
                                        else -> currentDestination?.hasRoute(item.route::class) == true
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        composable<GmvpRoute.Onboarding> {
                            OnboardingScreen(
                                selectedLanguage = language,
                                onSelectLanguage = { lang -> scope.launch { app.preferences.setLanguage(lang) } },
                                onComplete = {
                                    scope.launch { app.preferences.setOnboardingDone(true) }
                                    val next = if (currentUser != null) GmvpRoute.Home else GmvpRoute.Auth
                                    navController.navigate(next) {
                                        popUpTo<GmvpRoute.Onboarding> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<GmvpRoute.Auth> {
                            AuthScreen(
                                isFirebaseConfigured = app.repository.isFirebaseConfigured,
                                onGoogleTokenReceived = { token -> app.repository.signInWithGoogleIdToken(token) },
                                onPreviewMode = { app.repository.enterPreviewMode() },
                                onAuthenticated = {
                                    navController.navigate(GmvpRoute.Home) {
                                        popUpTo<GmvpRoute.Auth> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<GmvpRoute.Home> {
                            val user = currentUser ?: return@composable
                            HomeScreen(
                                contentPadding = innerPadding,
                                user = user,
                                leaderboard = leaderboard,
                                floatingAlerts = app.repository.unclaimedFloatingAlerts(),
                                onAcceptFloating = { gid, num -> app.repository.acceptFloatingAdhyay(gid, num) },
                                onOpenReader = { num -> navController.navigate(GmvpRoute.Granth(num)) },
                                onOpenGroups = { navController.navigate(GmvpRoute.Groups) },
                                onOpenCalendar = { navController.navigate(GmvpRoute.Calendar) },
                                onOpenLeaderboard = { navController.navigate(GmvpRoute.Leaderboard) },
                                onOpenRecording = { navController.navigate(GmvpRoute.Recording) }
                            )
                        }

                        composable<GmvpRoute.Granth> { entry ->
                            val user = currentUser ?: return@composable
                            val args = entry.toRoute<GmvpRoute.Granth>()
                            GranthReaderScreen(
                                contentPadding = innerPadding,
                                initialAdhyay = args.adhyayNumber,
                                user = user,
                                granthRepo = app.granthRepository,
                                audioEnabled = audioEnabled,
                                onePageMode = onePageMode,
                                onToggleAudio = { enabled -> scope.launch { app.preferences.setAudioEnabled(enabled) } },
                                onToggleOnePageMode = { enabled -> scope.launch { app.preferences.setOnePageMode(enabled) } },
                                onPlayBell = { app.audioManager.playBell() },
                                onPlayEndingMusic = { app.audioManager.playArzavEnding() },
                                onCompleteAdhyay = { num -> app.repository.completeAdhyay(num) },
                                onCompleteDailyPage = { num, page -> app.repository.completeDailyPage(num, page) }
                            )
                        }

                        composable<GmvpRoute.Groups> {
                            val user = currentUser ?: return@composable
                            GroupsScreen(
                                contentPadding = innerPadding,
                                user = user,
                                groups = groups,
                                onJoinGroup = { gid -> app.repository.joinGroup(gid) },
                                onCreateGroup = { title, loc, welcome, mode, photoUri ->
                                    app.repository.createGroup(title, loc, welcome, mode, photoUri)?.let { created ->
                                        navController.navigate(GmvpRoute.GroupDetail(created.id))
                                    }
                                },
                                onOpenGroup = { gid -> navController.navigate(GmvpRoute.GroupDetail(gid)) }
                            )
                        }

                        composable<GmvpRoute.GroupDetail> { entry ->
                            val user = currentUser ?: return@composable
                            val args = entry.toRoute<GmvpRoute.GroupDetail>()
                            val grp = groups.firstOrNull { it.id == args.groupId } ?: return@composable
                            GroupDetailScreen(
                                contentPadding = innerPadding,
                                group = grp,
                                user = user,
                                messages = messagesByGroup[grp.id].orEmpty(),
                                photos = photosByGroup[grp.id].orEmpty(),
                                onBack = { navController.popBackStack() },
                                onAllocateRandomly = { app.repository.allocateRandomly(grp.id) },
                                onReleaseToFloating = { num -> app.repository.releaseToFloating(grp.id, num) },
                                onAcceptFloating = { num -> app.repository.acceptFloatingAdhyay(grp.id, num) },
                                onReadAdhyay = { num -> navController.navigate(GmvpRoute.Granth(num)) },
                                onSendMessage = { text -> app.repository.sendMessage(grp.id, text) },
                                onAddPhoto = { url, caption -> app.repository.addGroupPhoto(grp.id, url, caption) },
                                onDeletePhoto = { pid -> app.repository.deleteGroupPhoto(grp.id, pid) }
                            )
                        }

                        composable<GmvpRoute.Calendar> {
                            val user = currentUser ?: return@composable
                            CalendarRemindersScreen(
                                contentPadding = innerPadding,
                                user = user,
                                history = history,
                                reminders = reminders,
                                onUpdateReminders = { updated ->
                                    scope.launch {
                                        app.preferences.saveReminders(updated)
                                        updated.forEach { app.reminderScheduler.scheduleRule(it) }
                                    }
                                }
                            )
                        }

                        composable<GmvpRoute.Leaderboard> {
                            LeaderboardScreen(
                                contentPadding = innerPadding,
                                stats = leaderboard,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<GmvpRoute.Recording> {
                            RecordingScreen(
                                contentPadding = innerPadding,
                                recordings = recordings,
                                onBack = { navController.popBackStack() },
                                onSaveRecording = { title, adhyay, dur, path ->
                                    app.repository.saveRecording(title, adhyay, dur, path)
                                },
                                onUploadRecording = { rec -> app.repository.uploadRecordingToFirebase(rec) }
                            )
                        }

                        composable<GmvpRoute.More> {
                            val user = currentUser ?: return@composable
                            MoreAboutCreditsScreen(
                                contentPadding = innerPadding,
                                user = user,
                                selectedLanguage = language,
                                isFirebaseConfigured = app.repository.isFirebaseConfigured,
                                onSelectLanguage = { lang -> scope.launch { app.preferences.setLanguage(lang) } },
                                onOpenLeaderboard = { navController.navigate(GmvpRoute.Leaderboard) },
                                onOpenRecording = { navController.navigate(GmvpRoute.Recording) },
                                onSignOut = {
                                    app.repository.signOut()
                                    navController.navigate(GmvpRoute.Auth) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
