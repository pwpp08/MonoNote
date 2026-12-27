package com.mononote.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.mononote.app.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MonoGestureAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val handler = Handler(Looper.getMainLooper())

    private var volumeSkipEnabled = true
    private var powerCameraEnabled = true
    private var gestureHapticEnabled = true

    // Volume long-press state
    private var pendingKeyCode = 0
    private var isLongPressActive = false
    private var longPressRunnable: Runnable? = null

    // Power double-press state via screen state changes
    private var lastScreenStateToggleTime = 0L
    private var lastPowerKeyTime = 0L
    private var screenStateReceiver: BroadcastReceiver? = null

    companion object {
        private const val VOLUME_LONG_PRESS_MS = 500L
        private const val POWER_DOUBLE_PRESS_WINDOW_MS = 800L
        var isServiceRunning = false
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceRunning = true

        val info = serviceInfo ?: AccessibilityServiceInfo()
        info.flags = info.flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        serviceInfo = info

        val prefs = UserPreferencesRepository(applicationContext)
        serviceScope.launch {
            prefs.isVolumeSkipEnabled.collectLatest { volumeSkipEnabled = it }
        }
        serviceScope.launch {
            prefs.isPowerCameraEnabled.collectLatest { powerCameraEnabled = it }
        }
        serviceScope.launch {
            prefs.isGestureHapticEnabled.collectLatest { gestureHapticEnabled = it }
        }

        registerScreenStateReceiver()
    }

    private fun registerScreenStateReceiver() {
        if (screenStateReceiver != null) return

        screenStateReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (!powerCameraEnabled) return
                val action = intent?.action ?: return
                if (action == Intent.ACTION_SCREEN_ON || action == Intent.ACTION_SCREEN_OFF) {
                    val now = SystemClock.uptimeMillis()
                    if (now - lastScreenStateToggleTime <= POWER_DOUBLE_PRESS_WINDOW_MS) {
                        // Double press detected!
                        lastScreenStateToggleTime = 0L
                        triggerHapticFeedback()
                        launchCamera()
                    } else {
                        lastScreenStateToggleTime = now
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode

        // Check if power key is ever delivered to accessibility service
        if (powerCameraEnabled && keyCode == KeyEvent.KEYCODE_POWER && event.action == KeyEvent.ACTION_DOWN) {
            val now = SystemClock.uptimeMillis()
            if (now - lastPowerKeyTime <= POWER_DOUBLE_PRESS_WINDOW_MS) {
                lastPowerKeyTime = 0L
                triggerHapticFeedback()
                launchCamera()
                return true
            } else {
                lastPowerKeyTime = now
            }
        }

        if (!volumeSkipEnabled) {
            return super.onKeyEvent(event)
        }

        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyEvent(event)
        }

        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val isScreenOff = !powerManager.isInteractive

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val isMusicActive = audioManager.isMusicActive

        // Only intercept when screen is off and media is actively playing
        if (!isScreenOff || !isMusicActive) {
            return super.onKeyEvent(event)
        }

        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    pendingKeyCode = keyCode
                    isLongPressActive = false

                    longPressRunnable?.let { handler.removeCallbacks(it) }
                    val runnable = Runnable {
                        isLongPressActive = true
                        triggerHapticFeedback()
                        if (pendingKeyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                            dispatchMediaTrackKey(KeyEvent.KEYCODE_MEDIA_NEXT)
                        } else if (pendingKeyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
                            dispatchMediaTrackKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                        }
                    }
                    longPressRunnable = runnable
                    handler.postDelayed(runnable, VOLUME_LONG_PRESS_MS)
                }

                // CRITICAL: Always swallow ACTION_DOWN while screen is off & music is playing.
                // This prevents Android from changing media volume while the user is holding the button!
                return true
            }

            KeyEvent.ACTION_UP -> {
                longPressRunnable?.let {
                    handler.removeCallbacks(it)
                    longPressRunnable = null
                }

                if (isLongPressActive) {
                    // Track was skipped; do NOT change volume!
                    isLongPressActive = false
                    return true
                } else {
                    // Quick tap released before 500ms: manually adjust media volume by 1 step
                    val direction = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                        AudioManager.ADJUST_RAISE
                    } else {
                        AudioManager.ADJUST_LOWER
                    }
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
                    return true
                }
            }
        }

        return true
    }

    private fun dispatchMediaTrackKey(mediaKeyCode: Int) {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val down = KeyEvent(KeyEvent.ACTION_DOWN, mediaKeyCode)
        val up = KeyEvent(KeyEvent.ACTION_UP, mediaKeyCode)
        audioManager.dispatchMediaKeyEvent(down)
        audioManager.dispatchMediaKeyEvent(up)
    }

    private fun launchCamera() {
        // 1. Wake up the display immediately so the camera is visible even if screen was turned off
        try {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            @Suppress("DEPRECATION")
            val wakeLock = powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                PowerManager.ACQUIRE_CAUSES_WAKEUP or
                PowerManager.ON_AFTER_RELEASE,
                "mononote:service_camera_wake"
            )
            wakeLock.acquire(3000)
        } catch (e: Exception) {
            // Ignore
        }

        // 2. Launch CameraShortcutActivity which enforces turnScreenOn and showWhenLocked
        try {
            val shortcutIntent = Intent(this, CameraShortcutActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                )
            }
            startActivity(shortcutIntent)
        } catch (e: Exception) {
            // Fallback direct camera intent
            try {
                val cameraIntent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                startActivity(cameraIntent)
            } catch (ex: Exception) {
                // Ignore
            }
        }
    }

    private fun triggerHapticFeedback() {
        if (!gestureHapticEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(50)
                }
            }
        } catch (e: Exception) {
            // Ignore vibration error
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Not used
    }

    override fun onInterrupt() {
        // Interrupted
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        screenStateReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
                // Ignore
            }
            screenStateReceiver = null
        }
        serviceScope.cancel()
    }
}
