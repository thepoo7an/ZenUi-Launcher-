package com.zenui.launcher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.model.ZenFolder
import com.zenui.launcher.model.ZenIconPackStyle
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.ui.theme.zenIconShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ZenFolderTile(
    folder: ZenFolder,
    iconShape: ZenIconShape,
    iconPackStyle: ZenIconPackStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tileSize: Dp = 54.dp,
    useLightForeground: Boolean = true
) {
    val shape = zenIconShape(iconShape)
    val previewApps = remember(folder.apps) { folder.apps.take(4) }
    val miniSize = (tileSize - 18.dp) / 2
    val isGlass = iconPackStyle == ZenIconPackStyle.TRANSLUCENT || iconPackStyle == ZenIconPackStyle.FROSTED_TINT
    val primaryColor = MaterialTheme.colorScheme.primary
    val labelStyle = if (useLightForeground) {
        MaterialTheme.typography.bodySmall.copy(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.62f),
                offset = Offset(0f, 1.5f),
                blurRadius = 4f
            )
        )
    } else {
        MaterialTheme.typography.bodySmall
    }
    val labelColor = if (useLightForeground) Color.White else MaterialTheme.colorScheme.onBackground
    val emptyIconTint = if (useLightForeground) Color.White.copy(alpha = 0.90f)
    else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp)
            .testTag("desktop_folder_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(shape)
                .then(
                    if (isGlass) {
                        Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        if (useLightForeground) Color.White.copy(alpha = 0.24f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = if (useLightForeground) 0.20f else 0.72f),
                                        if (useLightForeground) Color.White.copy(alpha = 0.08f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.60f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        if (useLightForeground) Color.White.copy(alpha = 0.58f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        primaryColor.copy(alpha = 0.35f)
                                    )
                                ),
                                shape = shape
                            )
                    } else {
                        Modifier
                            .background(
                                if (useLightForeground) Color.White.copy(alpha = 0.22f)
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.84f)
                            )
                            .border(
                                width = 0.75.dp,
                                color = if (useLightForeground) Color.White.copy(alpha = 0.34f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                shape = shape
                            )
                    }
                )
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (previewApps.isEmpty()) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = folder.name,
                    tint = emptyIconTint,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        previewApps.getOrNull(0)?.let { app ->
                            AppIconBadge(app = app, iconShape = iconShape, iconPackStyle = iconPackStyle, size = miniSize)
                        } ?: Spacer(modifier = Modifier.size(miniSize))
                        previewApps.getOrNull(1)?.let { app ->
                            AppIconBadge(app = app, iconShape = iconShape, iconPackStyle = iconPackStyle, size = miniSize)
                        } ?: Spacer(modifier = Modifier.size(miniSize))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        previewApps.getOrNull(2)?.let { app ->
                            AppIconBadge(app = app, iconShape = iconShape, iconPackStyle = iconPackStyle, size = miniSize)
                        } ?: Spacer(modifier = Modifier.size(miniSize))
                        previewApps.getOrNull(3)?.let { app ->
                            AppIconBadge(app = app, iconShape = iconShape, iconPackStyle = iconPackStyle, size = miniSize)
                        } ?: Spacer(modifier = Modifier.size(miniSize))
                    }
                }
            }
        }

        Text(
            text = folder.name,
            style = labelStyle,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ZenFolderPopupOverlay(
    folder: ZenFolder,
    allVisibleApps: List<InstalledApp>,
    iconShape: ZenIconShape,
    iconPackStyle: ZenIconPackStyle,
    onDismiss: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onToggleAppInFolder: (String) -> Unit,
    onRenameFolder: (String) -> Unit,
    onDeleteFolder: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var isEditingApps by remember(folder.id) { mutableStateOf(false) }
    var isRenaming by remember(folder.id) { mutableStateOf(false) }
    var renameText by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    val folderPkgSet = remember(folder.apps) { folder.apps.map { it.packageName }.toSet() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 24.dp, vertical = 48.dp)
            .testTag("zen_folder_popup_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            tonalElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Folder Title Bar
                if (isRenaming) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = renameText,
                            onValueChange = { if (it.length <= 24) renameText = it },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("folder_rename_input")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                onRenameFolder(renameText)
                                isRenaming = false
                            },
                            modifier = Modifier.testTag("folder_rename_confirm")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.action_save),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isRenaming = true }
                        )
                        IconButton(
                            onClick = { isRenaming = true },
                            modifier = Modifier.testTag("folder_edit_name_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.folder_rename),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { isEditingApps = !isEditingApps },
                            modifier = Modifier.testTag("folder_add_apps_button")
                        ) {
                            Icon(
                                imageVector = if (isEditingApps) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = stringResource(R.string.folder_add_apps),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onDeleteFolder,
                            modifier = Modifier.testTag("folder_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.folder_delete),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                if (isEditingApps) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(allVisibleApps, key = { it.packageName }) { app ->
                            val inFolder = folderPkgSet.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleAppInFolder(app.packageName) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconBadge(
                                    app = app,
                                    iconShape = iconShape,
                                    iconPackStyle = iconPackStyle,
                                    size = 36.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (inFolder) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                } else if (folder.apps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.folder_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(folder.apps, key = { it.packageName }) { app ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .combinedClickable(
                                        onClick = { onAppClick(app) },
                                        onLongClick = { onAppLongClick(app) }
                                    )
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppIconBadge(
                                    app = app,
                                    iconShape = iconShape,
                                    iconPackStyle = iconPackStyle,
                                    size = 50.dp
                                )
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.folder_create_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 24) name = it },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.folder_name_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_folder_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.ifBlank { "Folder" }) },
                modifier = Modifier.testTag("create_folder_confirm_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
fun FolderPickerDialog(
    app: InstalledApp,
    folders: List<ZenFolder>,
    onDismiss: () -> Unit,
    onToggleFolder: (String) -> Unit,
    onCreateNewFolderForApp: (String) -> Unit
) {
    var showInlineCreate by remember { mutableStateOf(folders.isEmpty()) }
    var newFolderName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.folder_picker_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (folders.isNotEmpty() && !showInlineCreate) {
                    folders.forEach { folder ->
                        val containsApp = folder.apps.any { it.packageName == app.packageName }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onToggleFolder(folder.id)
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (containsApp) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showInlineCreate = true }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreateNewFolder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.folder_create_new_option),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { if (it.length <= 24) newFolderName = it },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.folder_name_hint)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (showInlineCreate) {
                Button(onClick = { onCreateNewFolderForApp(newFolderName.ifBlank { "Folder" }) }) {
                    Text(stringResource(R.string.action_save))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
