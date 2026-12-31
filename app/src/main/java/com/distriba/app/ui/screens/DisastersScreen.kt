package com.distriba.app.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.model.DisasterCatalog
import com.distriba.app.data.model.DisasterCategoryInfo
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

@Composable
fun DisastersScreen(
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<DisasterCategoryInfo?>(null) }

    val active = selectedCategory
    if (active != null) {
        DisasterDetailScreen(
            category = active,
            onBack = { selectedCategory = null },
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Explore essential safety guides and response procedures for major disasters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(DisasterCatalog.categories, key = { it.id }) { category ->
                DisasterCategoryCard(
                    category = category,
                    onLearnMore = { selectedCategory = category }
                )
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun DisasterCategoryCard(
    category: DisasterCategoryInfo,
    onLearnMore: () -> Unit
) {
    val (badgeBg, badgeFg) = when (category.severityLabel) {
        "Critical" -> EmergencyRedContainer to EmergencyRed
        "High Risk" -> WarningAmberContainer to WarningAmber
        else -> BrandBlueSoft to BrandBlue
    }

    DistribaCard(modifier = Modifier.fillMaxWidth(), onClick = onLearnMore) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Image(
                    painter = painterResource(id = category.imageRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                                startY = 80f
                            )
                        )
                )
                StatusChip(
                    label = category.severityLabel,
                    backgroundColor = badgeBg,
                    contentColor = badgeFg,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                )
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = category.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = category.safetyTips.first(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onLearnMore,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandBlueSoft,
                        contentColor = BrandBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Learn More & Safety Guide",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DisasterDetailScreen(
    category: DisasterCategoryInfo,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = category.imageRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.6f))
                            )
                        )
                )
                Surface(
                    color = Color.White.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BrandBlue
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Safety & Preparedness Guide",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconBadge(Icons.Filled.Info, BrandBlue, BrandBlueSoft, size = 34.dp, iconSize = 18.dp)
                        Text("Overview", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = category.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            SafetyPhaseCard(
                title = "Key Safety Actions",
                items = category.safetyTips,
                icon = Icons.Filled.Shield,
                tint = BrandBlue,
                bg = BrandBlueSoft
            )
        }
        item {
            SafetyPhaseCard(
                title = "Before the Event",
                items = category.learnMoreBefore,
                icon = Icons.Filled.CheckCircle,
                tint = SafeGreen,
                bg = SafeGreenContainer
            )
        }
        item {
            SafetyPhaseCard(
                title = "During the Event",
                items = category.learnMoreDuring,
                icon = Icons.Filled.Warning,
                tint = EmergencyRed,
                bg = EmergencyRedContainer
            )
        }
        item {
            SafetyPhaseCard(
                title = "After the Event",
                items = category.learnMoreAfter,
                icon = Icons.Filled.HealthAndSafety,
                tint = WarningAmber,
                bg = WarningAmberContainer
            )
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun SafetyPhaseCard(
    title: String,
    items: List<String>,
    icon: ImageVector,
    tint: Color,
    bg: Color
) {
    DistribaCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconBadge(icon = icon, tint = tint, containerColor = bg, size = 34.dp, iconSize = 18.dp)
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            items.forEach { tip ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(text = "•", color = tint, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
