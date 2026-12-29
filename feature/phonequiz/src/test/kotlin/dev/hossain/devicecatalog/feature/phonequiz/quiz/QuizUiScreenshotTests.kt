package dev.hossain.devicecatalog.feature.phonequiz.quiz

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.hossain.android.catalogparser.models.AndroidDevice
import dev.hossain.android.catalogparser.models.FormFactor
import dev.hossain.devicecatalog.core.model.DeviceInfo
import dev.hossain.devicecatalog.core.screenshottesting.captureMultiTheme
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
class QuizUiScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun quizUi_question_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "QuizUiQuestion",
            overrideFileName = "question",
        ) {
            QuizUi(
                state =
                    QuizScreen.State(
                        manufacturer = "Google",
                        questions = sampleQuestions(),
                        currentQuestionIndex = 0,
                        selectedAnswer = null,
                        isAnswerRevealed = false,
                        userAnswers = emptyList(),
                        isLoading = false,
                        error = null,
                        eventSink = {},
                    ),
            )
        }
    }

    @Test
    fun quizUi_answerRevealed_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "QuizUiAnswerRevealed",
            overrideFileName = "answer_revealed",
        ) {
            QuizUi(
                state =
                    QuizScreen.State(
                        manufacturer = "Google",
                        questions = sampleQuestions(),
                        currentQuestionIndex = 0,
                        selectedAnswer = "Galaxy S24",
                        isAnswerRevealed = true,
                        userAnswers = emptyList(),
                        isLoading = false,
                        error = null,
                        eventSink = {},
                    ),
            )
        }
    }

    @Test
    fun quizUi_error_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "QuizUiError",
            overrideFileName = "error",
        ) {
            QuizUi(
                state =
                    QuizScreen.State(
                        manufacturer = "Google",
                        questions = emptyList(),
                        currentQuestionIndex = 0,
                        selectedAnswer = null,
                        isAnswerRevealed = false,
                        userAnswers = emptyList(),
                        isLoading = false,
                        error = "Failed to load quiz questions.",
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
