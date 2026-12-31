package com.distriba.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private data class KitItem(
    val id: String,
    val title: String,
    val detail: String,
    val quantity: String,
    val icon: ImageVector,
    val completed: Boolean = false
)

private enum class KitFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    PACKED("Packed")
}

private val defaultKitItems = listOf(
    KitItem("water", "Drinking Water", "Sealed bottled water for 72 hours", "3L / person daily", Icons.Filled.WaterDrop, true),
    KitItem("first_aid", "First-Aid Supplies", "Bandages, antiseptic, pain relief, gloves", "1 full kit", Icons.Filled.MedicalServices, false),
    KitItem("flashlight", "Flashlights", "Water-resistant LED torch for outages", "2 units", Icons.Filled.FlashlightOn, true),
    KitItem("batteries", "Batteries", "Spare AA, AAA, and charged power bank", "2 packs", Icons.Filled.BatteryChargingFull, false),
    KitItem("documents", "Documents", "IDs, insurance, medical & emergency contacts", "Sealed pouch", Icons.Filled.Description, false),
    KitItem("food", "Food Supplies", "Non-perishable rations, canned goods, opener", "3-day supply", Icons.Filled.Fastfood, false)
)

@Composable
fun EmergencyKitScreen(
    modifier: Modifier = Modifier
) {
    val items = remember { mutableStateListOf<KitItem>().apply { addAll(defaultKitItems) } }
    var filter by remember { mutableStateOf(KitFilter.ALL) }
    var showAddDialog by remember { mutableStateOf(false) }

    val completedCount = items.count { it.completed }
    val progress = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "kitProgress")

    val filteredItems = when (filter) {
        KitFilter.ALL -> items
        KitFilter.PENDING -> items.filter { !it.completed }
        KitFilter.PACKED -> items.filter { it.completed }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BrandBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add kit item")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                                Text("Go-Bag Readiness", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "$completedCount of ${items.size} essential items packed",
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
                        if (completedCount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = {
                                    for (i in items.indices) items[i] = items[i].copy(completed = false)
                                }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Reset all", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KitFilter.entries.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            items(filteredItems, key = { it.id }) { item ->
                DistribaCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val idx = items.indexOfFirst { it.id == item.id }
                        if (idx >= 0) items[idx] = items[idx].copy(completed = !items[idx].completed)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconBadge(
                            icon = item.icon,
                            tint = if (item.completed) SafeGreen else BrandBlue,
                            containerColor = if (item.completed) SafeGreenContainer else BrandBlueSoft,
                            size = 42.dp,
                            iconSize = 21.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Recommended: ${item.quantity}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.completed) SafeGreen else BrandBlue
                            )
                        }
                        Icon(
                            imageVector = if (item.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = if (item.completed) "Completed" else "Pending",
                            tint = if (item.completed) SafeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showAddDialog) {
        AddKitItemDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, qty ->
                items.add(
                    KitItem(
                        id = "custom_${System.currentTimeMillis()}",
                        title = name.trim(),
                        detail = "Custom household item",
                        quantity = qty.ifBlank { "1 item" },
                        icon = Icons.Filled.CheckCircle,
                        completed = false
                    )
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddKitItemDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Kit Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(name, quantity) },
                enabled = name.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
