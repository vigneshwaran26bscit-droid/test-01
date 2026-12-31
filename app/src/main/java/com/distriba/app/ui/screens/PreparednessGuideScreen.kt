package com.distriba.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueBright
import com.distriba.app.ui.theme.BrandBlueDark
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private data class ChecklistItem(val id: String, val text: String)

private data class GuideSection(
    val id: String,
    val chipLabel: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val gradient: List<Color>,
    val items: List<ChecklistItem>
)

private val guideSections = listOf(
    GuideSection(
        id = "planning",
        chipLabel = "Planning",
        title = "Emergency Planning",
        subtitle = "Build a family action plan before disaster strikes.",
        icon = Icons.Filled.Checklist,
        gradient = listOf(BrandBlueDark, BrandBlue),
        items = listOf(
            ChecklistItem("p1", "Identify safe rooms and hazard spots in every room"),
            ChecklistItem("p2", "Assign emergency roles for each household member"),
            ChecklistItem("p3", "Save copies of IDs, deeds, and insurance in waterproof bags"),
            ChecklistItem("p4", "Practice a 2-minute evacuation drill every 6 months")
        )
    ),
    GuideSection(
        id = "supplies",
        chipLabel = "Supplies",
        title = "Essential Supplies",
        subtitle = "Stock a 72-hour go-bag with food, water, and medical gear.",
        icon = Icons.Filled.Inventory2,
        gradient = listOf(Color(0xFF0277BD), BrandBlueBright),
        items = listOf(
            ChecklistItem("s1", "Store 3 liters of drinking water per person per day"),
            ChecklistItem("s2", "Pack non-perishable rations and a manual can opener"),
            ChecklistItem("s3", "Include a stocked first-aid kit and 7 days of prescriptions"),
            ChecklistItem("s4", "Keep flashlight, spare batteries, whistle, and power bank")
        )
    ),
    GuideSection(
        id = "communication",
        chipLabel = "Comms",
        title = "Communication Plan",
        subtitle = "Stay connected when cellular networks are congested.",
        icon = Icons.Filled.RecordVoiceOver,
        gradient = listOf(Color(0xFF1565C0), Color(0xFF42A5F5)),
        items = listOf(
            ChecklistItem("c1", "Designate an out-of-region emergency check-in contact"),
            ChecklistItem("c2", "Keep a printed list of local helpline and family numbers"),
            ChecklistItem("c3", "Use SMS instead of voice calls to conserve network load"),
            ChecklistItem("c4", "Enable government wireless emergency alert broadcasts")
        )
    ),
    GuideSection(
        id = "evacuation",
        chipLabel = "Evacuation",
        title = "Evacuation Awareness",
        subtitle = "Know your exits, shelters, and safe transport routes.",
        icon = Icons.AutoMirrored.Filled.DirectionsRun,
        gradient = listOf(Color(0xFF0D47A1), Color(0xFF1976D2)),
        items = listOf(
            ChecklistItem("e1", "Map primary and alternate routes to high ground"),
            ChecklistItem("e2", "Locate the two nearest Distriba-verified relief shelters"),
            ChecklistItem("e3", "Keep vehicle fuel tank above half during severe alerts"),
            ChecklistItem("e4", "Know how to shut off gas, water, and main electricity")
        )
    )
)

@Composable
fun PreparednessGuideScreen(
    modifier: Modifier = Modifier
) {
    val allItems = remember { guideSections.flatMap { it.items } }
    val checkedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            put("p1", true)
            put("s1", true)
            put("c2", true)
        }
    }
    var selectedFilter by remember { mutableStateOf("all") }

    val completedCount = allItems.count { checkedMap[it.id] == true }
    val targetProgress = if (allItems.isEmpty()) 0f else completedCount.toFloat() / allItems.size
    val animatedProgress by animateFloatAsState(targetValue = targetProgress, label = "guideProgress")
    val visibleSections = if (selectedFilter == "all") guideSections else guideSections.filter { it.id == selectedFilter }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Readiness summary
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Preparedness Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$completedCount of ${allItems.size} items completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(
                            label = "${(targetProgress * 100).toInt()}%",
                            backgroundColor = if (targetProgress >= 0.7f) SafeGreenContainer else BrandBlueSoft,
                            contentColor = if (targetProgress >= 0.7f) SafeGreen else BrandBlue
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = BrandBlue,
                        trackColor = BrandBlueSoft,
                        strokeCap = StrokeCap.Round
                    )
                    if (completedCount > 0) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(onClick = { checkedMap.clear() }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Reset checklist", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Category filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "all",
                    onClick = { selectedFilter = "all" },
                    label = { Text("All") }
                )
                guideSections.forEach { section ->
                    FilterChip(
                        selected = selectedFilter == section.id,
                        onClick = { selectedFilter = section.id },
                        label = { Text(section.chipLabel) }
                    )
                }
            }
        }

        // Illustrated guide sections with interactive checklists
        items(visibleSections, key = { it.id }) { section ->
            val sectionDone = section.items.count { checkedMap[it.id] == true }
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    IllustrationBanner(
                        title = section.title,
                        subtitle = section.subtitle,
                        icon = section.icon,
                        gradient = section.gradient,
                        badgeText = "$sectionDone/${section.items.size}"
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        section.items.forEach { item ->
                            val isChecked = checkedMap[item.id] == true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { checkedMap[item.id] = !isChecked }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = if (isChecked) "Checked" else "Unchecked",
                                    tint = if (isChecked) SafeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = item.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun IllustrationBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    badgeText: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .background(Brush.linearGradient(gradient))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.height * 0.72f,
                center = Offset(size.width * 0.92f, size.height * 0.25f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.height * 0.45f,
                center = Offset(size.width * 0.78f, size.height * 0.95f)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            StatusChip(
                label = badgeText,
                backgroundColor = Color.White.copy(alpha = 0.22f),
                contentColor = Color.White
            )
        }
    }
}
