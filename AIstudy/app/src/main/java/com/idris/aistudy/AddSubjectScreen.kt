package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
fun AddSubjectScreen(
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit,
    onSaveSubject: (SubjectCourse) -> Unit
) {
    val spec = rememberScreenSpec()

    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var newChapter by remember { mutableStateOf("") }
    var chapters by remember {
        mutableStateOf(
            listOf(
                "Introduction & Core Concepts",
                "Key Architecture & Principles"
            )
        )
    }

    val colorChoices = listOf(
        0xFF828EFFL,
        0xFF22C55EL,
        0xFFF59E0BL,
        0xFFA78BFAL,
        0xFF38BDF8L,
        0xFFF43F5EL
    )
    var selectedHex by remember { mutableLongStateOf(colorChoices.first()) }
    val activeColor = Color(selectedHex)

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
                text = "Add Subject",
                fontSize = if (spec.isCompact) 19.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Preview Badge + Name Input
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(activeColor.copy(alpha = 0.18f))
                    .border(1.5.dp, activeColor, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconBook,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title.trim().ifBlank { "New Subject" },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${chapters.size} chapters planned",
                    fontSize = 12.sp,
                    color = activeColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap + 4.dp))

        AddSubjectField(
            label = "SUBJECT NAME *",
            value = title,
            placeholder = "e.g., Operating Systems",
            palette = palette,
            onValueChange = { title = it }
        )

        Spacer(modifier = Modifier.height(spec.itemGap))

        AddSubjectField(
            label = "DESCRIPTION",
            value = subtitle,
            placeholder = "Processes, threads, scheduling & memory",
            palette = palette,
            onValueChange = { subtitle = it }
        )

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Color Swatches
        Text(
            text = "Accent Color",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            colorChoices.forEach { hex ->
                val isSelected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color.White else palette.border,
                            shape = CircleShape
                        )
                        .clickable { selectedHex = hex }
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // Chapters Section
        Text(
            text = "Chapters",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                AddSubjectField(
                    label = "",
                    value = newChapter,
                    placeholder = "Add chapter title...",
                    palette = palette,
                    onValueChange = { newChapter = it }
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(13.dp))
                    .background(palette.accentSoft)
                    .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(13.dp))
                    .clickable {
                        val clean = newChapter.trim()
                        if (clean.isNotEmpty()) {
                            chapters = chapters + clean
                            newChapter = ""
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 13.dp)
            ) {
                Text(
                    text = "+ Add",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        chapters.forEachIndexed { index, chTitle ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}. $chTitle",
                    fontSize = 12.sp,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                if (chapters.size > 1) {
                    Text(
                        text = "Remove",
                        fontSize = 11.sp,
                        color = palette.error,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            chapters = chapters.filterIndexed { i, _ -> i != index }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        Button(
            onClick = {
                val finalTitle = title.trim().ifBlank { "Operating Systems" }
                val finalSub = subtitle.trim().ifBlank { "Core topics & study chapters" }
                onSaveSubject(
                    SubjectCourse(
                        id = "sub_${System.currentTimeMillis()}",
                        title = finalTitle,
                        subtitle = finalSub,
                        chaptersCompleted = 0,
                        totalChapters = chapters.size.coerceAtLeast(1),
                        progressPercent = 0,
                        accentHex = selectedHex
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(if (spec.isCompact) 48.dp else 52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeColor,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Save Subject",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AddSubjectField(
    label: String,
    value: String,
    placeholder: String,
    palette: AppPalette,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontSize = 10.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accent
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.card)
                .border(
                    1.dp,
                    if (value.isNotBlank()) palette.accent else palette.border,
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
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
                        if (value.isEmpty()) {
                            Text(
                                text = "Enter subject detail",
                                color = palette.textSecondary.copy(alpha = 0.7f),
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
    }
}