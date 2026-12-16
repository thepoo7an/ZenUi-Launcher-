package com.zenui.launcher.model

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.serialization.Serializable

enum class ZenThemeStyle(val title: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("Auto")
}

enum class ZenAccentPalette(val title: String, val hexPreview: Long) {
    WALLPAPER_MONET("Monet Auto", 0xFF38BDF8),
    ZEN_BLUE("Zen Blue", 0xFF2979FF),
    GLACIER_CYAN("Glacier", 0xFF00B8D4),
    AURORA_IRIS("Aurora", 0xFF7C6CF6),
    EMERALD_MINT("Emerald", 0xFF10B981),
    ROG_CRIMSON("ROG Red", 0xFFFF3B5C),
    SYSTEM_DYNAMIC("Dynamic", 0xFF60A5FA)
}

enum class ZenIconShape(val title: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    TEARDROP("Teardrop")
}

enum class ZenIconPackStyle(val title: String) {
    ORIGINAL("Original"),
    TRANSLUCENT("Translucent"),
    FROSTED_TINT("Tinted Glass"),
    MONOCHROME("Monochrome")
}

enum class ZenStatusBarMode(val title: String) {
    ZENUI_CUSTOM("ZenUI 17"),
    SYSTEM("System"),
    HIDDEN("Clean")
}

enum class ZenClockStyle(val title: String) {
    STACKED_EDITORIAL("Android 17"),
    ZENUI_CARD("ZenUI Glass"),
    ANALOG_GLASS("Analog Glass")
}

enum class HomeDoubleTapAction(val title: String) {
    LOCK_SCREEN("Liquid Lock"),
    STANDBY_CLOCK("StandBy Desk"),
    SMART_SEARCH("Smart Search"),
    CONTROL_CENTER("Control Center"),
    OFF("Off")
}

data class FocusSessionState(
    val selectedMinutes: Int = 15,
    val remainingSeconds: Int = 15 * 60,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false
) {
    val totalSeconds: Int get() = selectedMinutes * 60
    val isActiveOrPaused: Boolean get() = isRunning || (remainingSeconds in 1 until totalSeconds)
}

enum class AsusSystemMode(val title: String, val subtitle: String) {
    DYNAMIC("Dynamic", "Balanced speed & battery"),
    HIGH_PERFORMANCE("Performance", "Maximum responsiveness"),
    DURABLE("Durable", "Extended daily endurance"),
    ULTRA_DURABLE("Ultra Durable", "Minimal background drain")
}

enum class ZenWallpaper(val title: String, val subtitle: String) {
    ASUS_HORIZON("ASUS Horizon", "Luminous flagship glass wave"),
    INK_MOUNTAIN("Sumi Peaks", "Misty obsidian mountain"),
    WASHI_BAMBOO("Washi Light", "Warm ivory bamboo paper"),
    SAND_GARDEN("Karesansui", "Twilight stone sand garden"),
    PURE_CANVAS("Pure Surface", "Clean minimal gradient")
}

enum class AppCategory(val title: String) {
    ALL("All"),
    COMMUNICATION("Social"),
    MEDIA("Media"),
    TOOLS("Tools"),
    GAMES("Games")
}

enum class EdgeToolSide(val title: String) {
    RIGHT("Right"),
    LEFT("Left")
}

enum class FingerprintGestureMode(val title: String, val subtitle: String) {
    OFF("Off", "Fingerprint swipe gestures disabled"),
    SCROLL_SCREEN("Scroll Screen", "Swipe sensor up/down to scroll pages & feeds"),
    LAUNCHER_CONTROLS("Quick Controls", "Swipe down for Control Center, up for Apps")
}

@Serializable
data class ZenFolderConfig(
    val id: String,
    val name: String,
    val packageNames: List<String> = emptyList()
)

data class ZenFolder(
    val id: String,
    val name: String,
    val apps: List<InstalledApp>
)

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val customLabel: String? = null,
    val category: AppCategory = AppCategory.TOOLS,
    val isPinned: Boolean = false,
    val isInDock: Boolean = false,
    val isInEdgeTool: Boolean = false,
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

sealed interface DesktopGridItem {
    val key: String

    data class FolderItem(val folder: ZenFolder) : DesktopGridItem {
        override val key: String get() = "folder_${folder.id}"
    }

    data class AppItem(val app: InstalledApp) : DesktopGridItem {
        override val key: String get() = "app_${app.packageName}"
    }
}

data class LauncherPreferences(
    val themeStyle: ZenThemeStyle = ZenThemeStyle.DARK,
    val accentPalette: ZenAccentPalette = ZenAccentPalette.WALLPAPER_MONET,
    val iconShape: ZenIconShape = ZenIconShape.SQUIRCLE,
    val iconPackStyle: ZenIconPackStyle = ZenIconPackStyle.ORIGINAL,
    val statusBarMode: ZenStatusBarMode = ZenStatusBarMode.ZENUI_CUSTOM,
    val clockStyle: ZenClockStyle = ZenClockStyle.STACKED_EDITORIAL,
    val doubleTapAction: HomeDoubleTapAction = HomeDoubleTapAction.LOCK_SCREEN,
    val showLockScreenOnLaunch: Boolean = true,
    val fingerprintGestureMode: FingerprintGestureMode = FingerprintGestureMode.SCROLL_SCREEN,
    val wallpaper: ZenWallpaper = ZenWallpaper.ASUS_HORIZON,
    val systemMode: AsusSystemMode = AsusSystemMode.DYNAMIC,
    val gridColumns: Int = 4,
    val drawerGridMode: Boolean = true,
    val use24HourClock: Boolean = false,
    val showAppIcons: Boolean = true,
    val monochromeIcons: Boolean = false,
    val edgeToolEnabled: Boolean = false,
    val edgeToolSide: EdgeToolSide = EdgeToolSide.RIGHT,
    val dailyIntention: String = "",
    val pinnedPackages: List<String> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val edgeToolPackages: List<String> = emptyList(),
    val folders: List<ZenFolderConfig> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val mindfulPackages: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val hasSeededDefaults: Boolean = false
)

data class ControlCenterState(
    val isWifiConnected: Boolean = false,
    val isMobileConnected: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val isAutoRotate: Boolean = true,
    val ringerMode: Int = 2,
    val isTorchOn: Boolean = false,
    val hasFlashUnit: Boolean = false,
    val mediaVolumeFraction: Float = 0.5f,
    val brightnessFraction: Float = 0.72f,
    val batteryPercentage: Int = 100,
    val isCharging: Boolean = false,
    val batteryTemperatureC: Float = 0f,
    val batteryVoltageV: Float = 0f,
    val batteryHealthLabel: String = "Good",
    val usedRamGb: Float = 0f,
    val totalRamGb: Float = 0f,
    val usedStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f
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
