package com.gokova.deutschquest

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.navigation.AppNavHost

@Composable
@Preview
fun App() {
    DeutschQuestTheme {
        AppNavHost()
    }
}
