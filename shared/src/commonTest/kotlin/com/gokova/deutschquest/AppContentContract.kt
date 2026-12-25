package com.gokova.deutschquest

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.security.ApiKeyStore
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.di.appModule
import com.gokova.deutschquest.feature.onboarding.di.onboardingFeatureModule
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import com.gokova.deutschquest.feature.practice.di.practiceFeatureModule
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import com.gokova.deutschquest.navigation.fake.FakeApiKeyStore
import com.gokova.deutschquest.navigation.fake.FakeSessionRepository
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import com.gokova.deutschquest.navigation.fake.FakeTutorProvider
import kotlinx.coroutines.test.runTest
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
abstract class AppContentContract {
    private var koinApp: KoinApplication? = null

    @AfterTest
    fun closeKoin() {
        koinApp?.close()
        koinApp = null
    }

    @Test
    fun darkAndLightThemes_applyDistinctSchemes() =
        runComposeUiTest {
            var darkGoMatchesPrimary = false
            var lightGoMatchesPrimary = true
            var darkSurfaceIsNotLight = false
            setContent {
                AppContent(darkTheme = true) {
                    darkGoMatchesPrimary =
                        MaterialTheme.colorScheme.primary == MaterialTheme.extendedColors.go
                    val darkBg = MaterialTheme.colorScheme.background
                    AppContent(darkTheme = false) {
                        lightGoMatchesPrimary =
                            MaterialTheme.colorScheme.primary == MaterialTheme.extendedColors.go
                        darkSurfaceIsNotLight = darkBg != MaterialTheme.colorScheme.background
                    }
                }
            }

            assertEquals(true, darkGoMatchesPrimary)
            assertEquals(false, lightGoMatchesPrimary)
            assertNotEquals(false, darkSurfaceIsNotLight)
        }

    @Test
    fun app_mountsNavHostAfterThemeReady_andTracksLiveThemeChanges() =
        runComposeUiTest {
            val settings = FakeSettingsRepository(onboardingDone = true)
            val koin = isolatedAppKoin(settings)
            koinApp = koin
            setContent {
                KoinIsolatedContext(context = koin) {
                    App()
                }
            }

            waitUntil(timeoutMillis = 5_000L) {
                onAllNodes(hasText("Practice")).fetchSemanticsNodes().size == 1
            }

            runTest {
                settings.setTheme(ThemePreference.DARK)
                settings.setTheme(ThemePreference.LIGHT)
            }
            waitForIdle()

            waitUntil(timeoutMillis = 5_000L) {
                onAllNodes(hasText("Practice")).fetchSemanticsNodes().size == 1
            }
        }

    protected fun isolatedAppKoin(settingsRepository: SettingsRepository): KoinApplication =
        koinApplication {
            modules(
                module {
                    single<ApiKeyStore> { FakeApiKeyStore(null) }
                    single<SettingsRepository> { settingsRepository }
                },
                onboardingFeatureModule,
                appModule,
                practiceFeatureModule,
                module {
                    single<SessionRepository> { FakeSessionRepository(returnNullSnapshot = true) }
                    single<TutorProvider> { FakeTutorProvider() }
                },
            )
        }
}
