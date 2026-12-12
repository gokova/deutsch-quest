package com.gokova.deutschquest.feature.template.presentation

data class TemplateCounterActions(
    val onIncrement: () -> Unit = {},
    val onDecrement: () -> Unit = {},
    val onReset: () -> Unit = {},
)
