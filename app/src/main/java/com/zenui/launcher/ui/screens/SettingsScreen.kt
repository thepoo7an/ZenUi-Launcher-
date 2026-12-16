package com.zenui.launcher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenui.launcher.R
import com.zenui.launcher.model.EdgeToolSide
import com.zenui.launcher.model.FingerprintGestureMode
import com.zenui.launcher.model.HomeDoubleTapAction
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.ZenAccentPalette
import com.zenui.launcher.model.ZenClockStyle
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.model.ZenStatusBarMode
import com.zenui.launcher.model.ZenThemeStyle
import com.zenui.launcher.model.ZenWallpaper
import com.zenui.launcher.service.ZenFingerprintGestureService
import com.zenui.launcher.ui.LauncherUiState
import com.zenui.launcher.ui.components.rememberWallpaperBitmap
import com.zenui.launcher.ui.components.wallpaperDrawableRes
import com.zenui.launcher.ui.components.zenTopBarPadding
import com.zenui.launcher.ui.theme.zenIconShape

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onSelectThemeStyle: (ZenThemeStyle) -> Unit,
    onSelectAccent: (ZenAccentPalette) -> Unit,
    onSelectIconShape: (ZenIconShape) -> Unit,
    onSelectIconPackStyle: (ZenIconPackStyle) -> Unit,
    onSelectStatusBarMode: (ZenStatusBarMode) -> Unit,
    onSelectClockStyle: (ZenClockStyle) -> Unit,
    onSelectDoubleTapAction: (HomeDoubleTapAction) -> Unit,
    onToggleLockOnLaunch: (Boolean) -> Unit,
    onSelectFingerprintMode: (FingerprintGestureMode) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onSelectWallpaper: (ZenWallpaper) -> Unit,
    onToggleEdgeTool: (Boolean) -> Unit,
    onSelectEdgeToolSide: (EdgeToolSide) -> Unit,
    onToggleCompactGrid: (Boolean) -> Unit,
    onToggleDrawerGrid: (Boolean) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onRemoveMindfulApp: (String) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    onRefreshApps: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val isFpServiceConnected by ZenFingerprintGestureService.isServiceConnected.collectAsStateWithLifecycle()
    val isFpHardwareAvailable by ZenFingerprintGestureService.isHardwareGestureAvailable.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .zenTopBarPadding(prefs.statusBarMode)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 36.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Section 1: ASUS System Appearance
            SectionTitle(text = stringResource(R.string.settings_section_appearance))

            Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                ZenThemeStyle.entries.forEachIndexed { idx, style ->
                    SegmentedButton(
                        selected = prefs.themeStyle == style,
                        onClick = { onSelectThemeStyle(style) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = ZenThemeStyle.entries.size
                        ),
                        modifier = Modifier.testTag("theme_style_${style.name.lowercase()}")
                    ) {
                        Text(style.title)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.settings_accent_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ZenAccentPalette.entries) { palette ->
                    AccentPaletteChip(
                        palette = palette,
                        selected = prefs.accentPalette == palette,
                        onClick = { onSelectAccent(palette) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.settings_icon_shape_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZenIconShape.entries.forEach { shapeOption ->
                    val selected = prefs.iconShape == shapeOption
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectIconShape(shapeOption) }
                            .testTag("setting_icon_shape_${shapeOption.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(zenIconShape(shapeOption))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                            )
                            Text(
                                text = shapeOption.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Icon Pack Style Selector (Original / Translucent / Tinted Glass / Monochrome)
            Text(
                text = stringResource(R.string.settings_icon_pack_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZenIconPackStyle.entries.forEach { packStyle ->
                    val selected = prefs.iconPackStyle == packStyle
                    val previewShape = zenIconShape(prefs.iconShape)
                    val primaryColor = MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) primaryColor
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectIconPackStyle(packStyle) }
                            .testTag("setting_icon_pack_${packStyle.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val swatchModifier = when (packStyle) {
                                ZenIconPackStyle.ORIGINAL -> Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF38BDF8), Color(0xFF6366F1))
                                        )
                                    )
                                ZenIconPackStyle.TRANSLUCENT -> Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.42f),
                                                Color.White.copy(alpha = 0.12f)
                                            )
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.72f), previewShape)
                                ZenIconPackStyle.FROSTED_TINT -> Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                primaryColor.copy(alpha = 0.50f),
                                                primaryColor.copy(alpha = 0.18f)
                                            )
                                        )
                                    )
                                    .border(1.dp, primaryColor.copy(alpha = 0.75f), previewShape)
                                ZenIconPackStyle.MONOCHROME -> Modifier
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(previewShape)
                                    .then(swatchModifier)
                            )
                            Text(
                                text = packStyle.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) primaryColor
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ASUS ZenUI 15 Custom Status Bar Selector
            Text(
                text = stringResource(R.string.settings_status_bar_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
            Text(
                text = stringResource(R.string.settings_status_bar_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                ZenStatusBarMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = prefs.statusBarMode == mode,
                        onClick = { onSelectStatusBarMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = ZenStatusBarMode.entries.size
                        ),
                        modifier = Modifier.testTag("setting_status_bar_${mode.name.lowercase()}")
                    ) {
                        Text(mode.title)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Home Clock Style Selector (Android 17 / ZenUI Glass / Analog Glass)
            Text(
                text = stringResource(R.string.settings_clock_style_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                ZenClockStyle.entries.forEachIndexed { idx, clockOpt ->
                    SegmentedButton(
                        selected = prefs.clockStyle == clockOpt,
                        onClick = { onSelectClockStyle(clockOpt) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = ZenClockStyle.entries.size
                        ),
                        modifier = Modifier.testTag("setting_clock_style_${clockOpt.name.lowercase()}")
                    ) {
                        Text(clockOpt.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Home Double-Tap Gesture Selector
            Text(
                text = stringResource(R.string.settings_double_tap_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HomeDoubleTapAction.entries) { action ->
                    val selected = prefs.doubleTapAction == action
                    Surface(
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectDoubleTapAction(action) }
                            .testTag("setting_double_tap_${action.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.settings_wallpaper_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ZenWallpaper.entries) { wallpaper ->
                    WallpaperPreviewCard(
                        wallpaper = wallpaper,
                        selected = prefs.wallpaper == wallpaper,
                        onClick = { onSelectWallpaper(wallpaper) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Desktop & Drawer
            SectionTitle(text = stringResource(R.string.settings_section_layout))

            SettingsCard {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_edge_tool),
                    subtitle = stringResource(R.string.settings_edge_tool_desc),
                    checked = prefs.edgeToolEnabled,
                    tag = "setting_edge_tool_switch",
                    onCheckedChange = onToggleEdgeTool
                )
                if (prefs.edgeToolEnabled) {
                    SettingsRowDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_edge_tool_side),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SingleChoiceSegmentedButtonRow {
                            com.zenui.launcher.model.EdgeToolSide.entries.forEachIndexed { idx, sideOption ->
                                SegmentedButton(
                                    selected = prefs.edgeToolSide == sideOption,
                                    onClick = { onSelectEdgeToolSide(sideOption) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = com.zenui.launcher.model.EdgeToolSide.entries.size
                                    ),
                                    modifier = Modifier.testTag("setting_edge_side_${sideOption.name.lowercase()}")
                                ) {
                                    Text(sideOption.title)
                                }
                            }
                        }
                    }
                }
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_grid_columns),
                    subtitle = stringResource(R.string.settings_grid_columns_desc),
                    checked = prefs.gridColumns == 5,
                    tag = "setting_grid_columns_switch",
                    onCheckedChange = onToggleCompactGrid
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_drawer_grid),
                    subtitle = stringResource(R.string.settings_drawer_grid_desc),
                    checked = prefs.drawerGridMode,
                    tag = "setting_drawer_grid_switch",
                    onCheckedChange = onToggleDrawerGrid
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_clock_24h),
                    subtitle = stringResource(R.string.settings_clock_24h_desc),
                    checked = prefs.use24HourClock,
                    tag = "setting_24h_switch",
                    onCheckedChange = onToggle24HourClock
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_lock_on_launch),
                    subtitle = stringResource(R.string.settings_lock_on_launch_desc),
                    checked = prefs.showLockScreenOnLaunch,
                    tag = "setting_lock_on_launch_switch",
                    onCheckedChange = onToggleLockOnLaunch
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 3: Mindfulness & Hidden Apps
            SectionTitle(text = stringResource(R.string.settings_section_mindfulness))

            SettingsCard {
                ManagedAppsListBlock(
                    header = stringResource(R.string.settings_mindful_apps, uiState.mindfulApps.size),
                    emptyText = stringResource(R.string.settings_mindful_apps_empty),
                    apps = uiState.mindfulApps,
                    actionLabel = stringResource(R.string.settings_remove),
                    onAction = onRemoveMindfulApp
                )
                SettingsRowDivider()
                ManagedAppsListBlock(
                    header = stringResource(R.string.settings_hidden_apps, uiState.hiddenApps.size),
                    emptyText = stringResource(R.string.settings_hidden_apps_empty),
                    apps = uiState.hiddenApps,
                    actionLabel = stringResource(R.string.settings_unhide),
                    onAction = onUnhideApp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 3.5: Fingerprint Sensor Gestures (Android 8+ Samsung/Pixel style swipe scroll)
            SectionTitle(text = stringResource(R.string.settings_section_fingerprint))

            Text(
                text = stringResource(R.string.settings_fingerprint_mode_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                FingerprintGestureMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = prefs.fingerprintGestureMode == mode,
                        onClick = { onSelectFingerprintMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = FingerprintGestureMode.entries.size
                        ),
                        modifier = Modifier.testTag("setting_fp_mode_${mode.name.lowercase()}")
                    ) {
                        Text(mode.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SettingsCard {
                val serviceSubtitle = if (isFpServiceConnected) {
                    val hwNote = when (isFpHardwareAvailable) {
                        true -> stringResource(R.string.settings_fingerprint_hw_supported)
                        false -> stringResource(R.string.settings_fingerprint_hw_unsupported)
                        null -> stringResource(R.string.settings_fingerprint_service_active)
                    }
                    "${stringResource(R.string.settings_fingerprint_service_active)} • $hwNote"
                } else {
                    stringResource(R.string.settings_fingerprint_service_inactive)
                }

                SettingsActionRow(
                    icon = Icons.Outlined.Fingerprint,
                    title = stringResource(R.string.settings_fingerprint_enable_service),
                    subtitle = serviceSubtitle,
                    tag = "setting_fingerprint_accessibility_row",
                    onClick = onOpenAccessibilitySettings
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 4: Android System Integration
            SectionTitle(text = stringResource(R.string.settings_section_system))

            SettingsCard {
                SettingsActionRow(
                    icon = Icons.Outlined.Home,
                    title = stringResource(R.string.settings_set_default_launcher),
                    subtitle = stringResource(R.string.settings_set_default_launcher_desc),
                    tag = "setting_default_launcher_row",
                    onClick = onSetDefaultLauncher
                )
                SettingsRowDivider()
                SettingsActionRow(
                    icon = Icons.Outlined.Settings,
                    title = stringResource(R.string.settings_open_android_settings),
                    subtitle = stringResource(R.string.settings_open_android_settings_desc),
                    tag = "setting_android_settings_row",
                    onClick = onOpenAndroidSettings
                )
                SettingsRowDivider()
                SettingsActionRow(
                    icon = Icons.Outlined.Refresh,
                    title = stringResource(R.string.settings_refresh_apps),
                    subtitle = stringResource(R.string.settings_refresh_apps_desc),
                    tag = "setting_refresh_apps_row",
                    onClick = onRefreshApps
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Transparent Android Platform Note
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.settings_android_scope_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 18.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    )
}

@Composable
private fun AccentPaletteChip(
    palette: ZenAccentPalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
        ),
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("setting_accent_${palette.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(palette.hexPreview))
            )
            Text(
                text = palette.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun WallpaperPreviewCard(
    wallpaper: ZenWallpaper,
    selected: Boolean,
    onClick: () -> Unit
) {
    val drawableRes = wallpaperDrawableRes(wallpaper)
    val borderColor = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Column(
        modifier = Modifier
            .width(114.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${wallpaper.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(18.dp)
                )
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopEnd
        ) {
            val thumbBitmap = rememberWallpaperBitmap(wallpaper = wallpaper, thumbnail = true)
            if (drawableRes != null && thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap,
                    contentDescription = wallpaper.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = wallpaper.title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun ManagedAppsListBlock(
    header: String,
    emptyText: String,
    apps: List<InstalledApp>,
    actionLabel: String,
    onAction: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = header,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (apps.isEmpty()) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            apps.forEach { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.displayLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { onAction(app.packageName) },
                        modifier = Modifier.testTag("manage_app_action_${app.packageName}")
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
