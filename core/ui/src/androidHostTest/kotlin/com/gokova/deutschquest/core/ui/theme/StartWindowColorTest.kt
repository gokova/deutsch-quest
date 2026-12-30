package com.gokova.deutschquest.core.ui.theme

import androidx.compose.ui.graphics.toArgb
import com.gokova.deutschquest.core.ui.R
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** The XML copy of the surface colour must not drift from the Compose token. */
@RunWith(RobolectricTestRunner::class)
class StartWindowColorTest {
    @Test
    @Config(qualifiers = "notnight")
    fun lightWindowColour_isTheLightSurface() {
        assertEquals(LightExtendedColors.surfaceBase.toArgb(), windowColor())
    }

    @Test
    @Config(qualifiers = "night")
    fun darkWindowColour_isTheDarkSurface() {
        assertEquals(DarkExtendedColors.surfaceBase.toArgb(), windowColor())
    }

    private fun windowColor(): Int =
        RuntimeEnvironment.getApplication().getColor(R.color.window_background)
}
