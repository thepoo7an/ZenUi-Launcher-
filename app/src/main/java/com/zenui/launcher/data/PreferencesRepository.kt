package com.zenui.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zenui.launcher.model.LauncherPreferences
import com.zenui.launcher.model.ZenThemeMode
import com.zenui.launcher.model.ZenWallpaper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.zenLauncherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "zenui_launcher_prefs"
)

class PreferencesRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_APP_ICONS = booleanPreferencesKey("show_app_icons")
        val MONOCHROME_ICONS = booleanPreferencesKey("monochrome_icons")
        val CENTER_ALIGNMENT = booleanPreferencesKey("center_alignment")
        val DAILY_INTENTION = stringPreferencesKey("daily_intention")
        val PINNED_PACKAGES_JSON = stringPreferencesKey("pinned_packages_json")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val MINDFUL_PACKAGES = stringSetPreferencesKey("mindful_packages")
        val CUSTOM_LABELS_JSON = stringPreferencesKey("custom_labels_json")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.zenLauncherDataStore.data.map { prefs ->
        val themeMode = prefs[Keys.THEME_MODE]?.let {
            runCatching { ZenThemeMode.valueOf(it) }.getOrNull()
        } ?: ZenThemeMode.OBSIDIAN

        val wallpaper = prefs[Keys.WALLPAPER]?.let {
            runCatching { ZenWallpaper.valueOf(it) }.getOrNull()
        } ?: ZenWallpaper.INK_MOUNTAIN

        val pinnedPackages: List<String> = prefs[Keys.PINNED_PACKAGES_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<List<String>>(encoded) }.getOrNull()
        } ?: emptyList()

        val customLabels: Map<String, String> = prefs[Keys.CUSTOM_LABELS_JSON]?.let { encoded ->
            runCatching { json.decodeFromString<Map<String, String>>(encoded) }.getOrNull()
        } ?: emptyMap()

        LauncherPreferences(
            themeMode = themeMode,
            wallpaper = wallpaper,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            showAppIcons = prefs[Keys.SHOW_APP_ICONS] ?: true,
            monochromeIcons = prefs[Keys.MONOCHROME_ICONS] ?: true,
            centerAlignment = prefs[Keys.CENTER_ALIGNMENT] ?: false,
            dailyIntention = prefs[Keys.DAILY_INTENTION] ?: "",
            pinnedPackages = pinnedPackages,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            mindfulPackages = prefs[Keys.MINDFUL_PACKAGES] ?: emptySet(),
            customLabels = customLabels,
            hasSeededDefaults = prefs[Keys.HAS_SEEDED_DEFAULTS] ?: false
        )
    }

    suspend fun setThemeMode(mode: ZenThemeMode) {
        context.zenLauncherDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            if (mode == ZenThemeMode.WASHI && prefs[Keys.WALLPAPER] == ZenWallpaper.INK_MOUNTAIN.name) {
                prefs[Keys.WALLPAPER] = ZenWallpaper.WASHI_BAMBOO.name
            } else if ((mode == ZenThemeMode.OBSIDIAN || mode == ZenThemeMode.CEDAR) &&
                prefs[Keys.WALLPAPER] == ZenWallpaper.WASHI_BAMBOO.name
            ) {
                prefs[Keys.WALLPAPER] = ZenWallpaper.INK_MOUNTAIN.name
            }
        }
    }

    suspend fun setWallpaper(wallpaper: ZenWallpaper) {
        context.zenLauncherDataStore.edit { it[Keys.WALLPAPER] = wallpaper.name }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = enabled }
    }

    suspend fun setShowAppIcons(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.SHOW_APP_ICONS] = enabled }
    }

    suspend fun setMonochromeIcons(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.MONOCHROME_ICONS] = enabled }
    }

    suspend fun setCenterAlignment(enabled: Boolean) {
        context.zenLauncherDataStore.edit { it[Keys.CENTER_ALIGNMENT] = enabled }
    }

    suspend fun setDailyIntention(intention: String) {
        context.zenLauncherDataStore.edit { it[Keys.DAILY_INTENTION] = intention.trim() }
    }

    suspend fun seedInitialPinnedApps(packages: List<String>) {
        context.zenLauncherDataStore.edit { prefs ->
            if (prefs[Keys.HAS_SEEDED_DEFAULTS] != true) {
                prefs[Keys.PINNED_PACKAGES_JSON] = json.encodeToString(packages)
                prefs[Keys.HAS_SEEDED_DEFAULTS] = true
            }
        }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES_JSON]?.let {
                runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
            }?.toMutableList() ?: mutableListOf()

            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES_JSON] = json.encodeToString(current)
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
            if (hidden) {
                current.add(packageName)
                // Also remove from pinned if hidden
                val pinned = prefs[Keys.PINNED_PACKAGES_JSON]?.let {
                    runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
                }?.filterNot { it == packageName } ?: emptyList()
                prefs[Keys.PINNED_PACKAGES_JSON] = json.encodeToString(pinned)
            } else {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun toggleMindfulPackage(packageName: String) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = (prefs[Keys.MINDFUL_PACKAGES] ?: emptySet()).toMutableSet()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.MINDFUL_PACKAGES] = current
        }
    }

    suspend fun setCustomLabel(packageName: String, customLabel: String?) {
        context.zenLauncherDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_LABELS_JSON]?.let {
                runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull()
            }?.toMutableMap() ?: mutableMapOf()

            val sanitized = customLabel?.trim()
            if (sanitized.isNullOrEmpty()) {
                current.remove(packageName)
            } else {
                current[packageName] = sanitized
            }
            prefs[Keys.CUSTOM_LABELS_JSON] = json.encodeToString(current)
        }
    }
}
