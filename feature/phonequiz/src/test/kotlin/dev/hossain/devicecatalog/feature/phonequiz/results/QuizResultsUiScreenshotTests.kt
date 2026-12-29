package dev.hossain.devicecatalog.feature.phonequiz.results

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.hossain.android.catalogparser.models.AndroidDevice
import dev.hossain.android.catalogparser.models.FormFactor
import dev.hossain.devicecatalog.core.model.DeviceInfo
import dev.hossain.devicecatalog.core.screenshottesting.captureMultiTheme
import dev.hossain.devicecatalog.feature.phonequiz.QuizAnswer
import dev.hossain.devicecatalog.feature.phonequiz.QuizQuestion
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "420dpi")
class QuizResultsUiScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun quizResultsUi_multipleThemes() {
        val questions = sampleQuestions()
        composeTestRule.captureMultiTheme("QuizResultsUi") {
            QuizResultsUi(
                state =
                    QuizResultsScreen.State(
                        manufacturer = "Google",
                        score = 4,
                        totalQuestions = 5,
                        answers =
                            listOf(
                                QuizAnswer(
                                    question = questions[0],
                                    userAnswer = questions[0].correctModelName,
                                    isCorrect = true,
                                ),
                                QuizAnswer(
                                    question = questions[1],
                                    userAnswer = "Galaxy S23",
                                    isCorrect = false,
                                ),
                            ),
                        accuracy = 80f,
                        scoreMessage = "Great job! You know your Pixel devices!",
                        eventSink = {},
                    ),
            )
        }
    }

    private fun sampleQuestions(): List<QuizQuestion> =
        listOf(
            QuizQuestion(
                questionNumber = 1,
                deviceCodename = "husky",
                correctModelName = "Pixel 8 Pro",
                deviceDetails = sampleDevice(),
                options = listOf("Pixel 8 Pro", "Galaxy S24", "OnePlus 12", "Xiaomi 14"),
                manufacturer = "Google",
            ),
            QuizQuestion(
                questionNumber = 2,
                deviceCodename = "shiba",
                correctModelName = "Pixel 8",
                deviceDetails = sampleDevice(),
                options = listOf("Pixel 8", "Pixel 7a", "Galaxy S23", "Xiaomi 13"),
                manufacturer = "Google",
            ),
        )

    private fun sampleDevice(): DeviceInfo =
        DeviceInfo(
            id = 1L,
            androidDevice =
                AndroidDevice(
                    brand = "google",
                    device = "husky",
                    manufacturer = "Google",
                    modelName = "Pixel 8 Pro",
                    ram = "12288MB",
                    formFactor = FormFactor.PHONE,
                    processorName = "Google Tensor G3",
                    gpu = "Mali-G715 MC10",
                    screenSizes = listOf("6.7\""),
                    screenDensities = listOf(489),
                    abis = listOf("arm64-v8a"),
                    sdkVersions = listOf(34),
                    openGlEsVersions = listOf("3.2"),
                ),
        )
}
