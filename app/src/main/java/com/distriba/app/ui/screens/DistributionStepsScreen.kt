package com.distriba.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private data class DistributionStage(
    val id: String,
    val number: Int,
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val actions: List<String>
)

private val distributionStages = listOf(
    DistributionStage(
        id = "community_needs",
        number = 1,
        title = "Community Needs",
        summary = "Assess who is affected and what essentials are urgently required.",
        icon = Icons.Filled.Groups,
        actions = listOf(
            "Count households, children, elderly, and medical-priority residents.",
            "Survey urgent gaps across water, food, shelter, and first aid.",
            "Flag the highest-risk neighborhoods for first dispatch."
        )
    ),
    DistributionStage(
        id = "resource_id",
        number = 2,
        title = "Resource Identification",
        summary = "Locate available stock, donors, vehicles, and trained volunteers.",
        icon = Icons.Filled.Search,
        actions = listOf(
            "Check warehouse inventory and nearby partner hub reserves.",
            "Verify expiry dates, water purity seals, and medicine storage.",
            "Confirm transport vehicles and safe road access routes."
        )
    ),
    DistributionStage(
        id = "supply_org",
        number = 3,
        title = "Supply Organization",
        summary = "Sort, bundle, and label relief kits for fast, safe handover.",
        icon = Icons.Filled.Inventory2,
        actions = listOf(
            "Group items into standardized family ration and hygiene packs.",
            "Label boxes clearly by category, weight, and priority tier.",
            "Stage loads in dispatch order (first-in, first-out)."
        )
    ),
    DistributionStage(
        id = "coordination",
        number = 4,
        title = "Coordination",
        summary = "Align teams, shelters, and local leaders for calm delivery.",
        icon = Icons.Filled.Handshake,
        actions = listOf(
            "Share dispatch times with shelter leads and volunteer teams.",
            "Set up orderly token queues with priority lanes.",
            "Maintain radio/SMS check-ins until every vehicle returns."
        )
    ),
    DistributionStage(
        id = "records",
        number = 5,
        title = "Record Maintenance",
        summary = "Document every delivery accurately for transparency and follow-up.",
        icon = Icons.Filled.Assignment,
        actions = listOf(
            "Log quantities delivered, recipient zone, and handover timestamp.",
            "Record remaining stock and flag items needing immediate restock.",
            "Save signed receipts and feedback notes for post-relief review."
        )
    )
)

@Composable
fun DistributionStepsScreen(
    modifier: Modifier = Modifier
) {
    val completed = remember {
        mutableStateMapOf<String, Boolean>().apply { put("community_needs", true) }
    }
    var expandedId by remember { mutableStateOf("resource_id") }

    val doneCount = distributionStages.count { completed[it.id] == true }
    val progress = doneCount.toFloat() / distributionStages.size
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "stepsProgress")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Progress Card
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
                            Text("Distribution Workflow", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$doneCount of ${distributionStages.size} stages completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(
                            label = "${(progress * 100).toInt()}%",
                            backgroundColor = if (progress >= 1f) SafeGreenContainer else BrandBlueSoft,
                            contentColor = if (progress >= 1f) SafeGreen else BrandBlue
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (progress >= 1f) SafeGreen else BrandBlue,
                        trackColor = BrandBlueSoft,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        // Interactive Stage Cards
        itemsIndexed(distributionStages, key = { _, s -> s.id }) { index, stage ->
            val isDone = completed[stage.id] == true
            val isExpanded = expandedId == stage.id

            DistribaCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { expandedId = if (isExpanded) "" else stage.id }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isDone) SafeGreen else BrandBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(Icons.Filled.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text(
                                    text = stage.number.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Stage ${stage.number}: ${stage.title}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stage.summary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(stage.icon, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Key Actions",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrandBlue
                                )
                            }
                            stage.actions.forEach { action ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("•", color = BrandBlue, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = action,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = {
                                    completed[stage.id] = !isDone
                                    if (!isDone && index < distributionStages.lastIndex) {
                                        expandedId = distributionStages[index + 1].id
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDone) SafeGreenContainer else BrandBlue,
                                    contentColor = if (isDone) SafeGreen else Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isDone) "Stage Completed" else "Mark Stage Complete",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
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
