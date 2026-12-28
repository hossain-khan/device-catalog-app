package dev.hossain.devicecatalog.core.common

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Manages onboarding state for first-time users.
 * Uses DataStore Preferences API for modern, type-safe data storage.
 *
 * Note: DataStore operations are asynchronous. Use the Flow API for reactive updates
 * or call suspend functions within a coroutine scope.
 */
object OnboardingManager {
    // Extension property to create DataStore instance
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
        name = PreferenceKeys.APP_PREFERENCES,
    )

    // Preference key for onboarding completion status
    private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey(PreferenceKeys.ONBOARDING_COMPLETED)

    // Preference key for catalog provenance banner dismissal on the Devices screen
    private val CATALOG_PROVENANCE_BANNER_DISMISSED_KEY =
        booleanPreferencesKey(PreferenceKeys.CATALOG_PROVENANCE_BANNER_DISMISSED)

    // Preference keys for Quiz Hub Daily Codename streak tracking
    private val QUIZ_CURRENT_STREAK_KEY = intPreferencesKey(PreferenceKeys.QUIZ_CURRENT_STREAK)
    private val QUIZ_BEST_STREAK_KEY = intPreferencesKey(PreferenceKeys.QUIZ_BEST_STREAK)
    private val QUIZ_TOTAL_SOLVED_KEY = intPreferencesKey(PreferenceKeys.QUIZ_TOTAL_SOLVED)
    private val QUIZ_LAST_SOLVED_DATE_KEY = stringPreferencesKey(PreferenceKeys.QUIZ_LAST_SOLVED_DATE)

    /**
     * Returns a Flow that emits the onboarding completion status.
     * Use this for reactive updates in Composables.
     *
     * @param context Android context for accessing DataStore
     * @return Flow<Boolean> that emits true if onboarding has been completed, false otherwise
     */
    fun onboardingCompletedFlow(context: Context): Flow<Boolean> =
        context.dataStore.data.map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }

    /**
     * Checks if the user has completed onboarding.
     * This is a suspend function that returns the current value.
     *
     * @param context Android context for accessing DataStore
     * @return true if onboarding has been completed, false otherwise
     */
    suspend fun hasCompletedOnboarding(context: Context): Boolean =
        context.dataStore.data.map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }.first()

    /**
     * Marks onboarding as completed.
     * This is a suspend function that should be called within a coroutine scope.
     *
     * @param context Android context for accessing DataStore
     */
    suspend fun markOnboardingCompleted(context: Context) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = true
        }
    }

    /**
     * Resets onboarding state (useful for testing).
     * This is a suspend function that should be called within a coroutine scope.
     *
     * @param context Android context for accessing DataStore
     */
    suspend fun resetOnboarding(context: Context) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = false
        }
    }

    /**
     * Returns a Flow that emits whether the user dismissed the catalog provenance banner.
     */
    fun catalogBannerDismissedFlow(context: Context): Flow<Boolean> =
        context.dataStore.data.map { preferences ->
            preferences[CATALOG_PROVENANCE_BANNER_DISMISSED_KEY] ?: false
        }

    /**
     * Marks the catalog provenance banner on the Devices screen as dismissed.
     */
    suspend fun dismissCatalogBanner(context: Context) {
        context.dataStore.edit { preferences ->
            preferences[CATALOG_PROVENANCE_BANNER_DISMISSED_KEY] = true
        }
    }

    /**
     * Emits the user's Quiz Hub Daily Codename streak stats.
     */
    fun quizStreakFlow(context: Context): Flow<QuizStreakState> =
        context.dataStore.data.map { preferences ->
            val today = LocalDate.now().toString()
            val yesterday = LocalDate.now().minusDays(1).toString()
            val lastSolved = preferences[QUIZ_LAST_SOLVED_DATE_KEY]
            val storedStreak = preferences[QUIZ_CURRENT_STREAK_KEY] ?: 0
            val activeStreak =
                if (lastSolved == today || lastSolved == yesterday) {
                    storedStreak
                } else {
                    0
                }
            QuizStreakState(
                currentStreak = activeStreak,
                bestStreak = preferences[QUIZ_BEST_STREAK_KEY] ?: 0,
                totalSolved = preferences[QUIZ_TOTAL_SOLVED_KEY] ?: 0,
                completedToday = lastSolved == today,
            )
        }

    /**
     * Records a Daily Codename attempt for today. Safe to call multiple times in the same day.
     */
    suspend fun recordDailyCodenameCompletion(
        context: Context,
        solvedDate: LocalDate = LocalDate.now(),
    ) {
        val today = solvedDate.toString()
        val yesterday = solvedDate.minusDays(1).toString()
        context.dataStore.edit { preferences ->
            val lastSolved = preferences[QUIZ_LAST_SOLVED_DATE_KEY]
            if (lastSolved == today) {
                return@edit
            }
            val currentStreak = preferences[QUIZ_CURRENT_STREAK_KEY] ?: 0
            val bestStreak = preferences[QUIZ_BEST_STREAK_KEY] ?: 0
            val totalSolved = preferences[QUIZ_TOTAL_SOLVED_KEY] ?: 0

            val nextStreak = if (lastSolved == yesterday) currentStreak + 1 else 1
            preferences[QUIZ_CURRENT_STREAK_KEY] = nextStreak
            preferences[QUIZ_BEST_STREAK_KEY] = maxOf(bestStreak, nextStreak)
            preferences[QUIZ_TOTAL_SOLVED_KEY] = totalSolved + 1
            preferences[QUIZ_LAST_SOLVED_DATE_KEY] = today
        }
    }
}

/**
 * Snapshot of the user's Quiz Hub Daily Codename streak statistics.
 */
data class QuizStreakState(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalSolved: Int = 0,
    val completedToday: Boolean = false,
)
