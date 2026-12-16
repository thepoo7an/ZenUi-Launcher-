package com.zenui.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import kotlinx.coroutines.delay

/**
 * Authentic iOS 18 Left-Edge Vertical Frosted Volume Pill HUD.
 * Pops out beside the hardware volume buttons, expands while adjusting/dragging,
 * slims down to a sleek glass line after ~750ms, and auto-hides after ~2.2s.
 */
@Composable
fun IosVolumeHudOverlay(
    visible: Boolean,
    volumeFraction: Float,
    lastInteractionToken: Long,
    onVolumeChange: (Float) -> Unit,
    onAutoHide: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(true) }
    var trackHeightPx by remember { mutableFloatStateOf(1f) }
    var localVolume by remember { mutableFloatStateOf(volumeFraction.coerceIn(0f, 1f)) }

    LaunchedEffect(volumeFraction) {
        if (!isDragging) {
            localVolume = volumeFraction.coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(visible, lastInteractionToken, isDragging) {
        if (!visible) return@LaunchedEffect
        isExpanded = true
        if (isDragging) return@LaunchedEffect
        delay(750L)
        isExpanded = false
        delay(1450L)
        onAutoHide()
    }

    val pillWidth by animateDpAsState(
        targetValue = if (isExpanded || isDragging) 28.dp else 10.dp,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ios_volume_pill_width"
    )

    val animatedFill by animateFloatAsState(
        targetValue = localVolume.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ios_volume_fill"
    )

    val volumeDesc = stringResource(R.string.ios_volume_hud_desc)

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            initialOffsetX = { -it }
        ) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
        modifier = modifier
            .padding(start = 6.dp, top = 110.dp)
    ) {
        // 48dp minimum interactive touch target wrapping the sleek 10dp-28dp visual pill
        Box(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .height(164.dp)
                .semantics { contentDescription = volumeDesc }
                .onSizeChanged { sz ->
                    if (sz.height > 0) trackHeightPx = sz.height.toFloat()
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val next = (1f - (offset.y / trackHeightPx)).coerceIn(0f, 1f)
                        localVolume = next
                        isExpanded = true
                        onVolumeChange(next)
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            isDragging = true
                            isExpanded = true
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val deltaFraction = -dragAmount / trackHeightPx
                            val next = (localVolume + deltaFraction).coerceIn(0f, 1f)
                            localVolume = next
                            onVolumeChange(next)
                        }
                    )
                }
                .testTag("ios_volume_hud"),
            contentAlignment = Alignment.CenterStart
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xD91A1D24),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.28f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .width(pillWidth)
                    .height(156.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                ) {
                    // Rising luminous iOS white volume fill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedFill)
                            .align(Alignment.BottomCenter)
                            .background(Color.White.copy(alpha = 0.94f))
                    )

                    // Dynamic speaker icon shown when expanded
                    if (pillWidth >= 20.dp) {
                        val icon = when {
                            animatedFill <= 0.01f -> Icons.AutoMirrored.Filled.VolumeOff
                            animatedFill < 0.45f -> Icons.AutoMirrored.Filled.VolumeDown
                            else -> Icons.AutoMirrored.Filled.VolumeUp
                        }
                        val iconTint = if (animatedFill > 0.20f) {
                            Color(0xFF1A1D24)
                        } else {
                            Color.White.copy(alpha = 0.88f)
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
