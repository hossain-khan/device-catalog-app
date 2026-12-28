package dev.hossain.devicecatalog.feature.quizhub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.produceRetainedState
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import dev.hossain.devicecatalog.core.data.AndroidDeviceRepository
import dev.hossain.devicecatalog.core.model.DeviceInfo
import dev.hossain.devicecatalog.feature.brandchallenge.BrandChallengeScreen
import dev.hossain.devicecatalog.feature.devicecomparison.DeviceComparisonScreen
import dev.hossain.devicecatalog.feature.phonequiz.selection.ManufacturerSelectionScreen
import dev.hossain.devicecatalog.feature.specmaster.SpecMasterScreen
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.time.LocalDate
import kotlin.random.Random

@AssistedInject
class QuizHubPresenter(
    @Assisted private val navigator: Navigator,
    private val deviceRepository: AndroidDeviceRepository,
) : Presenter<QuizHubScreen.State> {
    @Composable
    override fun present(): QuizHubScreen.State {
        Timber.d("QuizHubPresenter: Presenting quiz hub screen")

        val dailyCodename by produceRetainedState<QuizHubScreen.DailyCodenameChallenge?>(
            initialValue = null,
        ) {
            value =
                try {
                    val devices = deviceRepository.getAllDevicesLatestFirst().first()
                    buildDailyCodenameChallenge(devices, LocalDate.now().toEpochDay())
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.w(e, "Failed to build daily codename challenge")
                    null
                }
        }

        return QuizHubScreen.State(
            quizTypes = getAvailableQuizzes(),
            dailyCodename = dailyCodename,
            eventSink = { event ->
                when (event) {
                    is QuizHubScreen.Event.QuizSelected -> {
                        Timber.d("QuizHubPresenter: Quiz selected - ${event.quizType}")
                        when (event.quizType) {
                            QuizHubScreen.QuizType.CODENAME_GUESS -> {
                                Timber.i("Codename Guess quiz selected - navigating to manufacturer selection")
                                navigator.goTo(ManufacturerSelectionScreen)
                            }

                            QuizHubScreen.QuizType.BRAND_CHALLENGE -> {
                                Timber.i("Brand Challenge quiz selected - navigating to brand challenge")
                                navigator.goTo(BrandChallengeScreen())
                            }

                            QuizHubScreen.QuizType.DEVICE_COMPARE -> {
                                Timber.i("Device Compare selected - navigating to device comparison")
                                navigator.goTo(DeviceComparisonScreen())
                            }

                            QuizHubScreen.QuizType.SPEC_MASTER -> {
                                Timber.i("Spec Master selected - navigating to spec master")
                                navigator.goTo(SpecMasterScreen())
                            }
                        }
                    }
                }
            },
        )
    }

    @CircuitInject(QuizHubScreen::class, AppScope::class)
    @AssistedFactory
    fun interface Factory {
        fun create(navigator: Navigator): QuizHubPresenter
    }
}

/**
 * Deterministically picks a daily codename puzzle and 2 distractors from the catalog.
 */
internal fun buildDailyCodenameChallenge(
    devices: List<DeviceInfo>,
    epochDay: Long,
): QuizHubScreen.DailyCodenameChallenge? {
    val candidates =
        devices.filter {
            it.androidDevice.device.isNotBlank() &&
                it.androidDevice.modelName.isNotBlank() &&
                it.androidDevice.manufacturer.isNotBlank()
        }
    if (candidates.size < 3) {
        return null
    }
    val rng = Random(epochDay)
    val target = candidates[rng.nextInt(candidates.size)].androidDevice
    val distractors =
        candidates
            .map { it.androidDevice.modelName }
            .distinct()
            .filter { it != target.modelName }
            .shuffled(rng)
            .take(2)
    if (distractors.size < 2) {
        return null
    }
    val options = (distractors + target.modelName).shuffled(rng)
    return QuizHubScreen.DailyCodenameChallenge(
        codename = target.device,
        manufacturer = target.manufacturer,
        correctModelName = target.modelName,
        options = options,
    )
}
