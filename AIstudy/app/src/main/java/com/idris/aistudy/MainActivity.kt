package com.idris.aistudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AIStudyRoot()
            }
        }

        window?.decorView?.post {
            hideSystemNavigationBar(this)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemNavigationBar(this)
        }
    }
}

@Composable
fun AIStudyRoot() {
    val context = LocalContext.current
    val storage = remember { StudyStorage(context) }

    var profile by remember { mutableStateOf(storage.loadProfile()) }
    val palette = if (profile.darkMode) DarkPalette else LightPalette

    val isFirstLaunch = remember {
        !profile.onboardingHandled &&
            profile.name.isBlank() &&
            profile.courseOrClass.isBlank() &&
            profile.focusSubject.isBlank()
    }

    var splashFinished by remember { mutableStateOf(false) }
    var showWelcome by remember { mutableStateOf(!profile.onboardingHandled) }
    var showOnboarding by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(2100)
        splashFinished = true
    }

    if (!splashFinished) {
        SplashScreen(
            isFirstLaunch = isFirstLaunch,
            studentName = profile.name,
            palette = palette
        )
    } else if (showWelcome) {
        WelcomeScreen(
            palette = palette,
            onSkip = {
                val skipped = profile.copy(onboardingHandled = true)
                storage.saveProfile(skipped, markOnboardingHandled = true)
                profile = skipped
                showWelcome = false
                showOnboarding = false
            },
            onGetStarted = {
                showWelcome = false
                showOnboarding = true
            }
        )
    } else if (showOnboarding) {
        OnboardingScreen(
            initialProfile = profile,
            palette = palette,
            onSkip = {
                val skipped = profile.copy(onboardingHandled = true)
                storage.saveProfile(skipped, markOnboardingHandled = true)
                profile = skipped
                showOnboarding = false
            },
            onComplete = { updated ->
                val saved = updated.copy(onboardingHandled = true)
                storage.saveProfile(saved, markOnboardingHandled = true)
                profile = saved
                showOnboarding = false
            }
        )
    } else {
        AIStudyApp(
            profile = profile,
            palette = palette,
            onProfileUpdated = { updated ->
                val saved = updated.copy(onboardingHandled = true)
                storage.saveProfile(saved, markOnboardingHandled = true)
                profile = saved
            },
            onReopenOnboarding = {
                showWelcome = false
                showOnboarding = true
            }
        )
    }
}

@Composable
fun AIStudyApp(
    profile: StudentProfile,
    palette: AppPalette,
    onProfileUpdated: (StudentProfile) -> Unit,
    onReopenOnboarding: () -> Unit
) {
    var currentScreen by remember { mutableStateOf("Home") }
    val screenSpec = rememberScreenSpec()

    var customSubjects by remember { mutableStateOf<List<SubjectCourse>>(emptyList()) }
    var activeSubject by remember { mutableStateOf<SubjectCourse?>(null) }

    var notes by remember(profile.focusSubject) {
        mutableStateOf(defaultStudyNotes(profile.focusSubject))
    }
    var editingNote by remember { mutableStateOf<StudyNoteItem?>(null) }

    var customQuizzes by remember { mutableStateOf<List<QuizDeckItem>>(emptyList()) }
    var activeQuiz by remember {
        mutableStateOf(
            QuizDeckItem(
                id = "q_default",
                title = "${profile.focusSubject.ifBlank { "Data Structures" }} Quiz",
                subject = profile.focusSubject.ifBlank { "Data Structures" },
                difficulty = "Medium",
                questionCount = 8,
                durationLabel = "10 min"
            )
        )
    }
    var lastQuizResult by remember { mutableStateOf<QuizSubmissionResult?>(null) }

    BackHandler(enabled = currentScreen != "Home") {
        currentScreen = when (currentScreen) {
            "Chat History" -> "AI Tutor"
            "Subject Detail", "Add Subject" -> "Subjects"
            "Note Editor", "AI Notes" -> "Notes"
            "Active Quiz", "Create Quiz", "Quiz Results" -> "Quizzes"
            "Settings", "Analytics", "Study Plan" -> "Profile"
            else -> "Home"
        }
    }

    val bottomBarRoutes = setOf("Home", "Subjects", "Notes", "Profile", "AI Tutor")
    val showBottomBar = currentScreen in bottomBarRoutes

    Scaffold(
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                StudyBottomNavBar(
                    selectedTab = currentScreen,
                    palette = palette,
                    screenSpec = screenSpec,
                    onSelectTab = { currentScreen = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(innerPadding)
        ) {
            StudyScreenTransition(targetState = currentScreen) { screen ->
                when (screen) {
                    "Home" -> HomeScreen(
                        profile = profile,
                        palette = palette,
                        onFeatureClick = { route ->
                            when (route) {
                                "My Notes" -> currentScreen = "Notes"
                                "Quizzes" -> currentScreen = "Quizzes"
                                else -> currentScreen = route
                            }
                        },
                        onOpenProfile = { currentScreen = "Profile" },
                        onOpenNotifications = { currentScreen = "Notifications" },
                        onOpenSearch = { currentScreen = "Search" }
                    )

                    "AI Tutor" -> AiTutorScreen(
                        profile = profile,
                        palette = palette,
                        onOpenHistory = { currentScreen = "Chat History" },
                        onSaveToNotes = { noteTitle, noteBody ->
                            notes = listOf(
                                StudyNoteItem(
                                    id = "chat_note_${System.currentTimeMillis()}",
                                    title = noteTitle,
                                    subject = profile.focusSubject.ifBlank { "Data Structures" },
                                    content = noteBody,
                                    updatedAt = "Just now",
                                    isPinned = false
                                )
                            ) + notes
                            currentScreen = "Notes"
                        }
                    )

                    "Chat History" -> ChatHistoryScreen(
                        profile = profile,
                        palette = palette,
                        onBack = { currentScreen = "AI Tutor" },
                        onNewChat = { currentScreen = "AI Tutor" },
                        onSelectChat = { currentScreen = "AI Tutor" }
                    )

                    "Subjects" -> SubjectsScreen(
                        profile = profile,
                        palette = palette,
                        customSubjects = customSubjects,
                        onAddSubject = { currentScreen = "Add Subject" },
                        onOpenSubject = { subject ->
                            activeSubject = subject
                            currentScreen = "Subject Detail"
                        }
                    )

                    "Subject Detail" -> {
                        val targetSubject = activeSubject ?: SubjectCourse(
                            id = "sub_default",
                            title = profile.focusSubject.ifBlank { "Data Structures" },
                            subtitle = "Core concepts, practice & revision",
                            chaptersCompleted = 5,
                            totalChapters = 8,
                            progressPercent = 65,
                            accentHex = 0xFF828EFFL
                        )
                        SubjectDetailScreen(
                            subject = targetSubject,
                            palette = palette,
                            onBack = { currentScreen = "Subjects" },
                            onOpenNotes = { currentScreen = "Notes" },
                            onStartQuiz = { subName ->
                                activeQuiz = QuizDeckItem(
                                    id = "q_${System.currentTimeMillis()}",
                                    title = "$subName Practice Quiz",
                                    subject = subName,
                                    difficulty = "Medium",
                                    questionCount = 8,
                                    durationLabel = "10 min"
                                )
                                currentScreen = "Active Quiz"
                            }
                        )
                    }

                    "Add Subject" -> AddSubjectScreen(
                        palette = palette,
                        onBack = { currentScreen = "Subjects" },
                        onSaveSubject = { created ->
                            customSubjects = listOf(created) + customSubjects
                            val updatedList = (listOf(created.title) + profile.subjectsList).distinct()
                            onProfileUpdated(profile.copy(subjectsList = updatedList))
                            currentScreen = "Subjects"
                        }
                    )

                    "Notes", "My Notes" -> NotesListScreen(
                        profile = profile,
                        palette = palette,
                        notes = notes,
                        onTogglePin = { noteId ->
                            notes = notes.map { item ->
                                if (item.id == noteId) item.copy(isPinned = !item.isPinned) else item
                            }
                        },
                        onOpenEditor = { note ->
                            editingNote = note
                            currentScreen = "Note Editor"
                        },
                        onOpenAiGenerator = { currentScreen = "AI Notes" }
                    )

                    "Note Editor" -> NoteEditorScreen(
                        existingNote = editingNote,
                        availableSubjects = profile.subjectsList,
                        palette = palette,
                        onBack = { currentScreen = "Notes" },
                        onSaveNote = { savedNote ->
                            val exists = notes.any { it.id == savedNote.id }
                            notes = if (exists) {
                                notes.map { if (it.id == savedNote.id) savedNote else it }
                            } else {
                                listOf(savedNote) + notes
                            }
                            currentScreen = "Notes"
                        }
                    )

                    "AI Notes" -> AiNotesGeneratorScreen(
                        profile = profile,
                        palette = palette,
                        onBack = { currentScreen = "Notes" },
                        onSaveGeneratedNote = { generatedNote ->
                            notes = listOf(generatedNote) + notes
                            currentScreen = "Notes"
                        }
                    )

                    "Quizzes", "AI Quiz" -> QuizzesHubScreen(
                        profile = profile,
                        palette = palette,
                        customQuizzes = customQuizzes,
                        onCreateQuiz = { currentScreen = "Create Quiz" },
                        onStartQuiz = { deck ->
                            activeQuiz = deck
                            currentScreen = "Active Quiz"
                        }
                    )

                    "Create Quiz" -> CreateQuizScreen(
                        profile = profile,
                        palette = palette,
                        onBack = { currentScreen = "Quizzes" },
                        onCreateAndStart = { createdQuiz ->
                            customQuizzes = listOf(createdQuiz) + customQuizzes
                            activeQuiz = createdQuiz
                            currentScreen = "Active Quiz"
                        }
                    )

                    "Active Quiz" -> ActiveQuizScreen(
                        quiz = activeQuiz,
                        palette = palette,
                        onExit = { currentScreen = "Quizzes" },
                        onSubmitQuiz = { result ->
                            lastQuizResult = result
                            currentScreen = "Quiz Results"
                        }
                    )

                    "Quiz Results" -> {
                        val fallbackResult = lastQuizResult ?: QuizSubmissionResult(
                            quizTitle = activeQuiz.title,
                            subject = activeQuiz.subject,
                            scorePercent = 80,
                            correctCount = 4,
                            wrongCount = 1,
                            elapsedLabel = "04:15",
                            questions = emptyList(),
                            selectedAnswers = emptyMap()
                        )
                        QuizResultsScreen(
                            result = fallbackResult,
                            palette = palette,
                            onRetake = { currentScreen = "Active Quiz" },
                            onBackToQuizzes = { currentScreen = "Quizzes" }
                        )
                    }

                    "Flashcards" -> FlashcardsScreen(
                        profile = profile,
                        palette = palette,
                        onBack = { currentScreen = "Home" }
                    )

                    "Study Plan" -> StudyPlannerScreen(
                        profile = profile,
                        palette = palette,
                        onBack = { currentScreen = "Home" }
                    )

                    "Analytics" -> ProgressAnalyticsScreen(
                        profile = profile,
                        palette = palette,
                        onBack = { currentScreen = "Profile" }
                    )

                    "Profile" -> ProfileScreen(
                        profile = profile,
                        palette = palette,
                        onSave = { updated ->
                            onProfileUpdated(updated)
                            currentScreen = "Home"
                        },
                        onOpenSettings = { currentScreen = "Settings" },
                        onOpenAnalytics = { currentScreen = "Analytics" },
                        onOpenPlanner = { currentScreen = "Study Plan" },
                        onReopenOnboarding = onReopenOnboarding,
                        onBack = { currentScreen = "Home" }
                    )

                    "Settings" -> SettingsScreen(
                        profile = profile,
                        palette = palette,
                        onToggleDarkMode = { isDark ->
                            onProfileUpdated(profile.copy(darkMode = isDark))
                        },
                        onUpdateProfile = { updated ->
                            onProfileUpdated(updated)
                        },
                        onReopenOnboarding = onReopenOnboarding,
                        onBack = { currentScreen = "Profile" }
                    )

                    "Notifications" -> NotificationsScreen(
                        palette = palette,
                        onBack = { currentScreen = "Home" },
                        onOpenRoute = { route -> currentScreen = route }
                    )

                    "Search" -> GlobalSearchScreen(
                        profile = profile,
                        notes = notes,
                        palette = palette,
                        onBack = { currentScreen = "Home" },
                        onOpenRoute = { route -> currentScreen = route }
                    )
                }
            }
        }
    }
}