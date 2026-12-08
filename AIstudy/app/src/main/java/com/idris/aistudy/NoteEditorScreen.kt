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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NoteEditorScreen(
    existingNote: StudyNoteItem?,
    availableSubjects: List<String> = listOf("Data Structures", "Algorithms", "DBMS", "Operating Systems"),
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit,
    onSaveNote: (StudyNoteItem) -> Unit
) {
    val spec = rememberScreenSpec()
    val subjects = availableSubjects.ifEmpty { listOf("Data Structures", "Algorithms", "DBMS") }

    var title by remember {
        mutableStateOf(existingNote?.title ?: "Binary Search Trees & Traversals")
    }
    var selectedSubject by remember {
        mutableStateOf(existingNote?.subject ?: subjects.first())
    }
    var isPinned by remember {
        mutableStateOf(existingNote?.isPinned ?: false)
    }
    var bodyText by remember {
        mutableStateOf(
            existingNote?.content ?: buildString {
                appendLine("Key Properties:")
                appendLine("• Left subtree contains keys smaller than the node's key.")
                appendLine("• Right subtree contains keys greater than the node's key.")
                appendLine("• Average search, insert, and delete time is O(log n).")
            }.trimEnd()
        )
    }
    var codeSnippet by remember {
        mutableStateOf(
            """
            struct Node {
                int data;
                Node *left, *right;
            };
            """.trimIndent()
        )
    }
    var showCodeBox by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Top Bar: Back | Note Editor | Save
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

            Text(
                text = if (existingNote == null) "New Note" else "Note Editor",
                fontSize = if (spec.isCompact) 16.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                maxLines = 1
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accent)
                    .clickable {
                        val finalTitle = title.trim().ifBlank { "Untitled Study Note" }
                        val combinedContent = if (showCodeBox && codeSnippet.isNotBlank()) {
                            "${bodyText.trim()}\n\nCode:\n${codeSnippet.trim()}"
                        } else {
                            bodyText.trim()
                        }
                        onSaveNote(
                            StudyNoteItem(
                                id = existingNote?.id ?: "note_${System.currentTimeMillis()}",
                                title = finalTitle,
                                subject = selectedSubject,
                                content = combinedContent,
                                updatedAt = "Just now",
                                isPinned = isPinned
                            )
                        )
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Save",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Subject Chips + Pin Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjects.forEach { sub ->
                    val active = sub.equals(selectedSubject, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) palette.accentSoft else palette.card)
                            .border(
                                1.dp,
                                if (active) palette.accent else palette.border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedSubject = sub }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = sub,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) palette.accent else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .clickable { isPinned = !isPinned }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isPinned) "Pinned ★" else "Pin ☆",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isPinned) palette.warning else palette.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Formatting Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(13.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val formatActions: List<Pair<String, () -> Unit>> = listOf(
                "H1" to { bodyText = "$bodyText\n# Heading" },
                "Bold" to { bodyText = "$bodyText **Key Point**" },
                "Bullet" to { bodyText = "$bodyText\n• " },
                (if (showCodeBox) "Hide Code" else "+ Code") to { showCodeBox = !showCodeBox }
            )
            formatActions.forEach { (label, action) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.cardElevated)
                        .clickable(onClick = action)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Scrollable Note Canvas (Title + Content + Code Block)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .clip(RoundedCornerShape(18.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                .padding(if (spec.isCompact) 12.dp else 16.dp)
        ) {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = false,
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontSize = if (spec.isCompact) 17.sp else 20.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (bodyText.isEmpty()) {
                            Text(
                                text = "Write your study notes here...",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 24.sp
                            )
                        }
                        inner()
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.border)
            )

            Spacer(modifier = Modifier.height(12.dp))

            BasicTextField(
                value = bodyText,
                onValueChange = { bodyText = it },
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 140.dp),
                decorationBox = { inner ->
                    if (bodyText.isEmpty()) {
                        Text(
                            text = "Write your study notes here...",
                            color = palette.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                    inner()
                }
            )

            if (showCodeBox) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.background)
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "CODE SNIPPET",
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicTextField(
                        value = codeSnippet,
                        onValueChange = { codeSnippet = it },
                        textStyle = TextStyle(
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 17.sp
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom AI Helper Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(palette.accentSoft)
                .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(15.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = IconSparkle,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI Assist",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val aiChips: List<Pair<String, String>> = listOf(
                    "Summarize" to "\n\nSummary: Core rules & O(log n) lookup explained clearly.",
                    "Example" to "\n\nExample: Insert 50 -> 30 (left), 70 (right).",
                    "Simplify" to "\n\nQuick Tip: Always compare with root before moving left/right."
                )
                aiChips.forEach { (chip, addition) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.card)
                            .clickable { bodyText += addition }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = chip,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}