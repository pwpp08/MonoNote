package com.mononote.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mononote.app.data.repository.UserPreferencesRepository
import com.mononote.app.notifications.MonoNotificationManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val preferencesRepository = UserPreferencesRepository(context)

    val isPersistentNotificationEnabled: StateFlow<Boolean> = preferencesRepository.isPersistentNotificationEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val maxNotificationTasks: StateFlow<Int> = preferencesRepository.maxNotificationTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    val darkModeTheme: StateFlow<String> = preferencesRepository.darkModeTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "SYSTEM")

    val appTheme: StateFlow<String> = preferencesRepository.appTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ZINC")

    val showCompletedTasks: StateFlow<Boolean> = preferencesRepository.showCompletedTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val swipeRightAction: StateFlow<String> = preferencesRepository.swipeRightAction
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "DELETE")

    val swipeLeftAction: StateFlow<String> = preferencesRepository.swipeLeftAction
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "COMPLETE")

    val designSystem: StateFlow<String> = preferencesRepository.designSystem
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "MINIMAL")

    val isVolumeSkipEnabled: StateFlow<Boolean> = preferencesRepository.isVolumeSkipEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isPowerCameraEnabled: StateFlow<Boolean> = preferencesRepository.isPowerCameraEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isGestureHapticEnabled: StateFlow<Boolean> = preferencesRepository.isGestureHapticEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setDesignSystem(system: String) {
        viewModelScope.launch {
            preferencesRepository.setDesignSystem(system)
        }
    }

    fun setVolumeSkipEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setVolumeSkipEnabled(enabled)
        }
    }

    fun setPowerCameraEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPowerCameraEnabled(enabled)
        }
    }

    fun setGestureHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGestureHapticEnabled(enabled)
        }
    }

    fun setPersistentNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPersistentNotificationEnabled(enabled)
            if (enabled) {
                MonoNotificationManager.updateNotification(context)
            } else {
                MonoNotificationManager.cancelNotification(context)
            }
        }
    }

    fun setMaxNotificationTasks(count: Int) {
        viewModelScope.launch {
            preferencesRepository.setMaxNotificationTasks(count)
            MonoNotificationManager.updateNotification(context)
        }
    }

    fun setDarkModeTheme(theme: String) {
        viewModelScope.launch {
            preferencesRepository.setDarkModeTheme(theme)
        }
    }

    fun setAppTheme(theme: String) {
        viewModelScope.launch {
            preferencesRepository.setAppTheme(theme)
        }
    }

    fun setShowCompletedTasks(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowCompletedTasks(show)
        }
    }

    fun setSwipeRightAction(action: String) {
        viewModelScope.launch {
            preferencesRepository.setSwipeRightAction(action)
        }
    }

    fun setSwipeLeftAction(action: String) {
        viewModelScope.launch {
            preferencesRepository.setSwipeLeftAction(action)
        }
    }
}
