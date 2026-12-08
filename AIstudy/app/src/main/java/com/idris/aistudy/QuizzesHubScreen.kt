package com.idris.aistudy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuizDeckItem(
    val id: String,
    val title: String,
    val subject: String,
    val difficulty: String,
    val questionCount: Int,
    val durationLabel: String,
    val lastScorePercent: Int? = null
)

@Composable
fun QuizzesHubScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    customQuizzes: List<QuizDeckItem> = emptyList(),
    onCreateQuiz: () -> Unit = {},
    onStartQuiz: (QuizDeckItem) -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val focusSub = profile.focusSubject.ifBlank { "Data Structures" }

    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", focusSub, "Algorithms", "DBMS")

    val baseQuizzes = remember(focusSub, customQuizzes) {
        val defaults = listOf(
            QuizDeckItem(
                id = "q1",
                title = "$focusSub Fundamentals & Complexity",
                subject = focusSub,
                difficulty = "Medium",
                questionCount = 10,
                durationLabel = "10 min",
                lastScorePercent = 80
            ),
            QuizDeckItem(
                id = "q2",
                title = "Stacks, Queues & Circular Buffers",
                subject = focusSub,
                difficulty = "Easy",
                questionCount = 8,
                durationLabel = "8 min",
                lastScorePercent = 90
            ),
            QuizDeckItem(
                id = "q3",
                title = "Divide & Conquer + Dynamic Programming",
                subject = "Algorithms",
                difficulty = "Hard",
                questionCount = 10,
                durationLabel = "12 min",
                lastScorePercent = 65
            ),
            QuizDeckItem(
                id = "q4",
                title = "SQL Keys, Joins & Normalization",
                subject = "DBMS",
                difficulty = "Medium",
                questionCount = 8,
                durationLabel = "8 min",
                lastScorePercent = null
            )
        )
        customQuizzes + defaults
    }

    val filteredQuizzes = remember(baseQuizzes, selectedFilter) {
        if (selectedFilter == "All") baseQuizzes
        else baseQuizzes.filter { it.subject.equals(selectedFilter, ignoreCase = true) }
    }

    val completedCount = 12 + customQuizzes.size
    val avgScore = remember(baseQuizzes) {
        val scored = baseQuizzes.mapNotNull { it.lastScorePercent }
        if (scored.isEmpty()) 78 else scored.average().toInt()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quizzes",
                    fontSize = if (spec.isCompact) 21.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "Practice & test your concept mastery",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(13.dp))
                    .background(palette.accent)
                    .clickable(onClick = onCreateQuiz)
                    .padding(horizontal = if (spec.isCompact) 10.dp else 13.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "+ Create",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Summary Stats Row (12 Completed | 78% Avg Score | 3 Pending)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
        ) {
            QuizStatBox(
                value = "$completedCount",
                label = "Completed",
                valueColor = palette.textPrimary,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
            QuizStatBox(
                value = "$avgScore%",
                label = "Avg Score",
                valueColor = palette.success,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
            QuizStatBox(
                value = "3",
                label = "Pending",
                valueColor = palette.warning,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // AI Quick Quiz Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.accent, Color(0xFF6A48B8))
                    )
                )
                .padding(if (spec.isCompact) 12.dp else 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconSparkle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI Quick Quiz",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "Instant test on $focusSub",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    onStartQuiz(
                        filteredQuizzes.firstOrNull() ?: QuizDeckItem(
                            id = "quick_ai",
                            title = "$focusSub Quick Quiz",
                            subject = focusSub,
                            difficulty = "Medium",
                            questionCount = 5,
                            durationLabel = "5 min"
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = palette.accent
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Start", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Subject Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.distinct().forEach { chip ->
                val active = selectedFilter.equals(chip, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accent else palette.card)
                        .border(
                            1.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedFilter = chip }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = chip,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Quiz Deck Cards
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(filteredQuizzes, key = { it.id }) { quiz ->
                val diffColor = when (quiz.difficulty.lowercase()) {
                    "easy" -> palette.success
                    "hard" -> palette.error
                    else -> palette.warning
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .clickable { onStartQuiz(quiz) }
                        .padding(if (spec.isCompact) 12.dp else 15.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.accentSoft)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = quiz.subject,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accent,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(diffColor.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = quiz.difficulty,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = diffColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = quiz.title,
                        fontSize = if (spec.isCompact) 14.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${quiz.questionCount} Questions • ${quiz.durationLabel}",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )

                        Text(
                            text = quiz.lastScorePercent?.let { "Best: $it%" } ?: "Not attempted",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (quiz.lastScorePercent != null) palette.success else palette.accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizStatBox(
    value: String,
    label: String,
    valueColor: Color,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = palette.textSecondary,
            maxLines = 1
        )
    }
}