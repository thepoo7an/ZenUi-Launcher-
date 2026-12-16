package com.zenui.launcher.model

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.serialization.Serializable

enum class ZenThemeMode(val title: String, val subtitle: String) {
    OBSIDIAN("Obsidian Ink", "Deep slate & luminous jade"),
    WASHI("Morning Washi", "Warm ivory paper & deep moss"),
    CEDAR("Misty Cedar", "Forest pine & lantern gold"),
    DYNAMIC("System Dynamic", "Adapts to device wallpaper palette")
}

enum class ZenWallpaper(val title: String, val subtitle: String) {
    INK_MOUNTAIN("Sumi Mountain", "Misty obsidian ink peaks"),
    WASHI_BAMBOO("Washi Bamboo", "Soft sage on warm paper"),
    SAND_GARDEN("Karesansui", "Twilight raked stone garden"),
    PURE_CANVAS("Pure Canvas", "Zero-distraction solid backdrop")
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val customLabel: String? = null,
    val isPinned: Boolean = false,
    val isHidden: Boolean = false,
    val isMindful: Boolean = false,
    val icon: ImageBitmap? = null
) {
    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: originalLabel

    val sectionChar: Char
        get() {
            val first = displayLabel.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (first in 'A'..'Z') first else '#'
        }
}

data class LauncherPreferences(
    val themeMode: ZenThemeMode = ZenThemeMode.OBSIDIAN,
    val wallpaper: ZenWallpaper = ZenWallpaper.INK_MOUNTAIN,
    val use24HourClock: Boolean = false,
    val showAppIcons: Boolean = true,
    val monochromeIcons: Boolean = true,
    val centerAlignment: Boolean = false,
    val dailyIntention: String = "",
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val mindfulPackages: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val hasSeededDefaults: Boolean = false
)

data class BatteryStatus(
    val percentage: Int = 100,
    val isCharging: Boolean = false
)

sealed interface LauncherRoute {
    @Serializable
    data object Home : LauncherRoute

    @Serializable
    data object Drawer : LauncherRoute

    @Serializable
    data object Focus : LauncherRoute

    @Serializable
    data object Settings : LauncherRoute
}
