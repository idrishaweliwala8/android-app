package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuizResultsScreen(
    result: QuizSubmissionResult,
    palette: AppPalette = DarkPalette,
    onRetake: () -> Unit,
    onBackToQuizzes: () -> Unit
) {
    val spec = rememberScreenSpec()

    val headline = when {
        result.scorePercent >= 80 -> "Great Job!"
        result.scorePercent >= 50 -> "Good Effort!"
        else -> "Keep Practicing!"
    }

    val bannerGradient = if (result.scorePercent >= 50) {
        Brush.linearGradient(listOf(palette.accent, Color(0xFF6A48B8)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF334155), palette.card))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spec.itemGap),
            contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp)
        ) {
            // Hero Score Banner
            item(key = "result_hero") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(bannerGradient)
                        .border(1.dp, palette.border, RoundedCornerShape(22.dp))
                        .padding(if (spec.isCompact) 14.dp else 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = result.subject.uppercase(),
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = headline,
                            fontSize = if (spec.isCompact) 20.sp else 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.quizTitle,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 2
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    CircularProgressRing(
                        percent = result.scorePercent,
                        size = if (spec.isCompact) 58.dp else 70.dp,
                        strokeWidth = 6.dp,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        progressColor = Color.White,
                        textColor = Color.White
                    )
                }
            }

            // 3 Stat Cards: Correct | Wrong | Time
            item(key = "result_stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spec.itemGap)
                ) {
                    ResultStatPill(
                        value = "${result.correctCount}",
                        label = "Correct",
                        valueColor = palette.success,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                    ResultStatPill(
                        value = "${result.wrongCount}",
                        label = "Wrong",
                        valueColor = palette.error,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                    ResultStatPill(
                        value = result.elapsedLabel,
                        label = "Time",
                        valueColor = palette.accent,
                        palette = palette,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "review_heading") {
                Text(
                    text = "Answer Review",
                    fontSize = if (spec.isCompact) 15.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            itemsIndexed(result.questions, key = { _, q -> q.id }) { index, question ->
                val userIdx = result.selectedAnswers[index]
                val isCorrect = userIdx == question.correctIndex
                val userAnswerText = userIdx?.let { question.options.getOrNull(it) } ?: "Not answered"
                val correctAnswerText = question.options.getOrNull(question.correctIndex) ?: ""

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.card)
                        .border(
                            1.dp,
                            if (isCorrect) palette.success.copy(alpha = 0.45f) else palette.error.copy(alpha = 0.45f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(if (spec.isCompact) 12.dp else 15.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Q${index + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCorrect) palette.success.copy(alpha = 0.16f)
                                    else palette.error.copy(alpha = 0.16f)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isCorrect) "Correct" else "Incorrect",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) palette.success else palette.error
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = question.prompt,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Your answer: $userAnswerText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isCorrect) palette.success else palette.error
                    )

                    if (!isCorrect) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Correct answer: $correctAnswerText",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.success
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = question.explanation,
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Bottom Actions: Retake | Done
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetake,
                modifier = Modifier
                    .weight(1f)
                    .height(if (spec.isCompact) 46.dp else 50.dp),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary)
            ) {
                Text("Retake Quiz", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            Button(
                onClick = onBackToQuizzes,
                modifier = Modifier
                    .weight(1.2f)
                    .height(if (spec.isCompact) 46.dp else 50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White
                )
            ) {
                Text("Back to Quizzes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ResultStatPill(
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
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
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