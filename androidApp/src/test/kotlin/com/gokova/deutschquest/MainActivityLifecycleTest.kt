package com.gokova.deutschquest

import android.app.Application
import com.gokova.deutschquest.feature.practice.domain.AppOpenTracker
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.model.OpenKind
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.util.ReflectionHelpers
import org.robolectric.annotation.Config
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** The activity only has to report background and foreground, so nothing else is started. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class MainActivityLifecycleTest {
    private val tracker =
        AppOpenTracker(
            object : PracticeClock {
                override fun nowMillis(): Long = 0L
            },
        )

    @BeforeTest
    fun startTracker() {
        startKoin { modules(module { single { tracker } }) }
    }

    @AfterTest
    fun stopTracker() {
        stopKoin()
    }

    @Test
    fun leavingAndReturning_countsAsAWarmOpen() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().start()

        activity.stop().start()

        assertEquals(OpenKind.WARM, tracker.pending?.kind)
    }

    @Test
    fun aRotation_doesNotCountAsLeaving() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().start()

        // Recreating would compose the whole app; the flag is what a rotation sets for onStop.
        ReflectionHelpers.setField(activity.get(), "mChangingConfigurations", true)
        activity.stop().start()

        assertEquals(OpenKind.COLD, tracker.pending?.kind)
    }
}
