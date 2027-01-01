package com.distriba.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.SectionHeader
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

private data class VolunteerOrg(
    val id: String,
    val name: String,
    val scope: String,
    val focus: String,
    val url: String
)

private val authorizedOrgs = listOf(
    VolunteerOrg(
        "ifrc",
        "International Red Cross & Red Crescent",
        "Global",
        "Emergency shelter, first aid, blood drives, and community relief.",
        "https://www.ifrc.org"
    ),
    VolunteerOrg(
        "ndma",
        "NDMA / Aapda Mitra Volunteers",
        "India",
        "Trained community first responders supporting flood and cyclone rescue.",
        "https://ndma.gov.in"
    ),
    VolunteerOrg(
        "fema_cert",
        "FEMA CERT Program",
        "US",
        "Community Emergency Response Teams trained in light search & medical triage.",
        "https://www.ready.gov/cert"
    ),
    VolunteerOrg(
        "unv",
        "UN Volunteers",
        "Global",
        "Logistics, humanitarian coordination, and disaster recovery missions.",
        "https://www.unv.org"
    )
)

@Composable
fun VolunteerScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(Icons.Filled.VolunteerActivism, BrandBlue, BrandBlueSoft, size = 48.dp, iconSize = 24.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Disaster Relief Volunteering",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Trained volunteers multiply response speed—helping pack kits, guide shelters, and support affected families safely.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            VolunteerBulletCard(
                title = "Core Volunteer Responsibilities",
                icon = Icons.Filled.Groups,
                tint = BrandBlue,
                bg = BrandBlueSoft,
                items = listOf(
                    "Sort, pack, and label food, water, and hygiene relief boxes.",
                    "Guide residents calmly at shelter registration and token queues.",
                    "Assist elderly, children, and medical-priority families.",
                    "Keep accurate handover counts and report low-stock items."
                )
            )
        }

        item {
            VolunteerBulletCard(
                title = "Volunteer Safety Awareness",
                icon = Icons.Filled.HealthAndSafety,
                tint = WarningAmber,
                bg = WarningAmberContainer,
                items = listOf(
                    "Never self-deploy into active hazard zones without clearance.",
                    "Always wear high-visibility gear, gloves, and sturdy footwear.",
                    "Work in buddy pairs and check in with team leads regularly.",
                    "Take hydration breaks and protect your physical & mental health."
                )
            )
        }

        item {
            SectionHeader(title = "Authorized Organizations")
        }

        items(authorizedOrgs, key = { it.id }) { org ->
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = org.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Icon(Icons.Filled.Verified, contentDescription = "Authorized", tint = BrandBlue, modifier = Modifier.size(16.dp))
                        }
                        StatusChip(org.scope, SafeGreenContainer, SafeGreen)
                    }
                    Text(
                        text = org.focus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { openUrl(org.url) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlueSoft, contentColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Visit Official Site", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(16.dp))
                Text(
                    text = "Only join verified, officially authorized relief programs.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VolunteerBulletCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    items: List<String>
) {
    DistribaCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconBadge(icon, tint, bg, size = 36.dp, iconSize = 18.dp)
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
            items.forEach { text ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Text("•", color = tint, style = MaterialTheme.typography.bodyMedium)
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
