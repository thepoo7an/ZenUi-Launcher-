package com.zenui.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zenui.launcher.model.AsusSystemMode
import com.zenui.launcher.model.EdgeToolSide
import com.zenui.launcher.model.FingerprintGestureMode
import com.zenui.launcher.model.HomeDoubleTapAction
import com.zenui.launcher.model.LauncherPreferences
import com.zenui.launcher.model.ZenAccentPalette
import com.zenui.launcher.model.ZenClockStyle
import com.zenui.launcher.model.ZenFolderConfig
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.model.ZenStatusBarMode
import com.zenui.launcher.model.ZenThemeStyle
import com.zenui.launcher.model.ZenWallpaper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.zenLauncherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "zenui_launcher_prefs"
)

class PreferencesRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_PACK_STYLE = stringPreferencesKey("icon_pack_style_v2")
        val STATUS_BAR_MODE = stringPreferencesKey("status_bar_mode")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
        val SHOW_LOCK_ON_LAUNCH = booleanPreferencesKey("show_lock_on_wake_v2")
        val FINGERPRINT_GESTURE_MODE = stringPreferencesKey("fingerprint_gesture_mode")
        val WALLPAPER = stringPreferencesKey("wallpaper_v2")
        val SYSTEM_MODE = stringPreferencesKey("system_mode")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val DRAWER_GRID_MODE = booleanPreferencesKey("drawer_grid_mode")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_APP_ICONS = booleanPreferencesKey("show_app_icons")
        val MONOCHROME_ICONS = booleanPreferencesKey("monochrome_icons")
        val EDGE_TOOL_ENABLED = booleanPreferencesKey("edge_tool_enabled_v2")
        val EDGE_TOOL_SIDE = stringPreferencesKey("edge_tool_side")
        val DAILY_INTENTION = stringPreferencesKey("daily_intention")
        val PINNED_PACKAGES_JSON = stringPreferencesKey("pinned_packages_v2_json")
        val DOCK_PACKAGES_JSON = stringPreferencesKey("dock_packages_json")
        val EDGE_TOOL_PACKAGES_JSON = stringPreferencesKey("edge_tool_packages_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_v1_json")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val MINDFUL_PACKAGES = stringSetPreferencesKey("mindful_packages")
        val CUSTOM_LABELS_JSON = stringPreferencesKey("custom_labels_json")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults_v3")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.zenLauncherDataStore.data.map { prefs ->
        val themeStyle = prefs[Keys.THEME_STYLE]?.let {
            runCatching { ZenThemeStyle.valueOf(it) }.getOrNull()
        } ?: ZenThemeStyle.DARK

        val accentPalette = prefs[Keys.ACCENT_PALETTE]?.let {
            runCatching { ZenAccentPalette.valueOf(it) }.getOrNull()
        } ?: ZenAccentPalette.WALLPAPER_MONET

        val iconShape = prefs[Keys.ICON_SHAPE]?.let {
            runCatching { ZenIconShape.valueOf(it) }.getOrNull()
        } ?: ZenIconShape.SQUIRCLE

        val legacyMono = prefs[Keys.MONOCHROME_ICONS] ?: false
        val iconPackStyle = prefs[Keys.ICON_PACK_STYLE]?.let {
            runCatching { ZenIconPackStyle.valueOf(it) }.getOrNull()
        } ?: if (legacyMono) ZenIconPackStyle.MONOCHROME else ZenIconPackStyle.ORIGINAL

        val statusBarMode = prefs[Keys.STATUS_BAR_MODE]?.let {
            runCatching { ZenStatusBarMode.valueOf(it) }.getOrNull()
        } ?: ZenStatusBarMode.ZENUI_CUSTOM

        val clockStyle = prefs[Keys.CLOCK_STYLE]?.let {
            runCatching { ZenClockStyle.valueOf(it) }.getOrNull()
        } ?: ZenClockStyle.STACKED_EDITORIAL

        val doubleTapAction = prefs[Keys.DOUBLE_TAP_ACTION]?.let {
            runCatching { HomeDoubleTapAction.valueOf(it) }.getOrNull()
        } ?: HomeDoubleTapAction.LOCK_SCREEN

        val fingerprintGestureMode = prefs[Keys.FINGERPRINT_GESTURE_MODE]?.let {
            runCatching { FingerprintGestureMode.valueOf(it) }.getOrNull()
        } ?: FingerprintGestureMode.SCROLL_SCREEN

        val wallpaper = prefs[Keys.WALLPAPER]?.let {
            runCatching { ZenWallpaper.valueOf(it) }.getOrNull()
        } ?: ZenWallpaper.ASUS_HORIZON

        val systemMode = prefs[Keys.SYSTEM_MODE]?.let {
            runCatching { AsusSystemMode.valueOf(it) }.getOrNull()
        } ?: AsusSystemMode.DYNAMIC

        val edgeSide = prefs[Keys.EDGE_TOOL_SIDE]?.let {
            runCatching { EdgeToolSide.valueOf(it) }.getOrNull()
        } ?: EdgeToolSide.RIGHT

        val pinnedPackages: List<String> = prefs[Keys.PINNED_PACKAGES_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<List<String>>(encoded) }.getOrNull()
        } ?: emptyList()

        val dockPackages: List<String> = prefs[Keys.DOCK_PACKAGES_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<List<String>>(encoded) }.getOrNull()
        } ?: emptyList()

        val edgePackages: List<String> = prefs[Keys.EDGE_TOOL_PACKAGES_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<List<String>>(encoded) }.getOrNull()
        } ?: emptyList()

        val folders: List<ZenFolderConfig> = prefs[Keys.FOLDERS_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<List<ZenFolderConfig>>(encoded) }.getOrNull()
        } ?: emptyList()

        val customLabels: Map<String, String> = prefs[Keys.CUSTOM_LABELS_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<Map<String, String>>(encoded) }.getOrNull()
        } ?: emptyMap()

        LauncherPreferences(
            themeStyle = themeStyle,
            accentPalette = accentPalette,
            iconShape = iconShape,
            iconPackStyle = iconPackStyle,
            statusBarMode = statusBarMode,
            clockStyle = clockStyle,
            doubleTapAction = doubleTapAction,
            showLockScreenOnLaunch = prefs[Keys.SHOW_LOCK_ON_LAUNCH] ?: true,
            fingerprintGestureMode = fingerprintGestureMode,
            wallpaper = wallpaper,
            systemMode = systemMode,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
            drawerGridMode = prefs[Keys.DRAWER_GRID_MODE] ?: true,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            showAppIcons = prefs[Keys.SHOW_APP_ICONS] ?: true,
            monochromeIcons = iconPackStyle == ZenIconPackStyle.MONOCHROME,
            edgeToolEnabled = prefs[Keys.EDGE_TOOL_ENABLED] ?: false,
            edgeToolSide = edgeSide,
            dailyIntention = prefs[Keys.DAILY_INTENTION] ?: "",
            pinnedPackages = pinnedPackages,
            dockPackages = dockPackages,
            edgeToolPackages = edgePackages,
            folders = folders,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            mindfulPackages = prefs[Keys.MINDFUL_PACKAGES] ?: emptySet(),
            customLabels = customLabels,
            hasSeededDefaults = prefs[Keys.HAS_SEEDED_DEFAULTS] ?: false
        )
    }

    suspend fun setThemeStyle(style: ZenThemeStyle) {
        context.zenLauncherDataStore.edit { it[Keys.THEME_STYLE] = style.name }
    }

    suspend fun setAccentPalette(palette: ZenAccentPalette) {
        context.zenLauncherDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun setIconShape(shape: ZenIconShape) {
        context.zenLauncherDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun setIconPackStyle(style: ZenIconPackStyle) {
        context.zenLauncherDataStore.edit {
            it[Keys.ICON_PACK_STYLE] = style.name
            it[Keys.MONOCHROME_ICONS] = (style == ZenIconPackStyle.MONOCHROME)
        }
    }

    suspend fun setStatusBarMode(mode: ZenStatusBarMode) {
        context.zenLauncherDataStore.edit { it[Keys.STATUS_BAR_MODE] = mode.name }
    }

    suspend fun setClockStyle(style: ZenClockStyle) {
        context.zenLauncherDataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun setDoubleTapAction(action: HomeDoubleTapAction) {
        context.zenLauncherDataStore.edit { it[Keys.DOUBLE_TAP_ACTION] = action.name }
    }

    suspend fun setShowLockScreenOnLaunch(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.SHOW_LOCK_ON_LAUNCH] = enabled }
    }

    suspend fun setFingerprintGestureMode(mode: FingerprintGestureMode) {
        context.zenLauncherDataStore.edit { it[Keys.FINGERPRINT_GESTURE_MODE] = mode.name }
    }

    suspend fun setWallpaper(wallpaper: ZenWallpaper) {
        context.zenLauncherDataStore.edit { it[Keys.WALLPAPER] = wallpaper.name }
    }

    suspend fun setSystemMode(mode: AsusSystemMode) {
        context.zenLauncherDataStore.edit { it[Keys.SYSTEM_MODE] = mode.name }
    }

    suspend fun setGridColumns(columns: Int) {
        context.zenLauncherDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setDrawerGridMode(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.DRAWER_GRID_MODE] = enabled }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = enabled }
    }

    suspend fun setMonochromeIcons(enabled: Boolean) {
        context.zenLauncherDataStore.edit {
            it[Keys.MONOCHROME_ICONS] = enabled
            it[Keys.ICON_PACK_STYLE] = if (enabled) ZenIconPackStyle.MONOCHROME.name else ZenIconPackStyle.ORIGINAL.name
        }
    }

    suspend fun setEdgeToolEnabled(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.EDGE_TOOL_ENABLED] = enabled }
    }

    suspend fun setEdgeToolSide(side: EdgeToolSide) {
        context.zenLauncherDataStore.edit { it[Keys.EDGE_TOOL_SIDE] = side.name }
    }

    suspend fun setDailyIntention(intention: String) {
        context.zenLauncherDataStore.edit { it[Keys.DAILY_INTENTION] = intention.trim() }
    }

    suspend fun seedInitialLayout(
        desktopPackages: List<String>,
        dockPackages: List<String>,
        edgePackages: List<String>,
        initialFolders: List<ZenFolderConfig>
    ) {
        context.zenLauncherDataStore.edit { prefs ->
            if (prefs[Keys.HAS_SEEDED_DEFAULTS] != true) {
                if (prefs[Keys.PINNED_PACKAGES_JSON].isNullOrEmpty()) {
                    prefs[Keys.PINNED_PACKAGES_JSON] = json.encodeToString(desktopPackages)
                }
                if (prefs[Keys.DOCK_PACKAGES_JSON].isNullOrEmpty()) {
                    prefs[Keys.DOCK_PACKAGES_JSON] = json.encodeToString(dockPackages)
                }
                if (prefs[Keys.EDGE_TOOL_PACKAGES_JSON].isNullOrEmpty()) {
                    prefs[Keys.EDGE_TOOL_PACKAGES_JSON] = json.encodeToString(edgePackages)
                }
                if (prefs[Keys.FOLDERS_JSON].isNullOrEmpty() && initialFolders.isNotEmpty()) {
                    prefs[Keys.FOLDERS_JSON] = json.encodeToString(initialFolders)
                }
                prefs[Keys.HAS_SEEDED_DEFAULTS] = true
            }
        }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.PINNED_PACKAGES_JSON]).toMutableList()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            prefs[Keys.PINNED_PACKAGES_JSON] = json.encodeToString(current)
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }

    suspend fun toggleDockPackage(packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.DOCK_PACKAGES_JSON]).toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                if (current.size >= 4) current.removeAt(current.lastIndex)
                current.add(packageName)
            }
            prefs[Keys.DOCK_PACKAGES_JSON] = json.encodeToString(current)
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }

    suspend fun toggleEdgeToolPackage(packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.EDGE_TOOL_PACKAGES_JSON]).toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                if (current.size >= 6) current.removeAt(current.lastIndex)
                current.add(packageName)
            }
            prefs[Keys.EDGE_TOOL_PACKAGES_JSON] = json.encodeToString(current)
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }

    suspend fun createFolder(name: String, initialPackage: String? = null): String {
        val cleanName = name.trim().ifEmpty { "Folder" }
        val newId = UUID.randomUUID().toString()
        context.zenLauncherDataStore.edit { prefs ->
            val folders = decodeFolders(prefs[Keys.FOLDERS_JSON]).toMutableList()
            val pkgs = if (initialPackage != null) listOf(initialPackage) else emptyList()
            folders.add(ZenFolderConfig(id = newId, name = cleanName, packageNames = pkgs))
            prefs[Keys.FOLDERS_JSON] = json.encodeToString(folders)
        }
        return newId
    }

    suspend fun renameFolder(folderId: String, newName: String) {
        val cleanName = newName.trim().ifEmpty { return }
        context.zenLauncherDataStore.edit { prefs ->
            val updated = decodeFolders(prefs[Keys.FOLDERS_JSON]).map { folder ->
                if (folder.id == folderId) folder.copy(name = cleanName) else folder
            }
            prefs[Keys.FOLDERS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun deleteFolder(folderId: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val updated = decodeFolders(prefs[Keys.FOLDERS_JSON]).filterNot { it.id == folderId }
            prefs[Keys.FOLDERS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun toggleAppInFolder(folderId: String, packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val updated = decodeFolders(prefs[Keys.FOLDERS_JSON]).map { folder ->
                if (folder.id != folderId) {
                    folder
                } else {
                    val list = folder.packageNames.toMutableList()
                    if (list.contains(packageName)) list.remove(packageName) else list.add(packageName)
                    folder.copy(packageNames = list)
                }
            }
            prefs[Keys.FOLDERS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
            if (hidden) {
                current.add(packageName)
                prefs[Keys.PINNED_PACKAGES_JSON] = json.encodeToString(
                    decodeList(prefs[Keys.PINNED_PACKAGES_JSON]).filterNot { it == packageName }
                )
                prefs[Keys.DOCK_PACKAGES_JSON] = json.encodeToString(
                    decodeList(prefs[Keys.DOCK_PACKAGES_JSON]).filterNot { it == packageName }
                )
                prefs[Keys.EDGE_TOOL_PACKAGES_JSON] = json.encodeToString(
                    decodeList(prefs[Keys.EDGE_TOOL_PACKAGES_JSON]).filterNot { it == packageName }
                )
            } else {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun toggleMindfulPackage(packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = (prefs[Keys.MINDFUL_PACKAGES] ?: emptySet()).toMutableSet()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            prefs[Keys.MINDFUL_PACKAGES] = current
        }
    }

    suspend fun setCustomLabel(packageName: String, customLabel: String?) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_LABELS_JSON]?.let {
                runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull()
            }?.toMutableMap() ?: mutableMapOf()

            val sanitized = customLabel?.trim()
            if (sanitized.isNullOrEmpty()) current.remove(packageName) else current[packageName] = sanitized
            prefs[Keys.CUSTOM_LABELS_JSON] = json.encodeToString(current)
        }
    }

    private fun decodeList(encoded: String?): List<String> =
        encoded?.let { runCatching { json.decodeFromString<List<String>>(it) }.getOrNull() } ?: emptyList()

    private fun decodeFolders(encoded: String?): List<ZenFolderConfig> =
        encoded?.let { runCatching { json.decodeFromString<List<ZenFolderConfig>>(it) }.getOrNull() } ?: emptyList()
}
