package com.gokova.deutschquest.feature.practice.domain.model

import com.gokova.deutschquest.core.ai.domain.SessionOptions

data class SetupData(
    val options: SessionOptions,
    val topics: List<String>,
    val focuses: List<String>,
)
