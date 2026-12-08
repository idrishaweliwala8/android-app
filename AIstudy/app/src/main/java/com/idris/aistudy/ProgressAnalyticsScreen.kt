package com.idris.aistudy

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DailyActivityBar(
    val day: String,
    val hours: Float
)

@Composable
fun ProgressAnalyticsScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit = {}
) {
    val spec = rememberScreenSpec()
    var timeframe by remember { mutableStateOf("Week") }

    val totalStudyLabel = when (timeframe) {
        "Month" -> "142h"
        "All" -> "216h"
        else -> "48h"
    }

    val weeklyBars = remember(timeframe) {
        when (timeframe) {
            "Month" -> listOf(
                DailyActivityBar("Mon", 3.2f),
                DailyActivityBar("Tue", 2.8f),
                DailyActivityBar("Wed", 4.1f),
                DailyActivityBar("Thu", 3.5f),
                DailyActivityBar("Fri", 2.9f),
                DailyActivityBar("Sat", 4.6f),
                DailyActivityBar("Sun", 3.4f)
            )
            "All" -> listOf(
                DailyActivityBar("Mon", 3.8f),
                DailyActivityBar("Tue", 4.0f),
                DailyActivityBar("Wed", 3.6f),
                DailyActivityBar("Thu", 4.4f),
                DailyActivityBar("Fri", 3.9f),
                DailyActivityBar("Sat", 4.8f),
                DailyActivityBar("Sun", 3.7f)
            )
            else -> listOf(
                DailyActivityBar("Mon", 2.0f),
                DailyActivityBar("Tue", 1.5f),
                DailyActivityBar("Wed", 2.8f),
                DailyActivityBar("Thu", 1.8f),
                DailyActivityBar("Fri", 2.4f),
                DailyActivityBar("Sat", 3.2f),
                DailyActivityBar("Sun", 2.1f)
            )
        }
    }

    val maxBarHours = (weeklyBars.maxOfOrNull { it.hours } ?: 1f).coerceAtLeast(0.5f)

    val subjectsBreakdown = remember(profile.subjectsList, profile.focusSubject) {
        val list = profile.subjectsList.ifEmpty {
            listOf(profile.focusSubject.ifBlank { "Data Structures" }, "Algorithms", "DBMS")
        }
        val percents = listOf(65, 42, 28, 54)
        val colors = listOf(palette.accent, palette.success, palette.warning, Color(0xFFA78BFA))
        list.mapIndexed { idx, name ->
            Triple(name, percents[idx % percents.size], colors[idx % colors.size])
        }
    }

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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Analytics",
                    fontSize = if (spec.isCompact) 18.sp else 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }

            // Timeframe Selector: Week | Month | All
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(2.dp)
            ) {
                listOf("Week", "Month", "All").forEach { tf ->
                    val active = timeframe == tf
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) palette.accent else Color.Transparent)
                            .clickable { timeframe = tf }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = tf,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else palette.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Top Metric Cards: Total Time & Streak
        AnimatedEntry(delayMillis = 40, offsetY = 14) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(if (spec.isCompact) 12.dp else 15.dp)
                ) {
                    Text(
                        text = "TOTAL STUDY TIME",
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = totalStudyLabel,
                        fontSize = if (spec.isCompact) 20.sp else 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent
                    )
                    Text(
                        text = "Focus logged",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(if (spec.isCompact) 12.dp else 15.dp)
                ) {
                    Text(
                        text = "STUDY STREAK",
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "7 days",
                        fontSize = if (spec.isCompact) 20.sp else 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.success
                    )
                    Text(
                        text = "Keep consistency up",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Weekly Activity Bar Chart Card
        AnimatedEntry(delayMillis = 80, offsetY = 16) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(if (spec.isCompact) 12.dp else 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Weekly Activity",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Hours / day",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weeklyBars.forEach { bar ->
                        val targetFraction = (bar.hours / maxBarHours).coerceIn(0.12f, 1f)
                        val animatedFraction by animateFloatAsState(
                            targetValue = targetFraction,
                            animationSpec = tween(durationMillis = 520, easing = AppMotion.DecelEasing),
                            label = "BarHeight_${bar.day}"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = String.format("%.1fh", bar.hours),
                                fontSize = 9.sp,
                                color = palette.textSecondary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(animatedFraction * 0.76f)
                                    .width(if (spec.isCompact) 14.dp else 18.dp)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(palette.accent)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bar.day,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Subject Progress Breakdown
        Text(
            text = "Subject Progress",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        AnimatedEntry(delayMillis = 120, offsetY = 16) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(if (spec.isCompact) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                subjectsBreakdown.forEach { (subTitle, pct, tint) ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = subTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "$pct%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = tint
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        AnimatedProgressBar(
                            targetProgress = pct / 100f,
                            color = tint,
                            trackColor = palette.border,
                            height = 6.dp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Quick Highlights Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
        ) {
            AnalyticsHighlightBox("12", "Quizzes Done", palette.accent, palette, Modifier.weight(1f))
            AnalyticsHighlightBox("78%", "Quiz Avg", palette.success, palette, Modifier.weight(1f))
            AnalyticsHighlightBox("24", "Flashcards", palette.warning, palette, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AnalyticsHighlightBox(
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
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = palette.textSecondary,
            maxLines = 1
        )
    }
}