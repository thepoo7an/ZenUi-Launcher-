package com.zenui.launcher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenui.launcher.R
import com.zenui.launcher.model.AsusSystemMode
import com.zenui.launcher.model.DesktopGridItem
import com.zenui.launcher.model.EdgeToolSide
import com.zenui.launcher.model.FocusSessionState
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.ZenAccentPalette
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.model.ZenStatusBarMode
import com.zenui.launcher.ui.LauncherUiState
import com.zenui.launcher.ui.components.AppIconBadge
import com.zenui.launcher.ui.components.AsusEdgeToolHandle
import com.zenui.launcher.ui.components.ZenFolderTile
import com.zenui.launcher.ui.components.ZenHomeClockWidget
import com.zenui.launcher.ui.components.zenTopBarPadding
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    focusState: FocusSessionState,
    isOptimizing: Boolean,
    onQuickOptimize: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onFolderClick: (String) -> Unit,
    onCreateFolderClick: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenEdgeTool: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onHomeDoubleTap: () -> Unit,
    onCycleClockStyle: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditIntention: () -> Unit,
    onSelectSystemMode: (AsusSystemMode) -> Unit,
    onSelectAccent: (ZenAccentPalette) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 })
    var verticalDrag by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onHomeDoubleTap() })
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDrag = 0f },
                    onDragEnd = {
                        when {
                            verticalDrag < -100f -> onOpenDrawer()
                            verticalDrag > 100f -> onOpenControlCenter()
                        }
                        verticalDrag = 0f
                    },
                    onVerticalDrag = { _, delta -> verticalDrag += delta }
                )
            }
            .zenTopBarPadding(uiState.preferences.statusBarMode)
            .navigationBarsPadding()
    ) {
        // Adapts cleanly to compact 5.2" 16:9 displays like ASUS ZenFone 3 ZE520KL (~640dp height)
        val isCompactHeight = maxHeight < 700.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    AsusSystemHubPage(
                        uiState = uiState,
                        isOptimizing = isOptimizing,
                        onQuickOptimize = onQuickOptimize,
                        onSelectSystemMode = onSelectSystemMode,
                        onSelectAccent = onSelectAccent,
                        onEditIntention = onEditIntention,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenSettings = onOpenSettings
                    )
                } else {
                    AsusDesktopPage(
                        uiState = uiState,
                        focusState = focusState,
                        isCompactHeight = isCompactHeight,
                        onAppClick = onAppClick,
                        onAppLongClick = onAppLongClick,
                        onFolderClick = onFolderClick,
                        onCreateFolderClick = onCreateFolderClick,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenLockScreen = onOpenLockScreen,
                        onCycleClockStyle = onCycleClockStyle,
                        onOpenSearch = onOpenSearch,
                        onOpenFocus = onOpenFocus,
                        onOpenSettings = onOpenSettings
                    )
                }
            }

            // ASUS Page Dots Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = if (isCompactHeight) 3.dp else 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(5.dp)
                            .width(if (active) 18.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                            )
                    )
                }
            }

            // ASUS Glassmorphic Bottom Dock
            AsusGlassDock(
                dockApps = uiState.dockApps,
                iconShape = uiState.preferences.iconShape,
                iconPackStyle = uiState.preferences.iconPackStyle,
                isCompactHeight = isCompactHeight,
                onAppClick = onAppClick,
                onAppLongClick = onAppLongClick,
                onOpenDrawer = onOpenDrawer
            )
        }

        // ASUS Edge Tool Floating Handle (right or left edge)
        if (uiState.preferences.edgeToolEnabled) {
            AsusEdgeToolHandle(
                side = uiState.preferences.edgeToolSide,
                onOpen = onOpenEdgeTool,
                modifier = Modifier.align(
                    if (uiState.preferences.edgeToolSide == EdgeToolSide.RIGHT) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    }
                )
            )
        }
    }
}

@Composable
private fun AsusDesktopPage(
    uiState: LauncherUiState,
    focusState: FocusSessionState,
    isCompactHeight: Boolean,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onFolderClick: (String) -> Unit,
    onCreateFolderClick: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onCycleClockStyle: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val prefs = uiState.preferences
    val cc = uiState.controlCenter
    val tileSize = if (isCompactHeight) 48.dp else 54.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isCompactHeight) 16.dp else 20.dp)
    ) {
        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

        // Top ASUS Quick Status, Control Center Pull Pill & New Folder Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpenControlCenter)
                    .testTag("home_control_center_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = stringResource(R.string.cc_title),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.cc_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (prefs.statusBarMode != ZenStatusBarMode.ZENUI_CUSTOM) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (cc.isCharging) Icons.Outlined.BatteryChargingFull
                                else Icons.Outlined.BatteryStd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${cc.batteryPercentage}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenLockScreen,
                    modifier = Modifier.testTag("home_lock_screen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.lock_action_button),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onCreateFolderClick,
                    modifier = Modifier.testTag("home_new_folder_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CreateNewFolder,
                        contentDescription = stringResource(R.string.folder_new),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_style_studio_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

        // Expressive Android 17 / ZenUI / Analog Liquid Glass Clock Widget (long-press to switch)
        ZenHomeClockWidget(
            clockStyle = prefs.clockStyle,
            use24HourClock = prefs.use24HourClock,
            systemMode = prefs.systemMode,
            dailyIntention = prefs.dailyIntention,
            controlCenter = cc,
            focusState = focusState,
            isCompactHeight = isCompactHeight,
            onCycleClockStyle = onCycleClockStyle,
            onOpenFocus = onOpenFocus
        )

        Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 16.dp))

        // ASUS Home Desktop Grid (Folders + Pinned Apps)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (uiState.desktopItems.isEmpty() && !uiState.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.favorites_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.favorites_empty_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(prefs.gridColumns),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_desktop_grid"),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
                ) {
                    items(
                        items = uiState.desktopItems,
                        key = { it.key }
                    ) { item ->
                        when (item) {
                            is DesktopGridItem.FolderItem -> {
                                ZenFolderTile(
                                    folder = item.folder,
                                    iconShape = prefs.iconShape,
                                    iconPackStyle = prefs.iconPackStyle,
                                    tileSize = tileSize,
                                    onClick = { onFolderClick(item.folder.id) }
                                )
                            }

                            is DesktopGridItem.AppItem -> {
                                AsusDesktopAppTile(
                                    app = item.app,
                                    iconShape = prefs.iconShape,
                                    iconPackStyle = prefs.iconPackStyle,
                                    tileSize = tileSize,
                                    onClick = { onAppClick(item.app) },
                                    onLongClick = { onAppLongClick(item.app) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ASUS Search & Quick Focus Pill
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (isCompactHeight) 4.dp else 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSearch)
                        .padding(vertical = if (isCompactHeight) 10.dp else 12.dp)
                        .testTag("home_search_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.action_search),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.home_search_pill_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onOpenFocus,
                    modifier = Modifier.testTag("home_focus_shortcut_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SelfImprovement,
                        contentDescription = stringResource(R.string.nav_focus),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AsusSystemHubPage(
    uiState: LauncherUiState,
    isOptimizing: Boolean,
    onQuickOptimize: () -> Unit,
    onSelectSystemMode: (AsusSystemMode) -> Unit,
    onSelectAccent: (ZenAccentPalette) -> Unit,
    onEditIntention: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val cc = uiState.controlCenter
    val prefs = uiState.preferences

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.zenui_brand_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.glance_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("hub_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = stringResource(R.string.nav_settings),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // ASUS System Mode Switcher Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.glance_system_mode),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = prefs.systemMode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SystemModeChip(
                            mode = AsusSystemMode.DYNAMIC,
                            selected = prefs.systemMode == AsusSystemMode.DYNAMIC,
                            onClick = { onSelectSystemMode(AsusSystemMode.DYNAMIC) },
                            modifier = Modifier.weight(1f)
                        )
                        SystemModeChip(
                            mode = AsusSystemMode.HIGH_PERFORMANCE,
                            selected = prefs.systemMode == AsusSystemMode.HIGH_PERFORMANCE,
                            onClick = { onSelectSystemMode(AsusSystemMode.HIGH_PERFORMANCE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SystemModeChip(
                            mode = AsusSystemMode.DURABLE,
                            selected = prefs.systemMode == AsusSystemMode.DURABLE,
                            onClick = { onSelectSystemMode(AsusSystemMode.DURABLE) },
                            modifier = Modifier.weight(1f)
                        )
                        SystemModeChip(
                            mode = AsusSystemMode.ULTRA_DURABLE,
                            selected = prefs.systemMode == AsusSystemMode.ULTRA_DURABLE,
                            onClick = { onSelectSystemMode(AsusSystemMode.ULTRA_DURABLE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // ASUS Mobile Manager Mini: Real Hardware Telemetry (RAM, Storage, Battery, Real Temp & Boost)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.glance_device_health),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Thermostat,
                                contentDescription = stringResource(R.string.glance_temp_label),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (cc.batteryTemperatureC > 0f) {
                                    String.format(Locale.getDefault(), "%.1f°C • %s", cc.batteryTemperatureC, cc.batteryHealthLabel)
                                } else {
                                    cc.batteryHealthLabel
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                val ramRatio = if (cc.totalRamGb > 0f) (cc.usedRamGb / cc.totalRamGb).coerceIn(0f, 1f) else 0f
                val storageRatio = if (cc.totalStorageGb > 0f) (cc.usedStorageGb / cc.totalStorageGb).coerceIn(0f, 1f) else 0f

                TelemetryBarRow(
                    icon = Icons.Outlined.Memory,
                    label = stringResource(R.string.glance_ram_label),
                    valueText = String.format(Locale.getDefault(), "%.1f / %.1f GB", cc.usedRamGb, cc.totalRamGb),
                    progress = ramRatio
                )

                TelemetryBarRow(
                    icon = Icons.Outlined.Storage,
                    label = stringResource(R.string.glance_storage_label),
                    valueText = String.format(Locale.getDefault(), "%.1f / %.1f GB", cc.usedStorageGb, cc.totalStorageGb),
                    progress = storageRatio
                )

                val batteryExtra = if (cc.batteryVoltageV > 0f) {
                    String.format(Locale.getDefault(), "%d%% • %.2fV", cc.batteryPercentage, cc.batteryVoltageV)
                } else {
                    "${cc.batteryPercentage}%"
                }
                TelemetryBarRow(
                    icon = if (cc.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryStd,
                    label = stringResource(R.string.glance_battery_label),
                    valueText = batteryExtra,
                    progress = cc.batteryPercentage / 100f
                )

                FilledTonalButton(
                    onClick = onQuickOptimize,
                    enabled = !isOptimizing,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hub_quick_boost_button")
                ) {
                    if (isOptimizing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isOptimizing) R.string.glance_boosting else R.string.glance_boost_button
                        )
                    )
                }
            }
        }

        // Quick Memo / Daily Intention Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onEditIntention)
                .testTag("hub_daily_memo_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.daily_intention_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = prefs.dailyIntention.ifBlank {
                            stringResource(R.string.daily_intention_placeholder)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.daily_intention_dialog_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Live Accent + Control Center Button
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.glance_quick_style),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ZenAccentPalette.entries.take(5).forEach { palette ->
                        val selected = prefs.accentPalette == palette
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(palette.hexPreview))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface
                                    else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { onSelectAccent(palette) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenControlCenter,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hub_open_control_center_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.glance_open_control_center))
                }
            }
        }
    }
}

@Composable
private fun SystemModeChip(
    mode: AsusSystemMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("system_mode_${mode.name.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = mode.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TelemetryBarRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    progress: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AsusDesktopAppTile(
    app: InstalledApp,
    iconShape: ZenIconShape,
    iconPackStyle: ZenIconPackStyle,
    tileSize: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 4.dp)
            .testTag("desktop_app_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            AppIconBadge(
                app = app,
                iconShape = iconShape,
                iconPackStyle = iconPackStyle,
                size = tileSize
            )
            if (app.isMindful) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                )
            }
        }
        Text(
            text = app.displayLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AsusGlassDock(
    dockApps: List<InstalledApp>,
    iconShape: ZenIconShape,
    iconPackStyle: ZenIconPackStyle,
    isCompactHeight: Boolean,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val iconSize = if (isCompactHeight) 42.dp else 46.dp

    Surface(
        shape = RoundedCornerShape(if (isCompactHeight) 24.dp else 28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.34f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (isCompactHeight) 14.dp else 18.dp,
                end = if (isCompactHeight) 14.dp else 18.dp,
                bottom = if (isCompactHeight) 8.dp else 12.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = if (isCompactHeight) 6.dp else 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(4).forEach { app ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) }
                        )
                        .testTag("dock_app_${app.packageName}"),
                    contentAlignment = Alignment.Center
                ) {
                    AppIconBadge(
                        app = app,
                        iconShape = iconShape,
                        iconPackStyle = iconPackStyle,
                        size = iconSize
                    )
                }
            }

            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("dock_apps_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = stringResource(R.string.nav_apps),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}
