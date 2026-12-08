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
import androidx.compose.foundation.shape.CircleShape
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

data class StudyNotificationItem(
    val id: String,
    val section: String, // "NEW" or "EARLIER"
    val tag: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean
)

private data class GlobalSearchResultItem(
    val id: String,
    val category: String, // "Subjects", "Notes", "Quizzes"
    val title: String,
    val subtitle: String,
    val badge: String
)

@Composable
fun NotificationsScreen(
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit = {},
    onOpenRoute: (String) -> Unit = {}
) {
    val spec = rememberScreenSpec()

    var itemsList by remember {
        mutableStateOf(
            listOf(
                StudyNotificationItem(
                    id = "notif_1",
                    section = "NEW",
                    tag = "Quiz",
                    title = "Upcoming Data Structures Quiz",
                    body = "Scheduled for Today at 3:00 PM. Quick revision is ready.",
                    timeAgo = "15m ago",
                    isUnread = true
                ),
                StudyNotificationItem(
                    id = "notif_2",
                    section = "NEW",
                    tag = "Streak",
                    title = "7-Day Study Streak Active",
                    body = "Great consistency! Complete today's goal to keep your streak alive.",
                    timeAgo = "1h ago",
                    isUnread = true
                ),
                StudyNotificationItem(
                    id = "notif_3",
                    section = "EARLIER",
                    tag = "AI Notes",
                    title = "AI Study Notes Ready for Review",
                    body = "Binary Search Trees & Traversals summary has been saved to Notes.",
                    timeAgo = "Yesterday",
                    isUnread = false
                ),
                StudyNotificationItem(
                    id = "notif_4",
                    section = "EARLIER",
                    tag = "Planner",
                    title = "Study Plan Block Reminder",
                    body = "Evening revision block is set for 45 minutes.",
                    timeAgo = "2d ago",
                    isUnread = false
                )
            )
        )
    }

    val sections = listOf("NEW", "EARLIER")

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
                    text = "Notifications",
                    fontSize = if (spec.isCompact) 18.sp else 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }

            Text(
                text = "Mark all read",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        itemsList = itemsList.map { it.copy(isUnread = false) }
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            sections.forEach { sec ->
                val group = itemsList.filter { it.section == sec }
                if (group.isNotEmpty()) {
                    item(key = "notif_sec_$sec") {
                        Text(
                            text = sec,
                            fontSize = 11.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    itemsIndexed(group, key = { _, n -> n.id }) { index, notif ->
                        AnimatedEntry(delayMillis = (50 + index * 35).coerceAtMost(240), offsetY = 14) {
                            BouncyTap(
                                onClick = {
                                    itemsList = itemsList.map {
                                        if (it.id == notif.id) it.copy(isUnread = false) else it
                                    }
                                    when (notif.tag) {
                                        "Quiz" -> onOpenRoute("Quizzes")
                                        "AI Notes" -> onOpenRoute("Notes")
                                        "Planner" -> onOpenRoute("Study Plan")
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (notif.isUnread) palette.cardElevated else palette.card)
                                        .border(
                                            1.dp,
                                            if (notif.isUnread) palette.accent.copy(alpha = 0.5f) else palette.border,
                                            RoundedCornerShape(18.dp)
                                        )
                                        .padding(if (spec.isCompact) 12.dp else 15.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 5.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (notif.isUnread) palette.accent else palette.border
                                            )
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(palette.accentSoft)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = notif.tag,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.accent
                                                )
                                            }
                                            Text(
                                                text = notif.timeAgo,
                                                fontSize = 10.sp,
                                                color = palette.textSecondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = notif.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary
                                        )

                                        Spacer(modifier = Modifier.height(3.dp))

                                        Text(
                                            text = notif.body,
                                            fontSize = 12.sp,
                                            color = palette.textSecondary,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalSearchScreen(
    profile: StudentProfile,
    notes: List<StudyNoteItem> = defaultStudyNotes(profile.focusSubject),
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit = {},
    onOpenRoute: (String) -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val focusSub = profile.focusSubject.ifBlank { "Data Structures" }

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Subjects", "Notes", "Quizzes")

    val allResults = remember(profile.subjectsList, notes, focusSub) {
        val subjects = profile.subjectsList.ifEmpty {
            listOf(focusSub, "Algorithms", "DBMS")
        }
        val subItems = subjects.mapIndexed { i, sub ->
            GlobalSearchResultItem(
                id = "gs_sub_$i",
                category = "Subjects",
                title = sub,
                subtitle = "Course chapters, notes & practice quizzes",
                badge = "Subject"
            )
        }
        val noteItems = notes.map { note ->
            GlobalSearchResultItem(
                id = "gs_note_${note.id}",
                category = "Notes",
                title = note.title,
                subtitle = note.content,
                badge = note.subject
            )
        }
        val quizItems = listOf(
            GlobalSearchResultItem(
                id = "gs_quiz_1",
                category = "Quizzes",
                title = "$focusSub Fundamentals Quiz",
                subtitle = "10 questions • Binary search, trees & queues",
                badge = "10 Qs"
            ),
            GlobalSearchResultItem(
                id = "gs_quiz_2",
                category = "Quizzes",
                title = "Stacks, Queues & Circular Buffers",
                subtitle = "8 questions • FIFO, LIFO & pointers",
                badge = "8 Qs"
            )
        )
        subItems + noteItems + quizItems
    }

    val filteredResults = remember(query, selectedCategory, allResults) {
        val q = query.trim()
        allResults.filter { item ->
            val catMatch = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val qMatch = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.subtitle.contains(q, ignoreCase = true) ||
                item.badge.contains(q, ignoreCase = true)
            catMatch && qMatch
        }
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
                text = "Search",
                fontSize = if (spec.isCompact) 18.sp else 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Search Input Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 13.dp, vertical = if (spec.isCompact) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = IconSearch,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search subjects, notes, quizzes...",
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
            if (query.isNotEmpty()) {
                Text(
                    text = "Clear",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent,
                    modifier = Modifier.clickable { query = "" }
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val active = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accent else palette.card)
                        .border(
                            1.dp,
                            if (active) palette.accent else palette.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Results List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            itemsIndexed(filteredResults, key = { _, r -> r.id }) { index, res ->
                AnimatedEntry(delayMillis = (50 + index * 30).coerceAtMost(240), offsetY = 14) {
                    BouncyTap(onClick = { onOpenRoute(res.category) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(17.dp))
                                .background(palette.card)
                                .border(1.dp, palette.border, RoundedCornerShape(17.dp))
                                .padding(if (spec.isCompact) 12.dp else 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = res.category.uppercase(),
                                    fontSize = 10.sp,
                                    letterSpacing = 1.1.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(palette.accentSoft)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = res.badge,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = res.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = res.subtitle,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}