package com.zenui.launcher.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zenui.launcher.R
import com.zenui.launcher.data.InstalledAppsRepository
import com.zenui.launcher.data.PreferencesRepository
import com.zenui.launcher.data.SmartMathResult
import com.zenui.launcher.data.SmartSearchEngine
import com.zenui.launcher.data.SmartSettingShortcut
import com.zenui.launcher.data.SystemControlRepository
import com.zenui.launcher.model.AppCategory
import com.zenui.launcher.model.AsusSystemMode
import com.zenui.launcher.model.ControlCenterState
import com.zenui.launcher.model.DesktopGridItem
import com.zenui.launcher.model.EdgeToolSide
import com.zenui.launcher.model.FingerprintGestureMode
import com.zenui.launcher.model.FocusSessionState
import com.zenui.launcher.model.HomeDoubleTapAction
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.LauncherPreferences
import com.zenui.launcher.model.ZenAccentPalette
import com.zenui.launcher.model.ZenClockStyle
import com.zenui.launcher.model.ZenFolder
import com.zenui.launcher.model.ZenFolderConfig
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.model.ZenStatusBarMode
import com.zenui.launcher.model.ZenThemeStyle
import com.zenui.launcher.model.ZenWallpaper
import com.zenui.launcher.service.ZenFingerprintGestureService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class LauncherUiState(
    val isLoading: Boolean = true,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val controlCenter: ControlCenterState = ControlCenterState(),
    val allApps: List<InstalledApp> = emptyList(),
    val desktopItems: List<DesktopGridItem> = emptyList(),
    val folders: List<ZenFolder> = emptyList(),
    val dockApps: List<InstalledApp> = emptyList(),
    val edgeToolApps: List<InstalledApp> = emptyList(),
    val visibleDrawerApps: List<InstalledApp> = emptyList(),
    val hiddenApps: List<InstalledApp> = emptyList(),
    val mindfulApps: List<InstalledApp> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: AppCategory = AppCategory.ALL,
    val smartMathResult: SmartMathResult? = null,
    val smartSettings: List<SmartSettingShortcut> = emptyList()
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val appsRepo = InstalledAppsRepository(application.applicationContext)
    private val systemRepo = SystemControlRepository(application.applicationContext)

    private val rawInstalledApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val isLoadingApps = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow(AppCategory.ALL)
    private val controlCenterFlow = MutableStateFlow(ControlCenterState())

    private val _isControlCenterOpen = MutableStateFlow(false)
    val isControlCenterOpen: StateFlow<Boolean> = _isControlCenterOpen.asStateFlow()

    private val _isEdgeToolOpen = MutableStateFlow(false)
    val isEdgeToolOpen: StateFlow<Boolean> = _isEdgeToolOpen.asStateFlow()

    private val _openFolderId = MutableStateFlow<String?>(null)
    val openFolderId: StateFlow<String?> = _openFolderId.asStateFlow()

    private val _appForFolderPicker = MutableStateFlow<InstalledApp?>(null)
    val appForFolderPicker: StateFlow<InstalledApp?> = _appForFolderPicker.asStateFlow()

    private val _showCreateFolderDialog = MutableStateFlow(false)
    val showCreateFolderDialog: StateFlow<Boolean> = _showCreateFolderDialog.asStateFlow()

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

    private val _windowBrightness = MutableStateFlow<Float?>(null)
    val windowBrightness: StateFlow<Float?> = _windowBrightness.asStateFlow()

    private val _isOptimizing = MutableStateFlow(false)
    val isOptimizing: StateFlow<Boolean> = _isOptimizing.asStateFlow()

    private val _isLockScreenOpen = MutableStateFlow(false)
    val isLockScreenOpen: StateFlow<Boolean> = _isLockScreenOpen.asStateFlow()

    private val _isLockStandByInitial = MutableStateFlow(false)
    val isLockStandByInitial: StateFlow<Boolean> = _isLockStandByInitial.asStateFlow()

    private val _focusSession = MutableStateFlow(FocusSessionState())
    val focusSession: StateFlow<FocusSessionState> = _focusSession.asStateFlow()

    private val _isVolumeHudVisible = MutableStateFlow(false)
    val isVolumeHudVisible: StateFlow<Boolean> = _isVolumeHudVisible.asStateFlow()

    private val _volumeHudToken = MutableStateFlow(0L)
    val volumeHudToken: StateFlow<Long> = _volumeHudToken.asStateFlow()

    private var focusTickerJob: Job? = null
    private var refreshStatusJob: Job? = null
    private var refreshAppsJob: Job? = null

    private val filterFlow = combine(searchQueryFlow, selectedCategoryFlow) { q, cat -> q to cat }

    /**
     * App list enrichment & sorting runs strictly when apps, preferences, or search filter change
     * — NEVER on battery/volume/brightness ticks — keeping Snapdragon 625 idle CPU at ~0%.
     */
    private val baseLayoutFlow = combine(
        rawInstalledApps,
        prefsRepo.preferencesFlow,
        filterFlow,
        isLoadingApps
    ) { rawApps, prefs, (query, category), loading ->
        val pinnedSet = prefs.pinnedPackages.toSet()
        val dockSet = prefs.dockPackages.toSet()
        val edgeSet = prefs.edgeToolPackages.toSet()

        val enrichedApps = rawApps.map { app ->
            app.copy(
                customLabel = prefs.customLabels[app.packageName],
                isPinned = pinnedSet.contains(app.packageName),
                isInDock = dockSet.contains(app.packageName),
                isInEdgeTool = edgeSet.contains(app.packageName),
                isHidden = prefs.hiddenPackages.contains(app.packageName),
                isMindful = prefs.mindfulPackages.contains(app.packageName)
            )
        }.sortedBy { it.displayLabel.lowercase() }

        val appsByPackage = enrichedApps.associateBy { it.packageName }

        val resolvedFolders = prefs.folders.map { cfg ->
            ZenFolder(
                id = cfg.id,
                name = cfg.name,
                apps = cfg.packageNames
                    .mapNotNull { pkg -> appsByPackage[pkg] }
                    .filterNot { it.isHidden }
            )
        }

        val desktopApps = prefs.pinnedPackages
            .mapNotNull { pkg -> appsByPackage[pkg] }
            .filterNot { it.isHidden }

        val desktopItems = buildList<DesktopGridItem> {
            resolvedFolders.forEach { add(DesktopGridItem.FolderItem(it)) }
            desktopApps.forEach { add(DesktopGridItem.AppItem(it)) }
        }

        val dock = prefs.dockPackages
            .mapNotNull { pkg -> appsByPackage[pkg] }
            .filterNot { it.isHidden }

        val edgeApps = prefs.edgeToolPackages
            .mapNotNull { pkg -> appsByPackage[pkg] }
            .filterNot { it.isHidden }

        val trimmedQuery = query.trim()
        val drawerApps = enrichedApps
            .filterNot { it.isHidden }
            .filter { app -> category == AppCategory.ALL || app.category == category }
            .filter { app ->
                if (trimmedQuery.isEmpty()) true
                else app.displayLabel.contains(trimmedQuery, ignoreCase = true) ||
                    app.originalLabel.contains(trimmedQuery, ignoreCase = true)
            }

        LauncherUiState(
            isLoading = loading,
            preferences = prefs,
            allApps = enrichedApps,
            desktopItems = desktopItems,
            folders = resolvedFolders,
            dockApps = dock,
            edgeToolApps = edgeApps,
            visibleDrawerApps = drawerApps,
            hiddenApps = enrichedApps.filter { it.isHidden },
            mindfulApps = enrichedApps.filter { it.isMindful },
            searchQuery = query,
            selectedCategory = category,
            smartMathResult = SmartSearchEngine.evaluateMath(trimmedQuery),
            smartSettings = SmartSearchEngine.matchSettings(trimmedQuery)
        )
    }.flowOn(kotlinx.coroutines.Dispatchers.Default)

    val uiState: StateFlow<LauncherUiState> = combine(
        baseLayoutFlow,
        controlCenterFlow
    ) { layoutState, ccState ->
        layoutState.copy(controlCenter = ccState)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshInstalledApps()
        refreshSystemStatus()
        observePackageBroadcasts()
        observeSystemControlBroadcasts()
        seedDefaultLayoutOnce()
        checkInitialLockScreen()
        syncFingerprintGestureMode()
    }

    private fun syncFingerprintGestureMode() {
        viewModelScope.launch {
            prefsRepo.preferencesFlow
                .map { it.fingerprintGestureMode }
                .distinctUntilChanged()
                .collect { mode ->
                    ZenFingerprintGestureService.updateActiveMode(mode)
                }
        }
    }

    private fun checkInitialLockScreen() {
        viewModelScope.launch {
            val prefs = prefsRepo.preferencesFlow.first()
            if (prefs.showLockScreenOnLaunch) {
                _isLockStandByInitial.value = false
                _isLockScreenOpen.value = true
            }
        }
    }

    private fun observePackageBroadcasts() {
        viewModelScope.launch {
            appsRepo.observePackageChanges()
                .conflate()
                .collect {
                    delay(1_200L)
                    refreshInstalledApps()
                }
        }
    }

    private fun observeSystemControlBroadcasts() {
        viewModelScope.launch {
            systemRepo.observeSystemEvents()
                .conflate()
                .collect {
                    refreshSystemStatus()
                    delay(2_000L)
                }
        }
    }

    private fun seedDefaultLayoutOnce() {
        viewModelScope.launch {
            combine(rawInstalledApps, prefsRepo.preferencesFlow) { apps, prefs ->
                apps to prefs
            }.collect { (apps, prefs) ->
                if (!prefs.hasSeededDefaults && apps.isNotEmpty()) {
                    val dockKeywords = listOf("dialer", "phone", "messaging", "messages", "chrome", "browser", "camera", "settings")
                    val dockSelected = mutableListOf<String>()
                    for (kw in dockKeywords) {
                        val match = apps.firstOrNull { app ->
                            !dockSelected.contains(app.packageName) && (
                                app.packageName.contains(kw, ignoreCase = true) ||
                                    app.originalLabel.contains(kw, ignoreCase = true)
                                )
                        }
                        if (match != null) dockSelected.add(match.packageName)
                        if (dockSelected.size >= 4) break
                    }
                    for (app in apps) {
                        if (dockSelected.size >= 4) break
                        if (!dockSelected.contains(app.packageName)) dockSelected.add(app.packageName)
                    }

                    val remaining = apps.filterNot { dockSelected.contains(it.packageName) }

                    // Create a starter "Tools" folder with up to 4 real apps so ZenUI Folders shine immediately
                    val folderPkgs = remaining.take(4).map { it.packageName }
                    val starterFolders = if (folderPkgs.size >= 2) {
                        listOf(
                            ZenFolderConfig(
                                id = UUID.randomUUID().toString(),
                                name = getApplication<Application>().getString(R.string.folder_default_name),
                                packageNames = folderPkgs
                            )
                        )
                    } else emptyList()

                    val desktopSelected = remaining
                        .drop(if (starterFolders.isNotEmpty()) folderPkgs.size else 0)
                        .take(7)
                        .map { it.packageName }
                        .ifEmpty { apps.take(6).map { it.packageName } }

                    val edgeSelected = apps.take(5).map { it.packageName }

                    prefsRepo.seedInitialLayout(
                        desktopPackages = desktopSelected,
                        dockPackages = dockSelected,
                        edgePackages = edgeSelected,
                        initialFolders = starterFolders
                    )
                }
            }
        }
    }

    fun refreshInstalledApps() {
        refreshAppsJob?.cancel()
        refreshAppsJob = viewModelScope.launch {
            if (rawInstalledApps.value.isEmpty()) {
                isLoadingApps.value = true
            }
            rawInstalledApps.value = appsRepo.loadLaunchableApps()
            isLoadingApps.value = false
        }
    }

    fun refreshSystemStatus() {
        refreshStatusJob?.cancel()
        refreshStatusJob = viewModelScope.launch {
            val snapshot = systemRepo.readSnapshotAsync(_windowBrightness.value)
            if (snapshot != controlCenterFlow.value) {
                controlCenterFlow.value = snapshot
            }
        }
    }

    fun openControlCenter() {
        _isEdgeToolOpen.value = false
        refreshSystemStatus()
        _isControlCenterOpen.value = true
    }

    fun closeControlCenter() {
        _isControlCenterOpen.value = false
    }

    fun openEdgeTool() {
        _isControlCenterOpen.value = false
        refreshSystemStatus()
        _isEdgeToolOpen.value = true
    }

    fun closeEdgeTool() {
        _isEdgeToolOpen.value = false
    }

    fun openLockScreen(standByMode: Boolean = false) {
        _isControlCenterOpen.value = false
        _isEdgeToolOpen.value = false
        _openFolderId.value = null
        refreshSystemStatus()
        _isLockStandByInitial.value = standByMode
        _isLockScreenOpen.value = true
    }

    fun unlockScreen() {
        _isLockScreenOpen.value = false
        _isLockStandByInitial.value = false
    }

    fun selectFocusPreset(minutes: Int) {
        focusTickerJob?.cancel()
        _focusSession.value = FocusSessionState(
            selectedMinutes = minutes,
            remainingSeconds = minutes * 60,
            isRunning = false,
            isCompleted = false
        )
    }

    fun toggleFocusStartPause() {
        val current = _focusSession.value
        if (current.isRunning) {
            focusTickerJob?.cancel()
            _focusSession.value = current.copy(isRunning = false)
        } else {
            val startSeconds = if (current.remainingSeconds <= 0) current.totalSeconds else current.remainingSeconds
            _focusSession.value = current.copy(
                remainingSeconds = startSeconds,
                isRunning = true,
                isCompleted = false
            )
            focusTickerJob?.cancel()
            focusTickerJob = viewModelScope.launch {
                while (_focusSession.value.isRunning && _focusSession.value.remainingSeconds > 0) {
                    delay(1_000L)
                    val nextRemaining = (_focusSession.value.remainingSeconds - 1).coerceAtLeast(0)
                    if (nextRemaining == 0) {
                        _focusSession.value = _focusSession.value.copy(
                            remainingSeconds = 0,
                            isRunning = false,
                            isCompleted = true
                        )
                    } else {
                        _focusSession.value = _focusSession.value.copy(remainingSeconds = nextRemaining)
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusTickerJob?.cancel()
        val mins = _focusSession.value.selectedMinutes
        _focusSession.value = FocusSessionState(
            selectedMinutes = mins,
            remainingSeconds = mins * 60,
            isRunning = false,
            isCompleted = false
        )
    }

    fun openFolder(folderId: String) {
        _openFolderId.value = folderId
    }

    fun closeFolder() {
        _openFolderId.value = null
    }

    fun openCreateFolderDialog() {
        _showCreateFolderDialog.value = true
    }

    fun dismissCreateFolderDialog() {
        _showCreateFolderDialog.value = false
    }

    fun createFolder(name: String, initialPackage: String? = null) {
        _showCreateFolderDialog.value = false
        _appForFolderPicker.value = null
        viewModelScope.launch {
            val newId = prefsRepo.createFolder(name, initialPackage)
            if (initialPackage == null) {
                _openFolderId.value = newId
            }
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch { prefsRepo.renameFolder(folderId, newName) }
    }

    fun deleteFolder(folderId: String) {
        if (_openFolderId.value == folderId) _openFolderId.value = null
        viewModelScope.launch { prefsRepo.deleteFolder(folderId) }
    }

    fun toggleAppInFolder(folderId: String, packageName: String) {
        viewModelScope.launch { prefsRepo.toggleAppInFolder(folderId, packageName) }
    }

    fun startAddToFolder(app: InstalledApp) {
        _selectedAppForActions.value = null
        _appForFolderPicker.value = app
    }

    fun dismissFolderPicker() {
        _appForFolderPicker.value = null
    }

    fun onBrightnessChanged(fraction: Float) {
        val clamped = fraction.coerceIn(0.08f, 1f)
        _windowBrightness.value = clamped
        controlCenterFlow.value = controlCenterFlow.value.copy(brightnessFraction = clamped)
    }

    fun onMediaVolumeChanged(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        systemRepo.setMediaVolume(clamped)
        controlCenterFlow.value = controlCenterFlow.value.copy(mediaVolumeFraction = clamped)
    }

    fun onHardwareVolumeKey(volumeUp: Boolean) {
        val nextFraction = systemRepo.adjustMediaVolumeByStep(if (volumeUp) 1 else -1)
        controlCenterFlow.value = controlCenterFlow.value.copy(mediaVolumeFraction = nextFraction)
        _volumeHudToken.value = _volumeHudToken.value + 1L
        _isVolumeHudVisible.value = true
    }

    fun onVolumeHudDragged(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        systemRepo.setMediaVolume(clamped)
        controlCenterFlow.value = controlCenterFlow.value.copy(mediaVolumeFraction = clamped)
        _volumeHudToken.value = _volumeHudToken.value + 1L
    }

    fun hideVolumeHud() {
        _isVolumeHudVisible.value = false
    }

    fun onToggleFlashlight() {
        val toggled = systemRepo.toggleFlashlight()
        if (!toggled) {
            _snackbarMessage.value = getApplication<Application>().getString(R.string.cc_no_flash_available)
        }
        refreshSystemStatus()
    }

    fun onCycleRingerMode() {
        if (!systemRepo.cycleRingerMode()) {
            systemRepo.openSoundSettings()
        }
        refreshSystemStatus()
    }

    fun onCycleSystemMode() {
        val entries = AsusSystemMode.entries
        val current = uiState.value.preferences.systemMode
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        setSystemMode(next)
    }

    fun onToggleDarkLightQuick() {
        val current = uiState.value.preferences.themeStyle
        val next = if (current == ZenThemeStyle.LIGHT) ZenThemeStyle.DARK else ZenThemeStyle.LIGHT
        setThemeStyle(next)
    }

    fun openInternetPanel() = systemRepo.openInternetPanel()
    fun openBluetoothSettings() = systemRepo.openBluetoothSettings()
    fun openDisplaySettings() = systemRepo.openDisplaySettings()
    fun openBatterySaverSettings() = systemRepo.openBatterySaverSettings()
    fun openAirplaneSettings() = systemRepo.openAirplaneSettings()
    fun openSystemSettings() = systemRepo.openSystemSettings()
    fun openAccessibilitySettings() = systemRepo.openAccessibilitySettings()
    fun openSettingsAction(action: String) = systemRepo.openSettingsAction(action)
    fun openWebSearch(query: String) = systemRepo.openWebSearch(query)

    fun copyToClipboard(text: String) {
        val clipboard = getApplication<Application>()
            .getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("ZenUI Result", text))
        _snackbarMessage.value = getApplication<Application>()
            .getString(R.string.smart_search_copied, text)
    }

    fun performQuickOptimize() {
        if (_isOptimizing.value) return
        viewModelScope.launch {
            _isOptimizing.value = true
            val snapshot = systemRepo.performQuickOptimize(_windowBrightness.value)
            kotlinx.coroutines.delay(450L)
            controlCenterFlow.value = snapshot
            _isOptimizing.value = false
            val freeRam = (snapshot.totalRamGb - snapshot.usedRamGb).coerceAtLeast(0f)
            _snackbarMessage.value = getApplication<Application>()
                .getString(R.string.glance_boost_done, freeRam)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun clearSearchQuery() {
        searchQueryFlow.value = ""
    }

    fun selectCategory(category: AppCategory) {
        selectedCategoryFlow.value = category
    }

    fun onAppClicked(app: InstalledApp) {
        _isEdgeToolOpen.value = false
        _openFolderId.value = null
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
            _snackbarMessage.value = getApplication<Application>().getString(
                R.string.error_launch_failed,
                app.displayLabel
            )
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
        viewModelScope.launch { prefsRepo.setCustomLabel(packageName, customName) }
    }

    fun togglePinApp(packageName: String) {
        _selectedAppForActions.value = null
        viewModelScope.launch { prefsRepo.togglePinnedPackage(packageName) }
    }

    fun toggleDockApp(packageName: String) {
        _selectedAppForActions.value = null
        viewModelScope.launch { prefsRepo.toggleDockPackage(packageName) }
    }

    fun toggleEdgeToolApp(packageName: String) {
        _selectedAppForActions.value = null
        viewModelScope.launch { prefsRepo.toggleEdgeToolPackage(packageName) }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        _selectedAppForActions.value = null
        viewModelScope.launch { prefsRepo.setAppHidden(packageName, hidden) }
    }

    fun toggleMindfulApp(packageName: String) {
        _selectedAppForActions.value = null
        viewModelScope.launch { prefsRepo.toggleMindfulPackage(packageName) }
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
        viewModelScope.launch { prefsRepo.setDailyIntention(intention) }
    }

    fun setThemeStyle(style: ZenThemeStyle) {
        viewModelScope.launch { prefsRepo.setThemeStyle(style) }
    }

    fun setAccentPalette(palette: ZenAccentPalette) {
        viewModelScope.launch { prefsRepo.setAccentPalette(palette) }
    }

    fun setIconShape(shape: ZenIconShape) {
        viewModelScope.launch { prefsRepo.setIconShape(shape) }
    }

    fun setIconPackStyle(style: ZenIconPackStyle) {
        viewModelScope.launch { prefsRepo.setIconPackStyle(style) }
    }

    fun setStatusBarMode(mode: ZenStatusBarMode) {
        viewModelScope.launch { prefsRepo.setStatusBarMode(mode) }
    }

    fun setClockStyle(style: ZenClockStyle) {
        viewModelScope.launch { prefsRepo.setClockStyle(style) }
    }

    fun cycleClockStyle() {
        val entries = ZenClockStyle.entries
        val current = uiState.value.preferences.clockStyle
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        setClockStyle(next)
        _snackbarMessage.value = getApplication<Application>()
            .getString(R.string.home_clock_switched, next.title)
    }

    fun setDoubleTapAction(action: HomeDoubleTapAction) {
        viewModelScope.launch { prefsRepo.setDoubleTapAction(action) }
    }

    fun setShowLockScreenOnLaunch(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLockScreenOnLaunch(enabled) }
    }

    fun setWallpaper(wallpaper: ZenWallpaper) {
        viewModelScope.launch { prefsRepo.setWallpaper(wallpaper) }
    }

    fun setSystemMode(mode: AsusSystemMode) {
        viewModelScope.launch { prefsRepo.setSystemMode(mode) }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepo.setGridColumns(columns) }
    }

    fun setDrawerGridMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDrawerGridMode(enabled) }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUse24HourClock(enabled) }
    }

    fun setMonochromeIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMonochromeIcons(enabled) }
    }

    fun setEdgeToolEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setEdgeToolEnabled(enabled) }
    }

    fun setEdgeToolSide(side: EdgeToolSide) {
        viewModelScope.launch { prefsRepo.setEdgeToolSide(side) }
    }

    fun setFingerprintGestureMode(mode: FingerprintGestureMode) {
        ZenFingerprintGestureService.updateActiveMode(mode)
        viewModelScope.launch { prefsRepo.setFingerprintGestureMode(mode) }
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
