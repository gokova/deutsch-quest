package com.gokova.deutschquest

import com.gokova.deutschquest.feature.practice.domain.AppOpenTracker
import org.koin.mp.KoinPlatform

/** The platform shells report these, so a return from the background counts as a warm open. */
fun reportAppBackground() = KoinPlatform.getKoin().get<AppOpenTracker>().onBackground()

fun reportAppForeground() = KoinPlatform.getKoin().get<AppOpenTracker>().onForeground()
