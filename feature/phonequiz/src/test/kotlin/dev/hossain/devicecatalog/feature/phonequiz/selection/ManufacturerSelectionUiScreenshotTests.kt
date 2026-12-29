package dev.hossain.devicecatalog.feature.phonequiz.selection

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.hossain.devicecatalog.core.data.ManufacturerQuizInfo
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
class ManufacturerSelectionUiScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun manufacturerSelectionUi_populated_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "ManufacturerSelectionUiPopulated",
            overrideFileName = "populated",
        ) {
            ManufacturerSelectionUi(
                state =
                    ManufacturerSelectionScreen.State(
                        manufacturers =
                            listOf(
                                ManufacturerQuizInfo("Google", 120, true),
                                ManufacturerQuizInfo("Samsung", 450, true),
                                ManufacturerQuizInfo("Xiaomi", 380, true),
                                ManufacturerQuizInfo("Motorola", 95, true),
                                ManufacturerQuizInfo("OnePlus", 64, true),
                                ManufacturerQuizInfo("Sony", 42, true),
                            ),
                        isLoading = false,
                        error = null,
                        eventSink = {},
                    ),
            )
        }
    }

    @Test
    fun manufacturerSelectionUi_empty_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "ManufacturerSelectionUiEmpty",
            overrideFileName = "empty",
        ) {
            ManufacturerSelectionUi(
                state =
                    ManufacturerSelectionScreen.State(
                        manufacturers = emptyList(),
                        isLoading = false,
                        error = null,
                        eventSink = {},
                    ),
            )
        }
    }
}
