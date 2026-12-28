package com.gokova.deutschquest.feature.practice.navigation

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.Level
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionRouteTest {
    @Test
    fun everyChoice_survivesTheRoute() {
        val options =
            SessionOptions(
                levels = listOf(Level.B1, Level.B2),
                itemCount = 10,
                mode = PracticeMode.MIXED,
                focus = "CASE_ENDINGS",
                topic = "Berge",
                harder = true,
            )

        assertEquals(options, options.toRoute().toOptions())
    }
}
