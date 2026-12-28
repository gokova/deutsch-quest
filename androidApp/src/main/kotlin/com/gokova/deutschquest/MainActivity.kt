package com.gokova.deutschquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }

    override fun onStart() {
        super.onStart()
        reportAppForeground()
    }

    override fun onStop() {
        // A rotation recreates the activity; the app never left the screen.
        if (!isChangingConfigurations) reportAppBackground()
        super.onStop()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
