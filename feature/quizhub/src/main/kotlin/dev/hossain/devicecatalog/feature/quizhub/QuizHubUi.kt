package dev.hossain.devicecatalog.feature.quizhub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.devicecatalog.core.common.OnboardingManager
import dev.hossain.devicecatalog.core.common.QuizStreakState
import dev.hossain.devicecatalog.core.designsystem.component.DeviceCatalogTabTopBar
import dev.hossain.devicecatalog.core.designsystem.icon.DeviceCatalogIcons
import dev.hossain.devicecatalog.core.designsystem.theme.DeviceCatalogAppTheme
import dev.hossain.devicecatalog.core.designsystem.theme.monoFontFamily
import dev.hossain.devicecatalog.core.designsystem.theme.tabularNums
import dev.hossain.devicecatalog.feature.quizhub.components.QuizTile
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(QuizHubScreen::class, AppScope::class)
@Composable
fun QuizHubUi(
    state: QuizHubScreen.State,
    modifier: Modifier = Modifier,
) {
    Timber.d("QuizHubUi: Rendering with ${state.quizTypes.size} quiz types")

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val streak by remember(context) {
        OnboardingManager.quizStreakFlow(context)
    }.collectAsState(initial = QuizStreakState())

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            DeviceCatalogTabTopBar(
                title = "Quiz Hub",
                subtitle = "${state.quizTypes.size} modes · Test your Android IQ",
                icon = DeviceCatalogIcons.Quiz,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "streak_summary") {
                StreakSummaryRow(streak = streak)
            }

            state.dailyCodename?.let { challenge ->
                item(key = "daily_codename") {
                    DailyCodenameCard(
                        challenge = challenge,
                        completedToday = streak.completedToday,
                        onOptionSelected = {
                            coroutineScope.launch {
                                OnboardingManager.recordDailyCodenameCompletion(context)
                            }
                        },
                    )
                }
            }

            items(state.quizTypes.chunked(2)) { rowItems ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowItems.forEach { quizInfo ->
                        QuizTile(
                            quizInfo = quizInfo,
                            onQuizSelected = { quizType ->
                                state.eventSink(QuizHubScreen.Event.QuizSelected(quizType))
                            },
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakSummaryRow(streak: QuizStreakState) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            color =
                if (streak.currentStreak > 0) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
            contentColor =
                if (streak.currentStreak > 0) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "${streak.currentStreak}d streak",
                    style =
                        MaterialTheme.typography.labelMedium
                            .copy(fontWeight = FontWeight.SemiBold)
                            .tabularNums,
                )
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Text(
                text = "Best: ${streak.bestStreak}",
                style = MaterialTheme.typography.labelMedium.tabularNums,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Text(
                text = "Solved: ${streak.totalSolved}",
                style = MaterialTheme.typography.labelMedium.tabularNums,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun DailyCodenameCard(
    challenge: QuizHubScreen.DailyCodenameChallenge,
    completedToday: Boolean,
    onOptionSelected: () -> Unit,
) {
    var selectedOption by remember(challenge.codename) { mutableStateOf<String?>(null) }
    val isRevealed = selectedOption != null || completedToday

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DAILY CODENAME",
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                )
                if (completedToday) {
                    Text(
                        text = "Solved today",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = challenge.codename,
                    style =
                        MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = monoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Which ${challenge.manufacturer} device uses this codename?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                challenge.options.forEach { option ->
                    val isCorrect = option == challenge.correctModelName
                    val isSelected = option == selectedOption
                    val (bgColor, fgColor, borderColor) =
                        when {
                            isRevealed && isCorrect -> {
                                Triple(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    MaterialTheme.colorScheme.onPrimaryContainer,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                )
                            }

                            isRevealed && isSelected && !isCorrect -> {
                                Triple(
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                    MaterialTheme.colorScheme.onErrorContainer,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                                )
                            }

                            else -> {
                                Triple(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    MaterialTheme.colorScheme.onSurface,
                                    MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }

                    Surface(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isRevealed) {
                                    selectedOption = option
                                    onOptionSelected()
                                },
                        shape = RoundedCornerShape(8.dp),
                        color = bgColor,
                        contentColor = fgColor,
                        border = BorderStroke(1.dp, borderColor),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isRevealed && isCorrect) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            if (isRevealed && isCorrect) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correct answer",
                                    modifier = Modifier.size(18.dp),
                                )
                            } else if (isRevealed && isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Incorrect answer",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== Previews ====================

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    name = "Light Theme",
    showBackground = true,
    showSystemUi = true,
)
@Composable
private fun QuizHubUiPreviewLight() {
    DeviceCatalogAppTheme(
        darkTheme = false,
        dynamicColor = false,
    ) {
        QuizHubUi(
            state = createPreviewState(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    name = "Dark Theme",
    showBackground = true,
    showSystemUi = true,
)
@Composable
private fun QuizHubUiPreviewDark() {
    DeviceCatalogAppTheme(
        darkTheme = true,
        dynamicColor = false,
    ) {
        QuizHubUi(
            state = createPreviewState(),
        )
    }
}

private fun createPreviewState(): QuizHubScreen.State =
    QuizHubScreen.State(
        quizTypes = getAvailableQuizzes(),
        eventSink = {},
    )
