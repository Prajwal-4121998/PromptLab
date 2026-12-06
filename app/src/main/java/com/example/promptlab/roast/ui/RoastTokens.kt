package com.example.promptlab.roast.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Values copied from the Stitch design (dark theme).
internal object RoastColors {
    val Background = Color(0xFF13131B)
    val Card = Color(0xFF1F1F27)
    val Inset = Color(0xFF1B1B23)
    val InsetHigh = Color(0xFF292932)
    val OnSurface = Color(0xFFE4E1ED)
    val OnSurfaceVariant = Color(0xFF9E9DB0)
    val Outline = Color(0xFF908FA0)
    val OutlineVariant = Color(0xFF464554)
    val Primary = Color(0xFFC0C1FF)
    val Indigo = Color(0xFF5B5FE8)
    val IndigoDeep = Color(0xFF4144CE)
    val Violet = Color(0xFF8B5CF6)
    val OnAccent = Color(0xFFF7F4FF)
    val ErrorTint = Color(0xFF2A161B)
    val OnErrorTint = Color(0xFFFFB4AB)
    val ScoreRed = Color(0xFFF87171)
    val ScoreAmber = Color(0xFFFBBF24)
    val ScoreGreen = Color(0xFF34D399)
}

internal val RoastCardShape = RoundedCornerShape(28.dp)
internal val RoastFieldShape = RoundedCornerShape(16.dp)

internal val RoastButtonBrush = Brush.horizontalGradient(
    listOf(RoastColors.IndigoDeep, RoastColors.Indigo),
)
internal val RoastAccentBrush = Brush.linearGradient(
    listOf(RoastColors.Indigo, RoastColors.Violet),
)

// Inter and JetBrains Mono are not bundled yet. Default and monospace stand in.
internal object RoastText {
    val TitleMd = TextStyle(
        fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp,
    )
    val BodyLg = TextStyle(fontSize = 16.sp, lineHeight = 26.sp)
    val BodyMd = TextStyle(fontSize = 15.sp, lineHeight = 22.sp)
    val LabelMd = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
    )
    val MonoSm = TextStyle(
        fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp,
    )
    val Code = TextStyle(
        fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 19.5.sp,
        fontWeight = FontWeight.Medium,
    )
    val Overline = MonoSm.copy(letterSpacing = 1.2.sp)
}
