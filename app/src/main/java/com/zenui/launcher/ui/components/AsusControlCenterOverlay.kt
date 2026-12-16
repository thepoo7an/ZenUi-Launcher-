package com.zenui.launcher.ui.components

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wifi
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private val IosBlue = Color(0xFF0A84FF)
private val IosGreen = Color(0xFF30D158)
private val IosOrange = Color(0xFFFF9F0A)
private val IosRed = Color(0xFFFF453A)
private val IosIndigo = Color(0xFF5E5CE6)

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
    var dismissDragY by remember { mutableFloatStateOf(0f) }

    val glassSurface = if (isDark) Color(0xFF1C2029).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.76f)
    val glassBorder = if (isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.65f)
    val tileOffBg = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                    )
                )
            )
            .zenTopBarPadding(preferences.statusBarMode)
            .navigationBarsPadding()
            .testTag("asus_control_center_overlay"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            // Top iOS Control Center Header (Time + Lock / Style / Settings / Close)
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

            Spacer(modifier = Modifier.height(14.dp))

            // iOS Signature Hero Bento: 2x2 Connectivity Squircle (Left) + Dual Vertical Sliders (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 2x2 iOS Connectivity Glass Block
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = glassSurface,
                    border = BorderStroke(0.75.dp, glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IosConnectivityOrb(
                                icon = Icons.Filled.AirplanemodeActive,
                                label = stringResource(R.string.cc_airplane),
                                active = state.isAirplaneMode,
                                activeColor = IosOrange,
                                inactiveBg = tileOffBg,
                                tag = "cc_toggle_airplane",
                                onClick = onOpenAirplane
                            )
                            IosConnectivityOrb(
                                icon = Icons.Filled.SignalCellularAlt,
                                label = stringResource(R.string.cc_mobile_connected),
                                active = state.isMobileConnected && !state.isAirplaneMode,
                                activeColor = IosGreen,
                                inactiveBg = tileOffBg,
                                tag = "cc_tile_cellular",
                                onClick = onOpenInternet
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IosConnectivityOrb(
                                icon = Icons.Filled.Wifi,
                                label = stringResource(R.string.cc_internet),
                                active = state.isWifiConnected,
                                activeColor = IosBlue,
                                inactiveBg = tileOffBg,
                                tag = "cc_tile_internet",
                                onClick = onOpenInternet
                            )
                            IosConnectivityOrb(
                                icon = Icons.Filled.Bluetooth,
                                label = stringResource(R.string.cc_bluetooth),
                                active = state.isBluetoothEnabled,
                                activeColor = IosBlue,
                                inactiveBg = tileOffBg,
                                tag = "cc_tile_bluetooth",
                                onClick = onOpenBluetooth
                            )
                        }
                    }
                }

                // Right Half: Authentic iOS Vertical Touch-Draggable Brightness & Volume Capsules
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosVerticalPillSlider(
                        value = state.brightnessFraction,
                        valueRange = 0.08f..1f,
                        icon = Icons.Outlined.Brightness6,
                        contentDesc = stringResource(R.string.cc_brightness),
                        trackColor = glassSurface,
                        borderColor = glassBorder,
                        tag = "cc_brightness_slider",
                        onValueChange = onBrightnessChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    IosVerticalPillSlider(
                        value = state.mediaVolumeFraction,
                        valueRange = 0f..1f,
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDesc = stringResource(R.string.cc_media_volume),
                        trackColor = glassSurface,
                        borderColor = glassBorder,
                        tag = "cc_volume_slider",
                        onValueChange = onVolumeChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // iOS Row 2: 4 Circular Liquid Glass Quick Toggles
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IosCircleControlTile(
                    icon = Icons.Filled.FlashlightOn,
                    label = stringResource(R.string.cc_flashlight),
                    active = state.isTorchOn,
                    activeColor = Color.White,
                    activeIconTint = IosOrange,
                    surfaceColor = glassSurface,
                    borderColor = glassBorder,
                    tag = "cc_toggle_flashlight",
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f)
                )
                IosCircleControlTile(
                    icon = soundIcon,
                    label = soundLabel,
                    active = state.ringerMode == AudioManager.RINGER_MODE_SILENT,
                    activeColor = IosRed,
                    activeIconTint = Color.White,
                    surfaceColor = glassSurface,
                    borderColor = glassBorder,
                    tag = "cc_toggle_sound",
                    onClick = onCycleRingerMode,
                    modifier = Modifier.weight(1f)
                )
                IosCircleControlTile(
                    icon = if (isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                    label = stringResource(if (isDark) R.string.cc_dark_ui else R.string.cc_light_ui),
                    active = isDark,
                    activeColor = IosIndigo,
                    activeIconTint = Color.White,
                    surfaceColor = glassSurface,
                    borderColor = glassBorder,
                    tag = "cc_toggle_dark_ui",
                    onClick = onToggleDarkLight,
                    modifier = Modifier.weight(1f)
                )
                IosCircleControlTile(
                    icon = Icons.Outlined.ScreenRotation,
                    label = stringResource(R.string.cc_auto_rotate),
                    active = !state.isAutoRotate,
                    activeColor = IosRed,
                    activeIconTint = Color.White,
                    surfaceColor = glassSurface,
                    borderColor = glassBorder,
                    tag = "cc_toggle_rotate",
                    onClick = onOpenDisplaySettings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // iOS Row 3: Focus Pill + Power Mode Pill + Battery Saver Orb
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Focus Capsule (Classic iOS Focus pill)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = glassSurface,
                    border = BorderStroke(0.75.dp, glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            onDismiss()
                            onOpenFocusMode()
                        }
                        .testTag("cc_toggle_focus")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(IosIndigo.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SelfImprovement,
                                contentDescription = stringResource(R.string.cc_focus),
                                tint = IosIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.cc_focus),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // System Performance Mode Capsule
                val perfActive = preferences.systemMode == AsusSystemMode.HIGH_PERFORMANCE
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (perfActive) MaterialTheme.colorScheme.primary else glassSurface,
                    border = if (!perfActive) BorderStroke(0.75.dp, glassBorder) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onCycleSystemMode)
                        .testTag("cc_toggle_power_mode")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (perfActive) Color.White.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = preferences.systemMode.title,
                                tint = if (perfActive) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = preferences.systemMode.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (perfActive) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Battery Saver Quick Circle
                val saverActive = preferences.systemMode == AsusSystemMode.ULTRA_DURABLE
                Surface(
                    shape = CircleShape,
                    color = if (saverActive) IosOrange else glassSurface,
                    border = if (!saverActive) BorderStroke(0.75.dp, glassBorder) else null,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenBatterySaver)
                        .testTag("cc_toggle_battery")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.BatterySaver,
                            contentDescription = stringResource(R.string.cc_battery_saver),
                            tint = if (saverActive) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Device Thermal, RAM & Boost Glass Pill
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = glassSurface,
                border = BorderStroke(0.75.dp, glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                                tint = if (state.batteryTemperatureC >= 36f) IosOrange else IosGreen,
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
                                tint = IosBlue,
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

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Glass Style Card (Accent + Icon Shape + Liquid Glass Pack)
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = glassSurface,
                border = BorderStroke(0.75.dp, glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.cc_quick_theme).uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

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
                                    .size(32.dp)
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

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ZenIconShape.entries.forEach { shapeOption ->
                            val selected = preferences.iconShape == shapeOption
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else tileOffBg,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else glassBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectIconShape(shapeOption) }
                                    .testTag("cc_icon_shape_${shapeOption.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(zenIconShape(shapeOption))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)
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
                                else tileOffBg,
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

            Spacer(modifier = Modifier.height(14.dp))

            // iOS Home Indicator Dismiss Bar (tap or swipe up to close without fighting content scroll)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { dismissDragY = 0f },
                            onDragEnd = {
                                if (dismissDragY < -48f) onDismiss()
                                dismissDragY = 0f
                            },
                            onVerticalDrag = { _, delta -> dismissDragY += delta }
                        )
                    }
                    .clickable(onClick = onDismiss)
                    .testTag("cc_drag_handle"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f))
                )
            }
        }
    }
}

@Composable
private fun IosConnectivityOrb(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    inactiveBg: Color,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else inactiveBg)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun IosVerticalPillSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    icon: ImageVector,
    contentDesc: String,
    trackColor: Color,
    borderColor: Color,
    tag: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableFloatStateOf(1f) }
    val normalized = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
        .coerceIn(0f, 1f)

    fun updateFromY(yPx: Float) {
        val ratio = (1f - (yPx / heightPx)).coerceIn(0f, 1f)
        val mapped = valueRange.start + ratio * (valueRange.endInclusive - valueRange.start)
        onValueChange(mapped)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(trackColor)
            .border(0.75.dp, borderColor, RoundedCornerShape(26.dp))
            .semantics { contentDescription = contentDesc }
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectTapGestures { offset -> updateFromY(offset.y) }
            }
            .pointerInput(valueRange) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    updateFromY(change.position.y)
                }
            }
            .testTag(tag),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Luminous white iOS fill rising from bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(normalized.coerceAtLeast(0.06f))
                .background(Color.White.copy(alpha = 0.92f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (normalized > 0.84f) Color.Black.copy(alpha = 0.72f)
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = if (normalized > 0.22f) Color(0xFF1C2029)
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun IosCircleControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    activeIconTint: Color,
    surfaceColor: Color,
    borderColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else surfaceColor)
                .border(
                    width = if (active) 0.dp else 0.75.dp,
                    color = if (active) Color.Transparent else borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeIconTint else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                tint = if (isCharging) IosGreen else MaterialTheme.colorScheme.primary,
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
