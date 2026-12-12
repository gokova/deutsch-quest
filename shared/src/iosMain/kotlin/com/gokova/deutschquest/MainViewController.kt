package com.gokova.deutschquest

import androidx.compose.ui.window.ComposeUIViewController
import com.gokova.deutschquest.di.initKoin

fun MainViewController() =
    ComposeUIViewController(
        configure = {
            initKoin()
        },
    ) {
        App()
    }
