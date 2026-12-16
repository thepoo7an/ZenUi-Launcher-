package com.zenui.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zenui.launcher.R
import com.zenui.launcher.data.InstalledAppsRepository
import com.zenui.launcher.data.PreferencesRepository
import com.zenui.launcher.model.BatteryStatus
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.LauncherPreferences
import com.zenui.launcher.model.ZenThemeMode
import com.zenui.launcher.model.ZenWallpaper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isLoading: Boolean = true,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val batteryStatus: BatteryStatus = BatteryStatus(),
    val allApps: List<InstalledApp> = emptyList(),
    val favoriteApps: List<InstalledApp> = emptyList(),
    val visibleDrawerApps: List<InstalledApp> = emptyList(),
    val hiddenApps: List<InstalledApp> = emptyList(),
    val mindfulApps: List<InstalledApp> = emptyList(),
    val searchQuery: String = ""
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val appsRepo = InstalledAppsRepository(application.applicationContext)

    private val rawInstalledApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val isLoadingApps = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")

    private val _selectedAppForActions = MutableStateFlow<InstalledApp?>(null)
    val selectedAppForActions: StateFlow<InstalledApp?> = _selectedAppForActions.asStateFlow()

    private val _renamingApp = MutableStateFlow<InstalledApp?>(null)
    val renamingApp: StateFlow<InstalledApp?> = _renamingApp.asStateFlow()

    private val _pendingMindfulApp = MutableStateFlow<InstalledApp?>(null)
    val pendingMindfulApp: StateFlow<InstalledApp?> = _pendingMindfulApp.asStateFlow()

    private val _showIntentionDialog = MutableStateFlow(false)
    val showIntentionDialog: StateFlow<Boolean> = _showIntentionDialog.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        rawInstalledApps,
        prefsRepo.preferencesFlow,
        appsRepo.observeBatteryStatus(),
        searchQueryFlow,
        isLoadingApps
    ) { rawApps, prefs, battery, query, loading ->
        val pinnedSet = prefs.pinnedPackages.toSet()
        val enrichedApps = rawApps.map { app ->
            app.copy(
                customLabel = prefs.customLabels[app.packageName],
                isPinned = pinnedSet.contains(app.packageName),
                isHidden = prefs.hiddenPackages.contains(app.packageName),
                isMindful = prefs.mindfulPackages.contains(app.packageName)
            )
        }.sortedBy { it.displayLabel.lowercase() }

        val appsByPackage = enrichedApps.associateBy { it.packageName }

        val favorites = prefs.pinnedPackages
            .mapNotNull { pkg -> appsByPackage[pkg] }
            .filterNot { it.isHidden }

        val trimmedQuery = query.trim()
        val drawerApps = enrichedApps
            .filterNot { it.isHidden }
            .filter { app ->
                if (trimmedQuery.isEmpty()) true
                else app.displayLabel.contains(trimmedQuery, ignoreCase = true) ||
                    app.originalLabel.contains(trimmedQuery, ignoreCase = true)
            }

        val hidden = enrichedApps.filter { it.isHidden }
        val mindful = enrichedApps.filter { it.isMindful }

        LauncherUiState(
            isLoading = loading,
            preferences = prefs,
            batteryStatus = battery,
            allApps = enrichedApps,
            favoriteApps = favorites,
            visibleDrawerApps = drawerApps,
            hiddenApps = hidden,
            mindfulApps = mindful,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshInstalledApps()
        observePackageBroadcasts()
        seedDefaultFavoritesOnce()
    }

    private fun observePackageBroadcasts() {
        viewModelScope.launch {
            appsRepo.observePackageChanges().collect {
                refreshInstalledApps()
            }
        }
    }

    private fun seedDefaultFavoritesOnce() {
        viewModelScope.launch {
            combine(rawInstalledApps, prefsRepo.preferencesFlow) { apps, prefs ->
                apps to prefs
            }.collect { (apps, prefs) ->
                if (!prefs.hasSeededDefaults && apps.isNotEmpty()) {
                    val preferredKeywords = listOf(
                        "dialer", "phone", "messaging", "messages", "sms",
                        "camera", "chrome", "browser", "settings", "calendar", "clock"
                    )
                    val selected = mutableListOf<String>()
                    for (keyword in preferredKeywords) {
                        val match = apps.firstOrNull { app ->
                            !selected.contains(app.packageName) && (
                                app.packageName.contains(keyword, ignoreCase = true) ||
                                    app.originalLabel.contains(keyword, ignoreCase = true)
                                )
                        }
                        if (match != null) {
                            selected.add(match.packageName)
                        }
                        if (selected.size >= 5) break
                    }
                    if (selected.size < 5) {
                        for (app in apps) {
                            if (!selected.contains(app.packageName)) {
                                selected.add(app.packageName)
                            }
                            if (selected.size >= 5) break
                        }
                    }
                    prefsRepo.seedInitialPinnedApps(selected)
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            isLoadingApps.value = true
            rawInstalledApps.value = appsRepo.loadLaunchableApps()
            isLoadingApps.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun clearSearchQuery() {
        searchQueryFlow.value = ""
    }

    fun onAppClicked(app: InstalledApp) {
        if (app.isMindful) {
            _pendingMindfulApp.value = app
        } else {
            launchAppImmediately(app)
        }
    }

    fun launchAppImmediately(app: InstalledApp) {
        _pendingMindfulApp.value = null
        val launched = appsRepo.launchApp(app)
        if (!launched) {
            val message = getApplication<Application>().getString(
                R.string.error_launch_failed,
                app.displayLabel
            )
            _snackbarMessage.value = message
        }
    }

    fun dismissMindfulPause() {
        _pendingMindfulApp.value = null
    }

    fun openAppActions(app: InstalledApp) {
        _selectedAppForActions.value = app
    }

    fun dismissAppActions() {
        _selectedAppForActions.value = null
    }

    fun startRenamingApp(app: InstalledApp) {
        _selectedAppForActions.value = null
        _renamingApp.value = app
    }

    fun dismissRenameDialog() {
        _renamingApp.value = null
    }

    fun saveCustomAppName(packageName: String, customName: String?) {
        _renamingApp.value = null
        viewModelScope.launch {
            prefsRepo.setCustomLabel(packageName, customName)
        }
    }

    fun togglePinApp(packageName: String) {
        _selectedAppForActions.value = null
        viewModelScope.launch {
            prefsRepo.togglePinnedPackage(packageName)
        }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        _selectedAppForActions.value = null
        viewModelScope.launch {
            prefsRepo.setAppHidden(packageName, hidden)
        }
    }

    fun toggleMindfulApp(packageName: String) {
        _selectedAppForActions.value = null
        viewModelScope.launch {
            prefsRepo.toggleMindfulPackage(packageName)
        }
    }

    fun openAppInfo(packageName: String) {
        _selectedAppForActions.value = null
        appsRepo.openAppInfo(packageName)
    }

    fun openHomeLauncherSettings() {
        appsRepo.openHomeLauncherSettings()
    }

    fun openIntentionDialog() {
        _showIntentionDialog.value = true
    }

    fun dismissIntentionDialog() {
        _showIntentionDialog.value = false
    }

    fun saveDailyIntention(intention: String) {
        _showIntentionDialog.value = false
        viewModelScope.launch {
            prefsRepo.setDailyIntention(intention)
        }
    }

    fun setThemeMode(mode: ZenThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun setWallpaper(wallpaper: ZenWallpaper) {
        viewModelScope.launch {
            prefsRepo.setWallpaper(wallpaper)
        }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setUse24HourClock(enabled)
        }
    }

    fun setShowAppIcons(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowAppIcons(enabled)
        }
    }

    fun setMonochromeIcons(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setMonochromeIcons(enabled)
        }
    }

    fun setCenterAlignment(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setCenterAlignment(enabled)
        }
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
