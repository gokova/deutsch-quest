package com.gokova.deutschquest

import androidx.compose.ui.window.ComposeUIViewController
import com.gokova.deutschquest.di.initKoin
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification

fun MainViewController() =
    ComposeUIViewController(
        configure = {
            initKoin()
            observeAppLifecycle()
        },
    ) {
        App()
    }

private var observingAppLifecycle = false

// The observers are never removed, so a second view controller must not add them again.
private fun observeAppLifecycle() {
    if (observingAppLifecycle) return
    observingAppLifecycle = true
    val center = NSNotificationCenter.defaultCenter
    val queue = NSOperationQueue.mainQueue
    center.addObserverForName(UIApplicationDidEnterBackgroundNotification, null, queue) { _ ->
        reportAppBackground()
    }
    center.addObserverForName(UIApplicationWillEnterForegroundNotification, null, queue) { _ ->
        reportAppForeground()
    }
}
