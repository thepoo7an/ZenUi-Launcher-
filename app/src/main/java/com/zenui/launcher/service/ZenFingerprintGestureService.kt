package com.zenui.launcher.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.FingerprintGestureController
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import com.zenui.launcher.model.FingerprintGestureMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

enum class FingerprintLauncherEvent {
    SWIPE_DOWN,
    SWIPE_UP,
    SWIPE_LEFT,
    SWIPE_RIGHT
}

/**
 * Real Android 8.0+ (API 26+) Fingerprint Sensor Gesture Service.
 *
 * Uses Android's official [FingerprintGestureController] to detect directional swipes
 * on rear/side capacitive fingerprint sensors (Samsung / Pixel / ASUS OEM HALs that expose
 * fingerprint swipes). Zero background polling — purely event-driven.
 */
class ZenFingerprintGestureService : AccessibilityService() {

    private var fpCallback: FingerprintGestureController.FingerprintGestureCallback? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        _isServiceConnected.value = true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val controller = fingerprintGestureController
                _isHardwareGestureAvailable.value = controller.isGestureDetectionAvailable

                val callback = object : FingerprintGestureController.FingerprintGestureCallback() {
                    override fun onGestureDetectionAvailabilityChanged(available: Boolean) {
                        _isHardwareGestureAvailable.value = available
                    }

                    override fun onGestureDetected(gesture: Int) {
                        handleFingerprintGesture(gesture)
                    }
                }
                fpCallback = callback
                controller.registerFingerprintGestureCallback(callback, null)
            }.onFailure {
                _isHardwareGestureAvailable.value = false
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Pure fingerprint gesture service — no window event scanning for zero CPU overhead
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            fpCallback?.let { cb ->
                runCatching {
                    fingerprintGestureController.unregisterFingerprintGestureCallback(cb)
                }
            }
        }
        fpCallback = null
        _isServiceConnected.value = false
        super.onDestroy()
    }

    private fun handleFingerprintGesture(gesture: Int) {
        val mode = activeMode.value
        if (mode == FingerprintGestureMode.OFF) return

        when (mode) {
            FingerprintGestureMode.SCROLL_SCREEN -> {
                when (gesture) {
                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN ->
                        dispatchSmoothScroll(scrollDown = true)

                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP ->
                        dispatchSmoothScroll(scrollDown = false)

                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT ->
                        performGlobalAction(GLOBAL_ACTION_BACK)

                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT ->
                        performGlobalAction(GLOBAL_ACTION_RECENTS)
                }
            }

            FingerprintGestureMode.LAUNCHER_CONTROLS -> {
                when (gesture) {
                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN -> {
                        if (isLauncherInForeground) {
                            _launcherEvents.tryEmit(FingerprintLauncherEvent.SWIPE_DOWN)
                        } else {
                            performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
                        }
                    }

                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP -> {
                        if (isLauncherInForeground) {
                            _launcherEvents.tryEmit(FingerprintLauncherEvent.SWIPE_UP)
                        } else {
                            performGlobalAction(GLOBAL_ACTION_HOME)
                        }
                    }

                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT -> {
                        if (isLauncherInForeground) {
                            _launcherEvents.tryEmit(FingerprintLauncherEvent.SWIPE_LEFT)
                        } else {
                            performGlobalAction(GLOBAL_ACTION_BACK)
                        }
                    }

                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT -> {
                        if (isLauncherInForeground) {
                            _launcherEvents.tryEmit(FingerprintLauncherEvent.SWIPE_RIGHT)
                        } else {
                            performGlobalAction(GLOBAL_ACTION_RECENTS)
                        }
                    }
                }
            }

            FingerprintGestureMode.OFF -> Unit
        }
    }

    private fun dispatchSmoothScroll(scrollDown: Boolean) {
        val metrics = resources.displayMetrics
        val centerX = metrics.widthPixels * 0.5f
        val startY = if (scrollDown) metrics.heightPixels * 0.68f else metrics.heightPixels * 0.32f
        val endY = if (scrollDown) metrics.heightPixels * 0.28f else metrics.heightPixels * 0.72f

        val path = Path().apply {
            moveTo(centerX, startY)
            lineTo(centerX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 260L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        runCatching { dispatchGesture(gesture, null, null) }
    }

    companion object {
        @Volatile
        var isLauncherInForeground: Boolean = false

        private val _isServiceConnected = MutableStateFlow(false)
        val isServiceConnected: StateFlow<Boolean> = _isServiceConnected.asStateFlow()

        private val _isHardwareGestureAvailable = MutableStateFlow<Boolean?>(null)
        val isHardwareGestureAvailable: StateFlow<Boolean?> = _isHardwareGestureAvailable.asStateFlow()

        private val _activeMode = MutableStateFlow(FingerprintGestureMode.SCROLL_SCREEN)
        val activeMode: StateFlow<FingerprintGestureMode> = _activeMode.asStateFlow()

        private val _launcherEvents = MutableSharedFlow<FingerprintLauncherEvent>(extraBufferCapacity = 4)
        val launcherEvents: SharedFlow<FingerprintLauncherEvent> = _launcherEvents.asSharedFlow()

        fun updateActiveMode(mode: FingerprintGestureMode) {
            _activeMode.value = mode
        }
    }
}
