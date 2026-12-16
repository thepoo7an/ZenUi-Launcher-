package com.zenui.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenui.launcher.R
import com.zenui.launcher.model.AsusSystemMode
import com.zenui.launcher.model.ControlCenterState
import com.zenui.launcher.model.FocusSessionState
import com.zenui.launcher.model.ZenClockStyle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ZenHomeClockWidget(
    clockStyle: ZenClockStyle,
    use24HourClock: Boolean,
    systemMode: AsusSystemMode,
    dailyIntention: String,
    controlCenter: ControlCenterState,
    focusState: FocusSessionState,
    isCompactHeight: Boolean,
    onCycleClockStyle: () -> Unit,
    onOpenFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Syncs to the top of each minute so the UI never recomposes needlessly every second
    LaunchedEffect(Unit) {
        while (true) {
            val nowMs = System.currentTimeMillis()
            currentMillis = nowMs
            val waitMs = 60_000L - (nowMs % 60_000L)
            delay(waitMs.coerceAtLeast(1_000L))
        }
    }

    val dateObj = remember(currentMillis) { Date(currentMillis) }
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (isCompactHeight) 22.dp else 28.dp))
            .combinedClickable(
                onClick = { if (focusState.isActiveOrPaused) onOpenFocus() },
                onLongClick = onCycleClockStyle
            )
            .testTag("home_clock_widget")
    ) {
        when (clockStyle) {
            ZenClockStyle.STACKED_EDITORIAL -> {
                Android17EditorialClock(
                    dateObj = dateObj,
                    use24HourClock = use24HourClock,
                    systemMode = systemMode,
                    dailyIntention = dailyIntention,
                    controlCenter = controlCenter,
                    focusState = focusState,
                    isCompactHeight = isCompactHeight,
                    primaryColor = primaryColor
                )
            }

            ZenClockStyle.ZENUI_CARD -> {
                ZenUiGlassCardClock(
                    dateObj = dateObj,
                    use24HourClock = use24HourClock,
                    systemMode = systemMode,
                    isCompactHeight = isCompactHeight
                )
            }

            ZenClockStyle.ANALOG_GLASS -> {
                AnalogLiquidGlassClock(
                    currentMillis = currentMillis,
                    dateObj = dateObj,
                    systemMode = systemMode,
                    dailyIntention = dailyIntention,
                    controlCenter = controlCenter,
                    focusState = focusState,
                    isCompactHeight = isCompactHeight,
                    primaryColor = primaryColor
                )
            }
        }
    }
}

@Composable
private fun Android17EditorialClock(
    dateObj: Date,
    use24HourClock: Boolean,
    systemMode: AsusSystemMode,
    dailyIntention: String,
    controlCenter: ControlCenterState,
    focusState: FocusSessionState,
    isCompactHeight: Boolean,
    primaryColor: Color
) {
    val hourText = remember(dateObj, use24HourClock) {
        SimpleDateFormat(if (use24HourClock) "HH" else "hh", Locale.getDefault()).format(dateObj)
    }
    val minuteText = remember(dateObj) {
        SimpleDateFormat("mm", Locale.getDefault()).format(dateObj)
    }
    val dateLine = remember(dateObj) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(dateObj)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.34f),
                        primaryColor.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        primaryColor.copy(alpha = 0.25f)
                    )
                ),
                shape = RoundedCornerShape(if (isCompactHeight) 22.dp else 28.dp)
            )
            .padding(
                horizontal = if (isCompactHeight) 16.dp else 20.dp,
                vertical = if (isCompactHeight) 10.dp else 14.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Expressive Two-Line Stacked Android 17 / iOS 27 Numerals
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = hourText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (isCompactHeight) 36.sp else 44.sp,
                        lineHeight = if (isCompactHeight) 36.sp else 44.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("home_clock_text")
                )
                Text(
                    text = minuteText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (isCompactHeight) 36.sp else 44.sp,
                        lineHeight = if (isCompactHeight) 36.sp else 44.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryColor
                )
            }

            // At-a-Glance Smart Strip
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = dateLine,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val glanceText = when {
                    focusState.isActiveOrPaused -> String.format(
                        Locale.getDefault(),
                        "Focus • %02d:%02d left",
                        focusState.remainingSeconds / 60,
                        focusState.remainingSeconds % 60
                    )
                    dailyIntention.isNotBlank() -> dailyIntention
                    controlCenter.batteryTemperatureC > 0f -> String.format(
                        Locale.getDefault(),
                        "%.1f°C • %s",
                        controlCenter.batteryTemperatureC,
                        controlCenter.batteryHealthLabel
                    )
                    else -> systemMode.subtitle
                }

                Text(
                    text = glanceText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (focusState.isActiveOrPaused) Icons.Filled.Timer else Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (focusState.isActiveOrPaused) stringResource(R.string.live_capsule_focus)
                                else systemMode.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    if (controlCenter.batteryTemperatureC > 0f && dailyIntention.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Thermostat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%.0f°C", controlCenter.batteryTemperatureC),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZenUiGlassCardClock(
    dateObj: Date,
    use24HourClock: Boolean,
    systemMode: AsusSystemMode,
    isCompactHeight: Boolean
) {
    val timePattern = if (use24HourClock) "HH:mm" else "h:mm"
    val timeText = remember(dateObj, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(dateObj)
    }
    val amPmText = remember(dateObj) {
        SimpleDateFormat("a", Locale.getDefault()).format(dateObj).uppercase(Locale.getDefault())
    }
    val dateText = remember(dateObj) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj)
    }

    Surface(
        shape = RoundedCornerShape(if (isCompactHeight) 22.dp else 28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isCompactHeight) 18.dp else 22.dp,
                    vertical = if (isCompactHeight) 12.dp else 18.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.zenui_brand_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = systemMode.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        style = if (isCompactHeight) {
                            MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp, lineHeight = 52.sp)
                        } else {
                            MaterialTheme.typography.displayLarge
                        },
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("home_clock_text")
                    )
                    if (!use24HourClock) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = amPmText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = if (isCompactHeight) 8.dp else 12.dp)
                        )
                    }
                }

                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = if (isCompactHeight) 8.dp else 10.dp)
                )
            }
        }
    }
}

@Composable
private fun AnalogLiquidGlassClock(
    currentMillis: Long,
    dateObj: Date,
    systemMode: AsusSystemMode,
    dailyIntention: String,
    controlCenter: ControlCenterState,
    focusState: FocusSessionState,
    isCompactHeight: Boolean,
    primaryColor: Color
) {
    val calendar = remember(currentMillis) {
        Calendar.getInstance().apply { timeInMillis = currentMillis }
    }
    val hour = calendar.get(Calendar.HOUR)
    val minute = calendar.get(Calendar.MINUTE)
    val dateLine = remember(dateObj) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj)
    }
    val dialSize = if (isCompactHeight) 74.dp else 88.dp
    val handColor = MaterialTheme.colorScheme.onBackground

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.36f),
                        primaryColor.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.44f), primaryColor.copy(alpha = 0.28f))
                ),
                shape = RoundedCornerShape(if (isCompactHeight) 22.dp else 28.dp)
            )
            .padding(
                horizontal = if (isCompactHeight) 16.dp else 20.dp,
                vertical = if (isCompactHeight) 10.dp else 14.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(dialSize)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                    .testTag("home_clock_text"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f

                    // 12 precision dial markers
                    for (i in 0 until 12) {
                        val angleRad = (i * 30.0 - 90.0) * PI / 180.0
                        val isCardinal = i % 3 == 0
                        val innerR = radius * (if (isCardinal) 0.78f else 0.86f)
                        val start = Offset(
                            center.x + (innerR * cos(angleRad)).toFloat(),
                            center.y + (innerR * sin(angleRad)).toFloat()
                        )
                        val end = Offset(
                            center.x + (radius * cos(angleRad)).toFloat(),
                            center.y + (radius * sin(angleRad)).toFloat()
                        )
                        drawLine(
                            color = if (isCardinal) primaryColor else handColor.copy(alpha = 0.45f),
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 2.2.dp.toPx() else 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Hour hand
                    val hourAngle = ((hour + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
                    drawLine(
                        color = handColor,
                        start = center,
                        end = Offset(
                            center.x + (radius * 0.50f * cos(hourAngle)).toFloat(),
                            center.y + (radius * 0.50f * sin(hourAngle)).toFloat()
                        ),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Minute hand
                    val minuteAngle = (minute * 6.0 - 90.0) * PI / 180.0
                    drawLine(
                        color = primaryColor,
                        start = center,
                        end = Offset(
                            center.x + (radius * 0.74f * cos(minuteAngle)).toFloat(),
                            center.y + (radius * 0.74f * sin(minuteAngle)).toFloat()
                        ),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = center)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = dateLine,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        focusState.isActiveOrPaused -> String.format(
                            Locale.getDefault(),
                            "Focus • %02d:%02d left",
                            focusState.remainingSeconds / 60,
                            focusState.remainingSeconds % 60
                        )
                        dailyIntention.isNotBlank() -> dailyIntention
                        else -> "${systemMode.title} • ${controlCenter.batteryPercentage}%"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
