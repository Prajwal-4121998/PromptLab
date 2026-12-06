package com.example.promptlab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val IndigoAccent = Color(0xFF5B5FE8)
val VioletAccent = Color(0xFF8B5CF6)
val ErrorTint = Color(0xFF2A161B)
val EmeraldGreen = Color(0xFF34D399)
val AmberYellow = Color(0xFFFBBF24)

val AccentGradient = Brush.linearGradient(listOf(IndigoAccent, VioletAccent))

private val PromptLabDarkColors = darkColorScheme(
    primary = Color(0xFFC0C1FF),
    onPrimary = Color(0xFF0E01A9),
    primaryContainer = Color(0xFF5B5FE8),
    onPrimaryContainer = Color(0xFFF7F4FF),
    secondary = Color(0xFFC0C1FF),
    onSecondary = Color(0xFF292B5F),
    secondaryContainer = Color(0xFF3F4177),
    onSecondaryContainer = Color(0xFFAEB0EE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF13131B),
    onBackground = Color(0xFFE4E1ED),
    surface = Color(0xFF13131B),
    onSurface = Color(0xFFE4E1ED),
    onSurfaceVariant = Color(0xFF9E9DB0),
    surfaceContainerLow = Color(0xFF1B1B23),
    surfaceContainer = Color(0xFF1F1F27),
    surfaceContainerHigh = Color(0xFF292932),
    outline = Color(0xFF908FA0),
    outlineVariant = Color(0xFF464554)
)

private val PromptLabTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 30.sp, lineHeight = 38.sp,
        letterSpacing = (-0.4).sp, fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp, lineHeight = 24.sp,
        letterSpacing = (-0.2).sp, fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium
    )
)

val TokenTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.2.sp,
    fontWeight = FontWeight.Medium
)

@Composable
fun PromptLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PromptLabDarkColors,
        typography = PromptLabTypography,
        content = content
    )
}