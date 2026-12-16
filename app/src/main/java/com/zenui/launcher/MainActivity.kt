package com.zenui.launcher

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenui.launcher.model.LauncherRoute
import com.zenui.launcher.ui.LauncherViewModel
import com.zenui.launcher.ui.components.AppActionsBottomSheet
import com.zenui.launcher.ui.components.DailyIntentionDialog
import com.zenui.launcher.ui.components.MindfulPauseOverlay
import com.zenui.launcher.ui.components.RenameAppDialog
import com.zenui.launcher.ui.components.ZenBackdrop
import com.zenui.launcher.ui.screens.AppDrawerScreen
import com.zenui.launcher.ui.screens.FocusScreen
import com.zenui.launcher.ui.screens.HomeScreen
import com.zenui.launcher.ui.screens.SettingsScreen
import com.zenui.launcher.ui.theme.ZenUILauncherTheme
import com.zenui.launcher.ui.theme.isZenDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZenLauncherRoot(
                onDarkThemeChanged = { dark ->
                    val style = if (dark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                }
            )
        }
    }
}

@Composable
private fun ZenLauncherRoot(
    onDarkThemeChanged: (Boolean) -> Unit,
    viewModel: LauncherViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedAppForActions by viewModel.selectedAppForActions.collectAsStateWithLifecycle()
    val renamingApp by viewModel.renamingApp.collectAsStateWithLifecycle()
    val pendingMindfulApp by viewModel.pendingMindfulApp.collectAsStateWithLifecycle()
    val showIntentionDialog by viewModel.showIntentionDialog.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val isDark = isZenDarkTheme(uiState.preferences.themeMode)
    LaunchedEffect(isDark) {
        onDarkThemeChanged(isDark)
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var autoFocusDrawerSearch by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbarMessage()
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val isHomeRoute = currentBackStackEntry?.destination?.route
        ?.contains("Home") != false

    ZenUILauncherTheme(themeMode = uiState.preferences.themeMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Shared persistent Zen Canvas Backdrop across all destinations
            ZenBackdrop(
                wallpaper = uiState.preferences.wallpaper,
                isDarkTheme = isDark,
                dimStrength = if (isHomeRoute) 0.34f else 0.78f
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
                        onAppClick = viewModel::onAppClicked,
                        onAppLongClick = viewModel::openAppActions,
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
                        onEditIntention = viewModel::openIntentionDialog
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
                        onAppClick = viewModel::onAppClicked,
                        onAppLongClick = viewModel::openAppActions,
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
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<LauncherRoute.Settings>(
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    SettingsScreen(
                        uiState = uiState,
                        onSelectTheme = viewModel::setThemeMode,
                        onSelectWallpaper = viewModel::setWallpaper,
                        onToggle24HourClock = viewModel::setUse24HourClock,
                        onToggleShowIcons = viewModel::setShowAppIcons,
                        onToggleMonochromeIcons = viewModel::setMonochromeIcons,
                        onToggleCenterAlignment = viewModel::setCenterAlignment,
                        onUnhideApp = { pkg -> viewModel.setAppHidden(pkg, hidden = false) },
                        onRemoveMindfulApp = viewModel::toggleMindfulApp,
                        onSetDefaultLauncher = viewModel::openHomeLauncherSettings,
                        onRefreshApps = viewModel::refreshInstalledApps,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // App Long-Press Action Sheet
            selectedAppForActions?.let { app ->
                AppActionsBottomSheet(
                    app = app,
                    monochromeIcons = uiState.preferences.monochromeIcons,
                    onDismiss = viewModel::dismissAppActions,
                    onOpen = {
                        viewModel.dismissAppActions()
                        viewModel.onAppClicked(app)
                    },
                    onTogglePin = { viewModel.togglePinApp(app.packageName) },
                    onRename = { viewModel.startRenamingApp(app) },
                    onToggleMindful = { viewModel.toggleMindfulApp(app.packageName) },
                    onHide = { viewModel.setAppHidden(app.packageName, hidden = true) },
                    onAppInfo = { viewModel.openAppInfo(app.packageName) }
                )
            }

            // Rename App Dialog
            renamingApp?.let { app ->
                RenameAppDialog(
                    app = app,
                    onDismiss = viewModel::dismissRenameDialog,
                    onSave = { newName -> viewModel.saveCustomAppName(app.packageName, newName) }
                )
            }

            // Daily Intention Dialog
            if (showIntentionDialog) {
                DailyIntentionDialog(
                    currentIntention = uiState.preferences.dailyIntention,
                    onDismiss = viewModel::dismissIntentionDialog,
                    onSave = viewModel::saveDailyIntention
                )
            }

            // Full-Screen Mindful Pause Overlay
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
