package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateProfile: (StudentProfile) -> Unit = {},
    onReopenOnboarding: () -> Unit = {},
    onBack: () -> Unit
) {
    val spec = rememberScreenSpec()

    var studyReminders by remember { mutableStateOf(true) }
    var quizAlerts by remember { mutableStateOf(true) }
    var streakAlerts by remember { mutableStateOf(true) }
    var resetMessage by remember { mutableStateOf<String?>(null) }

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
                text = "Settings",
                fontSize = if (spec.isCompact) 19.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // APPEARANCE
        AnimatedEntry(delayMillis = 30, offsetY = 14) {
            Column {
                SettingsSectionLabel("APPEARANCE", palette)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    SettingsSwitchRow(
                        title = "Dark Mode",
                        subtitle = if (profile.darkMode) "Dark Navy (#0B1020) active" else "Light Mode (#F4F6FC) active",
                        checked = profile.darkMode,
                        palette = palette,
                        onCheckedChange = onToggleDarkMode
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // NOTIFICATIONS
        AnimatedEntry(delayMillis = 70, offsetY = 14) {
            Column {
                SettingsSectionLabel("NOTIFICATIONS", palette)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    SettingsSwitchRow(
                        title = "Daily Study Reminders",
                        subtitle = "Remind me to hit my ${profile.dailyGoalMinutes}m goal",
                        checked = studyReminders,
                        palette = palette,
                        onCheckedChange = { studyReminders = it }
                    )
                    HorizontalDivider(color = palette.border)
                    SettingsSwitchRow(
                        title = "Quiz & Task Deadlines",
                        subtitle = "Upcoming quizzes and assignment alerts",
                        checked = quizAlerts,
                        palette = palette,
                        onCheckedChange = { quizAlerts = it }
                    )
                    HorizontalDivider(color = palette.border)
                    SettingsSwitchRow(
                        title = "Streak Protection",
                        subtitle = "Evening nudge before streak resets",
                        checked = streakAlerts,
                        palette = palette,
                        onCheckedChange = { streakAlerts = it }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // AI ASSISTANT
        AnimatedEntry(delayMillis = 110, offsetY = 14) {
            Column {
                SettingsSectionLabel("AI ASSISTANT", palette)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Response Tone",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Friendly", "Professional", "Academic").forEach { tone ->
                            val active = profile.aiTone.equals(tone, ignoreCase = true)
                            BouncyTap(
                                modifier = Modifier.weight(1f),
                                onClick = { onUpdateProfile(profile.copy(aiTone = tone)) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (active) palette.accentSoft else palette.background)
                                        .border(
                                            1.dp,
                                            if (active) palette.accent else palette.border,
                                            RoundedCornerShape(11.dp)
                                        )
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tone,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) palette.accent else palette.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Response Length",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Concise", "Balanced", "Detailed").forEach { len ->
                            val active = profile.aiLength.equals(len, ignoreCase = true)
                            BouncyTap(
                                modifier = Modifier.weight(1f),
                                onClick = { onUpdateProfile(profile.copy(aiLength = len)) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (active) palette.accentSoft else palette.background)
                                        .border(
                                            1.dp,
                                            if (active) palette.accent else palette.border,
                                            RoundedCornerShape(11.dp)
                                        )
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = len,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) palette.accent else palette.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = palette.border)
                    SettingsSwitchRow(
                        title = "Auto-generate Notes",
                        subtitle = "Create summary notes from AI Tutor sessions",
                        checked = profile.autoNotes,
                        palette = palette,
                        onCheckedChange = { onUpdateProfile(profile.copy(autoNotes = it)) }
                    )
                    HorizontalDivider(color = palette.border)
                    SettingsSwitchRow(
                        title = "Smart Quiz Generation",
                        subtitle = "Suggest practice questions after topics",
                        checked = profile.smartQuiz,
                        palette = palette,
                        onCheckedChange = { onUpdateProfile(profile.copy(smartQuiz = it)) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionGap))

        // DATA & PRIVACY
        AnimatedEntry(delayMillis = 150, offsetY = 14) {
            Column {
                SettingsSectionLabel("DATA & PRIVACY", palette)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onReopenOnboarding)
                            .padding(horizontal = 15.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Re-run Setup Wizard",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Update subjects, learning style & study goals",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Text("›", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    }

                    HorizontalDivider(color = palette.border)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateProfile(
                                    StudentProfile(
                                        darkMode = profile.darkMode,
                                        onboardingHandled = true
                                    )
                                )
                                resetMessage = "Workspace profile reset to defaults."
                            }
                            .padding(horizontal = 15.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reset Local Profile Data",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.error
                            )
                            Text(
                                text = resetMessage ?: "Clear saved name, custom goal & preferences",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsSectionLabel(title: String, palette: AppPalette) {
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
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    palette: AppPalette,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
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
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent
            )
        )
    }
}