package com.gokova.deutschquest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import platform.Foundation.NSBundle
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

@Composable
internal actual fun SystemBarAppearance(darkTheme: Boolean) {
    val bundle = NSBundle.mainBundle
    // Headless test.kexe runs never start UIApplicationMain; touching sharedApplication faults.
    if (bundle.bundleIdentifier == null || !bundle.bundlePath.endsWith(".app")) return
    SideEffect {
        val style =
            if (darkTheme) {
                UIUserInterfaceStyle.UIUserInterfaceStyleDark
            } else {
                UIUserInterfaceStyle.UIUserInterfaceStyleLight
            }
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows }
            .filterIsInstance<UIWindow>()
            .forEach { it.overrideUserInterfaceStyle = style }
    }
}
