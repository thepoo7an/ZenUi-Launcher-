package com.zenui.launcher

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenui.launcher.model.EdgeToolSide
import com.zenui.launcher.model.HomeDoubleTapAction
import com.zenui.launcher.model.LauncherRoute
import com.zenui.launcher.model.ZenStatusBarMode
import com.zenui.launcher.service.FingerprintLauncherEvent
import com.zenui.launcher.service.ZenFingerprintGestureService
import com.zenui.launcher.ui.LauncherViewModel
import com.zenui.launcher.ui.components.AppActionsBottomSheet
import com.zenui.launcher.ui.components.AsusControlCenterOverlay
import com.zenui.launcher.ui.components.AsusEdgeToolOverlay
import com.zenui.launcher.ui.components.AsusZenStatusBar
import com.zenui.launcher.ui.components.CreateFolderDialog
import com.zenui.launcher.ui.components.DailyIntentionDialog
import com.zenui.launcher.ui.components.FolderPickerDialog
import com.zenui.launcher.ui.components.IosVolumeHudOverlay
import com.zenui.launcher.ui.components.MindfulPauseOverlay
import com.zenui.launcher.ui.components.RenameAppDialog
import com.zenui.launcher.ui.components.ZenBackdrop
import com.zenui.launcher.ui.components.ZenFolderPopupOverlay
import com.zenui.launcher.ui.components.ZenLockScreenOverlay
import com.zenui.launcher.ui.screens.AppDrawerScreen
import com.zenui.launcher.ui.screens.FocusScreen
import com.zenui.launcher.ui.screens.HomeScreen
import com.zenui.launcher.ui.screens.SettingsScreen
import com.zenui.launcher.ui.theme.ZenUILauncherTheme
import com.zenui.launcher.ui.theme.isZenDarkTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class MainActivity : ComponentActivity() {
    private val launcherViewModel: LauncherViewModel by viewModels()
    private var appliedEdgeToEdgeDark: Boolean? = null
    private var lastDarkTheme: Boolean = true
    private var lastStatusBarMode: ZenStatusBarMode = ZenStatusBarMode.ZENUI_CUSTOM
    private var screenOffReceiver: BroadcastReceiver? = null
    private val _homePressedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val homePressedEvents: SharedFlow<Unit> = _homePressedEvents.asSharedFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        appliedEdgeToEdgeDark = true
        registerScreenOffLockReceiver()

        setContent {
            ZenLauncherRoot(
                viewModel = launcherViewModel,
                homePressedEvents = homePressedEvents,
                onSystemBarsStyleChanged = { dark, statusBarMode ->
                    lastDarkTheme = dark
                    lastStatusBarMode = statusBarMode
                    applySystemBarConfiguration(dark, statusBarMode)
                },
                onBrightnessOverride = { fraction ->
                    if (fraction != null) {
                        val lp = window.attributes
                        lp.screenBrightness = fraction.coerceIn(0.08f, 1f)
                        window.attributes = lp
                    }
                },
                onShowWhenLockedChanged = { enabled ->
                    applyShowWhenLocked(enabled)
                },
                onRequestDismissKeyguard = {
                    dismissSystemKeyguardIfLocked()
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        ZenFingerprintGestureService.isLauncherInForeground = true
    }

    override fun onPause() {
        ZenFingerprintGestureService.isLauncherInForeground = false
        super.onPause()
    }

    override fun onDestroy() {
        screenOffReceiver?.let { receiver ->
            runCatching { unregisterReceiver(receiver) }
        }
        screenOffReceiver = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            _homePressedEvents.tryEmit(Unit)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                launcherViewModel.onHardwareVolumeKey(volumeUp = true)
                true
            }

            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                launcherViewModel.onHardwareVolumeKey(volumeUp = false)
                true
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN -> true

            else -> super.onKeyUp(keyCode, event)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyStatusBarVisibilityOnly(lastDarkTheme, lastStatusBarMode)
        }
    }

    private fun registerScreenOffLockReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                    if (launcherViewModel.uiState.value.preferences.showLockScreenOnLaunch) {
                        launcherViewModel.openLockScreen(standByMode = false)
                    }
                }
            }
        }
        screenOffReceiver = receiver
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    private fun applyShowWhenLocked(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(enabled)
        } else {
            @Suppress("DEPRECATION")
            if (enabled) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            }
        }
    }

    private fun dismissSystemKeyguardIfLocked() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return
            if (km.isKeyguardLocked) {
                runCatching { km.requestDismissKeyguard(this, null) }
            }
        }
    }

    private fun applySystemBarConfiguration(dark: Boolean, statusBarMode: ZenStatusBarMode) {
        if (appliedEdgeToEdgeDark != dark) {
            val style = if (dark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
            enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            appliedEdgeToEdgeDark = dark
        }
        applyStatusBarVisibilityOnly(dark, statusBarMode)
    }

    private fun applyStatusBarVisibilityOnly(dark: Boolean, statusBarMode: ZenStatusBarMode) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark

        when (statusBarMode) {
            ZenStatusBarMode.ZENUI_CUSTOM,
            ZenStatusBarMode.HIDDEN -> controller.hide(WindowInsetsCompat.Type.statusBars())

            ZenStatusBarMode.SYSTEM -> controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }
}

@Composable
private fun ZenLauncherRoot(
    viewModel: LauncherViewModel,
    homePressedEvents: SharedFlow<Unit>,
    onSystemBarsStyleChanged: (Boolean, ZenStatusBarMode) -> Unit,
    onBrightnessOverride: (Float?) -> Unit,
    onShowWhenLockedChanged: (Boolean) -> Unit,
    onRequestDismissKeyguard: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isControlCenterOpen by viewModel.isControlCenterOpen.collectAsStateWithLifecycle()
    val isEdgeToolOpen by viewModel.isEdgeToolOpen.collectAsStateWithLifecycle()
    val openFolderId by viewModel.openFolderId.collectAsStateWithLifecycle()
    val appForFolderPicker by viewModel.appForFolderPicker.collectAsStateWithLifecycle()
    val showCreateFolderDialog by viewModel.showCreateFolderDialog.collectAsStateWithLifecycle()
    val selectedAppForActions by viewModel.selectedAppForActions.collectAsStateWithLifecycle()
    val renamingApp by viewModel.renamingApp.collectAsStateWithLifecycle()
    val pendingMindfulApp by viewModel.pendingMindfulApp.collectAsStateWithLifecycle()
    val showIntentionDialog by viewModel.showIntentionDialog.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val windowBrightness by viewModel.windowBrightness.collectAsStateWithLifecycle()
    val isOptimizing by viewModel.isOptimizing.collectAsStateWithLifecycle()
    val isLockScreenOpen by viewModel.isLockScreenOpen.collectAsStateWithLifecycle()
    val isLockStandByInitial by viewModel.isLockStandByInitial.collectAsStateWithLifecycle()
    val focusSession by viewModel.focusSession.collectAsStateWithLifecycle()
    val isVolumeHudVisible by viewModel.isVolumeHudVisible.collectAsStateWithLifecycle()
    val volumeHudToken by viewModel.volumeHudToken.collectAsStateWithLifecycle()

    val isDark = isZenDarkTheme(uiState.preferences.themeStyle)
    val statusBarMode = uiState.preferences.statusBarMode
    LaunchedEffect(isDark, statusBarMode) {
        onSystemBarsStyleChanged(isDark, statusBarMode)
    }

    LaunchedEffect(uiState.preferences.showLockScreenOnLaunch) {
        onShowWhenLockedChanged(uiState.preferences.showLockScreenOnLaunch)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, isDark, statusBarMode) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onSystemBarsStyleChanged(isDark, statusBarMode)
                viewModel.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(windowBrightness) {
        onBrightnessOverride(windowBrightness)
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var autoFocusDrawerSearch by remember { mutableStateOf(false) }

    LaunchedEffect(homePressedEvents) {
        homePressedEvents.collect {
            viewModel.closeControlCenter()
            viewModel.closeEdgeTool()
            viewModel.closeFolder()
            viewModel.dismissAppActions()
            viewModel.dismissFolderPicker()
            viewModel.dismissCreateFolderDialog()
            viewModel.dismissRenameDialog()
            viewModel.dismissIntentionDialog()
            viewModel.dismissMindfulPause()
            viewModel.clearSearchQuery()
            navController.popBackStack(LauncherRoute.Home, inclusive = false)
        }
    }

    LaunchedEffect(Unit) {
        ZenFingerprintGestureService.launcherEvents.collect { event ->
            val locked = viewModel.isLockScreenOpen.value
            when (event) {
                FingerprintLauncherEvent.SWIPE_DOWN -> viewModel.openControlCenter()
                FingerprintLauncherEvent.SWIPE_UP -> {
                    if (viewModel.isControlCenterOpen.value) {
                        viewModel.closeControlCenter()
                    } else if (!locked) {
                        autoFocusDrawerSearch = false
                        viewModel.clearSearchQuery()
                        navController.navigate(LauncherRoute.Drawer) {
                            launchSingleTop = true
                        }
                    }
                }
                FingerprintLauncherEvent.SWIPE_LEFT -> {
                    if (viewModel.isControlCenterOpen.value) {
                        viewModel.closeControlCenter()
                    } else if (!locked) {
                        navController.popBackStack()
                    }
                }
                FingerprintLauncherEvent.SWIPE_RIGHT -> {
                    viewModel.openControlCenter()
                }
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbarMessage()
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val isHomeRoute = currentBackStackEntry?.destination?.route
        ?.contains("Home") != false

    val activeFolder = remember(openFolderId, uiState.folders) {
        openFolderId?.let { id -> uiState.folders.firstOrNull { it.id == id } }
    }

    ZenUILauncherTheme(
        themeStyle = uiState.preferences.themeStyle,
        accentPalette = uiState.preferences.accentPalette,
        wallpaper = uiState.preferences.wallpaper
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ZenBackdrop(
                wallpaper = uiState.preferences.wallpaper,
                isDarkTheme = isDark,
                dimStrength = if (isHomeRoute) 0.24f else 0.78f
            )

            NavHost(
                navController = navController,
                startDestination = LauncherRoute.Home,
                modifier = Modifier.fillMaxSize()
            ) {
                composable<LauncherRoute.Home>(
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    HomeScreen(
                        uiState = uiState,
                        focusState = focusSession,
                        isOptimizing = isOptimizing,
                        onQuickOptimize = viewModel::performQuickOptimize,
                        onAppClick = viewModel::onAppClicked,
                        onAppLongClick = viewModel::openAppActions,
                        onFolderClick = viewModel::openFolder,
                        onOpenDrawer = {
                            autoFocusDrawerSearch = false
                            viewModel.clearSearchQuery()
                            navController.navigate(LauncherRoute.Drawer) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSearch = {
                            autoFocusDrawerSearch = true
                            viewModel.clearSearchQuery()
                            navController.navigate(LauncherRoute.Drawer) {
                                launchSingleTop = true
                            }
                        },
                        onOpenControlCenter = viewModel::openControlCenter,
                        onOpenEdgeTool = viewModel::openEdgeTool,
                        onHomeDoubleTap = {
                            when (uiState.preferences.doubleTapAction) {
                                HomeDoubleTapAction.LOCK_SCREEN -> viewModel.openLockScreen(standByMode = false)
                                HomeDoubleTapAction.STANDBY_CLOCK -> viewModel.openLockScreen(standByMode = true)
                                HomeDoubleTapAction.SMART_SEARCH -> {
                                    autoFocusDrawerSearch = true
                                    viewModel.clearSearchQuery()
                                    navController.navigate(LauncherRoute.Drawer) {
                                        launchSingleTop = true
                                    }
                                }
                                HomeDoubleTapAction.CONTROL_CENTER -> viewModel.openControlCenter()
                                HomeDoubleTapAction.OFF -> Unit
                            }
                        },
                        onCycleClockStyle = viewModel::cycleClockStyle,
                        onOpenFocus = {
                            navController.navigate(LauncherRoute.Focus) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(LauncherRoute.Settings) {
                                launchSingleTop = true
                            }
                        },
                        onEditIntention = viewModel::openIntentionDialog,
                        onSelectSystemMode = viewModel::setSystemMode,
                        onSelectAccent = viewModel::setAccentPalette
                    )
                }

                composable<LauncherRoute.Drawer>(
                    enterTransition = { slideInVertically { it / 6 } + fadeIn() },
                    exitTransition = { slideOutVertically { it / 6 } + fadeOut() }
                ) {
                    AppDrawerScreen(
                        uiState = uiState,
                        autoFocusSearch = autoFocusDrawerSearch,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onClearSearch = viewModel::clearSearchQuery,
                        onSelectCategory = viewModel::selectCategory,
                        onToggleGridMode = viewModel::setDrawerGridMode,
                        onCreateFolderClick = viewModel::openCreateFolderDialog,
                        onAppClick = viewModel::onAppClicked,
                        onAppLongClick = viewModel::openAppActions,
                        onCopyMathResult = viewModel::copyToClipboard,
                        onOpenSettingsAction = viewModel::openSettingsAction,
                        onOpenWebSearch = viewModel::openWebSearch,
                        onBack = {
                            viewModel.clearSearchQuery()
                            navController.popBackStack()
                        }
                    )
                }

                composable<LauncherRoute.Focus>(
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    FocusScreen(
                        dailyIntention = uiState.preferences.dailyIntention,
                        statusBarMode = uiState.preferences.statusBarMode,
                        focusState = focusSession,
                        onSelectPreset = viewModel::selectFocusPreset,
                        onToggleStartPause = viewModel::toggleFocusStartPause,
                        onResetTimer = viewModel::resetFocusTimer,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<LauncherRoute.Settings>(
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    SettingsScreen(
                        uiState = uiState,
                        onSelectThemeStyle = viewModel::setThemeStyle,
                        onSelectAccent = viewModel::setAccentPalette,
                        onSelectIconShape = viewModel::setIconShape,
                        onSelectIconPackStyle = viewModel::setIconPackStyle,
                        onSelectStatusBarMode = viewModel::setStatusBarMode,
                        onSelectClockStyle = viewModel::setClockStyle,
                        onSelectDoubleTapAction = viewModel::setDoubleTapAction,
                        onToggleLockOnLaunch = viewModel::setShowLockScreenOnLaunch,
                        onSelectFingerprintMode = viewModel::setFingerprintGestureMode,
                        onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                        onSelectWallpaper = viewModel::setWallpaper,
                        onToggleEdgeTool = viewModel::setEdgeToolEnabled,
                        onSelectEdgeToolSide = viewModel::setEdgeToolSide,
                        onToggleCompactGrid = { compact ->
                            viewModel.setGridColumns(if (compact) 5 else 4)
                        },
                        onToggleDrawerGrid = viewModel::setDrawerGridMode,
                        onToggle24HourClock = viewModel::setUse24HourClock,
                        onUnhideApp = { pkg -> viewModel.setAppHidden(pkg, hidden = false) },
                        onRemoveMindfulApp = viewModel::toggleMindfulApp,
                        onSetDefaultLauncher = viewModel::openHomeLauncherSettings,
                        onOpenAndroidSettings = viewModel::openSystemSettings,
                        onRefreshApps = viewModel::refreshInstalledApps,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // Custom ASUS ZenUI 17 Status Bar + Android 17 Live Updates Capsule
            if (uiState.preferences.statusBarMode == ZenStatusBarMode.ZENUI_CUSTOM &&
                !isControlCenterOpen &&
                !isLockScreenOpen
            ) {
                AsusZenStatusBar(
                    controlCenterState = uiState.controlCenter,
                    focusState = focusSession,
                    use24HourClock = uiState.preferences.use24HourClock,
                    systemMode = uiState.preferences.systemMode,
                    onOpenControlCenter = viewModel::openControlCenter,
                    onOpenFocus = {
                        navController.navigate(LauncherRoute.Focus) {
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Material 3 Expressive Spring Physics Specs
            val springOffsetSpec = spring<IntOffset>(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
            val springScaleSpec = spring<Float>(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )

            // ASUS ZenUI Glassmorphic Folder Popup (Spring Physics)
            AnimatedVisibility(
                visible = activeFolder != null,
                enter = scaleIn(initialScale = 0.86f, animationSpec = springScaleSpec) + fadeIn(),
                exit = scaleOut(targetScale = 0.90f) + fadeOut()
            ) {
                activeFolder?.let { folder ->
                    ZenFolderPopupOverlay(
                        folder = folder,
                        allVisibleApps = uiState.allApps.filterNot { it.isHidden },
                        iconShape = uiState.preferences.iconShape,
                        iconPackStyle = uiState.preferences.iconPackStyle,
                        onDismiss = viewModel::closeFolder,
                        onAppClick = viewModel::onAppClicked,
                        onAppLongClick = viewModel::openAppActions,
                        onToggleAppInFolder = { pkg -> viewModel.toggleAppInFolder(folder.id, pkg) },
                        onRenameFolder = { newName -> viewModel.renameFolder(folder.id, newName) },
                        onDeleteFolder = { viewModel.deleteFolder(folder.id) }
                    )
                }
            }

            // ASUS Edge Tool Sliding Overlay (Spring Physics)
            val edgeSide = uiState.preferences.edgeToolSide
            AnimatedVisibility(
                visible = isEdgeToolOpen,
                enter = slideInHorizontally(animationSpec = springOffsetSpec) { width ->
                    if (edgeSide == EdgeToolSide.RIGHT) width / 2 else -width / 2
                } + fadeIn(),
                exit = slideOutHorizontally { width ->
                    if (edgeSide == EdgeToolSide.RIGHT) width / 2 else -width / 2
                } + fadeOut()
            ) {
                AsusEdgeToolOverlay(
                    side = edgeSide,
                    edgeApps = uiState.edgeToolApps,
                    allVisibleApps = uiState.allApps.filterNot { it.isHidden },
                    iconShape = uiState.preferences.iconShape,
                    iconPackStyle = uiState.preferences.iconPackStyle,
                    statusBarMode = uiState.preferences.statusBarMode,
                    controlCenterState = uiState.controlCenter,
                    onDismiss = viewModel::closeEdgeTool,
                    onAppClick = viewModel::onAppClicked,
                    onToggleEdgeApp = viewModel::toggleEdgeToolApp,
                    onToggleFlashlight = viewModel::onToggleFlashlight,
                    onCycleRingerMode = viewModel::onCycleRingerMode,
                    onOpenControlCenter = viewModel::openControlCenter,
                    onOpenFocusMode = {
                        navController.navigate(LauncherRoute.Focus) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // iOS 27 Liquid Glass Lock Screen & Night StandBy Desk Mode
            AnimatedVisibility(
                visible = isLockScreenOpen,
                enter = fadeIn() + scaleIn(initialScale = 1.04f, animationSpec = springScaleSpec),
                exit = fadeOut() + slideOutVertically { -it / 4 }
            ) {
                ZenLockScreenOverlay(
                    preferences = uiState.preferences,
                    controlCenter = uiState.controlCenter,
                    focusState = focusSession,
                    isDarkTheme = isDark,
                    initialStandByMode = isLockStandByInitial,
                    onUnlock = {
                        viewModel.unlockScreen()
                        onRequestDismissKeyguard()
                    },
                    onToggleFlashlight = viewModel::onToggleFlashlight,
                    onOpenControlCenter = viewModel::openControlCenter
                )
            }

            // ASUS ZenUI Pull-Down Control Center Overlay (Spring Physics, works over Home & Lock Screen)
            AnimatedVisibility(
                visible = isControlCenterOpen,
                enter = slideInVertically(
                    animationSpec = springOffsetSpec,
                    initialOffsetY = { -it / 2 }
                ) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut()
            ) {
                AsusControlCenterOverlay(
                    state = uiState.controlCenter,
                    preferences = uiState.preferences,
                    isOptimizing = isOptimizing,
                    onDismiss = viewModel::closeControlCenter,
                    onQuickOptimize = viewModel::performQuickOptimize,
                    onOpenInternet = viewModel::openInternetPanel,
                    onOpenBluetooth = viewModel::openBluetoothSettings,
                    onToggleFlashlight = viewModel::onToggleFlashlight,
                    onCycleRingerMode = viewModel::onCycleRingerMode,
                    onCycleSystemMode = viewModel::onCycleSystemMode,
                    onToggleDarkLight = viewModel::onToggleDarkLightQuick,
                    onOpenDisplaySettings = viewModel::openDisplaySettings,
                    onOpenBatterySaver = viewModel::openBatterySaverSettings,
                    onOpenAirplane = viewModel::openAirplaneSettings,
                    onOpenFocusMode = {
                        if (viewModel.isLockScreenOpen.value) {
                            viewModel.unlockScreen()
                            onRequestDismissKeyguard()
                        }
                        navController.navigate(LauncherRoute.Focus) {
                            launchSingleTop = true
                        }
                    },
                    onBrightnessChange = viewModel::onBrightnessChanged,
                    onVolumeChange = viewModel::onMediaVolumeChanged,
                    onSelectAccent = viewModel::setAccentPalette,
                    onSelectIconShape = viewModel::setIconShape,
                    onSelectIconPackStyle = viewModel::setIconPackStyle,
                    onOpenLockScreen = { viewModel.openLockScreen(standByMode = false) },
                    onOpenStyleStudio = {
                        if (viewModel.isLockScreenOpen.value) {
                            viewModel.unlockScreen()
                            onRequestDismissKeyguard()
                        }
                        navController.navigate(LauncherRoute.Settings) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSystemSettings = viewModel::openSystemSettings
                )
            }

            // App Long-Press Action Sheet
            selectedAppForActions?.let { app ->
                AppActionsBottomSheet(
                    app = app,
                    iconShape = uiState.preferences.iconShape,
                    iconPackStyle = uiState.preferences.iconPackStyle,
                    onDismiss = viewModel::dismissAppActions,
                    onOpen = {
                        viewModel.dismissAppActions()
                        viewModel.onAppClicked(app)
                    },
                    onTogglePin = { viewModel.togglePinApp(app.packageName) },
                    onToggleDock = { viewModel.toggleDockApp(app.packageName) },
                    onToggleEdgeTool = { viewModel.toggleEdgeToolApp(app.packageName) },
                    onAddToFolder = { viewModel.startAddToFolder(app) },
                    onRename = { viewModel.startRenamingApp(app) },
                    onToggleMindful = { viewModel.toggleMindfulApp(app.packageName) },
                    onHide = { viewModel.setAppHidden(app.packageName, hidden = true) },
                    onAppInfo = { viewModel.openAppInfo(app.packageName) }
                )
            }

            if (showCreateFolderDialog) {
                CreateFolderDialog(
                    onDismiss = viewModel::dismissCreateFolderDialog,
                    onCreate = { name -> viewModel.createFolder(name) }
                )
            }

            appForFolderPicker?.let { app ->
                FolderPickerDialog(
                    app = app,
                    folders = uiState.folders,
                    onDismiss = viewModel::dismissFolderPicker,
                    onToggleFolder = { folderId -> viewModel.toggleAppInFolder(folderId, app.packageName) },
                    onCreateNewFolderForApp = { name -> viewModel.createFolder(name, app.packageName) }
                )
            }

            renamingApp?.let { app ->
                RenameAppDialog(
                    app = app,
                    onDismiss = viewModel::dismissRenameDialog,
                    onSave = { newName -> viewModel.saveCustomAppName(app.packageName, newName) }
                )
            }

            if (showIntentionDialog) {
                DailyIntentionDialog(
                    currentIntention = uiState.preferences.dailyIntention,
                    onDismiss = viewModel::dismissIntentionDialog,
                    onSave = viewModel::saveDailyIntention
                )
            }

            AnimatedVisibility(
                visible = pendingMindfulApp != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                pendingMindfulApp?.let { app ->
                    MindfulPauseOverlay(
                        app = app,
                        dailyIntention = uiState.preferences.dailyIntention,
                        onProceed = { viewModel.launchAppImmediately(app) },
                        onCancel = viewModel::dismissMindfulPause
                    )
                }
            }

            // iOS 18 Left-Edge Hardware Volume Bar HUD (works over Home, Lock Screen & Control Center)
            IosVolumeHudOverlay(
                visible = isVolumeHudVisible,
                volumeFraction = uiState.controlCenter.mediaVolumeFraction,
                lastInteractionToken = volumeHudToken,
                onVolumeChange = viewModel::onVolumeHudDragged,
                onAutoHide = viewModel::hideVolumeHud,
                modifier = Modifier.align(Alignment.TopStart)
            )

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp)
            )
        }
    }
}
