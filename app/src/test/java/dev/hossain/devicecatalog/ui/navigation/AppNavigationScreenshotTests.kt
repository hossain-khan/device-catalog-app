package dev.hossain.devicecatalog.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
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
class AppNavigationScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun appBottomNavigation_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "AppNavigationBottomBar",
            overrideFileName = "bottom_bar",
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.weight(1f))
                    AppBottomNavigation(
                        selectedDestination = NavigationDestination.Devices,
                        onNavigationDestinationClicked = {},
                    )
                }
            }
        }
    }

    @Test
    fun appNavigationRail_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "AppNavigationRail",
            overrideFileName = "rail",
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxSize()) {
                    AppNavigationRail(
                        selectedDestination = NavigationDestination.Stats,
                        onNavigationDestinationClicked = {},
                    )
                }
            }
        }
    }

    @Test
    fun appNavigationDrawer_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "AppNavigationDrawer",
            overrideFileName = "drawer",
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                AppNavigationDrawerContent(
                    selectedDestination = NavigationDestination.Devices,
                    onNavigationDestinationClicked = {},
                )
            }
        }
    }
}
