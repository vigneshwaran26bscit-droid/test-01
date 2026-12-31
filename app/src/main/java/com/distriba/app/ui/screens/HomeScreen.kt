package com.distriba.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.distriba.app.data.model.DisasterAlert
import com.distriba.app.data.model.SupplyItem
import com.distriba.app.data.repository.SampleData
import com.distriba.app.ui.components.InfoMetaRow
import com.distriba.app.ui.components.SectionHeader
import com.distriba.app.ui.components.SeverityBadge
import com.distriba.app.ui.components.StatCard
import com.distriba.app.ui.components.SupplyStatusBadge
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.InfoBlue
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.WarningAmber

@Composable
fun HomeScreen(
    onViewAlerts: () -> Unit = {},
    onViewSupplies: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val metrics = SampleData.metrics
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Active Alerts",
                    value = metrics.activeAlerts.toString(),
                    icon = Icons.Filled.Warning,
                    accentColor = EmergencyRed,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Open Centers",
                    value = metrics.openCenters.toString(),
                    icon = Icons.Filled.LocationOn,
                    accentColor = SafeGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Families Helped",
                    value = metrics.familiesAssisted.toString(),
                    icon = Icons.Filled.Groups,
                    accentColor = InfoBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Dispatches",
                    value = metrics.pendingDispatches.toString(),
                    icon = Icons.Filled.LocalShipping,
                    accentColor = WarningAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "Active Disaster Alerts", actionLabel = "See all", onActionClick = onViewAlerts)
        }
        items(SampleData.alerts, key = { it.id }) { alert ->
            AlertSummaryCard(alert)
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "Priority Supplies", actionLabel = "Inventory", onActionClick = onViewSupplies)
        }
        items(SampleData.supplies, key = { it.id }) { supply ->
            SupplySummaryCard(supply)
        }
    }
}

@Composable
private fun AlertSummaryCard(alert: DisasterAlert) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = alert.title, style = MaterialTheme.typography.titleMedium)
                SeverityBadge(alert.severity)
            }
            Text(
                text = alert.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoMetaRow(Icons.Filled.LocationOn, alert.region)
                InfoMetaRow(Icons.Filled.Schedule, alert.issuedAt)
            }
        }
    }
}

@Composable
private fun SupplySummaryCard(item: SupplyItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${item.category.label} · ${item.quantity} ${item.unit}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SupplyStatusBadge(item.status)
        }
    }
}
