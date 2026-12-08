package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SubjectChapterItem(
    val id: String,
    val title: String,
    val durationLabel: String,
    val isCompleted: Boolean
)

@Composable
fun SubjectDetailScreen(
    subject: SubjectCourse,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit,
    onOpenNotes: (String) -> Unit = {},
    onStartQuiz: (String) -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val tint = Color(subject.accentHex)

    var selectedTab by remember { mutableStateOf("Chapters") }
    var chapters by remember(subject.id) {
        mutableStateOf(
            listOf(
                SubjectChapterItem("c1", "Introduction & Complexity Analysis", "25 min", true),
                SubjectChapterItem("c2", "Arrays, Strings & Two Pointers", "40 min", true),
                SubjectChapterItem("c3", "Linked Lists & Fast-Slow Pointers", "45 min", true),
                SubjectChapterItem("c4", "Stacks, Queues & Circular Queue", "35 min", subject.progressPercent >= 50),
                SubjectChapterItem("c5", "Trees, Traversals & Binary Search", "50 min", subject.progressPercent >= 65),
                SubjectChapterItem("c6", "Graphs, BFS, DFS & Shortest Path", "55 min", false)
            )
        )
    }

    val completedCount = chapters.count { it.isCompleted }
    val computedPercent = if (chapters.isNotEmpty()) {
        ((completedCount * 100f) / chapters.size).toInt().coerceIn(0, 100)
    } else {
        subject.progressPercent
    }

    val subjectNotes = remember(subject.title) {
        listOf(
            "${subject.title} — Core Concepts & Cheat Sheet" to "Key definitions, edge cases, and time complexity summary.",
            "${subject.title} — Practice Problems & Solutions" to "Step-by-step walkthroughs of common exam questions."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Top Back Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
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

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Subject Detail",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tint
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Subject Hero Card with Circular Progress Ring
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(22.dp))
                .padding(if (spec.isCompact) 13.dp else 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.title,
                    fontSize = if (spec.isCompact) 18.sp else 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subject.subtitle,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$completedCount of ${chapters.size} chapters completed",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tint
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            CircularProgressRing(
                percent = computedPercent,
                size = if (spec.isCompact) 54.dp else 64.dp,
                strokeWidth = 5.dp,
                trackColor = palette.border,
                progressColor = tint,
                textColor = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // 4 Counters Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailCounterPill("${chapters.size}", "Chapters", palette, Modifier.weight(1f))
            DetailCounterPill("4", "Notes", palette, Modifier.weight(1f))
            DetailCounterPill("3", "Quizzes", palette, Modifier.weight(1f))
            DetailCounterPill("6.5h", "Time", palette, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Tabs: Chapters | Notes | Quizzes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Chapters", "Notes", "Quizzes").forEach { tab ->
                val active = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.accent else Color.Transparent)
                        .clickable { selectedTab = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        when (selectedTab) {
            "Chapters" -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spec.itemGap),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    itemsIndexed(chapters, key = { _, item -> item.id }) { idx, chapter ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.card)
                                .border(
                                    1.dp,
                                    if (chapter.isCompleted) tint.copy(alpha = 0.5f) else palette.border,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    chapters = chapters.mapIndexed { i, item ->
                                        if (i == idx) item.copy(isCompleted = !item.isCompleted) else item
                                    }
                                }
                                .padding(if (spec.isCompact) 11.dp else 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (chapter.isCompleted) tint.copy(alpha = 0.18f) else palette.cardElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (chapter.isCompleted) "✓" else String.format("%02d", idx + 1),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (chapter.isCompleted) tint else palette.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = chapter.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = chapter.durationLabel,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (chapter.isCompleted) "Done" else "Tap",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (chapter.isCompleted) palette.success else palette.textSecondary
                            )
                        }
                    }
                }
            }

            "Notes" -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spec.itemGap),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(subjectNotes) { (nTitle, nSummary) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.card)
                                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                                .clickable { onOpenNotes(subject.title) }
                                .padding(14.dp)
                        ) {
                            Text(
                                text = nTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = nSummary,
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${subject.title} Practice Quiz",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Test your understanding of chapters $completedCount/${chapters.size} with timed multiple-choice questions.",
                            fontSize = 13.sp,
                            color = palette.textSecondary,
                            lineHeight = 19.sp
                        )
                    }

                    Button(
                        onClick = { onStartQuiz(subject.title) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Start Practice Quiz", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailCounterPill(
    value: String,
    label: String,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = palette.textSecondary,
            maxLines = 1
        )
    }
}