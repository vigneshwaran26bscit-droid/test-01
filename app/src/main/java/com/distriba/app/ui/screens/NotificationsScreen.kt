package com.distriba.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.repository.DistribaDatabase
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.SectionHeader
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

private data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val tag: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val verified: Boolean = false
)

private val notificationFeed = listOf(
    NotificationItem(
        "n1",
        "Verified Emergency Alert: Heavy Rain",
        "Coastal Sector B flood advisory active. Review elevated shelter routes.",
        "10m ago",
        "Emergency",
        Icons.Filled.Warning,
        EmergencyRed,
        EmergencyRedContainer,
        verified = true
    ),
    NotificationItem(
        "n2",
        "Quiz Result Saved",
        "Your latest Disaster Management Quiz attempt has been recorded to your profile.",
        "1h ago",
        "Quiz",
        Icons.Filled.EmojiEvents,
        SafeGreen,
        SafeGreenContainer
    ),
    NotificationItem(
        "n3",
        "Activity Completed",
        "Relief Allocation Planner progress saved safely in local database.",
        "3h ago",
        "Activity",
        Icons.Filled.CheckCircle,
        BrandBlue,
        BrandBlueSoft
    ),
    NotificationItem(
        "n4",
        "Learning Reminder",
        "Complete your remaining relief distribution module to unlock the Relief Scholar badge.",
        "1d ago",
        "Reminder",
        Icons.Filled.School,
        WarningAmber,
        WarningAmberContainer
    ),
    NotificationItem(
        "n5",
        "Preparedness Update",
        "Winter quarter inspection complete for all 12 regional community shelters.",
        "2d ago",
        "Update",
        Icons.Filled.Campaign,
        BrandBlue,
        BrandBlueSoft,
        verified = true
    )
)

@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { DistribaDatabase.getInstance(context) }

    var emergencyAlerts by remember { mutableStateOf(db.getNotificationPref("emergency_alerts", true)) }
    var learningReminders by remember { mutableStateOf(db.getNotificationPref("learning_reminders", true)) }
    var quizUpdates by remember { mutableStateOf(db.getNotificationPref("quiz_updates", true)) }
    var preparednessUpdates by remember { mutableStateOf(db.getNotificationPref("preparedness_updates", true)) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "Notification Preferences")
        }

        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrefToggleRow("Verified Emergency Alerts", "Critical regional advisories", emergencyAlerts) {
                        emergencyAlerts = it
                        db.setNotificationPref("emergency_alerts", it)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PrefToggleRow("Learning Reminders", "Daily preparedness study prompts", learningReminders) {
                        learningReminders = it
                        db.setNotificationPref("learning_reminders", it)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PrefToggleRow("Quiz & Activity Updates", "Saved scores and earned badges", quizUpdates) {
                        quizUpdates = it
                        db.setNotificationPref("quiz_updates", it)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PrefToggleRow("Preparedness Updates", "Shelter & safety guidance notices", preparednessUpdates) {
                        preparednessUpdates = it
                        db.setNotificationPref("preparedness_updates", it)
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Recent Alerts & Activity")
        }

        items(notificationFeed, key = { it.id }) { item ->
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    IconBadge(item.icon, item.tint, item.bg, size = 40.dp, iconSize = 20.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (item.verified) {
                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = BrandBlue, modifier = Modifier.size(15.dp))
                                }
                            }
                            Text(item.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StatusChip(item.tag, item.bg, item.tint)
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(16.dp))
                Text(
                    text = "Preferences are stored locally in the Distriba SQLite database.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PrefToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
