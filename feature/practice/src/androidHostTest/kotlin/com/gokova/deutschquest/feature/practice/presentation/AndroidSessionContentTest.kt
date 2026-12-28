package com.gokova.deutschquest.feature.practice.presentation

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

// Native graphics so text has its real width; the notice layout tests depend on it.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AndroidSessionContentTest : SessionContentContract()
