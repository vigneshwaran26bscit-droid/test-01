package com.distriba.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.distriba.app.data.repository.ProgressStore
import com.distriba.app.ui.components.DistribaCard
import com.distriba.app.ui.components.IconBadge
import com.distriba.app.ui.components.StatusChip
import com.distriba.app.ui.theme.BrandBlue
import com.distriba.app.ui.theme.BrandBlueSoft
import com.distriba.app.ui.theme.BrandBlueTint
import com.distriba.app.ui.theme.EmergencyRed
import com.distriba.app.ui.theme.EmergencyRedContainer
import com.distriba.app.ui.theme.SafeGreen
import com.distriba.app.ui.theme.SafeGreenContainer

private data class QuizQuestion(
    val id: Int,
    val topic: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private val quizQuestions = listOf(
    QuizQuestion(
        1, "Earthquakes",
        "What is the safest immediate action during strong earthquake shaking indoors?",
        listOf("Run to the nearest staircase", "Drop, Cover, and Hold On", "Stand right beside a window", "Use the elevator quickly"),
        1,
        "Dropping, taking cover under sturdy furniture, and holding on protects you from falling debris—most injuries occur while running."
    ),
    QuizQuestion(
        2, "Floods",
        "How much clean drinking water should an emergency kit store per person per day?",
        listOf("0.5 liters", "1 liter", "3 liters", "10 liters"),
        2,
        "Standard preparedness guidelines recommend at least 3 liters per person per day for drinking and basic hygiene for 72 hours."
    ),
    QuizQuestion(
        3, "Tsunamis",
        "Which natural sign warns that a tsunami may arrive shortly after a coastal quake?",
        listOf("Sudden calm breeze", "Ocean water receding rapidly", "Heavy fog rolling in", "Birds nesting in trees"),
        1,
        "A rapidly receding shoreline often precedes a tsunami wave. Move immediately to high ground without waiting for sirens."
    ),
    QuizQuestion(
        4, "Fires",
        "When escaping a smoke-filled room during a fire, how should you move?",
        listOf("Stand upright and sprint", "Stay low near the floor", "Open every window first", "Take the elevator down"),
        1,
        "Hot smoke and toxic gases rise toward the ceiling. Staying low provides cleaner, cooler air and better visibility."
    ),
    QuizQuestion(
        5, "Cyclones",
        "Why is it dangerous to go outside when the calm 'eye' of a cyclone passes over?",
        listOf("Lightning strikes only in the eye", "Winds suddenly return from the opposite direction", "Temperatures drop below freezing", "Roads turn icy immediately"),
        1,
        "The calm eye is temporary. The eyewall behind it brings extreme winds back abruptly from the opposite side."
    ),
    QuizQuestion(
        6, "Landslides",
        "Which direction should you move if you see a landslide rushing down a slope?",
        listOf("Straight downhill", "Perpendicular (sideways) away from the slide path", "Toward the nearest creek bed", "Under a steep rock ledge"),
        1,
        "Moving sideways out of the debris path gives the best chance to escape faster-moving mud and rock."
    ),
    QuizQuestion(
        7, "Relief Distribution",
        "Why do relief hubs use numbered tokens or priority lanes during aid handover?",
        listOf("To limit aid to one street", "To ensure fair, calm, and transparent distribution", "To slow down delivery trucks", "To replace inventory records"),
        1,
        "Token systems and priority lanes keep queues safe, reduce favoritism, and help elderly or vulnerable residents receive aid first."
    ),
    QuizQuestion(
        8, "Communication",
        "During a major disaster, why is SMS preferred over voice calls when checking in?",
        listOf("SMS requires no battery", "SMS uses less network bandwidth and goes through congested towers", "Voice calls cannot reach other cities", "SMS automatically calls rescue crews"),
        1,
        "Short text messages require minimal bandwidth and leave voice channels clear for emergency 112/rescue calls."
    )
)

@Composable
fun QuizScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var showResults by remember { mutableStateOf(false) }

    val total = quizQuestions.size
    val score = quizQuestions.count { q -> answers[q.id] == q.correctIndex }

    fun restart() {
        currentIndex = 0
        answers.clear()
        showResults = false
    }

    if (showResults) {
        QuizResultsView(
            score = score,
            total = total,
            answers = answers,
            onRetake = { restart() },
            modifier = modifier
        )
    } else {
        val question = quizQuestions[currentIndex]
        val selectedOption = answers[question.id]
        val isAnswered = selectedOption != null
        val isLast = currentIndex == quizQuestions.lastIndex

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Progress header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1} of $total",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        StatusChip(
                            label = "Score: $score",
                            backgroundColor = BrandBlueSoft,
                            contentColor = BrandBlue
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1f) / total },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = BrandBlue,
                        trackColor = BrandBlueSoft,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            // Question card
            item {
                DistribaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatusChip(
                            label = question.topic,
                            backgroundColor = BrandBlueTint,
                            contentColor = BrandBlue
                        )
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 4 Answer Options
            itemsIndexed(question.options) { idx, option ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == question.correctIndex
                val bg = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrect -> SafeGreenContainer
                    isSelected -> EmergencyRedContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> SafeGreen
                    isSelected -> EmergencyRed
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val labelLetter = ('A' + idx).toString()

                Card(
                    onClick = { if (!isAnswered) answers[question.id] = idx },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    border = BorderStroke(if (isAnswered && (isCorrect || isSelected)) 1.5.dp else 1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isAnswered && isCorrect -> SafeGreen
                                        isAnswered && isSelected -> EmergencyRed
                                        else -> BrandBlueSoft
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = labelLetter,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isAnswered && (isCorrect || isSelected)) Color.White else BrandBlue
                            )
                        }
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = SafeGreen, modifier = Modifier.size(22.dp))
                        } else if (isAnswered && isSelected) {
                            Icon(Icons.Filled.Cancel, contentDescription = "Incorrect", tint = EmergencyRed, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            // Explanation Card after answer
            if (isAnswered) {
                item {
                    Surface(
                        color = BrandBlueTint,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (selectedOption == question.correctIndex) "Correct!" else "Correct answer: ${('A' + question.correctIndex)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selectedOption == question.correctIndex) SafeGreen else BrandBlue
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (isLast) {
                                ProgressStore.saveQuizResult(context, (score * 100) / total)
                                showResults = true
                            } else {
                                currentIndex++
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = if (isLast) "View Score & Review" else "Next Question",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizResultsView(
    score: Int,
    total: Int,
    answers: Map<Int, Int>,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier
) {
    val percent = (score * 100) / total
    val badgeTitle = when {
        percent >= 85 -> "Disaster Hero"
        percent >= 60 -> "Ready Responder"
        else -> "Keep Practicing"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconBadge(
                        icon = Icons.Filled.EmojiEvents,
                        tint = if (percent >= 60) SafeGreen else BrandBlue,
                        containerColor = if (percent >= 60) SafeGreenContainer else BrandBlueSoft,
                        size = 64.dp,
                        iconSize = 34.dp
                    )
                    Text(
                        text = "$score / $total ($percent%)",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusChip(
                        label = badgeTitle,
                        backgroundColor = if (percent >= 60) SafeGreenContainer else BrandBlueSoft,
                        contentColor = if (percent >= 60) SafeGreen else BrandBlue
                    )
                    Text(
                        text = "Review every correct answer and explanation below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onRetake,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Retake Quiz", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }

        item {
            Text(
                text = "Answer Review",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        itemsIndexed(quizQuestions, key = { _, q -> q.id }) { idx, q ->
            val userAns = answers[q.id]
            val right = userAns == q.correctIndex
            DistribaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Q${idx + 1} · ${q.topic}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BrandBlue
                        )
                        StatusChip(
                            label = if (right) "Correct" else "Review",
                            backgroundColor = if (right) SafeGreenContainer else EmergencyRedContainer,
                            contentColor = if (right) SafeGreen else EmergencyRed
                        )
                    }
                    Text(text = q.prompt, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    Text(
                        text = "Correct: ${q.options[q.correctIndex]}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SafeGreen
                    )
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
