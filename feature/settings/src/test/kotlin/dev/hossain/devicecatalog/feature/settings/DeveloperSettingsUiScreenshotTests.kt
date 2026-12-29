package dev.hossain.devicecatalog.feature.settings

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.hossain.devicecatalog.core.screenshottesting.captureMultiTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "420dpi")
class DeveloperSettingsUiScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun developerSettingsUi_completed_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "DeveloperSettingsUiCompleted",
            overrideFileName = "completed",
        ) {
            DeveloperSettingsUi(
                state =
                    DeveloperSettingsScreenCircuit.State(
                        featureFlags =
                            mapOf(
                                "feature_haptic_feedback" to true,
                                "feature_advanced_statistics" to true,
                                "feature_device_comparison" to false,
                                "feature_export_pdf" to false,
                                "feature_deep_linking" to true,
                            ),
                        onboardingCompleted = true,
                        eventSink = {},
                    ),
            )
        }
    }

    @Test
    fun developerSettingsUi_onboardingIncomplete_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "DeveloperSettingsUiOnboardingIncomplete",
            overrideFileName = "onboarding_incomplete",
        ) {
            DeveloperSettingsUi(
                state =
                    DeveloperSettingsScreenCircuit.State(
                        featureFlags =
                            mapOf(
                                "feature_haptic_feedback" to true,
                                "feature_advanced_statistics" to false,
                            ),
                        onboardingCompleted = false,
                        eventSink = {},
                    ),
            )
        }
    }
}
