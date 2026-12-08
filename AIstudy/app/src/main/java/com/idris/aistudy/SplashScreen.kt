package com.idris.aistudy

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isFirstLaunch: Boolean,
    studentName: String,
    palette: AppPalette = DarkPalette
) {
    val spec = rememberScreenSpec()
    val infiniteTransition = rememberInfiniteTransition(label = "splash_dots")

    val activeDotFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_index"
    )
    val activeDot = activeDotFloat.toInt() % 3

    var stepIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(isFirstLaunch) {
        delay(650)
        stepIndex = 1
        delay(650)
        stepIndex = 2
    }

    val statusText = remember(isFirstLaunch, stepIndex, studentName) {
        if (isFirstLaunch) {
            when (stepIndex) {
                0 -> "Setting up fresh workspace..."
                1 -> "Preparing study environment..."
                else -> "Ready to start"
            }
        } else {
            val label = if (studentName.isNotBlank()) "$studentName's" else "student"
            when (stepIndex) {
                0 -> "Loading $label study data..."
                1 -> "Restoring subjects & progress..."
                else -> "Welcome back"
            }
        }
    }

    val logoSize = if (spec.isCompact) 88.dp else 104.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1F2B5B).copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    radius = 650f
                )
            )
            .padding(horizontal = spec.horizontalPad, vertical = 24.dp)
    ) {
        // Center Logo, Title, Subtitle & 3-Dot Indicator
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(logoSize)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.card)
                    .border(1.dp, palette.border, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.mipmap.ic_launcher),
                    contentDescription = "AI Study Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "AI Study",
                fontSize = if (spec.isCompact) 26.sp else 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your intelligent study companion",
                fontSize = if (spec.isCompact) 12.sp else 13.sp,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Video's 3-Dot Indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..2) {
                    val isSelected = i == activeDot
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 7.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) palette.accent
                                else palette.accent.copy(alpha = 0.32f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = statusText,
                fontSize = 11.sp,
                color = palette.textSecondary.copy(alpha = 0.85f)
            )
        }

        // Bottom Version Tag (exact v1.0.0 from video)
        Text(
            text = "v1.0.0",
            fontSize = 11.sp,
            color = palette.textSecondary.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}