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
fun AiNotesGeneratorScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit,
    onSaveGeneratedNote: (StudyNoteItem) -> Unit
) {
    val spec = rememberScreenSpec()
    val subjects = profile.subjectsList.ifEmpty {
        listOf("Data Structures", "Algorithms", "DBMS", "Operating Systems")
    }

    var topic by remember { mutableStateOf("Dijkstra's Shortest Path Algorithm") }
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var level by remember { mutableStateOf("Intermediate") }
    var includedSections by remember {
        mutableStateOf(setOf("Key Concepts", "Examples", "Code", "Summary"))
    }
    var generatedContent by remember {
        mutableStateOf(
            buildGeneratedNote(
                topic = "Dijkstra's Shortest Path Algorithm",
                subject = subjects.first(),
                level = "Intermediate",
                includes = setOf("Key Concepts", "Examples", "Code", "Summary")
            )
        )
    }

    val levels = listOf("Basic", "Intermediate", "Advanced")
    val includeOptions = listOf("Key Concepts", "Examples", "Code", "Summary")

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
                text = "AI Notes Generator",
                fontSize = if (spec.isCompact) 18.sp else 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Topic Input Card
        Text(
            text = "TOPIC OR CONCEPT",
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
                    if (topic.isNotBlank()) palette.accent else palette.border,
                    RoundedCornerShape(15.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = topic,
                onValueChange = { topic = it },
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
                        if (topic.isEmpty()) {
                            Text(
                                text = "Enter topic or chapter to generate notes...",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                maxLines = 1
                            )
                        }
                        inner()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(spec.itemGap + 2.dp))

        // Subject Chips
        Text(
            text = "Subject",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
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

        Spacer(modifier = Modifier.height(spec.itemGap + 2.dp))

        // Difficulty Level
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
            levels.forEach { lvl ->
                val active = level == lvl
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accentSoft else palette.card)
                        .border(
                            1.5.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { level = lvl }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lvl,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) palette.accent else palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap + 2.dp))

        // Include Sections Chips
        Text(
            text = "Include in Note",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            includeOptions.forEach { item ->
                val checked = item in includedSections
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (checked) palette.accent else palette.card)
                        .border(
                            1.dp,
                            if (checked) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            includedSections = if (checked) {
                                if (includedSections.size > 1) includedSections - item else includedSections
                            } else {
                                includedSections + item
                            }
                        }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (checked) "✓ $item" else item,
                        fontSize = 11.sp,
                        fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                        color = if (checked) Color.White else palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Generate Button
        Button(
            onClick = {
                val cleanTopic = topic.trim().ifBlank { "Core Study Concept" }
                generatedContent = buildGeneratedNote(
                    topic = cleanTopic,
                    subject = selectedSubject,
                    level = level,
                    includes = includedSections
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(if (spec.isCompact) 46.dp else 50.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = IconSparkle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate AI Notes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Generated Note Preview Card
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
                    text = "GENERATED PREVIEW",
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                Text(
                    text = "$level • $selectedSubject",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = topic.trim().ifBlank { "Core Study Concept" },
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = generatedContent,
                fontSize = 12.sp,
                color = palette.textSecondary,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    val cleanTopic = topic.trim().ifBlank { "AI Generated Note" }
                    onSaveGeneratedNote(
                        StudyNoteItem(
                            id = "ai_note_${System.currentTimeMillis()}",
                            title = cleanTopic,
                            subject = selectedSubject,
                            content = generatedContent,
                            updatedAt = "Just now",
                            isPinned = false
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.accent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.accent)
            ) {
                Text("Save to Notes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun buildGeneratedNote(
    topic: String,
    subject: String,
    level: String,
    includes: Set<String>
): String {
    val parts = mutableListOf<String>()
    if ("Key Concepts" in includes) {
        parts += "• Key Concepts ($level — $subject): Understand the core definition, invariants, and when $topic applies."
    }
    if ("Examples" in includes) {
        parts += "• Worked Example: Trace $topic on a small step-by-step input and verify each transition."
    }
    if ("Code" in includes) {
        parts += "• Pseudocode / Logic: Initialize state -> pick next optimal step -> update and repeat until done."
    }
    if ("Summary" in includes) {
        parts += "• Quick Summary: Focus on edge cases, complexity trade-offs, and practice problems for revision."
    }
    return parts.joinToString("\n\n")
}