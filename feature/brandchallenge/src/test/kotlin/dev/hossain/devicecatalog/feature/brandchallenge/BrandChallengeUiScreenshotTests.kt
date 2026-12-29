package dev.hossain.devicecatalog.feature.brandchallenge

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
class BrandChallengeUiScreenshotTests {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun brandChallengeUi_question_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "BrandChallengeUiQuestion",
            overrideFileName = "question",
        ) {
            BrandChallengeUi(
                state =
                    BrandChallengeScreen.State(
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
    fun brandChallengeUi_answerRevealed_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "BrandChallengeUiAnswerRevealed",
            overrideFileName = "answer_revealed",
        ) {
            BrandChallengeUi(
                state =
                    BrandChallengeScreen.State(
                        questions = sampleQuestions(),
                        currentQuestionIndex = 0,
                        selectedAnswer = "Samsung",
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
    fun brandChallengeUi_completed_multipleThemes() {
        val questions = sampleQuestions()
        composeTestRule.captureMultiTheme(
            name = "BrandChallengeUiCompleted",
            overrideFileName = "completed",
        ) {
            BrandChallengeUi(
                state =
                    BrandChallengeScreen.State(
                        questions = questions,
                        currentQuestionIndex = questions.size,
                        selectedAnswer = null,
                        isAnswerRevealed = false,
                        userAnswers =
                            listOf(
                                BrandAnswer(
                                    question = questions[0],
                                    userAnswer = questions[0].correctAnswer,
                                    isCorrect = true,
                                ),
                                BrandAnswer(
                                    question = questions[1],
                                    userAnswer = "False",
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
    fun brandChallengeUi_error_multipleThemes() {
        composeTestRule.captureMultiTheme(
            name = "BrandChallengeUiError",
            overrideFileName = "error",
        ) {
            BrandChallengeUi(
                state =
                    BrandChallengeScreen.State(
                        questions = emptyList(),
                        currentQuestionIndex = 0,
                        selectedAnswer = null,
                        isAnswerRevealed = false,
                        userAnswers = emptyList(),
                        isLoading = false,
                        error = "Unable to load brand questions. Please try again.",
                        eventSink = {},
                    ),
            )
        }
    }

    private fun sampleQuestions(): List<BrandQuestion> =
        listOf(
            BrandQuestion(
                questionNumber = 1,
                questionType = QuestionType.MANUFACTURER_FOR_BRAND,
                questionText = "Which manufacturer makes the Pixel brand?",
                correctAnswer = "Google",
                options = listOf("Google", "Samsung", "Xiaomi", "Motorola"),
                brand = "Pixel",
                manufacturer = "Google",
            ),
            BrandQuestion(
                questionNumber = 2,
                questionType = QuestionType.TRUE_FALSE,
                questionText = "Is the OnePlus brand made by Oppo?",
                correctAnswer = "True",
                options = listOf("True", "False"),
                brand = "OnePlus",
                manufacturer = "Oppo",
            ),
        )
}
