package com.gokova.deutschquest

import android.app.Application
import android.graphics.drawable.ColorDrawable
import android.util.TypedValue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The window drawn before Compose takes its colour from the app's night mode: the theme chosen in
 * Settings from Android 12 on, the phone's setting before that.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class StartWindowThemeTest {
    @Test
    fun lightPhone_startsOnTheLightSurface() {
        assertEquals(0xFFF6F7F5.toInt(), startWindowColor())
    }

    @Test
    @Config(qualifiers = "night")
    fun darkPhone_startsOnTheDarkSurface() {
        assertEquals(0xFF111214.toInt(), startWindowColor())
    }

    private fun startWindowColor(): Int {
        val context = RuntimeEnvironment.getApplication()
        context.setTheme(context.applicationInfo.theme)
        val value = TypedValue()
        context.theme.resolveAttribute(android.R.attr.windowBackground, value, true)
        return (context.getDrawable(value.resourceId) as ColorDrawable).color
    }
}
