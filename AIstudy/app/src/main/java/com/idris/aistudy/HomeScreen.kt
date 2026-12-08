package com.idris.aistudy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onFeatureClick: (String) -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenSearch: () -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val displayName = profile.name.trim().ifBlank { "Student" }
    val firstName = displayName.substringBefore(" ").ifBlank { "Student" }
    val focusSubject = profile.focusSubject.trim().ifBlank { "Data Structures" }
    val dailyMinutes = profile.dailyGoalMinutes.coerceAtLeast(30)
    val dailyHoursText = remember(dailyMinutes) {
        val h = dailyMinutes / 60f
        if (h >= 1f) String.format("%.1fh", h) else "${dailyMinutes}m"
    }
    val goalProgress = (dailyMinutes / 180f).coerceIn(0.25f, 0.92f)

    val stats = listOf(
        Triple("7", "Day Streak", palette.warning),
        Triple("48h", "Study Time", palette.accent),
        Triple("12", "Quizzes", palette.success),
        Triple(dailyHoursText, "Daily Goal", Color(0xFFA78BFA))
    )

    val features = listOf(
        Triple("AI Tutor", "Ask doubts & get instant explanations", "AI Tutor"),
        Triple("My Notes", "Organize study notes & summaries", "My Notes"),
        Triple("Quizzes", "Test your knowledge with smart quizzes", "Quizzes"),
        Triple("Flashcards", "Quick revision with active recall cards", "Flashcards"),
        Triple("Study Plan", "Schedule your daily & weekly sessions", "Study Plan"),
        Triple("Analytics", "Track study hours & quiz performance", "Analytics")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad),
        verticalArrangement = Arrangement.spacedBy(spec.itemGap),
        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp)
    ) {
        // Top Header Bar
        item(key = "home_header") {
            AnimatedEntry(delayMillis = 0, offsetY = 14) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        BouncyTap(onClick = onOpenProfile) {
                            Box(
                                modifier = Modifier
                                    .size(if (spec.isCompact) 38.dp else 44.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentSoft)
                                    .border(1.5.dp, palette.accent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayName.take(1).uppercase(),
                                    fontSize = if (spec.isCompact) 15.sp else 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "WELCOME BACK",
                                fontSize = 10.sp,
                                letterSpacing = 1.3.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                maxLines = 1
                            )
                            Text(
                                text = "Hi, $firstName!",
                                fontSize = if (spec.isCompact) 18.sp else 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BouncyTap(onClick = onOpenSearch) {
                            Box(
                                modifier = Modifier
                                    .size(if (spec.isCompact) 36.dp else 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.card)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconSearch,
                                    contentDescription = "Search",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        BouncyTap(onClick = onOpenNotifications) {
                            Box(
                                modifier = Modifier
                                    .size(if (spec.isCompact) 36.dp else 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.card)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconBell,
                                    contentDescription = "Notifications",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hero Banner Card
        item(key = "home_hero") {
            AnimatedEntry(delayMillis = 50, offsetY = 18) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(palette.accent, Color(0xFF6A48B8))
                            )
                        )
                        .padding(if (spec.isCompact) 14.dp else 18.dp)
                ) {
                    Text(
                        text = "FOCUS: ${focusSubject.uppercase()}",
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ready to master $focusSubject?",
                        fontSize = if (spec.isCompact) 17.sp else 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Style: ${profile.learningStyle} • ${profile.sessionMinutes}m sessions",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedProgressBar(
                        targetProgress = goalProgress,
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.24f),
                        height = 5.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BouncyTap(onClick = { onFeatureClick("AI Tutor") }) {
                        Button(
                            onClick = { onFeatureClick("AI Tutor") },
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = palette.accent
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = IconSparkle,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ask AI Tutor",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // 2x2 Stats Grid
        item(key = "home_stats") {
            AnimatedEntry(delayMillis = 90, offsetY = 18) {
                Column(verticalArrangement = Arrangement.spacedBy(spec.itemGap)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
                    ) {
                        stats.take(2).forEach { (valText, labelText, colorVal) ->
                            HomeStatTile(
                                value = valText,
                                label = labelText,
                                accentColor = colorVal,
                                palette = palette,
                                isCompact = spec.isCompact,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
                    ) {
                        stats.drop(2).forEach { (valText, labelText, colorVal) ->
                            HomeStatTile(
                                value = valText,
                                label = labelText,
                                accentColor = colorVal,
                                palette = palette,
                                isCompact = spec.isCompact,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Section Heading
        item(key = "home_features_heading") {
            AnimatedEntry(delayMillis = 120, offsetY = 12) {
                Text(
                    text = "Study Tools",
                    fontSize = if (spec.isCompact) 16.sp else 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Feature Cards
        itemsIndexed(features, key = { _, f -> f.first }) { index, (title, desc, route) ->
            AnimatedEntry(
                delayMillis = (140 + index * 35).coerceAtMost(320),
                offsetY = 16
            ) {
                BouncyTap(onClick = { onFeatureClick(route) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.card)
                            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                            .padding(if (spec.isCompact) 12.dp else 15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = if (spec.isCompact) 14.sp else 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = desc,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "›",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatTile(
    value: String,
    label: String,
    accentColor: Color,
    palette: AppPalette,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(if (isCompact) 12.dp else 15.dp)
    ) {
        Text(
            text = value,
            fontSize = if (isCompact) 18.sp else 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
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