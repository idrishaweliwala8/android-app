package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import kotlinx.coroutines.delay

data class QuizQuestionModel(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizSubmissionResult(
    val quizTitle: String,
    val subject: String,
    val scorePercent: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val elapsedLabel: String,
    val questions: List<QuizQuestionModel>,
    val selectedAnswers: Map<Int, Int>
)

@Composable
fun ActiveQuizScreen(
    quiz: QuizDeckItem,
    palette: AppPalette = DarkPalette,
    onExit: () -> Unit,
    onSubmitQuiz: (QuizSubmissionResult) -> Unit
) {
    val spec = rememberScreenSpec()

    val questions = remember(quiz.id, quiz.subject) {
        buildSampleQuizQuestions(quiz.subject, quiz.questionCount.coerceIn(3, 10))
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var secondsElapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            secondsElapsed += 1
        }
    }

    val elapsedLabel = remember(secondsElapsed) {
        val mins = secondsElapsed / 60
        val secs = secondsElapsed % 60
        String.format("%02d:%02d", mins, secs)
    }

    val currentQuestion = questions[currentIndex]
    val selectedOption = selectedAnswers[currentIndex]
    val letters = listOf("A", "B", "C", "D")

    fun finishQuiz() {
        val snapshot: Map<Int, Int> = selectedAnswers.toMap()
        var correct = 0
        questions.forEachIndexed { idx, q ->
            if (snapshot[idx] == q.correctIndex) {
                correct += 1
            }
        }
        val wrong = (questions.size - correct).coerceAtLeast(0)
        val percent = ((correct * 100f) / questions.size).toInt().coerceIn(0, 100)
        onSubmitQuiz(
            QuizSubmissionResult(
                quizTitle = quiz.title,
                subject = quiz.subject,
                scorePercent = percent,
                correctCount = correct,
                wrongCount = wrong,
                elapsedLabel = elapsedLabel,
                questions = questions,
                selectedAnswers = snapshot
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top Bar: Back | Question X of N | Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onExit,
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = IconArrowLeft,
                        contentDescription = "Exit",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exit", fontSize = 12.sp)
                }

                Text(
                    text = "Question ${currentIndex + 1} of ${questions.size}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accentSoft)
                        .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = elapsedLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { (currentIndex + 1) / questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = palette.accent,
                trackColor = palette.card
            )

            Spacer(modifier = Modifier.height(spec.itemGap))

            // Question Selector Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                questions.indices.forEach { idx ->
                    val isCurrent = idx == currentIndex
                    val isAnswered = selectedAnswers.containsKey(idx)
                    val bg = when {
                        isCurrent -> palette.accent
                        isAnswered -> palette.accentSoft
                        else -> palette.card
                    }
                    val fg = when {
                        isCurrent -> Color.White
                        isAnswered -> palette.accent
                        else -> palette.textSecondary
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(bg)
                            .border(
                                1.dp,
                                if (isCurrent) palette.accent else palette.border,
                                RoundedCornerShape(9.dp)
                            )
                            .clickable { currentIndex = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spec.sectionGap))

            // Question Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(if (spec.isCompact) 13.dp else 16.dp)
            ) {
                Text(
                    text = quiz.subject.uppercase(),
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentQuestion.prompt,
                    fontSize = if (spec.isCompact) 15.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    lineHeight = 23.sp
                )
            }

            Spacer(modifier = Modifier.height(spec.itemGap + 2.dp))

            // Option Cards (A / B / C / D)
            currentQuestion.options.forEachIndexed { optIdx, optionText ->
                val isSelected = selectedOption == optIdx
                val letter = letters.getOrElse(optIdx) { "${optIdx + 1}" }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = spec.itemGap)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) palette.accentSoft else palette.card)
                        .border(
                            1.5.dp,
                            if (isSelected) palette.accent else palette.border,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            selectedAnswers[currentIndex] = optIdx
                        }
                        .padding(if (spec.isCompact) 11.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) palette.accent else palette.cardElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else palette.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = optionText,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = palette.textPrimary,
                        lineHeight = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bottom Controls: Previous | Next / Submit Quiz
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { if (currentIndex > 0) currentIndex -= 1 },
                enabled = currentIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(if (spec.isCompact) 46.dp else 50.dp),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary)
            ) {
                Text("Previous", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            val isLast = currentIndex == questions.lastIndex
            Button(
                onClick = {
                    if (!isLast) currentIndex += 1 else finishQuiz()
                },
                modifier = Modifier
                    .weight(1.4f)
                    .height(if (spec.isCompact) 46.dp else 50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLast) palette.success else palette.accent,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isLast) "Submit Quiz ✓" else "Next Question",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

private fun buildSampleQuizQuestions(subject: String, count: Int): List<QuizQuestionModel> {
    val bank = listOf(
        QuizQuestionModel(
            id = "qq1",
            prompt = "In $subject, what is the worst-case time complexity of binary search on a sorted array of n elements?",
            options = listOf("O(1)", "O(log n)", "O(n)", "O(n log n)"),
            correctIndex = 1,
            explanation = "Binary search halves the remaining search interval at each step, taking at most log2(n) steps."
        ),
        QuizQuestionModel(
            id = "qq2",
            prompt = "Which ordering principle is used by a standard Queue data structure?",
            options = listOf("LIFO (Last-In, First-Out)", "FIFO (First-In, First-Out)", "Priority Sorted", "Random Access"),
            correctIndex = 1,
            explanation = "A queue removes elements in the exact order they were inserted (First-In, First-Out)."
        ),
        QuizQuestionModel(
            id = "qq3",
            prompt = "Which technique avoids recomputing overlapping subproblems in recursive algorithms?",
            options = listOf("Greedy Choice", "Memoization / Dynamic Programming", "Linear Scan", "Bubble Swap"),
            correctIndex = 1,
            explanation = "Dynamic programming stores results of subproblems so each subproblem is solved once."
        ),
        QuizQuestionModel(
            id = "qq4",
            prompt = "In a Binary Search Tree (BST), where are keys smaller than the root placed?",
            options = listOf("In the left subtree", "In the right subtree", "Only at leaf nodes", "Outside the tree"),
            correctIndex = 0,
            explanation = "BST invariant places smaller keys in the left subtree and larger keys in the right subtree."
        ),
        QuizQuestionModel(
            id = "qq5",
            prompt = "What is the main advantage of a circular queue over a simple linear array queue?",
            options = listOf("Sorts elements automatically", "Reuses freed front slots without shifting", "Eliminates pointers", "Runs in O(1) sorting"),
            correctIndex = 1,
            explanation = "Modulo indexing wraps the rear pointer back to empty slots at the front."
        )
    )
    return List(count) { i ->
        val base = bank[i % bank.size]
        base.copy(id = "q_${i + 1}", prompt = "Q${i + 1}. ${base.prompt.substringAfter(". ").ifBlank { base.prompt }}")
    }
}