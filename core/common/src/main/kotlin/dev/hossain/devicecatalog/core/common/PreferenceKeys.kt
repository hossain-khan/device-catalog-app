package dev.hossain.devicecatalog.core.common

/**
 * Constants for DataStore preference file names used throughout the app.
 * Centralizes preference file names to ensure consistency and prevent typos.
 *
 * Note: The app uses DataStore Preferences API instead of SharedPreferences.
 * @see androidx.datastore.preferences.preferencesDataStore
 */
object PreferenceKeys {
    /**
     * General app preferences (UI settings, user preferences, etc.)
     */
    const val APP_PREFERENCES = "app_preferences"

    /**
     * Feature flags for gradual rollouts and A/B testing
     */
    const val FEATURE_FLAGS = "feature_flags"

    /**
     * Secure preferences file name (reserved for future use with encrypted storage)
     */
    const val SECURE_PREFERENCES = "secure_preferences"

    /**
     * Key for storing onboarding completion status
     */
    const val ONBOARDING_COMPLETED = "onboarding_completed"

    /**
     * Key for storing whether the catalog provenance info banner was dismissed
     */
    const val CATALOG_PROVENANCE_BANNER_DISMISSED = "catalog_provenance_banner_dismissed"

    /**
     * Keys for Quiz Hub Daily Codename streak tracking
     */
    const val QUIZ_CURRENT_STREAK = "quiz_current_streak"
    const val QUIZ_BEST_STREAK = "quiz_best_streak"
    const val QUIZ_TOTAL_SOLVED = "quiz_total_solved"
    const val QUIZ_LAST_SOLVED_DATE = "quiz_last_solved_date"
}
