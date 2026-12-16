package com.zenui.launcher.ui.components

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import com.zenui.launcher.model.ControlCenterState
import com.zenui.launcher.model.EdgeToolSide
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.model.ZenStatusBarMode
import java.math.BigDecimal
import java.math.MathContext

@Composable
fun AsusEdgeToolHandle(
    side: EdgeToolSide,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val handleDesc = stringResource(R.string.edge_tool_handle_desc)
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .width(48.dp)
            .height(92.dp)
            .semantics { contentDescription = handleDesc }
            .pointerInput(side) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onDragEnd = {
                        val triggered = if (side == EdgeToolSide.RIGHT) dragAccumulated < -36f
                        else dragAccumulated > 36f
                        if (triggered) onOpen()
                        dragAccumulated = 0f
                    },
                    onHorizontalDrag = { _, dragAmount -> dragAccumulated += dragAmount }
                )
            }
            .clickable(onClick = onOpen)
            .testTag("edge_tool_handle"),
        contentAlignment = if (side == EdgeToolSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 3.dp)
                .width(5.dp)
                .height(62.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
        )
    }
}

@Composable
fun AsusEdgeToolOverlay(
    side: EdgeToolSide,
    edgeApps: List<InstalledApp>,
    allVisibleApps: List<InstalledApp>,
    iconShape: ZenIconShape,
    iconPackStyle: ZenIconPackStyle,
    statusBarMode: ZenStatusBarMode,
    controlCenterState: ControlCenterState,
    onDismiss: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onToggleEdgeApp: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onCycleRingerMode: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenFocusMode: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var showCalculator by remember { mutableStateOf(false) }
    var isEditingApps by remember { mutableStateOf(false) }

    val panelAlignment = if (side == EdgeToolSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(onClick = onDismiss)
            .zenTopBarPadding(statusBarMode)
            .navigationBarsPadding()
            .testTag("asus_edge_tool_overlay"),
        contentAlignment = panelAlignment
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .width(if (showCalculator || isEditingApps) 292.dp else 216.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            showCalculator -> stringResource(R.string.edge_tool_calculator)
                            isEditingApps -> stringResource(R.string.edge_tool_edit_apps)
                            else -> stringResource(R.string.edge_tool_title)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!showCalculator) {
                        IconButton(
                            onClick = { isEditingApps = !isEditingApps },
                            modifier = Modifier.testTag("edge_tool_edit_button")
                        ) {
                            Icon(
                                imageVector = if (isEditingApps) Icons.Filled.Check else Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.edge_tool_edit_apps),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (showCalculator) showCalculator = false else onDismiss()
                        },
                        modifier = Modifier.testTag("edge_tool_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                when {
                    showCalculator -> {
                        AsusMiniCalculator()
                    }

                    isEditingApps -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(allVisibleApps, key = { it.packageName }) { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onToggleEdgeApp(app.packageName) }
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppIconBadge(
                                        app = app,
                                        iconShape = iconShape,
                                        iconPackStyle = iconPackStyle,
                                        size = 34.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = app.displayLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (app.isInEdgeTool) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Quick Apps (2 columns)
                        Text(
                            text = stringResource(R.string.edge_tool_apps_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            edgeApps.chunked(2).forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowApps.forEach { app ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onAppClick(app) }
                                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                                .testTag("edge_app_${app.packageName}"),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            AppIconBadge(
                                                app = app,
                                                iconShape = iconShape,
                                                iconPackStyle = iconPackStyle,
                                                size = 44.dp
                                            )
                                            Text(
                                                text = app.displayLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                    if (rowApps.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(R.string.edge_tool_utilities_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )

                        val soundIcon = when (controlCenterState.ringerMode) {
                            AudioManager.RINGER_MODE_VIBRATE -> Icons.Filled.Vibration
                            AudioManager.RINGER_MODE_SILENT -> Icons.Filled.NotificationsOff
                            else -> Icons.Filled.NotificationsActive
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EdgeUtilityTile(
                                    icon = Icons.Filled.Calculate,
                                    label = stringResource(R.string.edge_tool_calculator),
                                    active = false,
                                    tag = "edge_util_calculator",
                                    onClick = { showCalculator = true },
                                    modifier = Modifier.weight(1f)
                                )
                                EdgeUtilityTile(
                                    icon = Icons.Filled.FlashlightOn,
                                    label = stringResource(R.string.cc_flashlight),
                                    active = controlCenterState.isTorchOn,
                                    tag = "edge_util_flashlight",
                                    onClick = onToggleFlashlight,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EdgeUtilityTile(
                                    icon = soundIcon,
                                    label = stringResource(
                                        when (controlCenterState.ringerMode) {
                                            AudioManager.RINGER_MODE_VIBRATE -> R.string.cc_sound_vibrate
                                            AudioManager.RINGER_MODE_SILENT -> R.string.cc_sound_silent
                                            else -> R.string.cc_sound_ring
                                        }
                                    ),
                                    active = controlCenterState.ringerMode != AudioManager.RINGER_MODE_SILENT,
                                    tag = "edge_util_sound",
                                    onClick = onCycleRingerMode,
                                    modifier = Modifier.weight(1f)
                                )
                                EdgeUtilityTile(
                                    icon = Icons.Filled.Tune,
                                    label = stringResource(R.string.cc_title),
                                    active = false,
                                    tag = "edge_util_control_center",
                                    onClick = onOpenControlCenter,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            EdgeUtilityTile(
                                icon = Icons.Outlined.SelfImprovement,
                                label = stringResource(R.string.cc_focus),
                                active = false,
                                tag = "edge_util_focus",
                                onClick = {
                                    onDismiss()
                                    onOpenFocusMode()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EdgeUtilityTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AsusMiniCalculator() {
    var display by remember { mutableStateOf("0") }
    var storedOperand by remember { mutableStateOf<BigDecimal?>(null) }
    var pendingOp by remember { mutableStateOf<Char?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    fun formatDecimal(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        return value.stripTrailingZeros().toPlainString().take(12)
    }

    fun evaluate(a: BigDecimal, b: BigDecimal, op: Char): BigDecimal? = runCatching {
        when (op) {
            '+' -> a.add(b, MathContext.DECIMAL64)
            '-' -> a.subtract(b, MathContext.DECIMAL64)
            '×' -> a.multiply(b, MathContext.DECIMAL64)
            '÷' -> if (b.compareTo(BigDecimal.ZERO) == 0) null else a.divide(b, MathContext.DECIMAL64)
            else -> b
        }
    }.getOrNull()

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                storedOperand = null
                pendingOp = null
                resetOnNextDigit = false
            }

            "⌫" -> {
                if (resetOnNextDigit) {
                    display = "0"
                    resetOnNextDigit = false
                } else {
                    display = if (display.length <= 1) "0" else display.dropLast(1)
                }
            }

            "+", "-", "×", "÷" -> {
                val current = display.toBigDecimalOrNull() ?: BigDecimal.ZERO
                val prev = storedOperand
                val op = pendingOp
                if (prev != null && op != null && !resetOnNextDigit) {
                    val res = evaluate(prev, current, op)
                    if (res == null) {
                        display = "Error"
                        storedOperand = null
                        pendingOp = null
                        resetOnNextDigit = true
                        return
                    }
                    display = formatDecimal(res)
                    storedOperand = res
                } else {
                    storedOperand = current
                }
                pendingOp = key.first()
                resetOnNextDigit = true
            }

            "=" -> {
                val prev = storedOperand ?: return
                val op = pendingOp ?: return
                val current = display.toBigDecimalOrNull() ?: BigDecimal.ZERO
                val res = evaluate(prev, current, op)
                display = if (res == null) "Error" else formatDecimal(res)
                storedOperand = null
                pendingOp = null
                resetOnNextDigit = true
            }

            "." -> {
                if (resetOnNextDigit) {
                    display = "0."
                    resetOnNextDigit = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }

            else -> {
                if (resetOnNextDigit || display == "0" || display == "Error") {
                    display = key
                    resetOnNextDigit = false
                } else if (display.length < 12) {
                    display += key
                }
            }
        }
    }

    val rows = remember {
        listOf(
            listOf("C", "⌫", "÷", "×"),
            listOf("7", "8", "9", "-"),
            listOf("4", "5", "6", "+"),
            listOf("1", "2", "3", "="),
            listOf("0", ".")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (pendingOp != null && storedOperand != null) {
                    Text(
                        text = "${formatDecimal(storedOperand!!)} $pendingOp",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = display,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("edge_calc_display")
                )
            }
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in listOf("÷", "×", "-", "+", "=")
                    val isClear = key == "C" || key == "⌫"
                    val container = when {
                        key == "=" -> MaterialTheme.colorScheme.primary
                        isOp -> MaterialTheme.colorScheme.primaryContainer
                        isClear -> MaterialTheme.colorScheme.surfaceVariant
                        else -> MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
                    }
                    val content = when {
                        key == "=" -> MaterialTheme.colorScheme.onPrimary
                        isOp -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = container,
                        modifier = Modifier
                            .weight(if (key == "0") 2f else 1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onKey(key) }
                            .testTag("edge_calc_key_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleMedium,
                                color = content
                            )
                        }
                    }
                }
            }
        }
    }
}
