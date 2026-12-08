package com.idris.aistudy

import android.content.Context

data class StudentProfile(
    val name: String = "",
    val email: String = "",
    val dob: String = "",
    val language: String = "English",
    val educationLevel: String = "Undergraduate",
    val courseOrClass: String = "",
    val academicYear: String = "2nd",
    val institution: String = "",
    val focusSubject: String = "Data Structures",
    val subjectsList: List<String> = listOf("Data Structures", "Algorithms", "DBMS"),
    val learningStyle: String = "Visual Learner",
    val explanationStyle: String = "Simple & Clear",
    val sessionMinutes: Int = 45,
    val dailyGoalMinutes: Int = 120,
    val aiTone: String = "Professional",
    val aiLength: String = "Concise",
    val autoNotes: Boolean = true,
    val smartQuiz: Boolean = true,
    val studySuggestions: Boolean = false,
    val spacedRepetition: Boolean = false,
    val darkMode: Boolean = true,
    val onboardingHandled: Boolean = false
)

class StudyStorage(context: Context) {
    private val prefs = context.getSharedPreferences("aistudy_prefs", Context.MODE_PRIVATE)

    fun loadProfile(): StudentProfile {
        val savedSubjects = prefs.getString("subjects_csv", "")
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()

        return StudentProfile(
            name = prefs.getString("name", "") ?: "",
            email = prefs.getString("email", "") ?: "",
            dob = prefs.getString("dob", "") ?: "",
            language = prefs.getString("language", "English") ?: "English",
            educationLevel = prefs.getString("education_level", "Undergraduate") ?: "Undergraduate",
            courseOrClass = prefs.getString("course_or_class", "") ?: "",
            academicYear = prefs.getString("academic_year", "2nd") ?: "2nd",
            institution = prefs.getString("institution", "") ?: "",
            focusSubject = prefs.getString("focus_subject", "Data Structures") ?: "Data Structures",
            subjectsList = if (savedSubjects.isNotEmpty()) savedSubjects else listOf("Data Structures", "Algorithms", "DBMS"),
            learningStyle = prefs.getString("learning_style", "Visual Learner") ?: "Visual Learner",
            explanationStyle = prefs.getString("explanation_style", "Simple & Clear") ?: "Simple & Clear",
            sessionMinutes = prefs.getInt("session_minutes", 45),
            dailyGoalMinutes = prefs.getInt("daily_goal_minutes", 120),
            aiTone = prefs.getString("ai_tone", "Professional") ?: "Professional",
            aiLength = prefs.getString("ai_length", "Concise") ?: "Concise",
            autoNotes = prefs.getBoolean("auto_notes", true),
            smartQuiz = prefs.getBoolean("smart_quiz", true),
            studySuggestions = prefs.getBoolean("study_suggestions", false),
            spacedRepetition = prefs.getBoolean("spaced_repetition", false),
            darkMode = prefs.getBoolean("dark_mode", true),
            onboardingHandled = prefs.getBoolean("onboarding_handled", false)
        )
    }

    fun saveProfile(profile: StudentProfile, markOnboardingHandled: Boolean = true) {
        val cleanSubjects = profile.subjectsList.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val primarySubject = profile.focusSubject.trim().ifBlank { cleanSubjects.firstOrNull() ?: "Data Structures" }

        prefs.edit()
            .putString("name", profile.name.trim())
            .putString("email", profile.email.trim())
            .putString("dob", profile.dob.trim())
            .putString("language", profile.language.ifBlank { "English" })
            .putString("education_level", profile.educationLevel.ifBlank { "Undergraduate" })
            .putString("course_or_class", profile.courseOrClass.trim())
            .putString("academic_year", profile.academicYear.ifBlank { "2nd" })
            .putString("institution", profile.institution.trim())
            .putString("focus_subject", primarySubject)
            .putString("subjects_csv", (if (cleanSubjects.isNotEmpty()) cleanSubjects else listOf(primarySubject)).joinToString(","))
            .putString("learning_style", profile.learningStyle.ifBlank { "Visual Learner" })
            .putString("explanation_style", profile.explanationStyle.ifBlank { "Simple & Clear" })
            .putInt("session_minutes", profile.sessionMinutes.coerceIn(15, 180))
            .putInt("daily_goal_minutes", profile.dailyGoalMinutes.coerceIn(15, 480))
            .putString("ai_tone", profile.aiTone.ifBlank { "Professional" })
            .putString("ai_length", profile.aiLength.ifBlank { "Concise" })
            .putBoolean("auto_notes", profile.autoNotes)
            .putBoolean("smart_quiz", profile.smartQuiz)
            .putBoolean("study_suggestions", profile.studySuggestions)
            .putBoolean("spaced_repetition", profile.spacedRepetition)
            .putBoolean("dark_mode", profile.darkMode)
            .putBoolean("onboarding_handled", markOnboardingHandled || profile.onboardingHandled)
            .apply()
    }
}