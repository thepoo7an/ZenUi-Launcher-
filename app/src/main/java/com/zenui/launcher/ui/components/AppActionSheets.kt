package com.zenui.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Dock
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.ui.theme.zenIconShape
import kotlinx.coroutines.delay

@Composable
fun AppIconBadge(
    app: InstalledApp,
    iconShape: ZenIconShape,
    modifier: Modifier = Modifier,
    iconPackStyle: ZenIconPackStyle = ZenIconPackStyle.TRANSLUCENT,
    size: Dp = 52.dp
) {
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.08f) })
    }
    val translucentColorFilter = remember {
        // Gentle luminous frost polish for translucent glass icons
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.06f, 0f, 0f, 0f, 8f,
                    0f, 1.06f, 0f, 0f, 8f,
                    0f, 0f, 1.06f, 0f, 10f,
                    0f, 0f, 0f, 0.90f, 0f
                )
            )
        )
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val tintedFilter = remember(primaryColor) {
        ColorFilter.tint(primaryColor.copy(alpha = 0.55f), BlendMode.SrcAtop)
    }

    val shape = zenIconShape(iconShape)
    val isTranslucent = iconPackStyle == ZenIconPackStyle.TRANSLUCENT
    val isTintedGlass = iconPackStyle == ZenIconPackStyle.FROSTED_TINT
    val isGlassStyle = isTranslucent || isTintedGlass

    val containerModifier = when (iconPackStyle) {
        ZenIconPackStyle.TRANSLUCENT -> {
            Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.62f),
                            Color.White.copy(alpha = 0.16f),
                            primaryColor.copy(alpha = 0.36f)
                        )
                    ),
                    shape = shape
                )
        }

        ZenIconPackStyle.FROSTED_TINT -> {
            Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.34f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.22f),
                            primaryColor.copy(alpha = 0.14f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            primaryColor.copy(alpha = 0.45f),
                            primaryColor.copy(alpha = 0.20f)
                        )
                    ),
                    shape = shape
                )
        }

        ZenIconPackStyle.MONOCHROME -> {
            Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                .border(
                    width = 0.75.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.32f),
                    shape = shape
                )
        }

        ZenIconPackStyle.ORIGINAL -> {
            Modifier
                .background(Color.White.copy(alpha = 0.08f))
                .border(
                    width = 0.5.dp,
                    color = Color.White.copy(alpha = 0.22f),
                    shape = shape
                )
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(containerModifier),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            val insetPadding = if (isGlassStyle) (size * 0.11f).coerceAtLeast(2.dp) else 0.dp
            val activeFilter = when (iconPackStyle) {
                ZenIconPackStyle.ORIGINAL -> null
                ZenIconPackStyle.TRANSLUCENT -> translucentColorFilter
                ZenIconPackStyle.FROSTED_TINT -> tintedFilter
                ZenIconPackStyle.MONOCHROME -> grayscaleFilter
            }
            Image(
                bitmap = app.icon,
                contentDescription = app.displayLabel,
                colorFilter = activeFilter,
                alpha = if (isGlassStyle) 0.92f else 1f,
                contentScale = ContentScale.Crop,
                modifier = if (isGlassStyle) {
                    Modifier
                        .fillMaxSize()
                        .padding(insetPadding)
                        .clip(shape)
                } else {
                    Modifier.fillMaxSize()
                }
            )
        } else {
            Text(
                text = app.displayLabel.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = if (isGlassStyle) Color.White.copy(alpha = 0.92f) else primaryColor
            )
        }

        // Specular top-glass sheen overlay for Translucent & Tinted Glass icon packs
        if (isGlassStyle) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(size * 0.44f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isTranslucent) 0.24f else 0.18f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionsBottomSheet(
    app: InstalledApp,
    iconShape: ZenIconShape,
    iconPackStyle: ZenIconPackStyle,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleDock: () -> Unit,
    onToggleEdgeTool: () -> Unit,
    onAddToFolder: () -> Unit,
    onRename: () -> Unit,
    onToggleMindful: () -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    app = app,
                    iconShape = iconShape,
                    iconPackStyle = iconPackStyle,
                    size = 46.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )

            ActionSheetRow(
                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                label = stringResource(R.string.app_action_open),
                tag = "sheet_action_open",
                onClick = onOpen
            )
            ActionSheetRow(
                icon = Icons.Outlined.PushPin,
                label = stringResource(
                    if (app.isPinned) R.string.app_action_unpin else R.string.app_action_pin
                ),
                tag = "sheet_action_pin",
                highlighted = app.isPinned,
                onClick = onTogglePin
            )
            ActionSheetRow(
                icon = Icons.Outlined.Dock,
                label = stringResource(
                    if (app.isInDock) R.string.app_action_dock_remove else R.string.app_action_dock_add
                ),
                tag = "sheet_action_dock",
                highlighted = app.isInDock,
                onClick = onToggleDock
            )
            ActionSheetRow(
                icon = Icons.Outlined.ViewSidebar,
                label = stringResource(
                    if (app.isInEdgeTool) R.string.app_action_edge_remove else R.string.app_action_edge_add
                ),
                tag = "sheet_action_edge",
                highlighted = app.isInEdgeTool,
                onClick = onToggleEdgeTool
            )
            ActionSheetRow(
                icon = Icons.Outlined.CreateNewFolder,
                label = stringResource(R.string.app_action_add_to_folder),
                tag = "sheet_action_folder",
                onClick = onAddToFolder
            )
            ActionSheetRow(
                icon = Icons.Outlined.SelfImprovement,
                label = stringResource(
                    if (app.isMindful) R.string.app_action_mindful_remove else R.string.app_action_mindful_add
                ),
                tag = "sheet_action_mindful",
                highlighted = app.isMindful,
                onClick = onToggleMindful
            )
            ActionSheetRow(
                icon = Icons.Outlined.DriveFileRenameOutline,
                label = stringResource(R.string.app_action_rename),
                tag = "sheet_action_rename",
                onClick = onRename
            )
            ActionSheetRow(
                icon = Icons.Outlined.VisibilityOff,
                label = stringResource(R.string.app_action_hide),
                tag = "sheet_action_hide",
                onClick = onHide
            )
            ActionSheetRow(
                icon = Icons.Outlined.Info,
                label = stringResource(R.string.app_action_info),
                tag = "sheet_action_info",
                onClick = onAppInfo
            )
        }
    }
}

@Composable
private fun ActionSheetRow(
    icon: ImageVector,
    label: String,
    tag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (highlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun RenameAppDialog(
    app: InstalledApp,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit
) {
    var text by remember(app.packageName) { mutableStateOf(app.displayLabel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.rename_dialog_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = app.originalLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.rename_dialog_hint)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_app_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                modifier = Modifier.testTag("rename_app_save_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            Row {
                if (app.customLabel != null) {
                    TextButton(
                        onClick = { onSave(null) },
                        modifier = Modifier.testTag("rename_app_reset_button")
                    ) {
                        Text(stringResource(R.string.rename_dialog_reset))
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("rename_app_cancel_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        }
    )
}

@Composable
fun DailyIntentionDialog(
    currentIntention: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(currentIntention) { mutableStateOf(currentIntention) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.daily_intention_dialog_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 120) text = it },
                maxLines = 3,
                placeholder = { Text(stringResource(R.string.daily_intention_dialog_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_intention_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                modifier = Modifier.testTag("daily_intention_save_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            Row {
                if (currentIntention.isNotBlank()) {
                    TextButton(
                        onClick = { onSave("") },
                        modifier = Modifier.testTag("daily_intention_clear_button")
                    ) {
                        Text(stringResource(R.string.action_clear))
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("daily_intention_cancel_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        }
    )
}

@Composable
fun MindfulPauseOverlay(
    app: InstalledApp,
    dailyIntention: String,
    onProceed: () -> Unit,
    onCancel: () -> Unit
) {
    var secondsLeft by remember(app.packageName) { mutableIntStateOf(5) }

    LaunchedEffect(app.packageName) {
        secondsLeft = 5
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mindful_breath")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.68f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.background

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mindful_pause_overlay"),
        color = surfaceColor.copy(alpha = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.mindful_pause_eyebrow),
                    style = MaterialTheme.typography.labelMedium,
                    color = primaryColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.mindful_pause_question, app.displayLabel),
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(36.dp))

                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxRadius = size.minDimension / 2f
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.14f),
                            radius = maxRadius * pulseScale
                        )
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.25f),
                            radius = maxRadius * (0.55f + 0.25f * pulseScale),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (secondsLeft > 0) "$secondsLeft" else "✓",
                            style = MaterialTheme.typography.displayMedium,
                            color = primaryColor
                        )
                        Text(
                            text = when {
                                secondsLeft >= 3 -> stringResource(R.string.mindful_pause_inhale)
                                secondsLeft > 0 -> stringResource(R.string.mindful_pause_exhale)
                                else -> stringResource(R.string.mindful_pause_ready)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (dailyIntention.isNotBlank()) {
                    Spacer(modifier = Modifier.height(28.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.daily_intention_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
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

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mindful_stay_home_button"),
                    shape = CircleShape
                ) {
                    Text(
                        text = stringResource(R.string.mindful_pause_return),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onProceed,
                    enabled = secondsLeft == 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mindful_continue_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Text(
                        text = if (secondsLeft > 0) {
                            stringResource(R.string.mindful_pause_wait, secondsLeft)
                        } else {
                            stringResource(R.string.mindful_pause_continue, app.displayLabel)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
