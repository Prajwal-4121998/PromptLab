package com.example.promptlab.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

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

val CloseIcon: ImageVector by lazy {
    strokeIcon("Close", "M18,6 L6,18", "M6,6 L18,18")
}

val LockIcon: ImageVector by lazy {
    strokeIcon("Lock", "M6,10 H18 V20 H6 Z", "M9,10 V7 A3,3 0 0,1 15,7 V10")
}

val TrophyIcon: ImageVector by lazy {
    strokeIcon("Trophy", "M8,4 H16 V11 A4,4 0 0,1 8,11 Z", "M12,15 V19", "M8,19 H16", "M6,6 H8", "M16,6 H18")
}

val FlagIcon: ImageVector by lazy {
    strokeIcon("Flag", "M5,4 V20", "M5,5 L19,10 L5,15")
}

val FiftyFiftyIcon: ImageVector by lazy {
    strokeIcon("FiftyFifty", "M4,6 H9 V18 H4 Z", "M15,6 H20 V18 H15 Z", "M9,12 H15")
}

val AutoAwesomeIcon: ImageVector by lazy {
    strokeIcon("AutoAwesome", "M12,2 L14.5,9.5 L22,12 L14.5,14.5 L12,22 L9.5,14.5 L2,12 L9.5,9.5 Z")
}

val CheckCircleIcon: ImageVector by lazy {
    strokeIcon("CheckCircle", "M12,2 A10,10 0 1,1 12,22 A10,10 0 1,1 12,2", "M8,12 L11,15 L16,9")
}

val CancelIcon: ImageVector by lazy {
    strokeIcon("Cancel", "M12,2 A10,10 0 1,1 12,22 A10,10 0 1,1 12,2", "M9,9 L15,15", "M15,9 L9,15")
}

val QuizDrawerIcon: ImageVector = strokeIcon(
    "QuizDrawer",
    "M12,2 A10,10 0 1,1 12,22 A10,10 0 1,1 12,2",
    "M8,7 H16",
    "M8,10 H15",
    "M10,7 V13 C10,15 12,16 13.5,15 C14.5,14 14.5,13 14.5,13",
    "M10,13 L16,17"
)
