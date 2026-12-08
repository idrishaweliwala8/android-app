package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen(
    initialProfile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onSkip: () -> Unit,
    onComplete: (StudentProfile) -> Unit
) {
    val spec = rememberScreenSpec()
    val totalSteps = 8

    var step by remember { mutableIntStateOf(1) }
    var isAllSet by remember { mutableStateOf(false) }

    // Step 1: Tell us about you
    var name by remember { mutableStateOf(initialProfile.name.ifBlank { "Alex Johnson" }) }
    var email by remember { mutableStateOf(initialProfile.email) }
    var dob by remember { mutableStateOf(initialProfile.dob) }
    var language by remember { mutableStateOf(initialProfile.language.ifBlank { "English" }) }

    // Step 2: Education Details
    var educationLevel by remember { mutableStateOf(initialProfile.educationLevel.ifBlank { "Undergraduate" }) }
    var courseOrClass by remember { mutableStateOf(initialProfile.courseOrClass.ifBlank { "Computer Science" }) }
    var academicYear by remember { mutableStateOf(initialProfile.academicYear.ifBlank { "2nd" }) }
    var institution by remember { mutableStateOf(initialProfile.institution) }
    var subjects by remember {
        mutableStateOf(
            initialProfile.subjectsList.ifEmpty { listOf("Data Structures", "Algorithms", "DBMS") }
        )
    }
    var newSubject by remember { mutableStateOf("") }

    // Step 3: Learning Style
    var learningStyle by remember { mutableStateOf(initialProfile.learningStyle.ifBlank { "Visual Learner" }) }
    var explanationStyle by remember { mutableStateOf(initialProfile.explanationStyle.ifBlank { "Simple & Clear" }) }
    var sessionMinutes by remember { mutableIntStateOf(initialProfile.sessionMinutes) }

    // Step 4: Study Goals
    val goalOptions = listOf(
        "Improve grades",
        "Build consistent study habits",
        "Prepare for exams",
        "Learn new subjects",
        "Master difficult concepts"
    )
    var selectedGoals by remember {
        mutableStateOf(setOf("Improve grades", "Build consistent study habits"))
    }
    var dailyGoalMinutes by remember { mutableIntStateOf(initialProfile.dailyGoalMinutes) }

    // Step 5: AI Assistant
    var aiTone by remember { mutableStateOf(initialProfile.aiTone.ifBlank { "Professional" }) }
    var aiLength by remember { mutableStateOf(initialProfile.aiLength.ifBlank { "Concise" }) }
    var autoNotes by remember { mutableStateOf(initialProfile.autoNotes) }
    var smartQuiz by remember { mutableStateOf(initialProfile.smartQuiz) }
    var studySuggestions by remember { mutableStateOf(initialProfile.studySuggestions) }
    var spacedRepetition by remember { mutableStateOf(initialProfile.spacedRepetition) }

    // Step 7 & 8: Study Preferences & Finalization
    var focusMode by remember { mutableStateOf("Pomodoro + Notes") }
    var reminderTime by remember { mutableStateOf("08:00 PM") }
    var weeklyTargetDays by remember { mutableIntStateOf(6) }
    var termsAccepted by remember { mutableStateOf(true) }

    fun buildProfile(): StudentProfile = StudentProfile(
        name = name,
        email = email,
        dob = dob,
        language = language,
        educationLevel = educationLevel,
        courseOrClass = courseOrClass,
        academicYear = academicYear,
        institution = institution,
        focusSubject = subjects.firstOrNull() ?: "Data Structures",
        subjectsList = subjects,
        learningStyle = learningStyle,
        explanationStyle = explanationStyle,
        sessionMinutes = sessionMinutes,
        dailyGoalMinutes = dailyGoalMinutes,
        aiTone = aiTone,
        aiLength = aiLength,
        autoNotes = autoNotes,
        smartQuiz = smartQuiz,
        studySuggestions = studySuggestions,
        spacedRepetition = spacedRepetition,
        darkMode = palette.background == DarkPalette.background,
        onboardingHandled = true
    )

    if (isAllSet) {
        val finalProfile = buildProfile()
        val goalHours = (finalProfile.dailyGoalMinutes / 60f).let {
            if (it % 1f == 0f) "${it.toInt()}h" else String.format("%.1fh", it)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(horizontal = spec.horizontalPad, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(palette.accentSoft)
                        .border(1.5.dp, palette.accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "You're All Set!",
                    fontSize = if (spec.isCompact) 23.sp else 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Your AI Study companion is ready. Let's start your learning journey together.",
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReadyStatBox(
                        value = "${subjects.size}",
                        label = "Subjects",
                        valueColor = palette.textPrimary,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                    ReadyStatBox(
                        value = goalHours,
                        label = "Daily Goal",
                        valueColor = palette.textPrimary,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                    ReadyStatBox(
                        value = "AI",
                        label = "Ready",
                        valueColor = palette.accent,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                StepIndicatorDots(currentStep = totalSteps, totalSteps = totalSteps, palette = palette)
            }

            Button(
                onClick = { onComplete(finalProfile) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (spec.isCompact) 48.dp else 54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Start Learning 🚀",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(6.dp))

            // Top Row: Back | "Step X of 8" | "Skip"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable {
                            if (step > 1) step -= 1 else onSkip()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconArrowLeft,
                        contentDescription = "Back",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "Step $step of $totalSteps",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )

                Text(
                    text = "Skip",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSkip)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { step / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = palette.accent,
                trackColor = palette.card
            )

            Spacer(modifier = Modifier.height(18.dp))

            when (step) {
                1 -> {
                    StepHeader("Tell us about you", "We'll personalize your experience", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(palette.card)
                            .border(1.5.dp, palette.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name.trim().take(1).uppercase().ifBlank { "A" },
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    StepInputField("Full Name *", name, "Alex Johnson", palette) { name = it }
                    Spacer(modifier = Modifier.height(12.dp))
                    StepInputField("Email Address *", email, "your.email@example.com", palette) { email = it }
                    Spacer(modifier = Modifier.height(12.dp))
                    StepInputField("Date of Birth", dob, "Select date", palette) { dob = it }
                    Spacer(modifier = Modifier.height(12.dp))
                    StepInputField("Preferred Language", language, "English", palette) { language = it }
                }

                2 -> {
                    StepHeader("Education Details", "Help us tailor content to your level", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(16.dp))

                    FieldLabel("Education Level *", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    val levels = listOf("High School", "Undergraduate", "Postgraduate", "Research")
                    levels.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { lvl ->
                                val selected = educationLevel == lvl
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) palette.accentSoft else palette.card)
                                        .border(
                                            1.5.dp,
                                            if (selected) palette.accent else palette.border,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { educationLevel = lvl }
                                        .padding(vertical = 13.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lvl,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) palette.accent else palette.textPrimary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    StepInputField("Course / Major *", courseOrClass, "Computer Science", palette) { courseOrClass = it }
                    Spacer(modifier = Modifier.height(12.dp))

                    FieldLabel("Academic Year", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("1st", "2nd", "3rd", "4th").forEach { yr ->
                            val selected = academicYear == yr
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accentSoft else palette.card)
                                    .border(
                                        1.dp,
                                        if (selected) palette.accent else palette.border,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { academicYear = yr }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = yr,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    StepInputField("College / Institution (Optional)", institution, "Enter institution name", palette) { institution = it }
                    Spacer(modifier = Modifier.height(12.dp))

                    FieldLabel("Subjects", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { sub ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.accentSoft)
                                    .border(1.dp, palette.accent, RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (subjects.size > 1) subjects = subjects - sub
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$sub ×",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            StepInputField("", newSubject, "+ Add Subject name...", palette) { newSubject = it }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.card)
                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                .clickable {
                                    val clean = newSubject.trim()
                                    if (clean.isNotEmpty() && clean !in subjects) {
                                        subjects = subjects + clean
                                        newSubject = ""
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp)
                        ) {
                            Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        }
                    }
                }

                3 -> {
                    StepHeader("Learning Style", "How do you learn best?", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(16.dp))

                    val styles = listOf(
                        "Visual Learner" to "Diagrams, charts, and images",
                        "Reading / Writing" to "Notes, articles, and text",
                        "Auditory Learner" to "Lectures, discussions, audio",
                        "Kinesthetic" to "Practice, experiments, hands-on"
                    )
                    styles.forEach { (title, desc) ->
                        val selected = learningStyle == title
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) palette.accentSoft else palette.card)
                                .border(
                                    1.5.dp,
                                    if (selected) palette.accent else palette.border,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { learningStyle = title }
                                .padding(13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(desc, fontSize = 12.sp, color = palette.textSecondary)
                            }
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .border(
                                        2.dp,
                                        if (selected) palette.accent else palette.textSecondary,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(palette.accent)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    FieldLabel("Preferred Explanation Style", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Simple & Clear", "Detailed", "With Examples", "Step-by-Step", "Conceptual").forEach { exp ->
                            val selected = explanationStyle == exp
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accentSoft else palette.card)
                                    .border(
                                        1.dp,
                                        if (selected) palette.accent else palette.border,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { explanationStyle = exp }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = exp,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    FieldLabel("Preferred Study Session Length", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(25, 45, 60, 90).forEach { mins ->
                            val selected = sessionMinutes == mins
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accentSoft else palette.card)
                                    .border(
                                        1.dp,
                                        if (selected) palette.accent else palette.border,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { sessionMinutes = mins }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$mins",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) palette.accent else palette.textPrimary
                                )
                                Text("min", fontSize = 10.sp, color = palette.textSecondary)
                            }
                        }
                    }
                }

                4 -> {
                    StepHeader("Study Goals", "What do you want to achieve?", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(16.dp))

                    FieldLabel("Select Your Goals", palette)
                    Spacer(modifier = Modifier.height(8.dp))

                    goalOptions.forEach { goal ->
                        val checked = goal in selectedGoals
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (checked) palette.accentSoft else palette.card)
                                .border(
                                    1.dp,
                                    if (checked) palette.accent else palette.border,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    selectedGoals = if (checked) selectedGoals - goal else selectedGoals + goal
                                }
                                .padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (checked) palette.accent else Color.Transparent)
                                    .border(
                                        1.5.dp,
                                        if (checked) palette.accent else palette.textSecondary,
                                        RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = goal,
                                fontSize = 13.sp,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                                color = palette.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.card)
                            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Daily Study Availability", fontSize = 12.sp, color = palette.textSecondary)
                            Text(
                                text = "${(dailyGoalMinutes * 7 / 60f).let { String.format("%.0f hrs/week", it) }}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${(dailyGoalMinutes / 60f).let { if (it % 1f == 0f) "${it.toInt()} hours / day" else String.format("%.1f hours / day", it) }}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Slider(
                            value = dailyGoalMinutes.toFloat(),
                            onValueChange = { dailyGoalMinutes = ((it / 15f).toInt() * 15).coerceIn(30, 240) },
                            valueRange = 30f..240f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = palette.border
                            )
                        )
                    }
                }

                5 -> {
                    StepHeader("AI Assistant", "Customize your AI study partner", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(16.dp))

                    FieldLabel("Response Tone", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Friendly", "Professional", "Academic").forEach { tone ->
                            val selected = aiTone == tone
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) palette.accentSoft else palette.card)
                                    .border(
                                        1.5.dp,
                                        if (selected) palette.accent else palette.border,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { aiTone = tone }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tone,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    FieldLabel("Response Length", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Concise", "Balanced", "Detailed").forEach { len ->
                            val selected = aiLength == len
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accentSoft else palette.card)
                                    .border(
                                        1.dp,
                                        if (selected) palette.accent else palette.border,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { aiLength = len }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = len,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    FieldLabel("Enable AI Features", palette)
                    Spacer(modifier = Modifier.height(8.dp))

                    FeatureToggleCard("Auto-generate notes", autoNotes, palette) { autoNotes = it }
                    FeatureToggleCard("Smart quiz generation", smartQuiz, palette) { smartQuiz = it }
                    FeatureToggleCard("Study suggestions", studySuggestions, palette) { studySuggestions = it }
                    FeatureToggleCard("Spaced repetition", spacedRepetition, palette) { spacedRepetition = it }
                }

                6 -> {
                    StepHeader("Review Your Info", "Make sure everything looks right", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(14.dp))

                    ReviewCardBlock(
                        title = name.ifBlank { "Alex Johnson" },
                        subtitle = email.ifBlank { "alex.johnson@email.com" },
                        items = listOf(
                            "Education" to educationLevel,
                            "Course" to courseOrClass.ifBlank { "Computer Science" },
                            "Year" to "$academicYear Year",
                            "Language" to language
                        ),
                        palette = palette,
                        onEdit = { step = 1 }
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ReviewCardBlock(
                        title = "Subjects",
                        subtitle = null,
                        items = listOf("Selected" to subjects.joinToString(", ")),
                        palette = palette,
                        onEdit = { step = 2 }
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ReviewCardBlock(
                        title = "Learning",
                        subtitle = null,
                        items = listOf(
                            "Style" to learningStyle,
                            "Explanation" to explanationStyle,
                            "Session" to "$sessionMinutes minutes",
                            "Daily Goal" to "${dailyGoalMinutes / 60} hours"
                        ),
                        palette = palette,
                        onEdit = { step = 3 }
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ReviewCardBlock(
                        title = "AI Settings",
                        subtitle = null,
                        items = listOf(
                            "Tone" to aiTone,
                            "Length" to aiLength
                        ),
                        palette = palette,
                        onEdit = { step = 5 }
                    )
                }

                7 -> {
                    StepHeader("Study Routine", "Set your schedule & reminder rhythm", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(16.dp))

                    FieldLabel("Focus Workflow", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf("Pomodoro + Notes", "Deep Focus + Quiz", "Flashcard Revision").forEach { mode ->
                        val active = focusMode == mode
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) palette.accentSoft else palette.card)
                                .border(
                                    1.5.dp,
                                    if (active) palette.accent else palette.border,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { focusMode = mode }
                                .padding(13.dp)
                        ) {
                            Text(
                                text = mode,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.accent else palette.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    StepInputField("Daily Reminder Time", reminderTime, "08:00 PM", palette) { reminderTime = it }

                    Spacer(modifier = Modifier.height(14.dp))
                    FieldLabel("Weekly Active Days", palette)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(4, 5, 6, 7).forEach { days ->
                            val selected = weeklyTargetDays == days
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accentSoft else palette.card)
                                    .border(
                                        1.dp,
                                        if (selected) palette.accent else palette.border,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { weeklyTargetDays = days }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$days days",
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textSecondary
                                )
                            }
                        }
                    }
                }

                else -> {
                    // Step 8 of 8: Finalization & Confirm
                    StepHeader("Final Check", "Ready to launch your study space", palette, spec.isCompact)
                    Spacer(modifier = Modifier.height(16.dp))

                    ReviewCardBlock(
                        title = "Workspace Summary",
                        subtitle = "$focusMode • $reminderTime",
                        items = listOf(
                            "Student" to name.ifBlank { "Alex Johnson" },
                            "Subjects (${subjects.size})" to subjects.joinToString(", "),
                            "Learning Style" to learningStyle,
                            "Daily Target" to "$dailyGoalMinutes min ($weeklyTargetDays days/wk)"
                        ),
                        palette = palette,
                        onEdit = { step = 6 }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.card)
                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                            .clickable { termsAccepted = !termsAccepted }
                            .padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (termsAccepted) palette.accent else Color.Transparent)
                                .border(
                                    1.5.dp,
                                    if (termsAccepted) palette.accent else palette.textSecondary,
                                    RoundedCornerShape(6.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (termsAccepted) {
                                Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Save preferences locally and personalize AI study tools",
                            fontSize = 12.sp,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)) {
            StepIndicatorDots(currentStep = step, totalSteps = totalSteps, palette = palette)
            Spacer(modifier = Modifier.height(14.dp))

            val isLast = step == totalSteps
            Button(
                onClick = {
                    if (step < totalSteps) {
                        step += 1
                    } else {
                        isAllSet = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (spec.isCompact) 48.dp else 52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isLast) "Confirm & Finish ✓" else "Continue",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                if (!isLast) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = IconArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHeader(
    title: String,
    subtitle: String,
    palette: AppPalette,
    isCompact: Boolean
) {
    Column {
        Text(
            text = title,
            fontSize = if (isCompact) 21.sp else 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun FieldLabel(
    text: String,
    palette: AppPalette
) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textSecondary
    )
}

@Composable
private fun StepInputField(
    label: String,
    value: String,
    placeholder: String,
    palette: AppPalette,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            FieldLabel(label, palette)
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
                fontSize = 13.sp,
                lineHeight = 18.sp
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        .wrapContentHeight(Alignment.CenterVertically),
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = "Enter value",
                                color = palette.textSecondary.copy(alpha = 0.65f),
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

@Composable
private fun FeatureToggleCard(
    title: String,
    checked: Boolean,
    palette: AppPalette,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary
        )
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

@Composable
private fun ReviewCardBlock(
    title: String,
    subtitle: String?,
    items: List<Pair<String, String>>,
    palette: AppPalette,
    onEdit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                if (subtitle != null) {
                    Text(subtitle, fontSize = 12.sp, color = palette.textSecondary)
                }
            }
            Text(
                text = "Edit",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accent,
                modifier = Modifier.clickable(onClick = onEdit)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        items.forEach { (k, v) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(k, fontSize = 12.sp, color = palette.textSecondary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(v, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            }
        }
    }
}

@Composable
private fun ReadyStatBox(
    value: String,
    label: String,
    valueColor: Color,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.card)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 11.sp, color = palette.textSecondary)
    }
}

@Composable
private fun StepIndicatorDots(
    currentStep: Int,
    totalSteps: Int,
    palette: AppPalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..totalSteps) {
            val active = i == currentStep
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .width(if (active) 20.dp else 6.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(if (active) palette.accent else palette.border)
            )
        }
    }
}