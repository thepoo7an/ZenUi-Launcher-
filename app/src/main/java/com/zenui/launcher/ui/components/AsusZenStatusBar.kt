package com.zenui.launcher.ui.components

import android.media.AudioManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenui.launcher.R
import com.zenui.launcher.model.AsusSystemMode
import com.zenui.launcher.model.ControlCenterState
import com.zenui.launcher.model.FocusSessionState
import com.zenui.launcher.model.ZenStatusBarMode
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val ZenStatusBarHeight = 44.dp

fun Modifier.zenTopBarPadding(statusBarMode: ZenStatusBarMode): Modifier = when (statusBarMode) {
    ZenStatusBarMode.SYSTEM -> this.statusBarsPadding()
    ZenStatusBarMode.ZENUI_CUSTOM -> this
        .displayCutoutPadding()
        .padding(top = ZenStatusBarHeight)
    ZenStatusBarMode.HIDDEN -> this
        .displayCutoutPadding()
        .padding(top = 6.dp)
}

private enum class DynamicIslandKind { IDLE, FOCUS, TORCH, CHARGING, PERFORMANCE }

@Composable
fun AsusZenStatusBar(
    controlCenterState: ControlCenterState,
    focusState: FocusSessionState,
    use24HourClock: Boolean,
    systemMode: AsusSystemMode,
    onOpenControlCenter: () -> Unit,
    onOpenFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var dragY by remember { mutableFloatStateOf(0f) }

    // Minute-aligned ticker: zero per-second recomposition overhead on ZenFone 3
    LaunchedEffect(Unit) {
        while (true) {
            val nowMs = System.currentTimeMillis()
            currentMillis = nowMs
            val waitMs = 60_000L - (nowMs % 60_000L)
            delay(waitMs.coerceAtLeast(1_000L))
        }
    }

    val timePattern = if (use24HourClock) "HH:mm" else "h:mm"
    val timeText = remember(currentMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentMillis))
    }

    val openDesc = stringResource(R.string.status_bar_open_cc_desc)
    val contentColor = MaterialTheme.colorScheme.onBackground
    val primaryColor = MaterialTheme.colorScheme.primary

    val islandKind = when {
        focusState.isActiveOrPaused -> DynamicIslandKind.FOCUS
        controlCenterState.isTorchOn -> DynamicIslandKind.TORCH
        controlCenterState.isCharging -> DynamicIslandKind.CHARGING
        systemMode == AsusSystemMode.HIGH_PERFORMANCE -> DynamicIslandKind.PERFORMANCE
        else -> DynamicIslandKind.IDLE
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background.copy(alpha = 0.30f),
                        Color.Transparent
                    )
                )
            )
            .displayCutoutPadding()
            .semantics { contentDescription = openDesc }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragY = 0f },
                    onDragEnd = {
                        if (dragY > 30f) onOpenControlCenter()
                        dragY = 0f
                    },
                    onVerticalDrag = { _, delta -> dragY += delta }
                )
            }
            .height(48.dp)
            .clickable(onClick = onOpenControlCenter)
            .testTag("asus_zen_status_bar"),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Left: Signature iPhone bold clock + ringer status
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp
                    ),
                    color = contentColor,
                    modifier = Modifier.testTag("status_bar_clock")
                )
                when (controlCenterState.ringerMode) {
                    AudioManager.RINGER_MODE_SILENT -> {
                        Icon(
                            imageVector = Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            tint = Color(0xFFFF453A),
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    AudioManager.RINGER_MODE_VIBRATE -> {
                        Icon(
                            imageVector = Icons.Filled.Vibration,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            // Center: Interactive iOS Dynamic Island Pill
            IosDynamicIsland(
                kind = islandKind,
                focusState = focusState,
                controlCenterState = controlCenterState,
                primaryColor = primaryColor,
                onClick = {
                    if (islandKind == DynamicIslandKind.FOCUS) onOpenFocus()
                    else onOpenControlCenter()
                },
                modifier = Modifier.align(Alignment.Center)
            )

            // Right: Clean iOS Signal, Wi-Fi & Rounded Capsule Battery
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (controlCenterState.isAirplaneMode) {
                    Icon(
                        imageVector = Icons.Filled.AirplanemodeActive,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.92f),
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    if (controlCenterState.isMobileConnected) {
                        Icon(
                            imageVector = Icons.Filled.SignalCellularAlt,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.94f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (controlCenterState.isWifiConnected) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.94f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                IosBatteryIndicator(
                    percentage = controlCenterState.batteryPercentage,
                    isCharging = controlCenterState.isCharging,
                    contentColor = contentColor
                )
            }
        }
    }
}

@Composable
private fun IosDynamicIsland(
    kind: DynamicIslandKind,
    focusState: FocusSessionState,
    controlCenterState: ControlCenterState,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpanded = kind != DynamicIslandKind.IDLE
    val borderColor = when (kind) {
        DynamicIslandKind.FOCUS -> primaryColor.copy(alpha = 0.65f)
        DynamicIslandKind.TORCH -> Color(0xFFFFB340).copy(alpha = 0.70f)
        DynamicIslandKind.CHARGING -> Color(0xFF30D158).copy(alpha = 0.65f)
        DynamicIslandKind.PERFORMANCE -> primaryColor.copy(alpha = 0.55f)
        DynamicIslandKind.IDLE -> Color.White.copy(alpha = 0.14f)
    }

    Box(
        modifier = modifier
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(CircleShape)
            .background(Color(0xFF050608))
            .border(0.75.dp, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (isExpanded) 11.dp else 10.dp,
                vertical = if (isExpanded) 4.dp else 4.dp
            )
            .testTag("ios_dynamic_island"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = kind,
            transitionSpec = {
                (scaleIn(
                    initialScale = 0.85f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn()) togetherWith (scaleOut(targetScale = 0.88f) + fadeOut())
            },
            label = "dynamic_island_content"
        ) { state ->
            when (state) {
                DynamicIslandKind.IDLE -> {
                    Row(
                        modifier = Modifier
                            .width(56.dp)
                            .height(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        // Subtle glass lens ring inside idle Dynamic Island
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF131A26))
                                .border(0.75.dp, Color(0xFF283A5A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(3.5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF3A5C99).copy(alpha = 0.7f))
                            )
                        }
                    }
                }

                DynamicIslandKind.FOCUS -> {
                    val mins = focusState.remainingSeconds / 60
                    val secs = focusState.remainingSeconds % 60
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("status_live_capsule_focus")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                DynamicIslandKind.TORCH -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.testTag("status_live_capsule_torch")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlashlightOn,
                            contentDescription = null,
                            tint = Color(0xFFFFB340),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = stringResource(R.string.live_capsule_torch),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White
                        )
                    }
                }

                DynamicIslandKind.CHARGING -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.testTag("status_live_capsule_charging")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = Color(0xFF30D158),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${controlCenterState.batteryPercentage}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF30D158)
                        )
                    }
                }

                DynamicIslandKind.PERFORMANCE -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("status_live_capsule_perf")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IosBatteryIndicator(
    percentage: Int,
    isCharging: Boolean,
    contentColor: Color
) {
    val clampedPct = percentage.coerceIn(0, 100)
    val fillFraction = clampedPct / 100f
    val fillColor = when {
        isCharging -> Color(0xFF30D158) // iOS System Green
        clampedPct <= 20 -> Color(0xFFFF453A) // iOS System Red
        else -> contentColor.copy(alpha = 0.92f)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.5.dp))
                .border(
                    width = 1.dp,
                    color = contentColor.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(4.5.dp)
                )
                .padding(1.5.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fillFraction.coerceAtLeast(0.12f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(fillColor)
            )
            // iOS-style centered bold battery number inside pill
            val textColor = when {
                isCharging -> Color.Black.copy(alpha = 0.85f)
                clampedPct > 45 -> MaterialTheme.colorScheme.background
                else -> contentColor
            }
            Text(
                text = "$clampedPct",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp
                ),
                color = textColor,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Box(
            modifier = Modifier
                .padding(start = 1.dp)
                .width(1.8.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(contentColor.copy(alpha = 0.55f))
        )
    }
}
