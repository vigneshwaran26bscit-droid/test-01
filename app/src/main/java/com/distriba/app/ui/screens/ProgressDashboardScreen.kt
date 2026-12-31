package com.distriba.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.repository.ProgressStore
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueBright
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer
import com.distriba.app.ui.theme.WarningAmber
import com.distriba.app.ui.theme.WarningAmberContainer

@Composable
fun ProgressDashboardScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(ProgressStore.loadSnapshot(context)) }
    val overallAnim by animateFloatAsState(
        targetValue = snapshot.overallPercent / 100f,
        animationSpec = tween(700),
        label = "overallRing"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Overall Readiness Donut Chart
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = BrandBlueSoft,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = BrandBlue,
                                startAngle = -90f,
                                sweepAngle = 360f * overallAnim,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${snapshot.overallPercent}%",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Overall Progress",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Automatically saved on this device as you complete lessons, quizzes, and activities.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StatusChip(
                            label = if (snapshot.overallPercent >= 80) "Ready Responder" else "Keep Learning",
                            backgroundColor = if (snapshot.overallPercent >= 80) SafeGreenContainer else BrandBlueSoft,
                            contentColor = if (snapshot.overallPercent >= 80) SafeGreen else BrandBlue
                        )
                    }
                }
            }
        }

        // 2. Bar Chart Comparison
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Performance Chart",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ChartBar("Lessons", snapshot.lessonsPercent, BrandBlue)
                        ChartBar("Quiz Best", snapshot.quizBestPercent, SafeGreen)
                        ChartBar("Quiz Last", snapshot.quizLastPercent, BrandBlueBright)
                        ChartBar("Activities", snapshot.activitiesPercent, WarningAmber)
                    }
                }
            }
        }

        // 3. Detailed Progress Bars
        item {
            ProgressDetailCard(
                title = "Completed Lessons",
                subtitle = "${snapshot.lessonsDone} of ${snapshot.lessonsTotal} relief modules finished",
                percent = snapshot.lessonsPercent,
                icon = Icons.Filled.MenuBook,
                accent = BrandBlue,
                container = BrandBlueSoft
            )
        }
        item {
            ProgressDetailCard(
                title = "Quiz Scores",
                subtitle = if (snapshot.quizAttempts == 0) "No attempts saved yet"
                else "Best ${snapshot.quizBestPercent}% · Latest ${snapshot.quizLastPercent}% (${snapshot.quizAttempts} attempts)",
                percent = snapshot.quizBestPercent,
                icon = Icons.Filled.EmojiEvents,
                accent = SafeGreen,
                container = SafeGreenContainer
            )
        }
        item {
            val avgAct = if (snapshot.activityScores.isEmpty()) 0
            else snapshot.activityScores.values.sum() / snapshot.activityScores.size
            ProgressDetailCard(
                title = "Completed Activities",
                subtitle = "${snapshot.activitiesDone} of ${snapshot.activitiesTotal} done · Avg score $avgAct%",
                percent = snapshot.activitiesPercent,
                icon = Icons.Filled.TaskAlt,
                accent = WarningAmber,
                container = WarningAmberContainer
            )
        }

        // Reset action
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = {
                    ProgressStore.clearAll(context)
                    snapshot = ProgressStore.loadSnapshot(context)
                }) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Saved Progress", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ChartBar(label: String, percent: Int, color: Color) {
    val barFraction by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f).coerceAtLeast(0.06f),
        animationSpec = tween(600),
        label = label
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(92.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BrandBlueSoft),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((92 * barFraction).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProgressDetailCard(
    title: String,
    subtitle: String,
    percent: Int,
    icon: ImageVector,
    accent: Color,
    container: Color
) {
    val animated by animateFloatAsState(targetValue = (percent / 100f).coerceIn(0f, 1f), label = title)
    DistribaCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(icon = icon, tint = accent, containerColor = container, size = 40.dp, iconSize = 20.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusChip("$percent%", container, accent)
            }
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = BrandBlueSoft,
                strokeCap = StrokeCap.Round
            )
        }
    }
}
