package com.zenui.launcher.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import kotlinx.coroutines.delay
import java.util.Locale

private enum class FocusModeTab { TIMER, BREATHE }
private enum class BreathePhase(val seconds: Int, val labelRes: Int) {
    INHALE(4, R.string.breathe_phase_inhale),
    HOLD(7, R.string.breathe_phase_hold),
    EXHALE(8, R.string.breathe_phase_exhale)
}

@Composable
fun FocusScreen(
    dailyIntention: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(FocusModeTab.TIMER) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("focus_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.focus_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.focus_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                SegmentedButton(
                    selected = selectedTab == FocusModeTab.TIMER,
                    onClick = { selectedTab = FocusModeTab.TIMER },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("focus_tab_timer")
                ) {
                    Text(stringResource(R.string.focus_tab_timer))
                }
                SegmentedButton(
                    selected = selectedTab == FocusModeTab.BREATHE,
                    onClick = { selectedTab = FocusModeTab.BREATHE },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("focus_tab_breathe")
                ) {
                    Text(stringResource(R.string.focus_tab_breathe))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (selectedTab) {
                FocusModeTab.TIMER -> FocusTimerSection(dailyIntention = dailyIntention)
                FocusModeTab.BREATHE -> BreathingGuideSection()
            }
        }
    }
}

@Composable
private fun FocusTimerSection(dailyIntention: String) {
    val presetMinutes = remember { listOf(5, 15, 25, 45) }
    var selectedMinutes by remember { mutableIntStateOf(15) }
    var remainingSeconds by remember { mutableIntStateOf(15 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }

    val totalSeconds = selectedMinutes * 60
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 450),
        label = "timer_progress"
    )

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                isCompleted = true
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", mins, secs)

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Duration Presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            presetMinutes.forEach { preset ->
                FilterChip(
                    selected = selectedMinutes == preset,
                    onClick = {
                        selectedMinutes = preset
                        remainingSeconds = preset * 60
                        isRunning = false
                        isCompleted = false
                    },
                    label = { Text("${preset}m") },
                    modifier = Modifier.testTag("focus_preset_${preset}m")
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Enso Progress Ring
        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("focus_timer_readout")
                )
                if (isCompleted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.focus_complete_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor
                    )
                }
            }
        }

        if (dailyIntention.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.daily_intention_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = primaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dailyIntention,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (isCompleted) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.focus_complete_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = {
                    if (remainingSeconds == 0) {
                        remainingSeconds = selectedMinutes * 60
                        isCompleted = false
                    }
                    isRunning = !isRunning
                },
                shape = CircleShape,
                modifier = Modifier
                    .height(52.dp)
                    .weight(1f)
                    .testTag("focus_start_pause_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isRunning -> stringResource(R.string.focus_pause)
                        remainingSeconds < totalSeconds && remainingSeconds > 0 -> stringResource(R.string.focus_resume)
                        else -> stringResource(R.string.focus_start)
                    }
                )
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    isCompleted = false
                    remainingSeconds = selectedMinutes * 60
                },
                shape = CircleShape,
                modifier = Modifier
                    .height(52.dp)
                    .testTag("focus_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.focus_reset),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun BreathingGuideSection() {
    var active by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(BreathePhase.INHALE) }
    var phaseRemaining by remember { mutableIntStateOf(BreathePhase.INHALE.seconds) }

    LaunchedEffect(active) {
        if (!active) {
            phase = BreathePhase.INHALE
            phaseRemaining = BreathePhase.INHALE.seconds
            return@LaunchedEffect
        }
        while (active) {
            for (step in BreathePhase.entries) {
                if (!active) break
                phase = step
                for (sec in step.seconds downTo 1) {
                    if (!active) break
                    phaseRemaining = sec
                    delay(1_000L)
                }
            }
        }
    }

    val targetScale = when {
        !active -> 0.56f
        phase == BreathePhase.INHALE -> 1.0f
        phase == BreathePhase.HOLD -> 1.0f
        else -> 0.50f
    }
    val durationMs = when {
        !active -> 500
        phase == BreathePhase.INHALE -> 4000
        phase == BreathePhase.HOLD -> 300
        else -> 8000
    }
    val breathScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = durationMs),
        label = "breath_circle_scale"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.minDimension / 2f
                drawCircle(
                    color = primaryColor.copy(alpha = 0.12f),
                    radius = maxR * breathScale
                )
                drawCircle(
                    color = primaryColor.copy(alpha = 0.22f),
                    radius = maxR * breathScale * 0.78f
                )
                drawCircle(
                    color = if (phase == BreathePhase.HOLD && active) secondaryColor else primaryColor,
                    radius = maxR * breathScale * 0.58f,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (active) stringResource(phase.labelRes) else "4 · 7 · 8",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (active) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${phaseRemaining}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { active = !active },
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("breathe_toggle_button")
        ) {
            Text(
                text = stringResource(if (active) R.string.breathe_stop else R.string.breathe_start),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
