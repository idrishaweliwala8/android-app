package com.idris.aistudy

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ScreenSpec(
    val widthDp: Int,
    val heightDp: Int,
    val isCompact: Boolean,
    val isShort: Boolean,
    val horizontalPad: Dp,
    val verticalPad: Dp,
    val itemGap: Dp,
    val sectionGap: Dp
)

@Composable
fun rememberScreenSpec(): ScreenSpec {
    val config = LocalConfiguration.current
    val widthDp = config.screenWidthDp
    val heightDp = config.screenHeightDp
    val isCompact = widthDp < 360
    val isShort = heightDp < 680

    return ScreenSpec(
        widthDp = widthDp,
        heightDp = heightDp,
        isCompact = isCompact,
        isShort = isShort,
        horizontalPad = if (isCompact) 12.dp else 16.dp,
        verticalPad = if (isShort) 10.dp else 14.dp,
        itemGap = if (isShort) 8.dp else 11.dp,
        sectionGap = if (isShort) 14.dp else 18.dp
    )
}

data class AppPalette(
    val background: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSoft: Color,
    val success: Color,
    val warning: Color,
    val error: Color
)

val DarkPalette = AppPalette(
    background = Color(0xFF0B1020),
    card = Color(0xFF131B31),
    cardElevated = Color(0xFF1A2440),
    border = Color(0xFF263354),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    accent = Color(0xFF828EFF),
    accentSoft = Color(0xFF828EFF).copy(alpha = 0.16f),
    success = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
    error = Color(0xFFEF4444)
)

val LightPalette = AppPalette(
    background = Color(0xFFF4F6FC),
    card = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFEEF2FB),
    border = Color(0xFFDCE3F2),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    accent = Color(0xFF5B67F1),
    accentSoft = Color(0xFF5B67F1).copy(alpha = 0.12f),
    success = Color(0xFF16A34A),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626)
)

fun hideSystemNavigationBar(activity: Activity) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        activity.window.setDecorFitsSystemWindows(false)
        activity.window.insetsController?.let { controller ->
            controller.hide(WindowInsets.Type.navigationBars())
            controller.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    } else {
        @Suppress("DEPRECATION")
        activity.window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }
}

@Composable
fun CircularProgressRing(
    percent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    strokeWidth: Dp = 6.dp,
    trackColor: Color = DarkPalette.border,
    progressColor: Color = DarkPalette.accent,
    textColor: Color = DarkPalette.textPrimary
) {
    val clamped = percent.coerceIn(0, 100)
    val animatedPercent by animateFloatAsState(
        targetValue = clamped.toFloat(),
        animationSpec = tween(durationMillis = 600, easing = AppMotion.DecelEasing),
        label = "RingProgress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = (animatedPercent / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "${animatedPercent.toInt()}%",
            fontSize = if (size < 58.dp) 11.sp else 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun StudyBottomNavBar(
    selectedTab: String,
    palette: AppPalette,
    screenSpec: ScreenSpec,
    onSelectTab: (String) -> Unit
) {
    val tabs = listOf(
        Triple("Home", "Home", IconHome),
        Triple("Subjects", "Subjects", IconBook),
        Triple("Notes", "Notes", IconNote),
        Triple("Profile", "Profile", IconUser)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.card)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (screenSpec.isCompact) 6.dp else 12.dp,
                    vertical = if (screenSpec.isCompact) 6.dp else 8.dp
                ),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (route, label, iconVector) ->
                val isSelected = selectedTab == route
                val tint by animateColorAsState(
                    targetValue = if (isSelected) palette.accent else palette.textSecondary,
                    animationSpec = tween(220),
                    label = "NavTint_$route"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) palette.accentSoft else Color.Transparent,
                    animationSpec = tween(220),
                    label = "NavPill_$route"
                )

                BouncyTap(
                    pressedScale = 0.94f,
                    onClick = { onSelectTab(route) }
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillBg)
                            .padding(
                                horizontal = if (screenSpec.isCompact) 10.dp else 14.dp,
                                vertical = 6.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(if (screenSpec.isCompact) 19.dp else 21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = if (screenSpec.isCompact) 10.sp else 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

// --- Vector Icons ---

val IconHome: ImageVector = ImageVector.Builder(
    name = "IconHome",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 3f)
        lineTo(3f, 10.5f)
        horizontalLineTo(5.5f)
        verticalLineTo(20f)
        horizontalLineTo(10f)
        verticalLineTo(14f)
        horizontalLineTo(14f)
        verticalLineTo(20f)
        horizontalLineTo(18.5f)
        verticalLineTo(10.5f)
        horizontalLineTo(21f)
        close()
    }
}.build()

val IconBook: ImageVector = ImageVector.Builder(
    name = "IconBook",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(6f, 3f)
        horizontalLineTo(18f)
        arcTo(2f, 2f, 0f, false, true, 20f, 5f)
        verticalLineTo(19f)
        arcTo(2f, 2f, 0f, false, true, 18f, 21f)
        horizontalLineTo(6f)
        arcTo(2f, 2f, 0f, false, true, 4f, 19f)
        verticalLineTo(5f)
        arcTo(2f, 2f, 0f, false, true, 6f, 3f)
        close()
        moveTo(8f, 7f)
        horizontalLineTo(16f)
        verticalLineTo(9f)
        horizontalLineTo(8f)
        close()
    }
}.build()

val IconNote: ImageVector = ImageVector.Builder(
    name = "IconNote",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(6f, 2f)
        horizontalLineTo(14f)
        lineTo(20f, 8f)
        verticalLineTo(20f)
        arcTo(2f, 2f, 0f, false, true, 18f, 22f)
        horizontalLineTo(6f)
        arcTo(2f, 2f, 0f, false, true, 4f, 20f)
        verticalLineTo(4f)
        arcTo(2f, 2f, 0f, false, true, 6f, 2f)
        close()
        moveTo(13f, 3.5f)
        verticalLineTo(9f)
        horizontalLineTo(18.5f)
        close()
    }
}.build()

val IconUser: ImageVector = ImageVector.Builder(
    name = "IconUser",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 4f)
        arcTo(4f, 4f, 0f, true, true, 8f, 8f)
        arcTo(4f, 4f, 0f, false, true, 12f, 4f)
        close()
        moveTo(4f, 19f)
        arcTo(8f, 5f, 0f, false, true, 20f, 19f)
        verticalLineTo(20f)
        horizontalLineTo(4f)
        close()
    }
}.build()

val IconSearch: ImageVector = ImageVector.Builder(
    name = "IconSearch",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round
    ) {
        moveTo(11f, 11f)
        moveToRelative(-7f, 0f)
        arcToRelative(7f, 7f, 0f, true, false, 14f, 0f)
        arcToRelative(7f, 7f, 0f, true, false, -14f, 0f)
        moveTo(16.5f, 16.5f)
        lineTo(21f, 21f)
    }
}.build()

val IconBell: ImageVector = ImageVector.Builder(
    name = "IconBell",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 3f)
        arcTo(5f, 5f, 0f, false, false, 7f, 8f)
        verticalLineTo(13f)
        lineTo(5f, 16f)
        verticalLineTo(17f)
        horizontalLineTo(19f)
        verticalLineTo(16f)
        lineTo(17f, 13f)
        verticalLineTo(8f)
        arcTo(5f, 5f, 0f, false, false, 12f, 3f)
        close()
        moveTo(10f, 19f)
        arcTo(2f, 2f, 0f, false, false, 14f, 19f)
        close()
    }
}.build()

val IconSparkle: ImageVector = ImageVector.Builder(
    name = "IconSparkle",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 2f)
        lineTo(14.5f, 9.5f)
        lineTo(22f, 12f)
        lineTo(14.5f, 14.5f)
        lineTo(12f, 22f)
        lineTo(9.5f, 14.5f)
        lineTo(2f, 12f)
        lineTo(9.5f, 9.5f)
        close()
    }
}.build()

val IconArrowLeft: ImageVector = ImageVector.Builder(
    name = "IconArrowLeft",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.4f,
        strokeLineCap = StrokeCap.Round
    ) {
        moveTo(15f, 6f)
        lineTo(9f, 12f)
        lineTo(15f, 18f)
    }
}.build()

@Composable
fun StudyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: AppPalette,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    fontSize: androidx.compose.ui.unit.TextUnit = 13.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 18.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textColor: Color = palette.textPrimary,
    placeholderColor: Color = palette.textSecondary
) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        textStyle = androidx.compose.ui.text.TextStyle(
            color = textColor,
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontWeight = fontWeight
        ),
        cursorBrush = SolidColor(palette.accent),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = placeholderColor,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        fontWeight = fontWeight,
                        maxLines = if (singleLine) 1 else Int.MAX_VALUE
                    )
                }
                innerTextField()
            }
        }
    )
}