package com.mononote.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mononote_settings")

class UserPreferencesRepository(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val KEY_PERSISTENT_NOTIFICATION = booleanPreferencesKey("persistent_notification_enabled")
        val KEY_MAX_NOTIFICATION_TASKS = intPreferencesKey("max_notification_tasks")
        val KEY_DARK_MODE_THEME = stringPreferencesKey("dark_mode_theme") // "SYSTEM", "DARK", "LIGHT"
        val KEY_APP_THEME = stringPreferencesKey("app_theme") // "ZINC", "OLED", "LIQUID_GLASS", "NORDIC", "CYBER", "SEPIA"
        val KEY_SHOW_COMPLETED = booleanPreferencesKey("show_completed_tasks")
        val KEY_SWIPE_RIGHT_ACTION = stringPreferencesKey("swipe_right_action") // "DELETE", "COMPLETE", "NONE"
        val KEY_SWIPE_LEFT_ACTION = stringPreferencesKey("swipe_left_action") // "COMPLETE", "DELETE", "NONE"
        val KEY_DESIGN_SYSTEM = stringPreferencesKey("design_system") // "MINIMAL", "APPLE_GLASS", "MATERIAL_YOU"
        val KEY_VOLUME_SKIP = booleanPreferencesKey("volume_skip_enabled")
        val KEY_POWER_CAMERA = booleanPreferencesKey("power_camera_enabled")
        val KEY_GESTURE_HAPTIC = booleanPreferencesKey("gesture_haptic_enabled")
    }

    val isPersistentNotificationEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_PERSISTENT_NOTIFICATION] ?: true
    }

    val maxNotificationTasks: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_MAX_NOTIFICATION_TASKS] ?: 5
    }

    val darkModeTheme: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_DARK_MODE_THEME] ?: "SYSTEM"
    }

    val appTheme: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_APP_THEME] ?: "ZINC"
    }

    val designSystem: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_DESIGN_SYSTEM] ?: "MINIMAL"
    }

    val isVolumeSkipEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_VOLUME_SKIP] ?: true
    }

    val isPowerCameraEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_POWER_CAMERA] ?: true
    }

    val isGestureHapticEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_GESTURE_HAPTIC] ?: true
    }

    val showCompletedTasks: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_SHOW_COMPLETED] ?: true
    }

    val swipeRightAction: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_SWIPE_RIGHT_ACTION] ?: "DELETE"
    }

    val swipeLeftAction: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_SWIPE_LEFT_ACTION] ?: "COMPLETE"
    }

    suspend fun setPersistentNotificationEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_PERSISTENT_NOTIFICATION] = enabled
        }
    }

    suspend fun setMaxNotificationTasks(count: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_MAX_NOTIFICATION_TASKS] = count.coerceIn(1, 10)
        }
    }

    suspend fun setDarkModeTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE_THEME] = theme
        }
    }

    suspend fun setAppTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[KEY_APP_THEME] = theme
        }
    }

    suspend fun setDesignSystem(system: String) {
        dataStore.edit { preferences ->
            preferences[KEY_DESIGN_SYSTEM] = system
        }
    }

    suspend fun setVolumeSkipEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_VOLUME_SKIP] = enabled
        }
    }

    suspend fun setPowerCameraEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_POWER_CAMERA] = enabled
        }
    }

    suspend fun setGestureHapticEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_GESTURE_HAPTIC] = enabled
        }
    }

    suspend fun setShowCompletedTasks(show: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_SHOW_COMPLETED] = show
        }
    }

    suspend fun setSwipeRightAction(action: String) {
        dataStore.edit { preferences ->
            preferences[KEY_SWIPE_RIGHT_ACTION] = action
        }
    }

    suspend fun setSwipeLeftAction(action: String) {
        dataStore.edit { preferences ->
            preferences[KEY_SWIPE_LEFT_ACTION] = action
        }
    }
}
