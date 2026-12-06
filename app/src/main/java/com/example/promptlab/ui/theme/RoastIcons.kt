package com.example.promptlab.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FlameIcon: ImageVector = ImageVector.Builder(
    name = "Flame",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 2f)
        curveTo(12f, 2f, 5.5f, 8.5f, 5.5f, 14.5f)
        curveTo(5.5f, 18.4f, 8.4f, 21.5f, 12f, 21.5f)
        curveTo(15.6f, 21.5f, 18.5f, 18.4f, 18.5f, 14.5f)
        curveTo(18.5f, 11.5f, 16.8f, 9.2f, 15f, 7.5f)
        curveTo(14.8f, 9f, 14f, 10f, 13f, 10.5f)
        curveTo(13.6f, 7.5f, 12.8f, 4.5f, 12f, 2f)
        close()
    }
}.build()

val RefreshIcon: ImageVector = ImageVector.Builder(
    name = "Refresh",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(17.65f, 6.35f)
        curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
        curveToRelative(-4.42f, 0f, -7.99f, 3.58f, -7.99f, 8f)
        reflectiveCurveToRelative(3.57f, 8f, 7.99f, 8f)
        curveToRelative(3.73f, 0f, 6.84f, -2.55f, 7.73f, -6f)
        horizontalLineToRelative(-2.08f)
        curveToRelative(-0.82f, 2.33f, -3.04f, 4f, -5.65f, 4f)
        curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
        reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
        curveToRelative(1.66f, 0f, 3.14f, 0.69f, 4.22f, 1.78f)
        lineTo(13f, 11f)
        horizontalLineToRelative(7f)
        verticalLineTo(4f)
        lineToRelative(-2.35f, 2.35f)
        close()
    }
}.build()
