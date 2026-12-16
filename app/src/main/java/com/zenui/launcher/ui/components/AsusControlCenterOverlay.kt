package com.zenui.launcher.ui.components

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.AirplanemodeActive
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import com.zenui.launcher.model.AsusSystemMode
import com.zenui.launcher.model.ControlCenterState
import com.zenui.launcher.model.LauncherPreferences
import com.zenui.launcher.model.ZenAccentPalette
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.ui.theme.isZenDarkTheme
import com.zenui.launcher.ui.theme.zenIconShape
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AsusControlCenterOverlay(
    state: ControlCenterState,
    preferences: LauncherPreferences,
    isOptimizing: Boolean,
    onDismiss: () -> Unit,
    onQuickOptimize: () -> Unit,
    onOpenInternet: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onCycleRingerMode: () -> Unit,
    onCycleSystemMode: () -> Unit,
    onToggleDarkLight: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenBatterySaver: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenFocusMode: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSelectAccent: (ZenAccentPalette) -> Unit,
    onSelectIconShape: (ZenIconShape) -> Unit,
    onSelectIconPackStyle: (ZenIconPackStyle) -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenStyleStudio: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val isDark = isZenDarkTheme(preferences.themeStyle)
    var dragY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    )
                )
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragY = 0f },
                    onDragEnd = {
                        if (dragY < -100f) onDismiss()
                        dragY = 0f
                    },
                    onVerticalDrag = { _, delta -> dragY += delta }
                )
            }
            .zenTopBarPadding(preferences.statusBarMode)
            .navigationBarsPadding()
            .testTag("asus_control_center_overlay"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top ASUS ZenUI Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ControlCenterClockHeader(
                    use24HourClock = preferences.use24HourClock,
                    batteryPercentage = state.batteryPercentage,
                    isCharging = state.isCharging,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        onDismiss()
                        onOpenLockScreen()
                    },
                    modifier = Modifier.testTag("cc_lock_screen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.lock_action_button),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(
                    onClick = {
                        onDismiss()
                        onOpenStyleStudio()
                    },
                    modifier = Modifier.testTag("cc_style_studio_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.testTag("cc_system_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cc_open_system_settings),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cc_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ASUS Signature Dual Pill Tiles (Internet + Bluetooth)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val internetActive = state.isWifiConnected || state.isMobileConnected
                val internetSub = when {
                    state.isWifiConnected -> stringResource(R.string.cc_wifi_connected)
                    state.isMobileConnected -> stringResource(R.string.cc_mobile_connected)
                    else -> stringResource(R.string.cc_offline)
                }
                AsusWidePillTile(
                    icon = Icons.Filled.Wifi,
                    title = stringResource(R.string.cc_internet),
                    subtitle = internetSub,
                    active = internetActive,
                    tag = "cc_tile_internet",
                    onClick = onOpenInternet,
                    modifier = Modifier.weight(1f)
                )

                AsusWidePillTile(
                    icon = Icons.Filled.Bluetooth,
                    title = stringResource(R.string.cc_bluetooth),
                    subtitle = stringResource(
                        if (state.isBluetoothEnabled) R.string.cc_state_on else R.string.cc_state_off
                    ),
                    active = state.isBluetoothEnabled,
                    tag = "cc_tile_bluetooth",
                    onClick = onOpenBluetooth,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ASUS 4x2 Circular Quick Toggles Grid
            val soundIcon = when (state.ringerMode) {
                AudioManager.RINGER_MODE_VIBRATE -> Icons.Filled.Vibration
                AudioManager.RINGER_MODE_SILENT -> Icons.Filled.NotificationsOff
                else -> Icons.Filled.NotificationsActive
            }
            val soundLabel = when (state.ringerMode) {
                AudioManager.RINGER_MODE_VIBRATE -> stringResource(R.string.cc_sound_vibrate)
                AudioManager.RINGER_MODE_SILENT -> stringResource(R.string.cc_sound_silent)
                else -> stringResource(R.string.cc_sound_ring)
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AsusCircularToggleTile(
                            icon = Icons.Filled.FlashlightOn,
                            label = stringResource(R.string.cc_flashlight),
                            active = state.isTorchOn,
                            tag = "cc_toggle_flashlight",
                            onClick = onToggleFlashlight,
                            modifier = Modifier.weight(1f)
                        )
                        AsusCircularToggleTile(
                            icon = soundIcon,
                            label = soundLabel,
                            active = state.ringerMode != AudioManager.RINGER_MODE_SILENT,
                            tag = "cc_toggle_sound",
                            onClick = onCycleRingerMode,
                            modifier = Modifier.weight(1f)
                        )
                        AsusCircularToggleTile(
                            icon = Icons.Filled.Bolt,
                            label = preferences.systemMode.title,
                            active = preferences.systemMode == AsusSystemMode.HIGH_PERFORMANCE ||
                                preferences.systemMode == AsusSystemMode.DYNAMIC,
                            tag = "cc_toggle_power_mode",
                            onClick = onCycleSystemMode,
                            modifier = Modifier.weight(1f)
                        )
                        AsusCircularToggleTile(
                            icon = if (isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            label = stringResource(if (isDark) R.string.cc_dark_ui else R.string.cc_light_ui),
                            active = isDark,
                            tag = "cc_toggle_dark_ui",
                            onClick = onToggleDarkLight,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AsusCircularToggleTile(
                            icon = Icons.Outlined.ScreenRotation,
                            label = stringResource(R.string.cc_auto_rotate),
                            active = state.isAutoRotate,
                            tag = "cc_toggle_rotate",
                            onClick = onOpenDisplaySettings,
                            modifier = Modifier.weight(1f)
                        )
                        AsusCircularToggleTile(
                            icon = Icons.Outlined.BatterySaver,
                            label = stringResource(R.string.cc_battery_saver),
                            active = preferences.systemMode == AsusSystemMode.ULTRA_DURABLE,
                            tag = "cc_toggle_battery",
                            onClick = onOpenBatterySaver,
                            modifier = Modifier.weight(1f)
                        )
                        AsusCircularToggleTile(
                            icon = Icons.Outlined.AirplanemodeActive,
                            label = stringResource(R.string.cc_airplane),
                            active = state.isAirplaneMode,
                            tag = "cc_toggle_airplane",
                            onClick = onOpenAirplane,
                            modifier = Modifier.weight(1f)
                        )
                        AsusCircularToggleTile(
                            icon = Icons.Outlined.SelfImprovement,
                            label = stringResource(R.string.cc_focus),
                            active = false,
                            tag = "cc_toggle_focus",
                            onClick = {
                                onDismiss()
                                onOpenFocusMode()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ASUS Brightness & Media Volume Pill Sliders
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsusControlSliderRow(
                        icon = Icons.Outlined.Brightness6,
                        label = stringResource(R.string.cc_brightness),
                        value = state.brightnessFraction,
                        valueRange = 0.08f..1f,
                        tag = "cc_brightness_slider",
                        onValueChange = onBrightnessChange
                    )

                    AsusControlSliderRow(
                        icon = Icons.AutoMirrored.Outlined.VolumeUp,
                        label = stringResource(R.string.cc_media_volume),
                        value = state.mediaVolumeFraction,
                        valueRange = 0f..1f,
                        tag = "cc_volume_slider",
                        onValueChange = onVolumeChange
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ASUS Mobile Manager Mini Live Telemetry & Boost Strip
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Thermostat,
                                contentDescription = stringResource(R.string.glance_temp_label),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (state.batteryTemperatureC > 0f) {
                                    String.format(Locale.getDefault(), "%.1f°C", state.batteryTemperatureC)
                                } else {
                                    state.batteryHealthLabel
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Memory,
                                contentDescription = stringResource(R.string.glance_ram_label),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%.1f/%.1fG",
                                    state.usedRamGb,
                                    state.totalRamGb
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isOptimizing, onClick = onQuickOptimize)
                            .testTag("cc_quick_boost_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isOptimizing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = stringResource(
                                    if (isOptimizing) R.string.glance_boosting else R.string.glance_boost_button
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ASUS Quick System Style Bar (Live Accent + Icon Shape)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.cc_quick_theme).uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Accent Swatches Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZenAccentPalette.entries.take(5).forEach { palette ->
                            val selected = preferences.accentPalette == palette
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(palette.hexPreview))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onBackground
                                        else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectAccent(palette) }
                                    .testTag("cc_accent_${palette.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Icon Shape Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ZenIconShape.entries.forEach { shapeOption ->
                            val selected = preferences.iconShape == shapeOption
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectIconShape(shapeOption) }
                                    .testTag("cc_icon_shape_${shapeOption.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(zenIconShape(shapeOption))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            )
                                    )
                                    Text(
                                        text = shapeOption.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Icon Pack Style Quick Row (Original / Translucent / Tinted / Mono)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ZenIconPackStyle.entries.forEach { packStyle ->
                            val selected = preferences.iconPackStyle == packStyle
                            val shortTitle = when (packStyle) {
                                ZenIconPackStyle.ORIGINAL -> "Original"
                                ZenIconPackStyle.TRANSLUCENT -> "Glass"
                                ZenIconPackStyle.FROSTED_TINT -> "Tinted"
                                ZenIconPackStyle.MONOCHROME -> "Mono"
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onSelectIconPackStyle(packStyle) }
                                    .testTag("cc_icon_pack_${packStyle.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = shortTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Drag Handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .minimumInteractiveComponentSize()
                    .width(48.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                    .clickable(onClick = onDismiss)
                    .testTag("cc_drag_handle")
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AsusWidePillTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (active) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    val contentColor = if (active) MaterialTheme.colorScheme.onPrimary
    else MaterialTheme.colorScheme.onSurface
    val subColor = if (active) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
    else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = if (!active) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)) else null,
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AsusCircularToggleTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AsusControlSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    tag: String,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(tag)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${(value * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ControlCenterClockHeader(
    use24HourClock: Boolean,
    batteryPercentage: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            val nowMs = System.currentTimeMillis()
            currentMillis = nowMs
            val waitMs = 60_000L - (nowMs % 60_000L)
            delay(waitMs.coerceAtLeast(1_000L))
        }
    }

    val dateObj = remember(currentMillis) { Date(currentMillis) }
    val timePattern = if (use24HourClock) "HH:mm" else "h:mm a"
    val timeText = remember(currentMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(dateObj)
    }
    val dateText = remember(currentMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj)
    }

    Column(modifier = modifier) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "•",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = if (isCharging) Icons.Outlined.BatteryChargingFull
                else Icons.Outlined.BatteryStd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "$batteryPercentage%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

