package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ChatHistoryEntry(
    val id: String,
    val section: String,
    val subject: String,
    val title: String,
    val preview: String,
    val timeLabel: String,
    val messageCount: Int
)

@Composable
fun ChatHistoryScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit,
    onNewChat: () -> Unit,
    onSelectChat: (ChatHistoryEntry) -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val focusSub = profile.focusSubject.ifBlank { "Data Structures" }

    var searchQuery by remember { mutableStateOf("") }

    val historyItems = remember(focusSub) {
        listOf(
            ChatHistoryEntry(
                id = "h1",
                section = "TODAY",
                subject = focusSub,
                title = "Binary Search vs Linear Search",
                preview = "Time complexity O(log n) vs O(n) with sorted array walkthrough.",
                timeLabel = "10:30 AM",
                messageCount = 8
            ),
            ChatHistoryEntry(
                id = "h2",
                section = "TODAY",
                subject = "Study Plan",
                title = "Daily Revision & Quiz Prep",
                preview = "Broken down into 45-minute blocks with short recall checks.",
                timeLabel = "08:15 AM",
                messageCount = 5
            ),
            ChatHistoryEntry(
                id = "h3",
                section = "YESTERDAY",
                subject = "Queues & Stacks",
                title = "FIFO vs LIFO Step-by-Step",
                preview = "Enqueue, dequeue, peek operations and edge cases explained.",
                timeLabel = "Yesterday",
                messageCount = 12
            ),
            ChatHistoryEntry(
                id = "h4",
                section = "THIS WEEK",
                subject = "Algorithms",
                title = "Recursion Base Case & Call Stack",
                preview = "How stack frames unwind with factorial and tree traversal examples.",
                timeLabel = "3 days ago",
                messageCount = 9
            )
        )
    }

    val filtered = remember(searchQuery, historyItems) {
        val q = searchQuery.trim()
        if (q.isEmpty()) historyItems
        else historyItems.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.preview.contains(q, ignoreCase = true) ||
                it.subject.contains(q, ignoreCase = true)
        }
    }

    val sections = listOf("TODAY", "YESTERDAY", "THIS WEEK")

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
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

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Chat History",
                    fontSize = if (spec.isCompact) 18.sp else 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentSoft)
                    .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onNewChat)
                    .padding(horizontal = 11.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "+ New Chat",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Search Input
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
                                text = "Search past chats...",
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

        // Grouped History List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            sections.forEach { group ->
                val groupEntries = filtered.filter { it.section == group }
                if (groupEntries.isNotEmpty()) {
                    item(key = "header_$group") {
                        Text(
                            text = group,
                            fontSize = 11.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(groupEntries, key = { it.id }) { entry ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.card)
                                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                                .clickable { onSelectChat(entry) }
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
                                        text = entry.subject,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = entry.timeLabel,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = entry.title,
                                fontSize = if (spec.isCompact) 14.sp else 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = entry.preview,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                lineHeight = 17.sp,
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${entry.messageCount} messages • Tap to resume",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
        }
    }
}