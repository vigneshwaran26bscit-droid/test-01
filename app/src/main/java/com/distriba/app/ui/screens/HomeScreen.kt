package com.distriba.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.model.ActivityType
import com.distriba.app.data.model.RecentActivity
import com.distriba.app.data.repository.SampleData
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.QuickActionTile
import com.distriba.app.ui.components.SectionHeader
import com.distriba.app.ui.components.StatCard
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueBright
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.InfoBlue
import com.distriba.app.ui.theme.InfoBlueContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

@Composable
fun HomeScreen(
    userName: String = "Responder",
    onViewAlerts: () -> Unit = {},
    onViewSupplies: () -> Unit = {},
    onViewCenters: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenKit: () -> Unit = {},
    onOpenQuiz: () -> Unit = {},
    onOpenActivities: () -> Unit = {},
    onOpenAwareness: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val metrics = SampleData.metrics
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Welcome Banner
        item {
            WelcomeBanner(
                userName = userName,
                activeAlerts = metrics.activeAlerts,
                openCenters = metrics.openCenters
            )
        }

        // 2. Quick Navigation
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Alerts", Icons.Filled.NotificationsActive, onViewAlerts, Modifier.weight(1f))
                QuickActionTile("Kit List", Icons.Filled.Inventory2, onOpenKit, Modifier.weight(1f))
                QuickActionTile("Quiz", Icons.Filled.School, onOpenQuiz, Modifier.weight(1f))
                QuickActionTile("Centers", Icons.Filled.LocationOn, onViewCenters, Modifier.weight(1f))
            }
        }

        // 3. Disaster Preparedness Card
        item {
            SectionHeader(title = "Disaster Preparedness", actionLabel = "Open Guide", onActionClick = onOpenGuide)
            Spacer(modifier = Modifier.height(6.dp))
            PreparednessCard(
                score = metrics.preparednessScore,
                completedModules = metrics.completedModules,
                totalModules = metrics.totalModules,
                onClick = onOpenGuide
            )
        }

        // 4. Relief Distribution Metrics
        item {
            SectionHeader(title = "Relief Distribution", actionLabel = "Inventory", onActionClick = onViewSupplies)
            Spacer(modifier = Modifier.height(6.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Active Alerts", metrics.activeAlerts.toString(), Icons.Filled.Warning, EmergencyRed, EmergencyRedContainer, Modifier.weight(1f))
                        StatCard("Open Centers", metrics.openCenters.toString(), Icons.Filled.LocationOn, SafeGreen, SafeGreenContainer, Modifier.weight(1f))
                        StatCard("Families Helped", metrics.familiesAssisted.toString(), Icons.Filled.Groups, InfoBlue, InfoBlueContainer, Modifier.weight(1f))
                        StatCard("Dispatches", metrics.pendingDispatches.toString(), Icons.Filled.LocalShipping, WarningAmber, WarningAmberContainer, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("Active Alerts", metrics.activeAlerts.toString(), Icons.Filled.Warning, EmergencyRed, EmergencyRedContainer, Modifier.weight(1f))
                            StatCard("Open Centers", metrics.openCenters.toString(), Icons.Filled.LocationOn, SafeGreen, SafeGreenContainer, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("Families Helped", metrics.familiesAssisted.toString(), Icons.Filled.Groups, InfoBlue, InfoBlueContainer, Modifier.weight(1f))
                            StatCard("Dispatches", metrics.pendingDispatches.toString(), Icons.Filled.LocalShipping, WarningAmber, WarningAmberContainer, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 5. Emergency Information Card
        item {
            SectionHeader(title = "Practice & Save Progress", actionLabel = "Activities", onActionClick = onOpenActivities)
            Spacer(modifier = Modifier.height(6.dp))
            DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenActivities) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(
                        icon = Icons.Filled.CheckCircle,
                        tint = BrandBlue,
                        containerColor = BrandBlueSoft,
                        size = 44.dp,
                        iconSize = 22.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Interactive Activities",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "Complete drills, myth checks, and relief planners with saved scores.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 6. Emergency Information Card
        item {
            SectionHeader(title = "Emergency Information", actionLabel = "Updates", onActionClick = onOpenAwareness)
            Spacer(modifier = Modifier.height(6.dp))
            EmergencyInfoCard(onViewAlerts = onOpenAwareness)
        }

        // 6. Recent Activities
        item {
            SectionHeader(title = "Recent Activities")
        }
        items(SampleData.recentActivities, key = { it.id }) { activity ->
            RecentActivityCard(activity)
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun WelcomeBanner(userName: String, activeAlerts: Int, openCenters: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(BrandBlue, BrandBlueBright)))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Operations Live",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Welcome, $userName",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "$activeAlerts active alerts · $openCenters shelters ready",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun PreparednessCard(score: Int, completedModules: Int, totalModules: Int, onClick: () -> Unit) {
    DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge(
                        icon = Icons.Filled.School,
                        tint = BrandBlue,
                        containerColor = BrandBlueSoft,
                        size = 42.dp,
                        iconSize = 22.dp
                    )
                    Column {
                        Text(
                            text = "Readiness Score",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$completedModules of $totalModules safety modules done",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusChip(
                    label = "$score%",
                    backgroundColor = SafeGreenContainer,
                    contentColor = SafeGreen
                )
            }
            LinearProgressIndicator(
                progress = { (score / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = BrandBlue,
                trackColor = BrandBlueSoft,
                strokeCap = StrokeCap.Round
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(16.dp))
                Text(
                    text = "Go-bag checklist and evacuation route verified",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmergencyInfoCard(onViewAlerts: () -> Unit) {
    DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = onViewAlerts) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                icon = Icons.Filled.Call,
                tint = EmergencyRed,
                containerColor = EmergencyRedContainer,
                size = 46.dp,
                iconSize = 24.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "24/7 Emergency Helpline",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Dial 112 or 1-800-555-HELP for immediate rescue & medical dispatch.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RecentActivityCard(activity: RecentActivity) {
    val (icon, tint, bg) = when (activity.type) {
        ActivityType.DISTRIBUTION -> Triple(Icons.Filled.LocalShipping, InfoBlue, InfoBlueContainer)
        ActivityType.LEARNING -> Triple(Icons.Filled.School, SafeGreen, SafeGreenContainer)
        ActivityType.ALERT -> Triple(Icons.Filled.Warning, WarningAmber, WarningAmberContainer)
        ActivityType.EMERGENCY -> Triple(Icons.Filled.MedicalServices, EmergencyRed, EmergencyRedContainer)
    }

    DistribaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon = icon, tint = tint, containerColor = bg, size = 40.dp, iconSize = 20.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = activity.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = activity.timestamp,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
