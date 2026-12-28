package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.core.model.Level
import kotlin.math.abs

/**
 * E01-REQ-32: one level, or two neighbouring ones. A neighbour of a single selected level joins
 * it, tapping one of two selected levels drops it, and any other tap selects only that level.
 */
fun List<Level>.toggled(tapped: Level): List<Level> {
    val single = singleOrNull()
    return when {
        tapped in this -> if (size > 1) this - tapped else this
        single != null && abs(single.ordinal - tapped.ordinal) == 1 ->
            listOf(single, tapped).sortedBy { it.ordinal }
        else -> listOf(tapped)
    }
}
