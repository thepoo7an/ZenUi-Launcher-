package com.zenui.launcher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenui.launcher.R
import com.zenui.launcher.model.InstalledApp
import com.zenui.launcher.ui.LauncherUiState
import com.zenui.launcher.ui.components.AppIconBadge
import kotlinx.coroutines.launch

private sealed interface DrawerRowItem {
    data class SectionHeader(val letter: Char) : DrawerRowItem
    data class AppEntry(val app: InstalledApp) : DrawerRowItem
}

@Composable
fun AppDrawerScreen(
    uiState: LauncherUiState,
    autoFocusSearch: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val drawerRows = remember(uiState.visibleDrawerApps) {
        buildList {
            var currentLetter: Char? = null
            for (app in uiState.visibleDrawerApps) {
                val letter = app.sectionChar
                if (letter != currentLetter) {
                    currentLetter = letter
                    add(DrawerRowItem.SectionHeader(letter))
                }
                add(DrawerRowItem.AppEntry(app))
            }
        }
    }

    val sectionIndexMap = remember(drawerRows) {
        val map = LinkedHashMap<Char, Int>()
        drawerRows.forEachIndexed { index, item ->
            if (item is DrawerRowItem.SectionHeader && !map.containsKey(item.letter)) {
                map[item.letter] = index
            }
        }
        map
    }

    val availableLetters = remember(sectionIndexMap) { sectionIndexMap.keys.toList() }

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
                .widthIn(max = 640.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("drawer_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.drawer_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = stringResource(R.string.drawer_apps_count, uiState.visibleDrawerApps.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Search Field
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.drawer_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = onClearSearch,
                            modifier = Modifier.testTag("drawer_clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.action_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .focusRequester(focusRequester)
                    .testTag("drawer_search_input")
            )

            // Main Content + A-Z Scrubber
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    uiState.visibleDrawerApps.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.drawer_empty_search_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.drawer_empty_search_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    else -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("drawer_apps_list"),
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = 8.dp,
                                    top = 4.dp,
                                    bottom = 28.dp
                                )
                            ) {
                                items(
                                    items = drawerRows,
                                    key = { row ->
                                        when (row) {
                                            is DrawerRowItem.SectionHeader -> "header_${row.letter}"
                                            is DrawerRowItem.AppEntry -> row.app.packageName
                                        }
                                    }
                                ) { row ->
                                    when (row) {
                                        is DrawerRowItem.SectionHeader -> {
                                            Text(
                                                text = row.letter.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 16.dp, bottom = 6.dp, start = 4.dp)
                                            )
                                        }

                                        is DrawerRowItem.AppEntry -> {
                                            DrawerAppItemRow(
                                                app = row.app,
                                                showIcon = uiState.preferences.showAppIcons,
                                                monochromeIcons = uiState.preferences.monochromeIcons,
                                                onClick = { onAppClick(row.app) },
                                                onLongClick = { onAppLongClick(row.app) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Alphabetical Fast Index Rail (48.dp wide tap & drag scrubber)
                            if (availableLetters.size > 3) {
                                AlphabetScrubberRail(
                                    letters = availableLetters,
                                    onLetterSelected = { letter ->
                                        sectionIndexMap[letter]?.let { idx ->
                                            scope.launch {
                                                listState.scrollToItem(idx)
                                            }
                                        }
                                    }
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
private fun AlphabetScrubberRail(
    letters: List<Char>,
    onLetterSelected: (Char) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(48.dp)
            .padding(top = 8.dp, bottom = 16.dp)
            .pointerInput(letters) {
                detectTapGestures { offset ->
                    if (size.height > 0 && letters.isNotEmpty()) {
                        val index = ((offset.y / size.height) * letters.size)
                            .toInt()
                            .coerceIn(0, letters.lastIndex)
                        onLetterSelected(letters[index])
                    }
                }
            }
            .pointerInput(letters) {
                detectVerticalDragGestures { change, _ ->
                    if (size.height > 0 && letters.isNotEmpty()) {
                        val index = ((change.position.y / size.height) * letters.size)
                            .toInt()
                            .coerceIn(0, letters.lastIndex)
                        onLetterSelected(letters[index])
                    }
                }
            }
            .testTag("drawer_alphabet_scrubber"),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppItemRow(
    app: InstalledApp,
    showIcon: Boolean,
    monochromeIcons: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 8.dp, vertical = 11.dp)
            .testTag("drawer_app_${app.packageName}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            AppIconBadge(
                app = app,
                monochrome = monochromeIcons,
                size = 34.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
        }

        Text(
            text = app.displayLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (app.isMindful) {
            Icon(
                imageVector = Icons.Outlined.SelfImprovement,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(16.dp)
            )
        }

        if (app.isPinned) {
            Icon(
                imageVector = Icons.Outlined.PushPin,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(16.dp)
            )
        }
    }
}
