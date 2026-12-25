package com.gokova.deutschquest.feature.onboarding

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

actual fun opensAppLocaleSettings(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

@Composable
actual fun rememberAppLocaleOpener(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            val intent =
                Intent(
                    Settings.ACTION_APP_LOCALE_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
            if (!context.hasActivityHost()) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            // Some OEM builds don't resolve or export this intent despite the SDK_INT gate above.
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                // No screen to open; the row stays visible but tapping it does nothing.
            } catch (_: SecurityException) {
                // Permission/export mismatch on OEM builds: degrade gracefully without crashing.
            }
        }
    }
}

private tailrec fun Context.hasActivityHost(): Boolean =
    when (this) {
        is Activity -> true
        is ContextWrapper -> baseContext.hasActivityHost()
        else -> false
    }
