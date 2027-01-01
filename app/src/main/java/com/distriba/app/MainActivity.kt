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
import com.distriba.app.ui.screens.LearnHubScreen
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

private enum class SubScreen(val title: String) {
    NONE(""),
    DISASTERS("Disaster Categories"),
    GUIDE("Preparedness Guide"),
    KIT("Emergency Kit"),
    RELIEF_LEARNING("Relief Learning"),
    STEPS("Distribution Steps"),
    QUIZ("Safety Quiz"),
    AWARENESS("Disaster Awareness"),
    CONTACTS("Emergency Contacts"),
    VOLUNTEER("Volunteer Info"),
    ACHIEVEMENTS("Achievements"),
    NOTIFICATIONS("Notifications")
}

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
                    animationSpec = tween(durationMillis = 380),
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
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }

    val inSubScreen = subScreen != SubScreen.NONE

    Scaffold(
        topBar = {
            DistribaTopBar(
                title = when {
                    inSubScreen -> subScreen.title
                    selected == DistribaDestination.HOME -> "Distriba"
                    else -> selected.label
                },
                subtitle = if (!inSubScreen && selected == DistribaDestination.HOME) "Learn, Prepare, Respond" else null,
                navigationIcon = {
                    if (inSubScreen) {
                        IconButton(onClick = { subScreen = SubScreen.NONE }) {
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
                            subScreen = SubScreen.NONE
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
            Crossfade(
                targetState = Pair(selected, subScreen),
                animationSpec = tween(durationMillis = 220),
                label = "screenTransition"
            ) { (tab, sub) ->
                when (sub) {
                    SubScreen.DISASTERS -> DisastersScreen()
                    SubScreen.GUIDE -> PreparednessGuideScreen()
                    SubScreen.KIT -> EmergencyKitScreen()
                    SubScreen.RELIEF_LEARNING -> ReliefLearningScreen(
                        onOpenSteps = { subScreen = SubScreen.STEPS }
                    )
                    SubScreen.STEPS -> DistributionStepsScreen()
                    SubScreen.QUIZ -> QuizScreen()
                    SubScreen.AWARENESS -> AwarenessScreen()
                    SubScreen.CONTACTS -> EmergencyContactsScreen()
                    SubScreen.VOLUNTEER -> VolunteerScreen()
                    SubScreen.ACHIEVEMENTS -> AchievementsScreen(userName = session.name)
                    SubScreen.NOTIFICATIONS -> NotificationsScreen()
                    SubScreen.NONE -> when (tab) {
                        DistribaDestination.HOME -> HomeScreen(
                            userName = session.name.substringBefore(" "),
                            onViewAlerts = { subScreen = SubScreen.DISASTERS },
                            onViewSupplies = { subScreen = SubScreen.RELIEF_LEARNING },
                            onViewCenters = { subScreen = SubScreen.CONTACTS },
                            onOpenGuide = { subScreen = SubScreen.GUIDE },
                            onOpenKit = { subScreen = SubScreen.KIT },
                            onOpenQuiz = { subScreen = SubScreen.QUIZ },
                            onOpenActivities = { selected = DistribaDestination.ACTIVITIES },
                            onOpenAwareness = { subScreen = SubScreen.AWARENESS }
                        )
                        DistribaDestination.LEARN -> LearnHubScreen(
                            onOpenDisasters = { subScreen = SubScreen.DISASTERS },
                            onOpenGuide = { subScreen = SubScreen.GUIDE },
                            onOpenKit = { subScreen = SubScreen.KIT },
                            onOpenReliefLearning = { subScreen = SubScreen.RELIEF_LEARNING },
                            onOpenSteps = { subScreen = SubScreen.STEPS },
                            onOpenQuiz = { subScreen = SubScreen.QUIZ },
                            onOpenAwareness = { subScreen = SubScreen.AWARENESS },
                            onOpenContacts = { subScreen = SubScreen.CONTACTS },
                            onOpenVolunteer = { subScreen = SubScreen.VOLUNTEER }
                        )
                        DistribaDestination.ACTIVITIES -> ActivitiesScreen()
                        DistribaDestination.PROGRESS -> ProgressDashboardScreen()
                        DistribaDestination.PROFILE -> ProfileScreen(
                            session = session,
                            onLogout = onLogout,
                            onUpdateSession = onUpdateSession,
                            onOpenProgress = { selected = DistribaDestination.PROGRESS },
                            onOpenAchievements = { subScreen = SubScreen.ACHIEVEMENTS },
                            onOpenVolunteer = { subScreen = SubScreen.VOLUNTEER },
                            onOpenNotifications = { subScreen = SubScreen.NOTIFICATIONS }
                        )
                    }
                }
            }
        }
    }
}
