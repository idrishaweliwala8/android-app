package com.idris.aistudy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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

data class SubjectCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val chaptersCompleted: Int,
    val totalChapters: Int,
    val progressPercent: Int,
    val accentHex: Long
)

@Composable
fun SubjectsScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    customSubjects: List<SubjectCourse> = emptyList(),
    onAddSubject: () -> Unit = {},
    onOpenSubject: (SubjectCourse) -> Unit = {}
) {
    val spec = rememberScreenSpec()
    var searchQuery by remember { mutableStateOf("") }

    val baseSubjects = remember(profile.subjectsList, customSubjects) {
        if (customSubjects.isNotEmpty()) {
            customSubjects
        } else {
            val names = profile.subjectsList.ifEmpty {
                listOf("Data Structures", "Algorithms", "DBMS")
            }
            val paletteHexes = listOf(0xFF828EFFL, 0xFF22C55EL, 0xFFF59E0BL, 0xFFA78BFAL)
            names.mapIndexed { idx, name ->
                SubjectCourse(
                    id = "sub_$idx",
                    title = name,
                    subtitle = "Core concepts, practice & revision",
                    chaptersCompleted = when (idx) {
                        0 -> 5
                        1 -> 3
                        else -> 2
                    },
                    totalChapters = 8,
                    progressPercent = when (idx) {
                        0 -> 65
                        1 -> 42
                        else -> 28
                    },
                    accentHex = paletteHexes[idx % paletteHexes.size]
                )
            }
        }
    }

    val filteredSubjects = remember(searchQuery, baseSubjects) {
        val q = searchQuery.trim()
        if (q.isEmpty()) baseSubjects
        else baseSubjects.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true)
        }
    }

    val avgProgress = if (baseSubjects.isNotEmpty()) {
        baseSubjects.sumOf { it.progressPercent } / baseSubjects.size
    } else {
        0
    }
    val totalChaptersCount = baseSubjects.sumOf { it.totalChapters }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Subjects",
                    fontSize = if (spec.isCompact) 21.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "Track your courses & chapter progress",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(13.dp))
                    .background(palette.accent)
                    .clickable(onClick = onAddSubject)
                    .padding(horizontal = if (spec.isCompact) 10.dp else 13.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "+ Add",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Summary Stats Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
        ) {
            SubjectStatCard(
                value = "${baseSubjects.size}",
                label = "Active",
                valueColor = palette.textPrimary,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
            SubjectStatCard(
                value = "$avgProgress%",
                label = "Avg Progress",
                valueColor = palette.accent,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
            SubjectStatCard(
                value = "$totalChaptersCount",
                label = "Chapters",
                valueColor = palette.success,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Search Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(15.dp))
                .padding(horizontal = 13.dp, vertical = if (spec.isCompact) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = IconSearch,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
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
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search subjects...",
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
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Subject Cards
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(filteredSubjects, key = { it.id }) { subject ->
                val tint = Color(subject.accentHex)
                val progressFloat = (subject.progressPercent / 100f).coerceIn(0f, 1f)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                        .clickable { onOpenSubject(subject) }
                        .padding(if (spec.isCompact) 12.dp else 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (spec.isCompact) 38.dp else 44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconBook,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = subject.title,
                                    fontSize = if (spec.isCompact) 14.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${subject.chaptersCompleted}/${subject.totalChapters} chapters • ${subject.subtitle}",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "${subject.progressPercent}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tint
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progressFloat },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = tint,
                        trackColor = palette.border
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectStatCard(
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
            .padding(vertical = 12.dp, horizontal = 8.dp),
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