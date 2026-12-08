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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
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

data class StudyNoteItem(
    val id: String,
    val title: String,
    val subject: String,
    val content: String,
    val updatedAt: String,
    val isPinned: Boolean = false
)

@Composable
fun NotesListScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    notes: List<StudyNoteItem> = defaultStudyNotes(profile.focusSubject),
    onTogglePin: (String) -> Unit = {},
    onOpenEditor: (StudyNoteItem?) -> Unit = {},
    onOpenAiGenerator: () -> Unit = {}
) {
    val spec = rememberScreenSpec()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All Notes") }

    val filterChips = listOf("All Notes", "Data Structures", "Algorithms", "DBMS", "Pinned")

    val filteredNotes = remember(notes, searchQuery, selectedFilter) {
        val q = searchQuery.trim()
        notes.filter { note ->
            val matchesFilter = when (selectedFilter) {
                "All Notes" -> true
                "Pinned" -> note.isPinned
                else -> note.subject.equals(selectedFilter, ignoreCase = true)
            }
            val matchesQuery = q.isEmpty() ||
                note.title.contains(q, ignoreCase = true) ||
                note.content.contains(q, ignoreCase = true) ||
                note.subject.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    val pinnedNotes = filteredNotes.filter { it.isPinned }
    val recentNotes = filteredNotes.filter { !it.isPinned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Notes",
                    fontSize = if (spec.isCompact) 21.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${notes.size} saved study notes",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accentSoft)
                        .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAiGenerator)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "AI Notes",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accent)
                        .clickable { onOpenEditor(null) }
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+ New",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Search Bar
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
                        fontSize = 13.sp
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
                                text = "Search notes or topics...",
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

        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterChips.forEach { chip ->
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

        // Notes List (PINNED + RECENT)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            if (pinnedNotes.isNotEmpty()) {
                item(key = "header_pinned") {
                    Text(
                        text = "PINNED",
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary
                    )
                }
                items(pinnedNotes, key = { it.id }) { note ->
                    NoteCardItem(
                        note = note,
                        palette = palette,
                        isCompact = spec.isCompact,
                        onTogglePin = { onTogglePin(note.id) },
                        onClick = { onOpenEditor(note) }
                    )
                }
            }

            if (recentNotes.isNotEmpty()) {
                item(key = "header_recent") {
                    Text(
                        text = "RECENT",
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(recentNotes, key = { it.id }) { note ->
                    NoteCardItem(
                        note = note,
                        palette = palette,
                        isCompact = spec.isCompact,
                        onTogglePin = { onTogglePin(note.id) },
                        onClick = { onOpenEditor(note) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteCardItem(
    note: StudyNoteItem,
    palette: AppPalette,
    isCompact: Boolean,
    onTogglePin: () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(if (isCompact) 12.dp else 15.dp)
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
                    text = note.subject,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent,
                    maxLines = 1
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = note.updatedAt,
                    fontSize = 10.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (note.isPinned) "Pinned ★" else "Pin ☆",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (note.isPinned) palette.warning else palette.textSecondary,
                    modifier = Modifier.clickable(onClick = onTogglePin)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = note.title,
            fontSize = if (isCompact) 14.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = note.content,
            fontSize = 12.sp,
            color = palette.textSecondary,
            lineHeight = 17.sp,
            maxLines = 2
        )
    }
}

fun defaultStudyNotes(primarySubject: String): List<StudyNoteItem> {
    val firstSub = primarySubject.ifBlank { "Data Structures" }
    return listOf(
        StudyNoteItem(
            id = "n1",
            title = "Binary Search Trees & Traversals",
            subject = firstSub,
            content = "Left child < root < right child. Inorder traversal visits nodes in sorted ascending order.",
            updatedAt = "Today",
            isPinned = true
        ),
        StudyNoteItem(
            id = "n2",
            title = "Queues, Circular Queue & Complexity",
            subject = "Data Structures",
            content = "FIFO ordering with front and rear pointers; modulo arithmetic wraps circular buffers cleanly.",
            updatedAt = "Yesterday",
            isPinned = true
        ),
        StudyNoteItem(
            id = "n3",
            title = "Dynamic Programming & Memoization",
            subject = "Algorithms",
            content = "Break overlapping subproblems and cache intermediate results to avoid repeated work.",
            updatedAt = "2d ago",
            isPinned = false
        ),
        StudyNoteItem(
            id = "n4",
            title = "Normalization (1NF, 2NF, 3NF, BCNF)",
            subject = "DBMS",
            content = "Eliminate redundant columns and partial/transitive dependencies to keep tables clean.",
            updatedAt = "4d ago",
            isPinned = false
        )
    )
}