package com.distriba.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.distriba.app.data.repository.ProgressStore
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueBright
import com.distriba.app.ui.theme.BrandBlueDark
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.BrandBlueTint
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private data class ReliefLesson(
    val id: String,
    val tag: String,
    val title: String,
    val explanation: String,
    val exampleTitle: String,
    val example: String,
    val takeaway: String,
    val icon: ImageVector,
    val gradient: List<Color>
)

private enum class LessonFilter(val label: String) {
    ALL("All"),
    REMAINING("Remaining"),
    DONE("Completed")
}

private val reliefLessons = listOf(
    ReliefLesson(
        id = "importance",
        tag = "Module 1",
        title = "Importance of Relief Distribution",
        explanation = "Timely relief distribution delivers life-saving food, clean water, medicine, and shelter to communities cut off by disasters. Fast, organized delivery saves lives and prevents secondary crises like disease outbreaks.",
        exampleTitle = "Practical Example",
        example = "After a coastal flood, delivering clean water packets within 24 hours sharply reduces dehydration and waterborne illness across temporary shelters.",
        takeaway = "Speed and coordination turn supplies into real protection.",
        icon = Icons.Filled.LocalShipping,
        gradient = listOf(BrandBlueDark, BrandBlue)
    ),
    ReliefLesson(
        id = "needs",
        tag = "Module 2",
        title = "Understanding Community Needs",
        explanation = "Every affected group has different needs. Families with infants need formula and hygiene kits, elders need regular medication, and displaced households need bedding and safe shelter space.",
        exampleTitle = "Practical Example",
        example = "Before loading trucks, coordinators run a quick shelter survey: 40 families need baby supplies, 15 seniors need insulin storage, and all need drinking water.",
        takeaway = "Listen first so aid matches what people truly need.",
        icon = Icons.Filled.Groups,
        gradient = listOf(Color(0xFF0277BD), BrandBlueBright)
    ),
    ReliefLesson(
        id = "resources",
        tag = "Module 3",
        title = "Smart Resource Management",
        explanation = "Good resource management tracks stock levels, expiry dates, and transport routes in real time. It prevents waste, avoids duplicate shipments, and flags low supplies before they run out.",
        exampleTitle = "Practical Example",
        example = "Using a shared log, Hub A sees it has extra blankets while Hub B is short on first-aid packs—re-routing supplies saves time and avoids shortages.",
        takeaway = "Clear inventory records keep help flowing smoothly.",
        icon = Icons.Filled.Inventory2,
        gradient = listOf(Color(0xFF1565C0), Color(0xFF42A5F5))
    ),
    ReliefLesson(
        id = "fairness",
        tag = "Module 4",
        title = "Fair & Transparent Distribution",
        explanation = "Fair distribution means every person receives aid based on need—without favoritism, confusion, or long unsafe queues. Transparent token or roster systems build community trust and safety.",
        exampleTitle = "Practical Example",
        example = "At Civic Hall, families receive numbered time-slot tokens with priority lanes for elderly, pregnant, and disabled residents so everyone collects aid calmly.",
        takeaway = "Fairness protects dignity and strengthens trust.",
        icon = Icons.Filled.Balance,
        gradient = listOf(Color(0xFF0D47A1), Color(0xFF1976D2))
    )
)

@Composable
fun ReliefLearningScreen(
    onOpenSteps: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val completed = remember {
        mutableStateMapOf<String, Boolean>().apply { put("importance", true) }
    }
    var filter by remember { mutableStateOf(LessonFilter.ALL) }

    val doneCount = reliefLessons.count { completed[it.id] == true }
    val progress = doneCount.toFloat() / reliefLessons.size
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "reliefLearnProgress")

    val visibleLessons = when (filter) {
        LessonFilter.ALL -> reliefLessons
        LessonFilter.REMAINING -> reliefLessons.filter { completed[it.id] != true }
        LessonFilter.DONE -> reliefLessons.filter { completed[it.id] == true }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Progress Summary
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
                            Text("Relief Distribution Learning", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$doneCount of ${reliefLessons.size} lessons completed",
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
                    Button(
                        onClick = onOpenSteps,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlueSoft,
                            contentColor = BrandBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Open Step-by-Step Distribution Guide",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        // Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LessonFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option.label) }
                    )
                }
            }
        }

        // Illustrated Lesson Cards
        items(visibleLessons, key = { it.id }) { lesson ->
            val isDone = completed[lesson.id] == true
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    LessonIllustrationHeader(
                        tag = lesson.tag,
                        title = lesson.title,
                        icon = lesson.icon,
                        gradient = lesson.gradient,
                        isDone = isDone
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = lesson.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Practical Example Box
                        Surface(
                            color = BrandBlueTint,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        tint = BrandBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = lesson.exampleTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrandBlue
                                    )
                                }
                                Text(
                                    text = lesson.example,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Key takeaway: ${lesson.takeaway}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = BrandBlue
                        )

                        Button(
                            onClick = {
                                completed[lesson.id] = !isDone
                                val count = reliefLessons.count { completed[it.id] == true }
                                ProgressStore.saveLessonsProgress(context, count, reliefLessons.size)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) SafeGreenContainer else BrandBlue,
                                contentColor = if (isDone) SafeGreen else Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDone) "Lesson Completed" else "Mark Lesson Complete",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun LessonIllustrationHeader(
    tag: String,
    title: String,
    icon: ImageVector,
    gradient: List<Color>,
    isDone: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .background(Brush.linearGradient(gradient))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.height * 0.7f,
                center = Offset(size.width * 0.9f, size.height * 0.25f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.height * 0.45f,
                center = Offset(size.width * 0.74f, size.height * 0.95f)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isDone) "$tag · Completed" else tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}
