package com.zenui.launcher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenui.launcher.R
import com.zenui.launcher.model.ControlCenterState
import com.zenui.launcher.model.FocusSessionState
import com.zenui.launcher.model.LauncherPreferences
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ZenLockScreenOverlay(
    preferences: LauncherPreferences,
    controlCenter: ControlCenterState,
    focusState: FocusSessionState,
    isDarkTheme: Boolean,
    initialStandByMode: Boolean,
    onUnlock: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    var standByMode by remember(initialStandByMode) { mutableStateOf(initialStandByMode) }
    var nightRedTint by remember { mutableStateOf(false) }

    BackHandler {
        if (standByMode && !initialStandByMode) {
            standByMode = false
        } else {
            onUnlock()
        }
    }

    // Keep screen gently awake only while StandBy Desk Mode is active
    val view = LocalView.current
    DisposableEffect(standByMode) {
        val prev = view.keepScreenOn
        if (standByMode) view.keepScreenOn = true
        onDispose { view.keepScreenOn = prev }
    }

    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            val nowMs = System.currentTimeMillis()
            currentMillis = nowMs
            val waitMs = 60_000L - (nowMs % 60_000L)
            delay(waitMs.coerceAtLeast(1_000L))
        }
    }

    AnimatedContent(
        targetState = standByMode,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "lock_vs_standby"
    ) { isStandBy ->
        if (isStandBy) {
            NightStandByDeskClock(
                currentMillis = currentMillis,
                use24HourClock = preferences.use24HourClock,
                controlCenter = controlCenter,
                focusState = focusState,
                nightRedTint = nightRedTint,
                onToggleNightTint = { nightRedTint = !nightRedTint },
                onSwitchToLockScreen = { standByMode = false },
                onUnlock = onUnlock
            )
        } else {
            LiquidGlassLockScreen(
                currentMillis = currentMillis,
                preferences = preferences,
                controlCenter = controlCenter,
                focusState = focusState,
                isDarkTheme = isDarkTheme,
                onUnlock = onUnlock,
                onToggleFlashlight = onToggleFlashlight,
                onEnterStandBy = { standByMode = true },
                onOpenControlCenter = onOpenControlCenter
            )
        }
    }
}

@Composable
private fun LiquidGlassLockScreen(
    currentMillis: Long,
    preferences: LauncherPreferences,
    controlCenter: ControlCenterState,
    focusState: FocusSessionState,
    isDarkTheme: Boolean,
    onUnlock: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onEnterStandBy: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    var rawDragOffset by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = rawDragOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "lock_drag_offset"
    )
    val unlockProgress = ((-animatedOffset) / 260f).coerceIn(0f, 1f)

    val dateObj = remember(currentMillis) { Date(currentMillis) }
    val timePattern = if (preferences.use24HourClock) "HH:mm" else "h:mm"
    val timeText = remember(currentMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(dateObj)
    }
    val fullDateText = remember(currentMillis) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(dateObj)
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        when {
                            rawDragOffset < -130f -> onUnlock()
                            rawDragOffset > 120f -> {
                                rawDragOffset = 0f
                                onOpenControlCenter()
                            }
                            else -> rawDragOffset = 0f
                        }
                    },
                    onDragCancel = { rawDragOffset = 0f },
                    onVerticalDrag = { _, delta ->
                        rawDragOffset = (rawDragOffset + delta).coerceIn(-360f, 160f)
                    }
                )
            }
            .testTag("zen_liquid_lock_screen")
    ) {
        val isCompactHeight = maxHeight < 700.dp

        // Lightweight atmospheric scrim over the already-rendered root wallpaper (zero double bitmap/overdraw)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = if (isDarkTheme) 0.42f else 0.24f),
                        0.45f to Color.Black.copy(alpha = if (isDarkTheme) 0.24f else 0.14f),
                        1.0f to Color.Black.copy(alpha = if (isDarkTheme) 0.52f else 0.32f)
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, animatedOffset.coerceAtMost(0f).roundToInt()) }
                .alpha(1f - unlockProgress * 0.55f)
                .displayCutoutPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = if (isCompactHeight) 10.dp else 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top iOS Dynamic Island Lock Pill
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF050608))
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 18.dp else 30.dp))

                // Date Header
                Text(
                    text = fullDateText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp
                    ),
                    color = Color.White.copy(alpha = 0.92f)
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                // iOS 27 Liquid Glass Oversized Depth Clock
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (isCompactHeight) 74.sp else 92.sp,
                        lineHeight = if (isCompactHeight) 78.sp else 96.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-2).sp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.96f),
                                Color.White.copy(alpha = 0.72f),
                                primaryColor.copy(alpha = 0.58f)
                            )
                        )
                    ),
                    modifier = Modifier.testTag("lock_screen_clock")
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 22.dp))

                // iOS 27 Liquid Glass Lock Widgets Row (Battery Ring + Thermal + System Mode/Focus)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                ) {
                    LockBatteryRingWidget(
                        percentage = controlCenter.batteryPercentage,
                        isCharging = controlCenter.isCharging,
                        accentColor = primaryColor
                    )

                    LockGlassMetricWidget(
                        icon = Icons.Outlined.Thermostat,
                        valueText = if (controlCenter.batteryTemperatureC > 0f) {
                            String.format(Locale.getDefault(), "%.0f°C", controlCenter.batteryTemperatureC)
                        } else {
                            controlCenter.batteryHealthLabel
                        },
                        label = stringResource(R.string.glance_temp_label),
                        accentColor = primaryColor
                    )

                    LockGlassMetricWidget(
                        icon = if (focusState.isActiveOrPaused) Icons.Filled.Timer else Icons.Filled.Bolt,
                        valueText = if (focusState.isActiveOrPaused) {
                            String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                focusState.remainingSeconds / 60,
                                focusState.remainingSeconds % 60
                            )
                        } else {
                            preferences.systemMode.title.take(7)
                        },
                        label = if (focusState.isActiveOrPaused) stringResource(R.string.live_capsule_focus)
                        else stringResource(R.string.cc_system_mode),
                        accentColor = primaryColor
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 16.dp else 24.dp))

                // Live Activity Liquid Glass Card (Charging / Focus / Daily Memo)
                val showLiveActivity = focusState.isActiveOrPaused ||
                    controlCenter.isCharging ||
                    preferences.dailyIntention.isNotBlank()

                if (showLiveActivity) {
                    LiquidGlassCard(
                        accentColor = primaryColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lock_live_activity_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor.copy(alpha = 0.28f))
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        focusState.isActiveOrPaused -> Icons.Filled.Timer
                                        controlCenter.isCharging -> Icons.Filled.Bolt
                                        else -> Icons.Outlined.Tune
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        focusState.isActiveOrPaused -> stringResource(R.string.lock_live_focus)
                                        controlCenter.isCharging -> stringResource(R.string.lock_live_charging)
                                        else -> stringResource(R.string.daily_intention_label)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = when {
                                        focusState.isActiveOrPaused -> String.format(
                                            Locale.getDefault(),
                                            "%02d:%02d remaining",
                                            focusState.remainingSeconds / 60,
                                            focusState.remainingSeconds % 60
                                        )
                                        controlCenter.isCharging -> {
                                            val volt = if (controlCenter.batteryVoltageV > 0f) {
                                                String.format(Locale.getDefault(), " • %.2fV", controlCenter.batteryVoltageV)
                                            } else ""
                                            "${controlCenter.batteryPercentage}%$volt"
                                        }
                                        else -> preferences.dailyIntention
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bottom Corner iOS 27 Liquid Glass Quick Action Buttons (Flashlight & StandBy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassCircleButton(
                        icon = Icons.Filled.FlashlightOn,
                        contentDescription = stringResource(R.string.cc_flashlight),
                        active = controlCenter.isTorchOn,
                        accentColor = primaryColor,
                        tag = "lock_flashlight_button",
                        onClick = onToggleFlashlight
                    )

                    // Center Unlock Prompt Pill
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onUnlock)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("lock_unlock_pill")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowUp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.lock_swipe_unlock),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }

                    LiquidGlassCircleButton(
                        icon = Icons.Filled.Bedtime,
                        contentDescription = stringResource(R.string.lock_standby_label),
                        active = false,
                        accentColor = primaryColor,
                        tag = "lock_standby_button",
                        onClick = onEnterStandBy
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Luminous Home Bar Indicator
                Box(
                    modifier = Modifier
                        .width(124.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.78f))
                )
            }
        }
    }
}

@Composable
private fun NightStandByDeskClock(
    currentMillis: Long,
    use24HourClock: Boolean,
    controlCenter: ControlCenterState,
    focusState: FocusSessionState,
    nightRedTint: Boolean,
    onToggleNightTint: () -> Unit,
    onSwitchToLockScreen: () -> Unit,
    onUnlock: () -> Unit
) {
    val dateObj = remember(currentMillis) { Date(currentMillis) }
    val hourText = remember(currentMillis, use24HourClock) {
        SimpleDateFormat(if (use24HourClock) "HH" else "hh", Locale.getDefault()).format(dateObj)
    }
    val minuteText = remember(currentMillis) {
        SimpleDateFormat("mm", Locale.getDefault()).format(dateObj)
    }
    val dateText = remember(currentMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj).uppercase(Locale.getDefault())
    }

    val primaryGlow = if (nightRedTint) Color(0xFFFF4D4D) else MaterialTheme.colorScheme.primary
    val textPrimary = if (nightRedTint) Color(0xFFFF6B6B) else Color.White.copy(alpha = 0.94f)
    val textMuted = if (nightRedTint) Color(0xFFCC4444) else Color.White.copy(alpha = 0.56f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("zen_standby_desk_clock")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top StandBy Status Line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.4.sp),
                    color = textMuted
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (controlCenter.isCharging) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = if (nightRedTint) primaryGlow else Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "${controlCenter.batteryPercentage}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = textPrimary
                    )
                }
            }

            // Center Enormous StandBy Night Clock
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = hourText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 96.sp,
                            lineHeight = 98.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = textPrimary
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 84.sp,
                            lineHeight = 88.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = primaryGlow
                    )
                    Text(
                        text = minuteText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 96.sp,
                            lineHeight = 98.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = primaryGlow
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (focusState.isActiveOrPaused) {
                    Surface(
                        shape = CircleShape,
                        color = primaryGlow.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, primaryGlow.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = primaryGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%02d:%02d",
                                    focusState.remainingSeconds / 60,
                                    focusState.remainingSeconds % 60
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = textPrimary
                            )
                        }
                    }
                } else if (controlCenter.batteryTemperatureC > 0f) {
                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%.1f°C • %s",
                            controlCenter.batteryTemperatureC,
                            controlCenter.batteryHealthLabel
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                }
            }

            // Bottom Subtle StandBy Controls (Night Red Tint, Back to Lock, Unlock)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StandByControlPill(
                    icon = Icons.Outlined.NightsStay,
                    label = stringResource(R.string.lock_night_tint),
                    highlighted = nightRedTint,
                    accentColor = primaryGlow,
                    tag = "standby_night_tint_button",
                    onClick = onToggleNightTint,
                    modifier = Modifier.weight(1f)
                )
                StandByControlPill(
                    icon = Icons.Outlined.Lock,
                    label = stringResource(R.string.lock_action_button),
                    highlighted = false,
                    accentColor = primaryGlow,
                    tag = "standby_to_lock_button",
                    onClick = onSwitchToLockScreen,
                    modifier = Modifier.weight(1f)
                )
                StandByControlPill(
                    icon = Icons.Filled.LockOpen,
                    label = stringResource(R.string.lock_exit_standby),
                    highlighted = false,
                    accentColor = primaryGlow,
                    tag = "standby_unlock_button",
                    onClick = onUnlock,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StandByControlPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (highlighted) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f)
        ),
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) accentColor else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) accentColor else Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LockBatteryRingWidget(
    percentage: Int,
    isCharging: Boolean,
    accentColor: Color
) {
    val ringColor = if (isCharging) Color(0xFF10B981) else accentColor
    LiquidGlassCard(
        accentColor = accentColor,
        shape = CircleShape,
        modifier = Modifier.size(74.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(58.dp)) {
                val strokeW = 4.dp.toPx()
                val inset = strokeW / 2f
                val arcSize = Size(size.width - strokeW, size.height - strokeW)
                drawArc(
                    color = Color.White.copy(alpha = 0.20f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * (percentage.coerceIn(0, 100) / 100f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isCharging) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun LockGlassMetricWidget(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    valueText: String,
    label: String,
    accentColor: Color
) {
    LiquidGlassCard(
        accentColor = accentColor,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .width(96.dp)
            .height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.70f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LiquidGlassCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.Black.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.56f),
                        Color.White.copy(alpha = 0.16f),
                        accentColor.copy(alpha = 0.42f)
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}

@Composable
private fun LiquidGlassCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(
                if (active) Color.White.copy(alpha = 0.90f)
                else Color.White.copy(alpha = 0.20f)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.62f),
                        accentColor.copy(alpha = 0.36f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) Color.Black else Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}
