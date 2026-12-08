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

@Composable
fun ProfileScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onSave: (StudentProfile) -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenAnalytics: () -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    onReopenOnboarding: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val spec = rememberScreenSpec()
    var isEditing by remember { mutableStateOf(false) }

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var course by remember(profile.courseOrClass) { mutableStateOf(profile.courseOrClass) }
    var focusSubject by remember(profile.focusSubject) { mutableStateOf(profile.focusSubject) }
    var dailyGoalText by remember(profile.dailyGoalMinutes) {
        mutableStateOf(profile.dailyGoalMinutes.toString())
    }

    val displayName = name.trim().ifBlank { "Student" }
    val displayCourse = course.trim().ifBlank { "BCA" }
    val displayFocus = focusSubject.trim().ifBlank { "Data Structures" }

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
                    text = "Profile",
                    fontSize = if (spec.isCompact) 18.sp else 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )
            }

            BouncyTap(
                onClick = {
                    if (isEditing) {
                        val parsedGoal = dailyGoalText.trim().toIntOrNull()?.coerceIn(15, 480)
                            ?: profile.dailyGoalMinutes
                        val updatedSubjects = if (displayFocus !in profile.subjectsList) {
                            listOf(displayFocus) + profile.subjectsList
                        } else {
                            profile.subjectsList
                        }
                        onSave(
                            profile.copy(
                                name = displayName,
                                email = email.trim(),
                                courseOrClass = displayCourse,
                                focusSubject = displayFocus,
                                subjectsList = updatedSubjects,
                                dailyGoalMinutes = parsedGoal
                            )
                        )
                        isEditing = false
                    } else {
                        isEditing = true
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isEditing) palette.accent else palette.accentSoft)
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isEditing) "Save" else "Edit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEditing) Color.White else palette.accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.itemGap))

        // Profile Identity Card
        AnimatedEntry(delayMillis = 40, offsetY = 16) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(22.dp))
                    .padding(if (spec.isCompact) 14.dp else 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(if (spec.isCompact) 62.dp else 72.dp)
                        .clip(CircleShape)
                        .background(palette.accentSoft)
                        .border(2.dp, palette.accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayName.take(1).uppercase(),
                        fontSize = if (spec.isCompact) 22.sp else 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = displayName,
                    fontSize = if (spec.isCompact) 17.sp else 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "$displayCourse • ${profile.academicYear} Year",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )

                if (email.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = email,
                        fontSize = 11.sp,
                        color = palette.accent
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileStatPill("7", "Streak", palette.warning, palette, Modifier.weight(1f))
                    ProfileStatPill("48h", "Study", palette.accent, palette, Modifier.weight(1f))
                    ProfileStatPill("78%", "Avg Score", palette.success, palette, Modifier.weight(1f))
                }
            }
        }

        if (isEditing) {
            Spacer(modifier = Modifier.height(spec.sectionGap))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "EDIT DETAILS",
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                ProfileEditField("Full Name", name, "Student Name", palette) { name = it }
                ProfileEditField("Email", email, "student@example.com", palette) { email = it }
                ProfileEditField("Course / Major", course, "BCA", palette) { course = it }
                ProfileEditField("Focus Subject", focusSubject, "Data Structures", palette) { focusSubject = it }
                ProfileEditField("Daily Goal (minutes)", dailyGoalText, "120", palette) { dailyGoalText = it }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // ACCOUNT Section
        AnimatedEntry(delayMillis = 90, offsetY = 16) {
            Column {
                ProfileSectionHeading("ACCOUNT", palette)
                Spacer(modifier = Modifier.height(8.dp))
                ProfileActionCard(
                    items = listOf(
                        Triple("Study Planner", "Daily schedule & study blocks", onOpenPlanner),
                        Triple("Progress Analytics", "Weekly hours & subject progress", onOpenAnalytics)
                    ),
                    palette = palette
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // APP Section
        AnimatedEntry(delayMillis = 130, offsetY = 16) {
            Column {
                ProfileSectionHeading("APP", palette)
                Spacer(modifier = Modifier.height(8.dp))
                ProfileActionCard(
                    items = listOf(
                        Triple("Settings", "Theme, AI preferences & notifications", onOpenSettings),
                        Triple("Setup Wizard", "Re-run 8-step onboarding guide", onReopenOnboarding)
                    ),
                    palette = palette
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // SUPPORT Section
        AnimatedEntry(delayMillis = 170, offsetY = 16) {
            Column {
                ProfileSectionHeading("SUPPORT", palette)
                Spacer(modifier = Modifier.height(8.dp))
                ProfileActionCard(
                    items = listOf(
                        Triple("Learning Style", "${profile.learningStyle} • ${profile.explanationStyle}", onOpenSettings),
                        Triple("AI Study v1.0.0", "Local workspace ready", {})
                    ),
                    palette = palette
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProfileSectionHeading(title: String, palette: AppPalette) {
    Text(
        text = title,
        fontSize = 10.sp,
        letterSpacing = 1.3.sp,
        fontWeight = FontWeight.Bold,
        color = palette.textSecondary,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun ProfileActionCard(
    items: List<Triple<String, String, () -> Unit>>,
    palette: AppPalette
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
    ) {
        items.forEachIndexed { index, (title, subtitle, onClick) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
                Text(
                    text = "›",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary
                )
            }
            if (index < items.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.border)
                )
            }
        }
    }
}

@Composable
private fun ProfileStatPill(
    value: String,
    label: String,
    valueColor: Color,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.background)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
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

@Composable
private fun ProfileEditField(
    label: String,
    value: String,
    placeholder: String,
    palette: AppPalette,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.background)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                color = palette.textSecondary.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                        inner()
                    }
                }
            )
        }
    }
}