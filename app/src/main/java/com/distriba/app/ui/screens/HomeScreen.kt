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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.model.DisasterAlert
import com.distriba.app.data.model.ReliefCategory
import com.distriba.app.data.model.SupplyItem
import com.distriba.app.data.repository.SampleData
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.InfoMetaRow
import com.distriba.app.ui.components.QuickActionTile
import com.distriba.app.ui.components.SectionHeader
import com.distriba.app.ui.components.SeverityBadge
import com.distriba.app.ui.components.StatCard
import com.distriba.app.ui.components.SupplyStatusBadge
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueBright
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
    onViewAlerts: () -> Unit = {},
    onViewSupplies: () -> Unit = {},
    onViewCenters: () -> Unit = {},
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
        item {
            HeroStatusBanner(
                activeAlerts = metrics.activeAlerts,
                openCenters = metrics.openCenters
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Alerts", Icons.Filled.NotificationsActive, onViewAlerts, Modifier.weight(1f))
                QuickActionTile("Supplies", Icons.Filled.Inventory2, onViewSupplies, Modifier.weight(1f))
                QuickActionTile("Centers", Icons.Filled.LocationOn, onViewCenters, Modifier.weight(1f))
            }
        }
        item {
            SectionHeader(title = "Relief Overview")
            Spacer(modifier = Modifier.height(6.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
        item {
            SectionHeader(title = "Active Disaster Alerts", actionLabel = "See all", onActionClick = onViewAlerts)
        }
        items(SampleData.alerts, key = { it.id }) { alert ->
            AlertSummaryCard(alert)
        }
        item {
            SectionHeader(title = "Priority Supplies", actionLabel = "Inventory", onActionClick = onViewSupplies)
        }
        items(SampleData.supplies, key = { it.id }) { supply ->
            SupplySummaryCard(supply)
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun HeroStatusBanner(activeAlerts: Int, openCenters: Int) {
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
                    text = "Distriba Command",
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
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun AlertSummaryCard(alert: DisasterAlert) {
    DistribaCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconBadge(
                        icon = Icons.Filled.Warning,
                        tint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                SeverityBadge(alert.severity)
            }
            Text(
                text = alert.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                InfoMetaRow(Icons.Filled.LocationOn, alert.region)
                InfoMetaRow(Icons.Filled.Schedule, alert.issuedAt)
            }
        }
    }
}

@Composable
private fun SupplySummaryCard(item: SupplyItem) {
    val icon = when (item.category) {
        ReliefCategory.WATER -> Icons.Filled.WaterDrop
        ReliefCategory.MEDICAL -> Icons.Filled.MedicalServices
        else -> Icons.Filled.Inventory2
    }
    DistribaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconBadge(
                    icon = icon,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.category.label} · ${item.quantity} ${item.unit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SupplyStatusBadge(item.status)
        }
    }
}
