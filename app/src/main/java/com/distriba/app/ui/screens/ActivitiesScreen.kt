package com.distriba.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.repository.DistribaDatabase
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private enum class ActivityId(
    val key: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector
) {
    PREPAREDNESS(
        "act_preparedness",
        "Preparedness Drill",
        "Select the safest immediate actions during an earthquake.",
        "Preparedness",
        Icons.Filled.Shield
    ),
    AWARENESS(
        "act_awareness",
        "Myth vs Fact Check",
        "Identify true safety statements for floods and tsunamis.",
        "Awareness",
        Icons.Filled.Campaign
    ),
    DISTRIBUTION(
        "act_distribution",
        "Relief Allocation Planner",
        "Balance 100 relief kits across Water, Food, Medical & Hygiene.",
        "Distribution",
        Icons.Filled.LocalShipping
    ),
    KIT_PREP(
        "act_kit",
        "Smart Go-Bag Builder",
        "Pick the 5 essential items and skip unnecessary extras.",
        "Kit Prep",
        Icons.Filled.Inventory2
    )
}

@Composable
fun ActivitiesScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { DistribaDatabase.getInstance(context) }
    val prefs = remember { context.getSharedPreferences("distriba_activities", Context.MODE_PRIVATE) }
    val savedScores = remember {
        val dbScores = db.getActivityScores()
        mutableStateMapOf<String, Int>().apply {
            ActivityId.entries.forEach { act ->
                val score = dbScores[act.key] ?: prefs.getInt(act.key, -1)
                if (score >= 0) put(act.key, score)
            }
        }
    }
    var activeActivity by remember { mutableStateOf<ActivityId?>(null) }

    fun saveResult(activity: ActivityId, score: Int) {
        val clamped = score.coerceIn(0, 100)
        prefs.edit().putInt(activity.key, clamped).apply()
        db.saveActivityScore(activity.key, clamped)
        savedScores[activity.key] = clamped
        activeActivity = null
    }

    val completedCount = ActivityId.entries.count { savedScores.containsKey(it.key) }
    val avgScore = if (completedCount == 0) 0 else savedScores.values.sum() / completedCount

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Saved Summary Card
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
                            Text("Interactive Activities", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$completedCount of ${ActivityId.entries.size} completed · Avg score $avgScore%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(
                            label = if (completedCount == ActivityId.entries.size) "All Saved" else "In Progress",
                            backgroundColor = if (completedCount == ActivityId.entries.size) SafeGreenContainer else BrandBlueSoft,
                            contentColor = if (completedCount == ActivityId.entries.size) SafeGreen else BrandBlue
                        )
                    }
                    LinearProgressIndicator(
                        progress = { completedCount.toFloat() / ActivityId.entries.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (completedCount == ActivityId.entries.size) SafeGreen else BrandBlue,
                        trackColor = BrandBlueSoft,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        items(ActivityId.entries, key = { it.key }) { activity ->
            val score = savedScores[activity.key]
            DistribaCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { activeActivity = activity }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(
                            icon = activity.icon,
                            tint = if (score != null) SafeGreen else BrandBlue,
                            containerColor = if (score != null) SafeGreenContainer else BrandBlueSoft,
                            size = 44.dp,
                            iconSize = 22.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = activity.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(
                            label = if (score != null) "Saved · $score%" else activity.category,
                            backgroundColor = if (score != null) SafeGreenContainer else BrandBlueSoft,
                            contentColor = if (score != null) SafeGreen else BrandBlue
                        )
                    }
                    Button(
                        onClick = { activeActivity = activity },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (score != null) BrandBlueSoft else BrandBlue,
                            contentColor = if (score != null) BrandBlue else Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (score != null) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (score != null) "Retry Activity" else "Start Activity",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }

    // Activity dialogs
    when (activeActivity) {
        ActivityId.PREPAREDNESS -> MultiSelectActivityDialog(
            title = "Preparedness Drill",
            prompt = "Select all SAFE actions during an earthquake:",
            options = listOf(
                "Drop, Cover, and Hold On" to true,
                "Stay away from windows & shelves" to true,
                "Run to the elevator" to false,
                "Move to open area if outdoors" to true,
                "Stand under a tall glass doorway" to false
            ),
            onDismiss = { activeActivity = null },
            onSave = { saveResult(ActivityId.PREPAREDNESS, it) }
        )

        ActivityId.AWARENESS -> MultiSelectActivityDialog(
            title = "Myth vs Fact Check",
            prompt = "Select ONLY the TRUE disaster safety facts:",
            options = listOf(
                "Receding ocean water warns of a tsunami" to true,
                "It is safe to drive through shallow floodwater" to false,
                "SMS works better than voice calls in disasters" to true,
                "The calm cyclone eye means the storm is over" to false,
                "Boil flood-affected water before drinking" to true
            ),
            onDismiss = { activeActivity = null },
            onSave = { saveResult(ActivityId.AWARENESS, it) }
        )

        ActivityId.DISTRIBUTION -> AllocationActivityDialog(
            onDismiss = { activeActivity = null },
            onSave = { saveResult(ActivityId.DISTRIBUTION, it) }
        )

        ActivityId.KIT_PREP -> MultiSelectActivityDialog(
            title = "Smart Go-Bag Builder",
            prompt = "Pick the essential emergency kit items:",
            options = listOf(
                "Clean drinking water" to true,
                "First-aid kit" to true,
                "Gaming console" to false,
                "Flashlight & spare batteries" to true,
                "Important sealed documents" to true,
                "Non-perishable food" to true
            ),
            onDismiss = { activeActivity = null },
            onSave = { saveResult(ActivityId.KIT_PREP, it) }
        )

        null -> Unit
    }
}

@Composable
private fun MultiSelectActivityDialog(
    title: String,
    prompt: String,
    options: List<Pair<String, Boolean>>,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val selected = remember { mutableStateMapOf<Int, Boolean>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(prompt, style = MaterialTheme.typography.bodyMedium)
                options.forEachIndexed { idx, (label, _) ->
                    val checked = selected[idx] == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selected[idx] = !checked }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val correct = options.indices.count { i ->
                        (selected[i] == true) == options[i].second
                    }
                    onSave((correct * 100) / options.size)
                }
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Result")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AllocationActivityDialog(
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var water by remember { mutableFloatStateOf(30f) }
    var food by remember { mutableFloatStateOf(30f) }
    var medical by remember { mutableFloatStateOf(20f) }
    var hygiene by remember { mutableFloatStateOf(20f) }

    val total = (water + food + medical + hygiene).toInt()
    val valid = total in 90..100

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Relief Allocation Planner") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Allocate up to 100 kits fairly across categories (Total: $total/100)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (total <= 100) BrandBlue else MaterialTheme.colorScheme.error
                )
                AllocationSlider("Water", water) { water = it }
                AllocationSlider("Food", food) { food = it }
                AllocationSlider("Medical", medical) { medical = it }
                AllocationSlider("Hygiene", hygiene) { hygiene = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val score = when {
                        total > 100 -> 40
                        water >= 20 && food >= 20 && medical >= 15 && hygiene >= 10 && valid -> 100
                        total in 80..100 -> 80
                        else -> 60
                    }
                    onSave(score)
                }
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Plan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AllocationSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("${value.toInt()} kits", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
        Slider(value = value, onValueChange = onChange, valueRange = 0f..60f)
    }
}
