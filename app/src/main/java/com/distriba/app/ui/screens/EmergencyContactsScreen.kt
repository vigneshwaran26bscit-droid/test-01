package com.distriba.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private data class EmergencyContact(
    val id: String,
    val name: String,
    val number: String,
    val region: String,
    val description: String,
    val hours: String,
    val icon: ImageVector,
    val isPrimary: Boolean = false
)

private val regions = listOf("All", "India", "US", "UK", "Global")

private val emergencyContacts = listOf(
    EmergencyContact("in_112", "National Emergency", "112", "India", "Unified emergency dispatch for police, fire, and medical rescue.", "24/7 Free", Icons.Filled.Shield, true),
    EmergencyContact("in_ndma", "NDMA Disaster Helpline", "1078", "India", "Official National Disaster Management Authority response line.", "24/7 Free", Icons.Filled.Public),
    EmergencyContact("in_108", "Ambulance & Medical", "108", "India", "Emergency medical transport and paramedic dispatch.", "24/7 Free", Icons.Filled.LocalHospital),
    EmergencyContact("in_101", "Fire & Rescue", "101", "India", "Firefighting units and urban search & rescue.", "24/7 Free", Icons.Filled.LocalFireDepartment),
    EmergencyContact("in_100", "Police Control Room", "100", "India", "Immediate law enforcement and evacuation support.", "24/7 Free", Icons.Filled.LocalPolice),
    EmergencyContact("us_911", "Emergency Dispatch", "911", "US", "Immediate police, fire, and EMS emergency response.", "24/7 Free", Icons.Filled.Shield, true),
    EmergencyContact("us_fema", "FEMA Disaster Helpline", "1-800-621-3362", "US", "Federal disaster assistance, relief registration, and shelter info.", "7AM–11PM ET", Icons.Filled.Public),
    EmergencyContact("us_redcross", "American Red Cross", "1-800-733-2767", "US", "Disaster shelter, relief kits, and family reunification support.", "24/7", Icons.Filled.LocalHospital),
    EmergencyContact("uk_999", "Emergency Services", "999", "UK", "Police, fire, ambulance, and coastguard emergencies.", "24/7 Free", Icons.Filled.Shield, true),
    EmergencyContact("uk_111", "NHS Medical Advice", "111", "UK", "Urgent non-life-threatening medical guidance and triage.", "24/7 Free", Icons.Filled.LocalHospital),
    EmergencyContact("uk_flood", "UK Floodline", "0345-988-1188", "UK", "Live flood warnings and local flood safety advice.", "24/7", Icons.Filled.WaterDrop),
    EmergencyContact("gl_112", "International Emergency", "112", "Global", "Works on GSM mobile networks in most countries worldwide.", "24/7 Free", Icons.Filled.Public, true)
)

@Composable
fun EmergencyContactsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedRegion by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }

    val filtered = emergencyContacts.filter { contact ->
        val matchesRegion = selectedRegion == "All" || contact.region == selectedRegion
        val matchesQuery = query.isBlank() ||
            contact.name.contains(query, ignoreCase = true) ||
            contact.number.contains(query, ignoreCase = true) ||
            contact.description.contains(query, ignoreCase = true)
        matchesRegion && matchesQuery
    }

    fun dial(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search helpline or number...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                regions.forEach { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(region) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { contact ->
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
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
                            icon = contact.icon,
                            tint = if (contact.isPrimary) EmergencyRed else BrandBlue,
                            containerColor = if (contact.isPrimary) EmergencyRedContainer else BrandBlueSoft,
                            size = 44.dp,
                            iconSize = 22.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = BrandBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = contact.number,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (contact.isPrimary) EmergencyRed else BrandBlue
                            )
                        }
                        StatusChip(
                            label = contact.region,
                            backgroundColor = SafeGreenContainer,
                            contentColor = SafeGreen
                        )
                    }

                    Text(
                        text = contact.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Verified · ${contact.hours}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { dial(contact.number) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (contact.isPrimary) EmergencyRed else BrandBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Now", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
