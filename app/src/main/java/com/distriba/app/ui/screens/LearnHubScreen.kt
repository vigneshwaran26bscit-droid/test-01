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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.SectionHeader
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

private data class LearnMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val onClick: () -> Unit
)

@Composable
fun LearnHubScreen(
    onOpenDisasters: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenKit: () -> Unit,
    onOpenReliefLearning: () -> Unit,
    onOpenSteps: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenAwareness: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenVolunteer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coreModules = listOf(
        LearnMenuItem("Disaster Categories", "Floods, quakes, cyclones, fires, landslides & tsunamis", Icons.Filled.Warning, EmergencyRed, EmergencyRedContainer, onOpenDisasters),
        LearnMenuItem("Preparedness Guide", "Planning, supplies, comms & evacuation checklists", Icons.Filled.Checklist, BrandBlue, BrandBlueSoft, onOpenGuide),
        LearnMenuItem("Emergency Kit", "Interactive 72-hour go-bag checklist", Icons.Filled.Inventory2, SafeGreen, SafeGreenContainer, onOpenKit),
        LearnMenuItem("Relief Distribution Learning", "Importance, community needs, resources & fairness", Icons.Filled.LocalShipping, BrandBlue, BrandBlueSoft, onOpenReliefLearning),
        LearnMenuItem("Step-by-Step Distribution", "5 interactive operational stages", Icons.Filled.Route, WarningAmber, WarningAmberContainer, onOpenSteps),
        LearnMenuItem("Safety Quiz", "8 MCQs with auto-scoring & explanations", Icons.Filled.Quiz, BrandBlue, BrandBlueSoft, onOpenQuiz)
    )

    val communityResources = listOf(
        LearnMenuItem("Disaster Awareness", "Verified announcements & safety updates", Icons.Filled.Campaign, WarningAmber, WarningAmberContainer, onOpenAwareness),
        LearnMenuItem("Emergency Contacts", "Verified regional helplines & direct call", Icons.Filled.Call, EmergencyRed, EmergencyRedContainer, onOpenContacts),
        LearnMenuItem("Volunteer Information", "Roles, safety awareness & authorized orgs", Icons.Filled.VolunteerActivism, SafeGreen, SafeGreenContainer, onOpenVolunteer)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(Icons.Filled.School, BrandBlue, BrandBlueSoft, size = 44.dp, iconSize = 22.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Learning Center",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Learn, Prepare, Respond — explore all guides and community resources.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { SectionHeader(title = "Core Modules") }

        items(coreModules, key = { it.title }) { item ->
            LearnMenuRow(item)
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "Awareness & Support")
        }

        items(communityResources, key = { it.title }) { item ->
            LearnMenuRow(item)
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun LearnMenuRow(item: LearnMenuItem) {
    DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = item.onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(item.icon, item.tint, item.bg, size = 42.dp, iconSize = 21.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
