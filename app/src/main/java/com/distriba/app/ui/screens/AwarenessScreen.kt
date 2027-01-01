package com.distriba.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.InfoMetaRow
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

private enum class AwarenessCategory(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val container: Color
) {
    ANNOUNCEMENT("Announcements", Icons.Filled.Campaign, EmergencyRed, EmergencyRedContainer),
    PREPAREDNESS("Preparedness", Icons.Filled.Shield, BrandBlue, BrandBlueSoft),
    SAFETY("Safety Updates", Icons.Filled.HealthAndSafety, SafeGreen, SafeGreenContainer)
}

private data class AwarenessPost(
    val id: String,
    val category: AwarenessCategory,
    val title: String,
    val summary: String,
    val source: String,
    val publishedDate: String,
    val updatedInfo: String
)

private val awarenessPosts = listOf(
    AwarenessPost(
        id = "aw_1",
        category = AwarenessCategory.ANNOUNCEMENT,
        title = "Coastal Flood Readiness Advisory",
        summary = "Low-lying coastal wards should review elevated evacuation routes and keep waterproof emergency kits ready ahead of expected heavy rainfall.",
        source = "National Meteorological Service",
        publishedDate = "01 Jan 2027",
        updatedInfo = "Updated 2h ago · Advisory active"
    ),
    AwarenessPost(
        id = "aw_2",
        category = AwarenessCategory.SAFETY,
        title = "Safe Drinking Water Guidelines",
        summary = "After heavy rains or local flooding, boil tap water for at least 1 minute or use certified purification tablets before drinking or preparing food.",
        source = "Public Health Authority",
        publishedDate = "31 Dec 2026",
        updatedInfo = "Updated 6h ago · Verified"
    ),
    AwarenessPost(
        id = "aw_3",
        category = AwarenessCategory.PREPAREDNESS,
        title = "72-Hour Family Go-Bag Checklist",
        summary = "Official guidance recommends refreshing bottled water, batteries, prescriptions, and sealed ID copies in household emergency bags every 6 months.",
        source = "NDMA Preparedness Division",
        publishedDate = "29 Dec 2026",
        updatedInfo = "Updated 1d ago · Seasonal guide"
    ),
    AwarenessPost(
        id = "aw_4",
        category = AwarenessCategory.ANNOUNCEMENT,
        title = "Relief Shelter Verification Complete",
        summary = "All 12 regional community shelters have passed structural, generator backup, and clean water inspections for the winter quarter.",
        source = "District Emergency Operations Center",
        publishedDate = "28 Dec 2026",
        updatedInfo = "Updated 2d ago · All open"
    ),
    AwarenessPost(
        id = "aw_5",
        category = AwarenessCategory.SAFETY,
        title = "Power Outage & Electrical Safety",
        summary = "Unplug sensitive appliances during voltage surges, keep flashlights accessible instead of candles, and stay clear of downed utility lines.",
        source = "Civil Safety Commission",
        publishedDate = "27 Dec 2026",
        updatedInfo = "Updated 3d ago · Verified"
    ),
    AwarenessPost(
        id = "aw_6",
        category = AwarenessCategory.PREPAREDNESS,
        title = "Community Earthquake Drill Schedule",
        summary = "Schools and offices are encouraged to run a 2-minute Drop, Cover, and Hold On safety drill this month to reinforce rapid response habits.",
        source = "Global Resilience Network",
        publishedDate = "25 Dec 2026",
        updatedInfo = "Updated 5d ago · Ongoing"
    )
)

@Composable
fun AwarenessScreen(
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<AwarenessCategory?>(null) }
    val filtered = if (selectedCategory == null) awarenessPosts
    else awarenessPosts.filter { it.category == selectedCategory }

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
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(Icons.Filled.Public, BrandBlue, BrandBlueSoft, size = 40.dp, iconSize = 20.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Verified Public Updates",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "Official announcements, preparedness briefs, and safety advisories with source attribution.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") }
                )
                AwarenessCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { post ->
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconBadge(post.category.icon, post.category.tint, post.category.container, size = 36.dp, iconSize = 18.dp)
                            StatusChip(post.category.label, post.category.container, post.category.tint)
                        }
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified source",
                            tint = BrandBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = post.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        InfoMetaRow(Icons.Filled.Public, "Source: ${post.source}")
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            InfoMetaRow(Icons.Filled.Schedule, post.publishedDate)
                            InfoMetaRow(Icons.Filled.Update, post.updatedInfo)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
