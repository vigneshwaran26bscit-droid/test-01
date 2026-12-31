package com.distriba.app.data.model

enum class AlertSeverity(val label: String) {
    CRITICAL("Critical"),
    HIGH("High"),
    MODERATE("Moderate"),
    INFO("Advisory")
}

enum class ReliefCategory(val label: String) {
    FOOD("Food"),
    WATER("Water"),
    MEDICAL("Medical"),
    SHELTER("Shelter"),
    HYGIENE("Hygiene"),
    CLOTHING("Clothing")
}

enum class SupplyStatus(val label: String) {
    ADEQUATE("Adequate"),
    LOW("Low Stock"),
    CRITICAL("Critical")
}

data class DisasterAlert(
    val id: String,
    val title: String,
    val region: String,
    val severity: AlertSeverity,
    val issuedAt: String,
    val summary: String,
    val active: Boolean = true
)

data class ReliefCenter(
    val id: String,
    val name: String,
    val district: String,
    val capacity: Int,
    val occupied: Int,
    val open: Boolean = true,
    val contactPhone: String
)

data class SupplyItem(
    val id: String,
    val name: String,
    val category: ReliefCategory,
    val quantity: Int,
    val unit: String,
    val status: SupplyStatus
)

data class DashboardMetrics(
    val activeAlerts: Int,
    val openCenters: Int,
    val familiesAssisted: Int,
    val pendingDispatches: Int,
    val preparednessScore: Int = 78,
    val completedModules: Int = 7,
    val totalModules: Int = 9
)

enum class ActivityType {
    ALERT,
    DISTRIBUTION,
    LEARNING,
    EMERGENCY
}

data class RecentActivity(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val type: ActivityType
)
