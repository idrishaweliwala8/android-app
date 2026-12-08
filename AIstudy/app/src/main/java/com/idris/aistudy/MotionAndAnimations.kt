package com.idris.aistudy

import androidx.compose.ui.graphics.vector.path
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object AppMotion {
    const val ScreenDurationMs = 280
    const val CardDurationMs = 320

    val SmoothEasing = FastOutSlowInEasing
    val DecelEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    fun <T> uiSpring(
        dampingRatio: Float = Spring.DampingRatioNoBouncy,
        stiffness: Float = Spring.StiffnessMediumLow
    ): SpringSpec<T> = spring(dampingRatio = dampingRatio, stiffness = stiffness)

    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
}

@Composable
fun StudyScreenTransition(
    targetState: String,
    modifier: Modifier = Modifier,
    content: @Composable (String) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        label = "StudyScreenTransition",
        transitionSpec = {
            val enterSlide = slideInHorizontally(
                animationSpec = tween(
                    durationMillis = AppMotion.ScreenDurationMs,
                    easing = AppMotion.DecelEasing
                ),
                initialOffsetX = { fullWidth -> fullWidth / 6 }
            ) + fadeIn(
                animationSpec = tween(
                    durationMillis = AppMotion.ScreenDurationMs,
                    easing = AppMotion.SmoothEasing
                )
            )

            val exitSlide = slideOutHorizontally(
                animationSpec = tween(
                    durationMillis = 220,
                    easing = AppMotion.SmoothEasing
                ),
                targetOffsetX = { fullWidth -> -fullWidth / 8 }
            ) + fadeOut(
                animationSpec = tween(
                    durationMillis = 180,
                    easing = AppMotion.SmoothEasing
                )
            )

            enterSlide togetherWith exitSlide using SizeTransform(clip = false)
        }
    ) { screen ->
        content(screen)
    }
}

@Composable
fun AnimatedEntry(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    offsetY: Int = 20,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (delayMillis > 0) {
            kotlinx.coroutines.delay(delayMillis.toLong())
        }
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = AppMotion.CardDurationMs,
                easing = AppMotion.DecelEasing
            )
        ) + slideInVertically(
            animationSpec = tween(
                durationMillis = AppMotion.CardDurationMs,
                easing = AppMotion.DecelEasing
            ),
            initialOffsetY = { offsetY }
        )
    ) {
        content()
    }
}

@Composable
fun BouncyTap(
    modifier: Modifier = Modifier,
    pressedScale: Float = 0.96f,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "BouncyTapScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(onClick) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            isPressed = false
                        }
                    },
                    onTap = {
                        onClick?.invoke()
                    }
                )
            }
    ) {
        content()
    }
}

@Composable
fun AnimatedProgressBar(
    targetProgress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = AppMotion.DecelEasing),
        label = "AnimatedProgress"
    )

    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50)),
        color = color,
        trackColor = trackColor
    )
}

val IconArrowRight: androidx.compose.ui.graphics.vector.ImageVector =
    androidx.compose.ui.graphics.vector.ImageVector.Builder(
        name = "IconArrowRight",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color.Black),
            strokeLineWidth = 2.4f,
            strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round
        ) {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }.build()