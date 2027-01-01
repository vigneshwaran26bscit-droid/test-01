package com.distriba.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.model.AuthValidator
import com.distriba.app.data.model.UserSession
import com.distriba.app.data.repository.DistribaDatabase
import com.distriba.app.data.repository.ProgressStore
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

@Composable
fun ProfileScreen(
    session: UserSession,
    onLogout: () -> Unit,
    onUpdateSession: (UserSession) -> Unit = {},
    onOpenProgress: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenVolunteer: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { DistribaDatabase.getInstance(context) }
    val snapshot = remember { ProgressStore.loadSnapshot(context) }

    var showEditDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val initials = session.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "DR" }

    val earnedBadges = listOf(
        snapshot.lessonsDone >= 1,
        snapshot.lessonsDone >= snapshot.lessonsTotal,
        snapshot.quizAttempts >= 1,
        snapshot.quizBestPercent >= 80,
        snapshot.activitiesDone >= 1,
        snapshot.activitiesDone >= snapshot.activitiesTotal
    ).count { it }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header with Photo/Avatar + Edit
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(BrandBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = session.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = session.email,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StatusChip(
                            label = if (session.isGuest) "Guest Mode" else "Verified Account",
                            backgroundColor = if (session.isGuest) BrandBlueSoft else SafeGreenContainer,
                            contentColor = if (session.isGuest) BrandBlue else SafeGreen
                        )
                    }
                    TextButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Learning Statistics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCard("Lessons", "${snapshot.lessonsDone}/${snapshot.lessonsTotal}", Modifier.weight(1f))
                MiniStatCard("Quiz Best", "${snapshot.quizBestPercent}%", Modifier.weight(1f))
                MiniStatCard("Badges", "$earnedBadges/6", Modifier.weight(1f))
            }
        }

        // Quick Profile Links
        item {
            ProfileMenuCard(Icons.Filled.BarChart, "Progress Dashboard", "Charts, scores & saved activity", onOpenProgress)
        }
        item {
            ProfileMenuCard(Icons.Filled.EmojiEvents, "Achievements & Certificate", "Badges & downloadable PDF", onOpenAchievements)
        }
        item {
            ProfileMenuCard(Icons.Filled.Notifications, "Notifications & Alerts", "Manage reminders & safety alerts", onOpenNotifications)
        }
        item {
            ProfileMenuCard(Icons.Filled.VolunteerActivism, "Volunteer Information", "Responsibilities & relief organizations", onOpenVolunteer)
        }

        // Account Management
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = { showClearDialog = true }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge(Icons.Filled.DeleteOutline, EmergencyRed, EmergencyRedContainer, size = 38.dp, iconSize = 20.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Clear Saved Learning Data", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Reset local database progress for this device",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Logout
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmergencyRedContainer,
                    contentColor = EmergencyRed
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (session.isGuest) "Exit Guest Mode" else "Log Out",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            session = session,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                db.upsertProfile(updated)
                onUpdateSession(updated)
                showEditDialog = false
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Learning Data?") },
            text = { Text("This will remove saved lesson progress, quiz scores, and activity results from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        ProgressStore.clearAll(context)
                        db.clearLearningData()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed, contentColor = Color.White)
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    DistribaCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BrandBlue)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(icon, BrandBlue, BrandBlueSoft, size = 40.dp, iconSize = 20.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    session: UserSession,
    onDismiss: () -> Unit,
    onSave: (UserSession) -> Unit
) {
    var name by remember { mutableStateOf(session.name) }
    var email by remember { mutableStateOf(session.email) }
    var nameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameErr = null },
                    label = { Text("Full Name") },
                    isError = nameErr != null,
                    supportingText = nameErr?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; emailErr = null },
                    label = { Text("Email") },
                    isError = emailErr != null,
                    supportingText = emailErr?.let { { Text(it) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                nameErr = AuthValidator.validateName(name)
                emailErr = AuthValidator.validateEmail(email)
                if (nameErr == null && emailErr == null) {
                    onSave(session.copy(name = name.trim(), email = email.trim()))
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
