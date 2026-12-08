package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StudyBlockItem(
    val id: String,
    val dayShort: String,
    val timeRange: String,
    val title: String,
    val subject: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false
)

@Composable
fun StudyPlannerScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val focusSub = profile.focusSubject.ifBlank { "Data Structures" }

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by remember { mutableStateOf("Mon") }
    var viewMode by remember { mutableStateOf("Daily") }
    var newBlockTitle by remember { mutableStateOf("") }

    var blocks by remember(focusSub) {
        mutableStateOf(
            listOf(
                StudyBlockItem(
                    id = "sb1",
                    dayShort = "Mon",
                    timeRange = "09:00 - 09:45 AM",
                    title = "$focusSub Concepts & Trees",
                    subject = focusSub,
                    durationMinutes = 45,
                    isCompleted = true
                ),
                StudyBlockItem(
                    id = "sb2",
                    dayShort = "Mon",
                    timeRange = "03:00 - 03:45 PM",
                    title = "Practice Quiz & Doubt Review",
                    subject = focusSub,
                    durationMinutes = 45,
                    isCompleted = false
                ),
                StudyBlockItem(
                    id = "sb3",
                    dayShort = "Mon",
                    timeRange = "07:30 - 08:15 PM",
                    title = "Algorithms Problem Walkthrough",
                    subject = "Algorithms",
                    durationMinutes = 45,
                    isCompleted = false
                ),
                StudyBlockItem(
                    id = "sb4",
                    dayShort = "Tue",
                    timeRange = "10:00 - 11:00 AM",
                    title = "DBMS Normalization & SQL Joins",
                    subject = "DBMS",
                    durationMinutes = 60,
                    isCompleted = false
                ),
                StudyBlockItem(
                    id = "sb5",
                    dayShort = "Wed",
                    timeRange = "04:00 - 05:00 PM",
                    title = "Flashcard Spaced Revision",
                    subject = focusSub,
                    durationMinutes = 60,
                    isCompleted = false
                )
            )
        )
    }

    val dayBlocks = remember(blocks, selectedDay, viewMode) {
        if (viewMode == "Daily") {
            blocks.filter { it.dayShort == selectedDay }
        } else {
            blocks
        }
    }

    val completedMinutes = dayBlocks.filter { it.isCompleted }.sumOf { it.durationMinutes }
    val targetMinutes = profile.dailyGoalMinutes.coerceAtLeast(30)
    val progressFraction = (completedMinutes / targetMinutes.toFloat()).coerceIn(0f, 1f)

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
                    text = "Study Planner",
                    fontSize = if (spec.isCompact) 18.sp else 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }

            // View Mode Switcher: Daily | Weekly | Calendar
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(2.dp)
            ) {
                listOf("Daily", "Weekly", "Calendar").forEach { mode ->
                    val active = viewMode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) palette.accent else Color.Transparent)
                            .clickable { viewMode = mode }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = mode,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else palette.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Day Strip (Mon - Sun)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEachIndexed { idx, day ->
                val isSelected = selectedDay == day
                BouncyTap(onClick = { selectedDay = day }) {
                    Box(
                        modifier = Modifier
                            .width(if (spec.isCompact) 44.dp else 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) palette.accent else palette.card)
                            .border(
                                1.dp,
                                if (isSelected) palette.accent else palette.border,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = day,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${7 + idx}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Summary Card
        AnimatedEntry(delayMillis = 40, offsetY = 14) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                    .padding(if (spec.isCompact) 12.dp else 15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewMode == "Daily") "$selectedDay Study Summary" else "$viewMode Schedule Summary",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "$completedMinutes / $targetMinutes min",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedProgressBar(
                    targetProgress = progressFraction,
                    color = palette.accent,
                    trackColor = palette.border,
                    height = 6.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Quick Add Block Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp)
            ) {
                BasicTextField(
                    value = newBlockTitle,
                    onValueChange = { newBlockTitle = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (newBlockTitle.isEmpty()) {
                            Text(
                                text = "Add study block for $selectedDay...",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                }

                )
            }

            BouncyTap(
                onClick = {
                    val clean = newBlockTitle.trim()
                    if (clean.isNotEmpty()) {
                        blocks = blocks + StudyBlockItem(
                            id = "sb_${System.currentTimeMillis()}",
                            dayShort = selectedDay,
                            timeRange = "08:30 - 09:15 PM",
                            title = clean,
                            subject = focusSub,
                            durationMinutes = profile.sessionMinutes,
                            isCompleted = false
                        )
                        newBlockTitle = ""
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(palette.accent)
                        .padding(horizontal = 13.dp, vertical = 11.dp)
                ) {
                    Text("+ Add", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Study Blocks Timeline
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            itemsIndexed(dayBlocks, key = { _, b -> b.id }) { index, item ->
                AnimatedEntry(delayMillis = (80 + index * 35).coerceAtMost(280), offsetY = 14) {
                    BouncyTap(
                        onClick = {
                            blocks = blocks.map { existing ->
                                if (existing.id == item.id) {
                                    existing.copy(isCompleted = !existing.isCompleted)
                                } else {
                                    existing
                                }
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(17.dp))
                                .background(palette.card)
                                .border(
                                    1.dp,
                                    if (item.isCompleted) palette.success.copy(alpha = 0.5f) else palette.border,
                                    RoundedCornerShape(17.dp)
                                )
                                .padding(if (spec.isCompact) 11.dp else 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.timeRange,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent
                                    )
                                    if (viewMode != "Daily") {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "• ${item.dayShort}",
                                            fontSize = 11.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${item.subject} • ${item.durationMinutes} min",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (item.isCompleted) palette.success.copy(alpha = 0.16f)
                                        else palette.accentSoft
                                    )
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (item.isCompleted) "Done ✓" else "Mark",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isCompleted) palette.success else palette.accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}