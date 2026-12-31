package com.distriba.app.data.repository

import com.distriba.app.data.model.ActivityType
import com.distriba.app.data.model.AlertSeverity
import com.distriba.app.data.model.DashboardMetrics
import com.distriba.app.data.model.DisasterAlert
import com.distriba.app.data.model.RecentActivity
import com.distriba.app.data.model.ReliefCategory
import com.distriba.app.data.model.ReliefCenter
import com.distriba.app.data.model.SupplyItem
import com.distriba.app.data.model.SupplyStatus

object SampleData {
    val metrics = DashboardMetrics(
        activeAlerts = 3,
        openCenters = 12,
        familiesAssisted = 1_480,
        pendingDispatches = 7
    )

    val alerts = listOf(
        DisasterAlert(
            id = "ALT-101",
            title = "Flash Flood Warning",
            region = "Coastal Sector B",
            severity = AlertSeverity.CRITICAL,
            issuedAt = "12m ago",
            summary = "Water levels rising rapidly near the lower embankment. Move to elevated shelters."
        ),
        DisasterAlert(
            id = "ALT-102",
            title = "Cyclone Watch",
            region = "Eastern Harbor Zone",
            severity = AlertSeverity.HIGH,
            issuedAt = "45m ago",
            summary = "Sustained winds expected within 6 hours. Secure loose structures and supplies."
        ),
        DisasterAlert(
            id = "ALT-103",
            title = "Power Grid Outage",
            region = "North Ridge District",
            severity = AlertSeverity.MODERATE,
            issuedAt = "2h ago",
            summary = "Backup generators active at primary clinics and distribution hubs."
        )
    )

    val centers = listOf(
        ReliefCenter("CTR-01", "Central Civic Hall", "Coastal Sector B", 500, 380, true, "+1 800-555-0101"),
        ReliefCenter("CTR-02", "Eastside School Camp", "Eastern Harbor", 350, 210, true, "+1 800-555-0102"),
        ReliefCenter("CTR-03", "North Ridge Hub", "North Ridge", 250, 95, true, "+1 800-555-0103")
    )

    val supplies = listOf(
        SupplyItem("SUP-01", "Clean Drinking Water", ReliefCategory.WATER, 4_200, "L", SupplyStatus.ADEQUATE),
        SupplyItem("SUP-02", "Emergency Ration Kits", ReliefCategory.FOOD, 320, "kits", SupplyStatus.LOW),
        SupplyItem("SUP-03", "First-Aid Trauma Packs", ReliefCategory.MEDICAL, 85, "packs", SupplyStatus.CRITICAL)
    )

    val recentActivities = listOf(
        RecentActivity(
            id = "ACT-01",
            title = "Water shipment dispatched",
            subtitle = "1,200L sent to Central Civic Hall",
            timestamp = "18m ago",
            type = ActivityType.DISTRIBUTION
        ),
        RecentActivity(
            id = "ACT-02",
            title = "Flood drill module completed",
            subtitle = "Preparedness score increased to 78%",
            timestamp = "1h ago",
            type = ActivityType.LEARNING
        ),
        RecentActivity(
            id = "ACT-03",
            title = "Advisory updated for Sector B",
            subtitle = "Shelter capacity confirmed open",
            timestamp = "2h ago",
            type = ActivityType.ALERT
        ),
        RecentActivity(
            id = "ACT-04",
            title = "Medical kits restock requested",
            subtitle = "Priority dispatch flagged for approval",
            timestamp = "4h ago",
            type = ActivityType.EMERGENCY
        )
    )
}
