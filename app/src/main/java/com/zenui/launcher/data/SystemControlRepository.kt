package com.zenui.launcher.data

import android.app.ActivityManager
import android.app.SearchManager
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import com.zenui.launcher.model.ControlCenterState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class SystemControlRepository(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    private var torchEnabledState = false

    private val flashCameraId: String? by lazy {
        runCatching {
            cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun readSnapshot(currentBrightness: Float? = null): ControlCenterState {
        val activeNetwork = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val mobileConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val btEnabled = runCatching {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            btManager?.adapter?.isEnabled == true
        }.getOrDefault(false)

        val airplaneOn = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)

        val autoRotate = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        }.getOrDefault(true)

        val maxMusicVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curMusicVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val volFraction = (curMusicVol.toFloat() / maxMusicVol.toFloat()).coerceIn(0f, 1f)

        val sysBrightness = currentBrightness ?: runCatching {
            val raw = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 180)
            (raw / 255f).coerceIn(0.08f, 1f)
        }.getOrDefault(0.72f)

        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (scale > 0) ((level * 100) / scale).coerceIn(0, 100) else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = if (rawTemp > 0) rawTemp / 10f else 0f

        val rawVoltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val voltageV = when {
            rawVoltageMv > 100 -> rawVoltageMv / 1000f
            rawVoltageMv > 0 -> rawVoltageMv.toFloat()
            else -> 0f
        }

        val healthInt = batteryIntent?.getIntExtra(
            BatteryManager.EXTRA_HEALTH,
            BatteryManager.BATTERY_HEALTH_GOOD
        ) ?: BatteryManager.BATTERY_HEALTH_GOOD
        val healthLabel = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "High Voltage"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Weak"
            else -> "Normal"
        }

        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val usedRamGb = (memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L) / (1024f * 1024f * 1024f)

        val (usedStorageGb, totalStorageGb) = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes / (1024f * 1024f * 1024f)
            val avail = stat.availableBytes / (1024f * 1024f * 1024f)
            (total - avail).coerceAtLeast(0f) to total
        }.getOrDefault(0f to 0f)

        return ControlCenterState(
            isWifiConnected = wifiConnected,
            isMobileConnected = mobileConnected,
            isBluetoothEnabled = btEnabled,
            isAirplaneMode = airplaneOn,
            isAutoRotate = autoRotate,
            ringerMode = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL),
            isTorchOn = torchEnabledState,
            hasFlashUnit = flashCameraId != null,
            mediaVolumeFraction = volFraction,
            brightnessFraction = sysBrightness,
            batteryPercentage = batteryPct,
            isCharging = charging,
            batteryTemperatureC = tempC,
            batteryVoltageV = voltageV,
            batteryHealthLabel = healthLabel,
            usedRamGb = usedRamGb,
            totalRamGb = totalRamGb,
            usedStorageGb = usedStorageGb,
            totalStorageGb = totalStorageGb
        )
    }

    suspend fun performQuickOptimize(currentBrightness: Float? = null): ControlCenterState =
        withContext(Dispatchers.Default) {
            System.gc()
            readSnapshot(currentBrightness)
        }

    fun observeSystemEvents(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction("android.media.VOLUME_CHANGED_ACTION")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun toggleFlashlight(): Boolean {
        val camId = flashCameraId ?: return false
        val next = !torchEnabledState
        return runCatching {
            cameraManager.setTorchMode(camId, next)
            torchEnabledState = next
            true
        }.getOrDefault(false)
    }

    fun setMediaVolume(fraction: Float) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt().coerceIn(0, max)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun cycleRingerMode(): Boolean {
        val current = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)
        val nextMode = when (current) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        val changed = runCatching {
            audioManager.ringerMode = nextMode
            true
        }.getOrDefault(false)

        if (!changed && nextMode == AudioManager.RINGER_MODE_SILENT) {
            return runCatching {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                true
            }.getOrDefault(false)
        }
        return changed
    }

    fun openInternetPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        if (!startSafe(intent)) {
            startSafe(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openBluetoothSettings() {
        startSafe(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun openDisplaySettings() {
        startSafe(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun openBatterySaverSettings() {
        if (!startSafe(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) {
            startSafe(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openAirplaneSettings() {
        startSafe(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun openSoundSettings() {
        startSafe(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun openSystemSettings() {
        startSafe(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun openSettingsAction(settingsAction: String) {
        val intent = Intent(settingsAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!startSafe(intent)) {
            openSystemSettings()
        }
    }

    fun openWebSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        val webSearchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, clean)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!startSafe(webSearchIntent)) {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=${Uri.encode(clean)}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startSafe(browserIntent)
        }
    }

    private fun startSafe(intent: Intent): Boolean = runCatching {
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
