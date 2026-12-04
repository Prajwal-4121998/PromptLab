package com.example.promptlab.sampling.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Design tokens from the Stitch "Sampling Playground" screen. */
internal object SamplerColors {
    val Background = Color(0xFF13131B)
    val Surface = Color(0xFF1F1F27)
    val SurfaceHigh = Color(0xFF292932)
    val OnSurface = Color(0xFFE4E1ED)
    val OnSurfaceVariant = Color(0xFF9E9DB0)
    val Outline = Color(0xFF908FA0)
    val OutlineVariant = Color(0xFF464554)
    val Primary = Color(0xFFC0C1FF)
    val OnPrimaryContainer = Color(0xFFF7F4FF)
    val SecondaryContainer = Color(0xFF3F4177)
    val Indigo = Color(0xFF5B5FE8)
    val Violet = Color(0xFF8B5CF6)
    val ButtonStart = Color(0xFF4144CE)
}

internal val AccentBrush: Brush =
    Brush.horizontalGradient(listOf(SamplerColors.Indigo, SamplerColors.Violet))

internal val ButtonBrush: Brush =
    Brush.horizontalGradient(listOf(SamplerColors.ButtonStart, SamplerColors.Indigo))

internal val CardShape = RoundedCornerShape(28.dp)

/** Swap these two families when Inter and JetBrains Mono are added. */
internal object SamplerText {
    private val Body = FontFamily.Default
    private val Mono = FontFamily.Monospace

    val Title = TextStyle(
        fontFamily = Body, fontSize = 18.sp, lineHeight = 24.sp,
        letterSpacing = (-0.2).sp, fontWeight = FontWeight.SemiBold,
    )
    val BodyLg = TextStyle(
        fontFamily = Body, fontSize = 16.sp, lineHeight = 26.sp,
        fontWeight = FontWeight.Normal,
    )
    val BodyMd = TextStyle(
        fontFamily = Body, fontSize = 15.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
    )
    val LabelMd = TextStyle(
        fontFamily = Body, fontSize = 14.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    )
    val MonoSm = TextStyle(
        fontFamily = Mono, fontSize = 12.sp, lineHeight = 16.sp,
        letterSpacing = 0.2.sp, fontWeight = FontWeight.Medium,
    )
}