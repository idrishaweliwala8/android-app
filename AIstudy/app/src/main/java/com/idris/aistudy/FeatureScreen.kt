package com.idris.aistudy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FeatureScreen(
    title: String,
    subtitle: String,
    description: String,
    icon: ImageVector,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit
) {
    val spec = rememberScreenSpec()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad + 4.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onBack,
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary)
        ) {
            Icon(
                imageVector = IconArrowLeft,
                contentDescription = "Back",
                tint = palette.textPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back")
        }

        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.card),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = palette.accent,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            fontSize = if (spec.isCompact) 24.sp else 29.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = subtitle,
            fontSize = 15.sp,
            color = palette.accent
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = description,
            fontSize = 14.sp,
            color = palette.textSecondary,
            lineHeight = 23.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Coming Soon",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accent
        )
    }
}