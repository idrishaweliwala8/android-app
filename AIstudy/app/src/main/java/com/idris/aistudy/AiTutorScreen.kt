package com.idris.aistudy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class ChatMessageItem(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val codeSnippet: String? = null,
    val timestamp: String = "Just now"
)

@Composable
fun AiTutorScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onOpenHistory: () -> Unit = {},
    onSaveToNotes: (String, String) -> Unit = { _, _ -> }
) {
    val spec = rememberScreenSpec()
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val studentName = profile.name.ifBlank { "there" }
    val defaultSubject = profile.focusSubject.ifBlank { "Data Structures" }

    var inputText by remember { mutableStateOf("") }
    var copiedId by remember { mutableStateOf<String?>(null) }
    var savedId by remember { mutableStateOf<String?>(null) }

    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessageItem(
                    id = "m1",
                    isUser = false,
                    text = "Hi $studentName! I'm your AI Study Assistant (${profile.explanationStyle}). Ask me anything about $defaultSubject, request a practice quiz, or ask for step-by-step explanations.",
                    codeSnippet = """
                        // Example: Binary Search in O(log n)
                        int binarySearch(int arr[], int n, int target) {
                            int lo = 0, hi = n - 1;
                            while (lo <= hi) {
                                int mid = lo + (hi - lo) / 2;
                                if (arr[mid] == target) return mid;
                                if (arr[mid] < target) lo = mid + 1;
                                else hi = mid - 1;
                            }
                            return -1;
                        }
                    """.trimIndent(),
                    timestamp = "Today"
                )
            )
        )
    }

    val suggestions = listOf(
        "Explain $defaultSubject simply",
        "Give 3 quiz questions",
        "Key revision points",
        "Create flashcards"
    )

    fun sendPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return

        val userMsg = ChatMessageItem(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean,
            timestamp = "Now"
        )

        val replyText = when {
            clean.contains("quiz", ignoreCase = true) ->
                "Quick Quiz on $defaultSubject:\n1. What is the worst-case time complexity of binary search?\n2. Which data structure follows FIFO order?\n3. When is linear search preferred over binary search?"
            clean.contains("flashcard", ignoreCase = true) ->
                "Flashcard Set ($defaultSubject):\n• Front: FIFO Principle\n• Back: First-In, First-Out — used in standard queues and task scheduling."
            else ->
                "Here is a ${profile.aiLength.lowercase()} breakdown for \"$clean\" in $defaultSubject:\n• Core idea: Break the problem into smaller, clear sub-steps.\n• Practice tip: Solve 2 examples on paper before coding."
        }

        val aiMsg = ChatMessageItem(
            id = "a_${System.currentTimeMillis() + 1}",
            isUser = false,
            text = replyText,
            timestamp = "Now"
        )

        messages = messages + userMsg + aiMsg
        inputText = ""

        scope.launch {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Header Bar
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
                        .size(if (spec.isCompact) 38.dp else 42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(palette.accentSoft)
                        .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconSparkle,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI Study Assistant",
                        fontSize = if (spec.isCompact) 16.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${profile.aiTone} • $defaultSubject",
                        fontSize = 11.sp,
                        color = palette.success,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenHistory)
                    .padding(horizontal = 11.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "History",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Messages Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = if (spec.isCompact) 250.dp else 300.dp)
                                .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                .background(palette.accent)
                                .padding(if (spec.isCompact) 11.dp else 14.dp)
                        ) {
                            Text(
                                text = msg.text,
                                fontSize = 13.sp,
                                color = Color.White,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.timestamp,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                            .background(palette.card)
                            .border(1.dp, palette.border, RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                            .padding(if (spec.isCompact) 11.dp else 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AI Tutor",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                            Text(
                                text = msg.timestamp,
                                fontSize = 10.sp,
                                color = palette.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = msg.text,
                            fontSize = 13.sp,
                            color = palette.textPrimary,
                            lineHeight = 19.sp
                        )

                        if (msg.codeSnippet != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.background)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "C++ / Code",
                                        fontSize = 10.sp,
                                        color = palette.textSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (copiedId == msg.id) "Copied" else "Copy",
                                        fontSize = 10.sp,
                                        color = palette.accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            clipboard.setText(AnnotatedString(msg.codeSnippet))
                                            copiedId = msg.id
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = msg.codeSnippet,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = palette.textPrimary,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = if (copiedId == msg.id) "Copied ✓" else "Copy",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary,
                                modifier = Modifier.clickable {
                                    clipboard.setText(AnnotatedString(msg.text))
                                    copiedId = msg.id
                                }
                            )
                            Text(
                                text = if (savedId == msg.id) "Saved ✓" else "Save to Notes",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accent,
                                modifier = Modifier.clickable {
                                    onSaveToNotes("$defaultSubject — AI Note", msg.text)
                                    savedId = msg.id
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Suggestion Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { chip ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable { sendPrompt(chip) }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = chip,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    singleLine = false,
                    maxLines = 3,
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
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Ask anything about your subject...",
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

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (inputText.isNotBlank()) palette.accent else palette.accentSoft)
                    .clickable { sendPrompt(inputText) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconArrowRight,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}