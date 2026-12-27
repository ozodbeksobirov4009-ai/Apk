package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.SoundPreference
import com.example.domain.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "intizom_prefs")

data class UserProfilePrefs(
    val name: String = "Foydalanuvchi",
    val age: Int = 18,
    val mainGoal: String = "Har kuni intizom bilan eng yaxshi natijaga erishish",
    val disciplineOath: String = "Bugun bahona emas, natija yarataman. Vaqtim — eng qimmat boyligim.",
    val avatarUri: String = "",
    val startDateIso: String = LocalDate.now().toString(),
    val challengeStartDateIso: String = LocalDate.now().toString(),
    val focusSessionsCompleted: Int = 0
)

data class AppSettingsPrefs(
    val themePreference: ThemePreference = ThemePreference.WINTER_DARK,
    val notificationsEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true,
    val soundPreference: SoundPreference = SoundPreference.CHIME,
    val hapticsEnabled: Boolean = true,
    val snowfallEnabled: Boolean = true,
    val strictModeEnabled: Boolean = true,
    val youtubeBlockerEnabled: Boolean = true,
    val youtubePenaltyPoints: Int = 30
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("profile_name")
        val AGE = intPreferencesKey("profile_age")
        val MAIN_GOAL = stringPreferencesKey("profile_main_goal")
        val DISCIPLINE_OATH = stringPreferencesKey("profile_discipline_oath")
        val AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val START_DATE_ISO = stringPreferencesKey("profile_start_date_iso")
        val CHALLENGE_START_ISO = stringPreferencesKey("challenge_start_date_iso")
        val FOCUS_SESSIONS = intPreferencesKey("profile_focus_sessions")

        val THEME_MODE = stringPreferencesKey("settings_theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("settings_notifications_enabled")
        val WATER_REMINDERS_ENABLED = booleanPreferencesKey("settings_water_reminders_enabled")
        val SOUND_PREFERENCE = stringPreferencesKey("settings_sound_pref")
        val HAPTICS_ENABLED = booleanPreferencesKey("settings_haptics_enabled")
        val SNOWFALL_ENABLED = booleanPreferencesKey("settings_snowfall_enabled")
        val STRICT_MODE_ENABLED = booleanPreferencesKey("settings_strict_mode_enabled")
        val YOUTUBE_BLOCKER_ENABLED = booleanPreferencesKey("settings_youtube_blocker_enabled")
        val YOUTUBE_PENALTY_POINTS = intPreferencesKey("settings_youtube_penalty_points")

        fun lastMsgIndex(categoryKey: String) = intPreferencesKey("last_msg_idx_$categoryKey")
    }

    val profileFlow: Flow<UserProfilePrefs> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toString()
        UserProfilePrefs(
            name = prefs[Keys.NAME] ?: "Ozodbek",
            age = prefs[Keys.AGE] ?: 18,
            mainGoal = prefs[Keys.MAIN_GOAL] ?: "Har kuni vaqtimni qadrlab, 90%+ intizom bilan o'sish",
            disciplineOath = prefs[Keys.DISCIPLINE_OATH]
                ?: "Bugun bahona emas, natija yarataman. Vaqtim — eng qimmat boyligim.",
            avatarUri = prefs[Keys.AVATAR_URI] ?: "",
            startDateIso = prefs[Keys.START_DATE_ISO] ?: today,
            challengeStartDateIso = prefs[Keys.CHALLENGE_START_ISO] ?: today,
            focusSessionsCompleted = prefs[Keys.FOCUS_SESSIONS] ?: 0
        )
    }

    val settingsFlow: Flow<AppSettingsPrefs> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemePreference.valueOf(it) }.getOrNull()
        } ?: ThemePreference.WINTER_DARK
        val sound = prefs[Keys.SOUND_PREFERENCE]?.let {
            runCatching { SoundPreference.valueOf(it) }.getOrNull()
        } ?: SoundPreference.CHIME
        AppSettingsPrefs(
            themePreference = theme,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            waterRemindersEnabled = prefs[Keys.WATER_REMINDERS_ENABLED] ?: true,
            soundPreference = sound,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            snowfallEnabled = prefs[Keys.SNOWFALL_ENABLED] ?: true,
            strictModeEnabled = prefs[Keys.STRICT_MODE_ENABLED] ?: true,
            youtubeBlockerEnabled = prefs[Keys.YOUTUBE_BLOCKER_ENABLED] ?: true,
            youtubePenaltyPoints = (prefs[Keys.YOUTUBE_PENALTY_POINTS] ?: 30).coerceIn(5, 200)
        )
    }

    suspend fun ensureInitialDatesSet() {
        val today = LocalDate.now().toString()
        context.dataStore.edit { prefs ->
            if (prefs[Keys.START_DATE_ISO] == null) prefs[Keys.START_DATE_ISO] = today
            if (prefs[Keys.CHALLENGE_START_ISO] == null) prefs[Keys.CHALLENGE_START_ISO] = today
        }
    }

    suspend fun updateProfile(name: String, age: Int, mainGoal: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = name.ifBlank { "Foydalanuvchi" }
            prefs[Keys.AGE] = age.coerceIn(7, 100)
            prefs[Keys.MAIN_GOAL] = mainGoal.ifBlank { "Har kuni tartibli yashash" }
        }
    }

    suspend fun updateAvatarUri(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AVATAR_URI] = uri
        }
    }

    suspend fun restartChallengeToday() {
        context.dataStore.edit { prefs ->
            prefs[Keys.CHALLENGE_START_ISO] = LocalDate.now().toString()
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = theme.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setWaterRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.WATER_REMINDERS_ENABLED] = enabled }
    }

    suspend fun setSoundPreference(sound: SoundPreference) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUND_PREFERENCE] = sound.name }
    }

    suspend fun updateDisciplineOath(oath: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DISCIPLINE_OATH] = oath.trim().ifBlank {
                "Bugun bahona emas, natija yarataman. Vaqtim — eng qimmat boyligim."
            }
        }
    }

    suspend fun incrementFocusSessions(): Int {
        var newCount = 0
        context.dataStore.edit { prefs ->
            newCount = (prefs[Keys.FOCUS_SESSIONS] ?: 0) + 1
            prefs[Keys.FOCUS_SESSIONS] = newCount
        }
        return newCount
    }

    suspend fun setSnowfallEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.SNOWFALL_ENABLED] = enabled }
    }

    suspend fun setStrictModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.STRICT_MODE_ENABLED] = enabled }
    }

    suspend fun setYoutubeBlockerEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.YOUTUBE_BLOCKER_ENABLED] = enabled }
    }

    suspend fun setYoutubePenaltyPoints(points: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.YOUTUBE_PENALTY_POINTS] = points.coerceIn(5, 200) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun getLastMessageIndex(categoryKey: String): Int? {
        val prefs = context.dataStore.data.first()
        return prefs[Keys.lastMsgIndex(categoryKey)]
    }

    suspend fun saveLastMessageIndex(categoryKey: String, index: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.lastMsgIndex(categoryKey)] = index
        }
    }

    suspend fun setAllFromBackup(
        profile: UserProfilePrefs,
        settings: AppSettingsPrefs
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.AGE] = profile.age
            prefs[Keys.MAIN_GOAL] = profile.mainGoal
            prefs[Keys.DISCIPLINE_OATH] = profile.disciplineOath
            prefs[Keys.AVATAR_URI] = profile.avatarUri
            prefs[Keys.START_DATE_ISO] = profile.startDateIso
            prefs[Keys.CHALLENGE_START_ISO] = profile.challengeStartDateIso
            prefs[Keys.FOCUS_SESSIONS] = profile.focusSessionsCompleted
            prefs[Keys.THEME_MODE] = settings.themePreference.name
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.WATER_REMINDERS_ENABLED] = settings.waterRemindersEnabled
            prefs[Keys.SOUND_PREFERENCE] = settings.soundPreference.name
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
            prefs[Keys.SNOWFALL_ENABLED] = settings.snowfallEnabled
            prefs[Keys.STRICT_MODE_ENABLED] = settings.strictModeEnabled
            prefs[Keys.YOUTUBE_BLOCKER_ENABLED] = settings.youtubeBlockerEnabled
            prefs[Keys.YOUTUBE_PENALTY_POINTS] = settings.youtubePenaltyPoints.coerceIn(5, 200)
        }
    }
}
