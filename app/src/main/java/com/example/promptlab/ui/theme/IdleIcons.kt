package com.example.promptlab.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Draws an icon from outline paths. The color is set later by Icon(tint = ...). */
private fun strokeIcon(name: String, vararg paths: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        paths.forEach { d ->
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
    }.build()

/** Lightning bolt (filled). */
val BoltIcon: ImageVector = ImageVector.Builder(
    name = "Bolt",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = PathParser().parsePathString("M13,2 L4,14 H11 L10,22 L20,9 H13 Z").toNodes(),
        fill = SolidColor(Color.Black),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1f,
        strokeLineJoin = StrokeJoin.Round
    )
}.build()

/** Letter A on the left, a small script mark on the right. */
val TranslateIcon: ImageVector = strokeIcon(
    "Translate",
    "M3,19 L8,6 L13,19",
    "M5,15 H11",
    "M15,8 H21 M18,6 V8",
    "M16,8 C16.5,12 19,14 21,15 M20,8 C19.5,12 17.5,14 15,15"
)

/** Three text lines and a pencil. */
val EditNoteIcon: ImageVector = strokeIcon(
    "EditNote",
    "M4,7 H13",
    "M4,12 H9",
    "M4,17 H8",
    "M19,9 L13,15 L12.5,18 L15.5,17.5 L21.5,11.5 Z"
)

/** Gauge arc with a needle. */
val SpeedIcon: ImageVector = strokeIcon(
    "Speed",
    "M4,18 A9,9 0 1 1 20,18",
    "M12,14 L16,8"
)

/** Small arrow pointing up and right. */
val ArrowUpRightIcon: ImageVector = strokeIcon(
    "ArrowUpRight",
    "M7,17 L17,7",
    "M8,7 H17 V16"
)