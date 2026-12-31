package com.distriba.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.distriba.app.data.repository.CertificateGenerator
import com.distriba.app.data.repository.ProgressStore
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class AchievementBadge(
    val id: String,
    val title: String,
    val requirement: String,
    val icon: ImageVector,
    val unlocked: Boolean,
    val tint: Color,
    val bg: Color
)

@Composable
fun AchievementsScreen(
    userName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snapshot = remember { ProgressStore.loadSnapshot(context) }
    val completionDate = remember {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
    }
    var downloadStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val badges = listOf(
        AchievementBadge("b1", "Lesson Explorer", "Complete 1+ relief lesson", Icons.Filled.MenuBook, snapshot.lessonsDone >= 1, BrandBlue, BrandBlueSoft),
        AchievementBadge("b2", "Relief Scholar", "Complete all 4 relief lessons", Icons.Filled.School, snapshot.lessonsDone >= snapshot.lessonsTotal, SafeGreen, SafeGreenContainer),
        AchievementBadge("b3", "Quiz Challenger", "Complete the safety quiz", Icons.Filled.EmojiEvents, snapshot.quizAttempts >= 1, BrandBlue, BrandBlueSoft),
        AchievementBadge("b4", "Safety Champion", "Score 80%+ on the safety quiz", Icons.Filled.Shield, snapshot.quizBestPercent >= 80, WarningAmber, WarningAmberContainer),
        AchievementBadge("b5", "Action Taker", "Finish 1+ interactive activity", Icons.Filled.TaskAlt, snapshot.activitiesDone >= 1, BrandBlue, BrandBlueSoft),
        AchievementBadge("b6", "Distriba Master", "Finish all 4 interactive activities", Icons.Filled.Verified, snapshot.activitiesDone >= snapshot.activitiesTotal, SafeGreen, SafeGreenContainer)
    )
    val unlockedCount = badges.count { it.unlocked }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Certificate Preview & Download
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, BrandBlue),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DISTRIBA CERTIFICATE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrandBlue
                    )
                    Text(
                        text = "Certificate of Completion",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Awarded to",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandBlue
                    )
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(0.7f),
                        color = BrandBlueSoft,
                        thickness = 2.dp
                    )
                    Text(
                        text = "Disaster Preparedness & Relief Distribution\nCompleted on $completionDate · Score ${snapshot.overallPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val result = CertificateGenerator.saveCertificatePdf(
                                context = context,
                                userName = userName,
                                completionDate = completionDate,
                                overallPercent = snapshot.overallPercent
                            )
                            downloadStatus = result.fold(
                                onSuccess = { name -> true to "Saved to Downloads: $name" },
                                onFailure = { err -> false to (err.message ?: "Failed to save certificate") }
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download Certificate (PDF)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                    }

                    downloadStatus?.let { (ok, msg) ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ok) SafeGreen else EmergencyRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Badge summary header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Achievement Badges",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                StatusChip(
                    label = "$unlockedCount / ${badges.size} Earned",
                    backgroundColor = BrandBlueSoft,
                    contentColor = BrandBlue
                )
            }
        }

        items(badges, key = { it.id }) { badge ->
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge(
                        icon = if (badge.unlocked) badge.icon else Icons.Filled.Lock,
                        tint = if (badge.unlocked) badge.tint else MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = if (badge.unlocked) badge.bg else MaterialTheme.colorScheme.surfaceVariant,
                        size = 46.dp,
                        iconSize = 23.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badge.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = badge.requirement,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusChip(
                        label = if (badge.unlocked) "Earned" else "Locked",
                        backgroundColor = if (badge.unlocked) SafeGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (badge.unlocked) SafeGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
