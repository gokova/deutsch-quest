package com.gokova.deutschquest.core.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Night gym radii: xs 4, sm 8, md 14, lg 16 and xl 24 dp. Things you press are pills
 * (`MaterialTheme.shapes.full`) and things that hold content are rounded rectangles.
 */
internal val DeutschQuestShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(24.dp),
    )

/** The pill shape for buttons, chips and the progress bar. */
val Shapes.full: Shape
    get() = CircleShape
