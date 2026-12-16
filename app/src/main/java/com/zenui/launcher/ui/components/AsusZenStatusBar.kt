package com.zenui.launcher.ui.components

import android.media.AudioManager
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.filled.Bluetooth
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
import androidx.compose.ui.composed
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

fun Modifier.zenTopBarPadding(statusBarMode: ZenStatusBarMode): Modifier = composed {
    when (statusBarMode) {
        ZenStatusBarMode.SYSTEM -> this.statusBarsPadding()
        ZenStatusBarMode.ZENUI_CUSTOM -> this
            .displayCutoutPadding()
            .padding(top = ZenStatusBarHeight)
        ZenStatusBarMode.HIDDEN -> this
            .displayCutoutPadding()
            .padding(top = 6.dp)
    }
}

private enum class LiveCapsuleKind { NONE, FOCUS, TORCH, CHARGING, PERFORMANCE }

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

    val capsuleKind = when {
        focusState.isActiveOrPaused -> LiveCapsuleKind.FOCUS
        controlCenterState.isTorchOn -> LiveCapsuleKind.TORCH
        controlCenterState.isCharging -> LiveCapsuleKind.CHARGING
        systemMode == AsusSystemMode.HIGH_PERFORMANCE -> LiveCapsuleKind.PERFORMANCE
        else -> LiveCapsuleKind.NONE
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background.copy(alpha = 0.36f),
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left cluster: ZenUI 17 Clock + Android 17 Live Updates Capsule
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = contentColor,
                    modifier = Modifier.testTag("status_bar_clock")
                )

                AnimatedContent(
                    targetState = capsuleKind,
                    transitionSpec = {
                        (scaleIn(
                            initialScale = 0.82f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn()) togetherWith (scaleOut(targetScale = 0.85f) + fadeOut())
                    },
                    label = "live_updates_capsule"
                ) { kind ->
                    when (kind) {
                        LiveCapsuleKind.FOCUS -> {
                            val mins = focusState.remainingSeconds / 60
                            val secs = focusState.remainingSeconds % 60
                            LiveUpdateCapsulePill(
                                accentColor = primaryColor,
                                onClick = onOpenFocus,
                                tag = "status_live_capsule_focus"
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "%02d:%02d", mins, secs),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        LiveCapsuleKind.TORCH -> {
                            LiveUpdateCapsulePill(
                                accentColor = Color(0xFFF59E0B),
                                onClick = onOpenControlCenter,
                                tag = "status_live_capsule_torch"
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FlashlightOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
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

                        LiveCapsuleKind.CHARGING -> {
                            LiveUpdateCapsulePill(
                                accentColor = Color(0xFF10B981),
                                onClick = onOpenControlCenter,
                                tag = "status_live_capsule_charging"
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${controlCenterState.batteryPercentage}%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        LiveCapsuleKind.PERFORMANCE -> {
                            LiveUpdateCapsulePill(
                                accentColor = primaryColor.copy(alpha = 0.88f),
                                onClick = onOpenControlCenter,
                                tag = "status_live_capsule_perf"
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = "PERF",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        LiveCapsuleKind.NONE -> {
                            if (systemMode == AsusSystemMode.ULTRA_DURABLE) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                            }
                        }
                    }
                }
            }

            // Right cluster: Real Hardware Connectivity, Ringer & ASUS ZenUI 17 Pill Battery
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (controlCenterState.ringerMode) {
                    AudioManager.RINGER_MODE_VIBRATE -> {
                        Icon(
                            imageVector = Icons.Filled.Vibration,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.88f),
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    AudioManager.RINGER_MODE_SILENT -> {
                        Icon(
                            imageVector = Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.88f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                if (controlCenterState.isBluetoothEnabled) {
                    Icon(
                        imageVector = Icons.Filled.Bluetooth,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.88f),
                        modifier = Modifier.size(13.dp)
                    )
                }

                if (controlCenterState.isAirplaneMode) {
                    Icon(
                        imageVector = Icons.Filled.AirplanemodeActive,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.88f),
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    if (controlCenterState.isWifiConnected) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.92f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (controlCenterState.isMobileConnected) {
                        Icon(
                            imageVector = Icons.Filled.SignalCellularAlt,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.92f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(1.dp))

                AsusZenBatteryPill(
                    percentage = controlCenterState.batteryPercentage,
                    isCharging = controlCenterState.isCharging,
                    contentColor = contentColor
                )
            }
        }
    }
}

@Composable
private fun LiveUpdateCapsulePill(
    accentColor: Color,
    onClick: () -> Unit,
    tag: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.92f),
                        accentColor.copy(alpha = 0.72f)
                    )
                )
            )
            .border(0.75.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        content()
    }
}

@Composable
private fun AsusZenBatteryPill(
    percentage: Int,
    isCharging: Boolean,
    contentColor: Color
) {
    val clampedPct = percentage.coerceIn(0, 100)
    val fillFraction = clampedPct / 100f
    val fillColor = when {
        isCharging -> Color(0xFF10B981)
        clampedPct <= 20 -> Color(0xFFF59E0B)
        else -> contentColor.copy(alpha = 0.90f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "$clampedPct%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = contentColor.copy(alpha = 0.92f)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(
                        width = 1.dp,
                        color = contentColor.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(1.5.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFraction.coerceAtLeast(0.08f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.5.dp))
                        .background(fillColor)
                )
                if (isCharging) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.Center)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .padding(start = 1.dp)
                    .width(2.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                    .background(contentColor.copy(alpha = 0.55f))
            )
        }
    }
}
