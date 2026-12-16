package com.zenui.launcher.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.ZenThemeMode
import com.zenui.launcher.model.ZenWallpaper
import com.zenui.launcher.ui.LauncherUiState
import com.zenui.launcher.ui.components.wallpaperDrawableRes
import com.zenui.launcher.ui.theme.CedarBg
import com.zenui.launcher.ui.theme.CedarCeladon
import com.zenui.launcher.ui.theme.ObsidianBg
import com.zenui.launcher.ui.theme.ObsidianJade
import com.zenui.launcher.ui.theme.WashiBg
import com.zenui.launcher.ui.theme.WashiMoss

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onSelectTheme: (ZenThemeMode) -> Unit,
    onSelectWallpaper: (ZenWallpaper) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowIcons: (Boolean) -> Unit,
    onToggleMonochromeIcons: (Boolean) -> Unit,
    onToggleCenterAlignment: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onRemoveMindfulApp: (String) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onRefreshApps: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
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
            // Header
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

            // Section 1: Atmosphere & Theme
            SectionTitle(text = stringResource(R.string.settings_section_appearance))

            Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ZenThemeMode.entries) { mode ->
                    ThemeSwatchCard(
                        mode = mode,
                        selected = prefs.themeMode == mode,
                        onClick = { onSelectTheme(mode) }
                    )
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
                contentPadding = PaddingValues(horizontal = 24.dp),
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

            // Section 2: Home Screen Layout
            SectionTitle(text = stringResource(R.string.settings_section_layout))

            SettingsCard {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_clock_24h),
                    subtitle = stringResource(R.string.settings_clock_24h_desc),
                    checked = prefs.use24HourClock,
                    tag = "setting_24h_switch",
                    onCheckedChange = onToggle24HourClock
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_show_icons),
                    subtitle = stringResource(R.string.settings_show_icons_desc),
                    checked = prefs.showAppIcons,
                    tag = "setting_show_icons_switch",
                    onCheckedChange = onToggleShowIcons
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_monochrome_icons),
                    subtitle = stringResource(R.string.settings_monochrome_icons_desc),
                    checked = prefs.monochromeIcons,
                    enabled = prefs.showAppIcons,
                    tag = "setting_monochrome_switch",
                    onCheckedChange = onToggleMonochromeIcons
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_center_alignment),
                    subtitle = stringResource(R.string.settings_center_alignment_desc),
                    checked = prefs.centerAlignment,
                    tag = "setting_center_alignment_switch",
                    onCheckedChange = onToggleCenterAlignment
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

            // Section 4: System Launcher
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
                    icon = Icons.Outlined.Refresh,
                    title = stringResource(R.string.settings_refresh_apps),
                    subtitle = stringResource(R.string.settings_refresh_apps_desc),
                    tag = "setting_refresh_apps_row",
                    onClick = onRefreshApps
                )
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
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
        ),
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
private fun ThemeSwatchCard(
    mode: ZenThemeMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    val (bgSwatch, accentSwatch) = when (mode) {
        ZenThemeMode.OBSIDIAN -> ObsidianBg to ObsidianJade
        ZenThemeMode.WASHI -> WashiBg to WashiMoss
        ZenThemeMode.CEDAR -> CedarBg to CedarCeladon
        ZenThemeMode.DYNAMIC -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.primary
    }

    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        modifier = Modifier
            .width(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${mode.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(bgSwatch)
                            .border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accentSwatch)
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = mode.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Column(
        modifier = Modifier
            .width(114.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${wallpaper.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopEnd
        ) {
            if (drawableRes != null) {
                Image(
                    painter = painterResource(id = drawableRes),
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
