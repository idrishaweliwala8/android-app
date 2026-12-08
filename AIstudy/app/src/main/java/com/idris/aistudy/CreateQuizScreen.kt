package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CreateQuizScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit = {},
    onCreateAndStart: (QuizDeckItem) -> Unit
) {
    val spec = rememberScreenSpec()
    val subjects = profile.subjectsList.ifEmpty {
        listOf(profile.focusSubject.ifBlank { "Data Structures" }, "Algorithms", "DBMS")
    }

    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var topicTitle by remember { mutableStateOf("Stacks & Queues") }
    var difficulty by remember { mutableStateOf("Medium") }
    var questionCount by remember { mutableIntStateOf(10) }
    var durationMinutes by remember { mutableIntStateOf(10) }

    val difficulties = listOf("Easy", "Medium", "Hard")
    val questionCounts = listOf(5, 8, 10, 15)
    val durations = listOf(5, 10, 15, 20)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = IconArrowLeft,
                    contentDescription = "Back",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Back", fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Create Quiz",
                fontSize = if (spec.isCompact) 19.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Subject Chips
        Text(
            text = "SELECT SUBJECT",
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accent
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjects.forEach { sub ->
                val active = sub.equals(selectedSubject, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accentSoft else palette.card)
                        .border(
                            1.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedSubject = sub }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = sub,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) palette.accent else palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Topic Input
        Text(
            text = "TOPIC / CHAPTER TITLE",
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accent
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(palette.card)
                .border(
                    1.dp,
                    if (topicTitle.isNotBlank()) palette.accent else palette.border,
                    RoundedCornerShape(15.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = topicTitle,
                onValueChange = { topicTitle = it },
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (topicTitle.isEmpty()) {
                            Text(
                                text = "e.g., Stacks & Queues",
                                color = palette.textSecondary.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                        inner()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Difficulty Selector
        Text(
            text = "Difficulty Level",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            difficulties.forEach { lvl ->
                val active = difficulty == lvl
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (active) palette.accentSoft else palette.card)
                        .border(
                            1.5.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(13.dp)
                        )
                        .clickable { difficulty = lvl }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lvl,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) palette.accent else palette.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Question Count
        Text(
            text = "Number of Questions",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            questionCounts.forEach { count ->
                val active = questionCount == count
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accent else palette.card)
                        .border(
                            1.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { questionCount = count }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$count Qs",
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Duration Selector
        Text(
            text = "Time Limit",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            durations.forEach { mins ->
                val active = durationMinutes == mins
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accentSoft else palette.card)
                        .border(
                            1.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { durationMinutes = mins }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$mins min",
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) palette.accent else palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap + 8.dp))

        Button(
            onClick = {
                val finalTopic = topicTitle.trim().ifBlank { "$selectedSubject Practice" }
                onCreateAndStart(
                    QuizDeckItem(
                        id = "quiz_${System.currentTimeMillis()}",
                        title = finalTopic,
                        subject = selectedSubject,
                        difficulty = difficulty,
                        questionCount = questionCount,
                        durationLabel = "$durationMinutes min",
                        lastScorePercent = null
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(if (spec.isCompact) 48.dp else 54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = IconSparkle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Create & Start Quiz",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}