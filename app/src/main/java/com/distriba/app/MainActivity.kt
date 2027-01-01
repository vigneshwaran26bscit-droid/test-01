package com.distriba.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.distriba.app.data.model.UserSession
import com.distriba.app.data.repository.DistribaDatabase
import com.distriba.app.ui.components.DistribaTopBar
import com.distriba.app.ui.components.EmptyStateView
import com.distriba.app.ui.navigation.DistribaDestination
import com.distriba.app.ui.screens.AchievementsScreen
import com.distriba.app.ui.screens.ActivitiesScreen
import com.distriba.app.ui.screens.AuthScreen
import com.distriba.app.ui.screens.AwarenessScreen
import com.distriba.app.ui.screens.DisastersScreen
import com.distriba.app.ui.screens.DistributionStepsScreen
import com.distriba.app.ui.screens.EmergencyContactsScreen
import com.distriba.app.ui.screens.EmergencyKitScreen
import com.distriba.app.ui.screens.HomeScreen
import com.distriba.app.ui.screens.NotificationsScreen
import com.distriba.app.ui.screens.OnboardingScreen
import com.distriba.app.ui.screens.PreparednessGuideScreen
import com.distriba.app.ui.screens.ProfileScreen
import com.distriba.app.ui.screens.ProgressDashboardScreen
import com.distriba.app.ui.screens.QuizScreen
import com.distriba.app.ui.screens.ReliefLearningScreen
import com.distriba.app.ui.screens.SplashScreen
import com.distriba.app.ui.screens.VolunteerScreen
import com.distriba.app.ui.theme.DistribaTheme

private enum class AppStage { SPLASH, ONBOARDING, AUTH, MAIN }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DistribaTheme {
                val db = remember { DistribaDatabase.getInstance(this) }
                var stage by remember { mutableStateOf(AppStage.SPLASH) }
                var session by remember { mutableStateOf<UserSession?>(db.getLastProfile()) }

                Crossfade(
                    targetState = stage,
                    animationSpec = tween(durationMillis = 400),
                    label = "appStageTransition"
                ) { current ->
                    when (current) {
                        AppStage.SPLASH -> SplashScreen(
                            onFinished = {
                                stage = if (session != null) AppStage.MAIN else AppStage.ONBOARDING
                            }
                        )
                        AppStage.ONBOARDING -> OnboardingScreen(onFinished = { stage = AppStage.AUTH })
                        AppStage.AUTH -> AuthScreen(
                            onAuthenticated = { user ->
                                db.upsertProfile(user)
                                session = user
                                stage = AppStage.MAIN
                            }
                        )
                        AppStage.MAIN -> DistribaRoot(
                            session = session ?: UserSession("Guest Responder", "guest@distriba.local", true),
                            onUpdateSession = { updated -> session = updated },
                            onLogout = {
                                session?.let { db.deleteProfile(it.email) }
                                session = null
                                stage = AppStage.AUTH
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DistribaRoot(
    session: UserSession,
    onUpdateSession: (UserSession) -> Unit,
    onLogout: () -> Unit
) {
    var selected by remember { mutableStateOf(DistribaDestination.HOME) }
    var showGuide by remember { mutableStateOf(false) }
    var showKit by remember { mutableStateOf(false) }
    var showSteps by remember { mutableStateOf(false) }
    var showQuiz by remember { mutableStateOf(false) }
    var showActivities by remember { mutableStateOf(false) }
    var showProgress by remember { mutableStateOf(false) }
    var showAchievements by remember { mutableStateOf(false) }
    var showAwareness by remember { mutableStateOf(false) }
    var showVolunteer by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }

    val inSubScreen = showGuide || showKit || showSteps || showQuiz ||
        showActivities || showProgress || showAchievements || showAwareness ||
        showVolunteer || showNotifications

    fun clearSubScreens() {
        showGuide = false
        showKit = false
        showSteps = false
        showQuiz = false
        showActivities = false
        showProgress = false
        showAchievements = false
        showAwareness = false
        showVolunteer = false
        showNotifications = false
    }

    Scaffold(
        topBar = {
            DistribaTopBar(
                title = when {
                    showGuide -> "Preparedness Guide"
                    showKit -> "Emergency Kit"
                    showSteps -> "Distribution Steps"
                    showQuiz -> "Safety Quiz"
                    showActivities -> "Activities"
                    showProgress -> "Progress Dashboard"
                    showAchievements -> "Achievements"
                    showAwareness -> "Disaster Awareness"
                    showVolunteer -> "Volunteer Info"
                    showNotifications -> "Notifications"
                    selected == DistribaDestination.HOME -> "Distriba"
                    else -> selected.label
                },
                subtitle = if (!inSubScreen && selected == DistribaDestination.HOME) "Learn, Prepare, Respond" else null,
                navigationIcon = {
                    if (inSubScreen) {
                        IconButton(onClick = { clearSubScreens() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                DistribaDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = !inSubScreen && selected == destination,
                        onClick = {
                            clearSubScreens()
                            selected = destination
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                showGuide -> PreparednessGuideScreen()
                showKit -> EmergencyKitScreen()
                showSteps -> DistributionStepsScreen()
                showQuiz -> QuizScreen()
                showActivities -> ActivitiesScreen()
                showProgress -> ProgressDashboardScreen()
                showAchievements -> AchievementsScreen(userName = session.name)
                showAwareness -> AwarenessScreen()
                showVolunteer -> VolunteerScreen()
                showNotifications -> NotificationsScreen()
                else -> when (selected) {
                    DistribaDestination.HOME -> HomeScreen(
                        userName = session.name.substringBefore(" "),
                        onViewAlerts = { selected = DistribaDestination.ALERTS },
                        onViewSupplies = { selected = DistribaDestination.SUPPLIES },
                        onViewCenters = { selected = DistribaDestination.CENTERS },
                        onOpenGuide = { showGuide = true },
                        onOpenKit = { showKit = true },
                        onOpenQuiz = { showQuiz = true },
                        onOpenActivities = { showActivities = true },
                        onOpenAwareness = { showAwareness = true }
                    )
                    DistribaDestination.ALERTS -> DisastersScreen()
                    DistribaDestination.SUPPLIES -> ReliefLearningScreen(
                        onOpenSteps = { showSteps = true }
                    )
                    DistribaDestination.CENTERS -> EmergencyContactsScreen()
                    DistribaDestination.PROFILE -> ProfileScreen(
                        session = session,
                        onLogout = onLogout,
                        onUpdateSession = onUpdateSession,
                        onOpenProgress = { showProgress = true },
                        onOpenAchievements = { showAchievements = true },
                        onOpenVolunteer = { showVolunteer = true },
                        onOpenNotifications = { showNotifications = true }
                    )
                    else -> EmptyStateView(
                        icon = Icons.Filled.Build,
                        title = "${selected.label} Module",
                        description = "Ready to be built in the next step."
                    )
                }
            }
        }
    }
}
