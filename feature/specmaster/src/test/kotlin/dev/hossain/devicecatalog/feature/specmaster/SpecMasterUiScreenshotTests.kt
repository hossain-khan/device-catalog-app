package dev.hossain.devicecatalog.feature.specmaster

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
class SpecMasterUiScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun specMasterUi_question_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "SpecMasterUiQuestion",
            overrideFileName = "question",
        ) {
            SpecMasterUi(
                state =
                    SpecMasterScreen.State(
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
    fun specMasterUi_answerRevealed_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "SpecMasterUiAnswerRevealed",
            overrideFileName = "answer_revealed",
        ) {
            SpecMasterUi(
                state =
                    SpecMasterScreen.State(
                        questions = sampleQuestions(),
                        currentQuestionIndex = 0,
                        selectedAnswer = "Snapdragon 8 Gen 2",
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
    fun specMasterUi_completed_multipleThemes() {
        val questions = sampleQuestions()
        composeTestRule.captureMultiTheme(
            name = "SpecMasterUiCompleted",
            overrideFileName = "completed",
        ) {
            SpecMasterUi(
                state =
                    SpecMasterScreen.State(
                        questions = questions,
                        currentQuestionIndex = questions.size,
                        selectedAnswer = null,
                        isAnswerRevealed = false,
                        userAnswers =
                            listOf(
                                SpecAnswer(
                                    question = questions[0],
                                    userAnswer = questions[0].correctAnswer,
                                    isCorrect = true,
                                ),
                                SpecAnswer(
                                    question = questions[1],
                                    userAnswer = "Adreno 750",
                                    isCorrect = false,
                                ),
                            ),
                        isLoading = false,
                        error = null,
                        eventSink = {},
                    ),
            )
        }
    }

    @Test
    fun specMasterUi_error_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "SpecMasterUiError",
            overrideFileName = "error",
        ) {
            SpecMasterUi(
                state =
                    SpecMasterScreen.State(
                        questions = emptyList(),
                        currentQuestionIndex = 0,
                        selectedAnswer = null,
                        isAnswerRevealed = false,
                        userAnswers = emptyList(),
                        isLoading = false,
                        error = "Unable to load spec questions. Please try again.",
                        eventSink = {},
                    ),
            )
        }
    }

    private fun sampleQuestions(): List<SpecQuestion> =
        listOf(
            SpecQuestion(
                questionNumber = 1,
                category = SpecCategory.PROCESSOR,
                questionText = "Which processor powers the Google Pixel 8 Pro?",
                deviceName = "Pixel 8 Pro",
                correctAnswer = "Google Tensor G3",
                options =
                    listOf(
                        "Google Tensor G3",
                        "Snapdragon 8 Gen 2",
                        "Exynos 2400",
                        "MediaTek Dimensity 9300",
                    ),
            ),
            SpecQuestion(
                questionNumber = 2,
                category = SpecCategory.GPU,
                questionText = "Which GPU is used in the Google Pixel 8 Pro?",
                deviceName = "Pixel 8 Pro",
                correctAnswer = "Mali-G715 MC10",
                options =
                    listOf(
                        "Adreno 750",
                        "Mali-G715 MC10",
                        "Xclipse 940",
                        "Immortalis-G720",
                    ),
            ),
        )
}
