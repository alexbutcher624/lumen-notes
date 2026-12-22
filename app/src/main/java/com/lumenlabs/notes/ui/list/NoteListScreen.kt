package com.lumenlabs.notes.ui.list

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lumenlabs.notes.R
import com.lumenlabs.notes.data.Note
import com.lumenlabs.notes.ui.components.NoteCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    viewModel: NoteListViewModel,
    onNoteClick: (Long) -> Unit,
    onCreateNote: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val scaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()
    var showSortMenu by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun trashWithUndo(note: Note) {
        viewModel.trash(note)
        scope.launch {
            val result = scaffoldState.snackbarHostState.showSnackbar(
                message = "Moved to trash",
                actionLabel = "Undo"
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.restore(note)
        }
    }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = state.query,
                        onValueChange = viewModel::setQuery,
                        placeholder = { Text(stringResource(R.string.search_notes)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                actions = {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Default.Sort, contentDescription = stringResource(R.string.sort_by))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_updated)) },
                            onClick = { viewModel.setSort(NoteSort.UPDATED); showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_created)) },
                            onClick = { viewModel.setSort(NoteSort.CREATED); showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_title)) },
                            onClick = { viewModel.setSort(NoteSort.TITLE); showSortMenu = false }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateNote) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_note))
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (state.tab == ListTab.NOTES) {
                Text(
                    text = "${state.notes.size} ${if (state.notes.size == 1) "note" else "notes"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            TabRow(selectedTabIndex = state.tab.ordinal) {
                ListTab.entries.forEach { tab ->
                    Tab(
                        selected = state.tab == tab,
                        onClick = { viewModel.setTab(tab) },
                        text = {
                            Text(
                                when (tab) {
                                    ListTab.NOTES -> stringResource(R.string.notes)
                                    ListTab.ARCHIVE -> stringResource(R.string.archive)
                                    ListTab.TRASH -> stringResource(R.string.trash)
                                }
                            )
                        }
                    )
                }
            }
            NoteListContent(
                state = state,
                viewModel = viewModel,
                onNoteClick = onNoteClick,
                onTrash = ::trashWithUndo,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun NoteListContent(
    state: NoteListUiState,
    viewModel: NoteListViewModel,
    onNoteClick: (Long) -> Unit,
    onTrash: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    val emptyText = when (state.tab) {
        ListTab.NOTES -> stringResource(R.string.empty_notes)
        ListTab.ARCHIVE -> stringResource(R.string.empty_archive)
        ListTab.TRASH -> stringResource(R.string.empty_trash)
    }

    if (state.notes.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🗒️", style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.tab == ListTab.NOTES && state.pinned.isNotEmpty()) {
            item { Text(stringResource(R.string.pinned), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(state.pinned, key = { "pinned-${it.id}" }) { note ->
                AnimatedItem(note, state.tab, viewModel, onNoteClick, onTrash, state.query)
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.others), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val others = if (state.tab == ListTab.NOTES) state.others else state.notes
        items(others, key = { "other-${it.id}" }) { note ->
            AnimatedItem(note, state.tab, viewModel, onNoteClick, onTrash, state.query)
        }
    }
}

@Composable
private fun AnimatedItem(
    note: Note,
    tab: ListTab,
    viewModel: NoteListViewModel,
    onNoteClick: (Long) -> Unit,
    onTrash: (Note) -> Unit,
    highlight: String = ""
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Box {
            NoteCard(note = note, onClick = { onNoteClick(note.id) }, highlight = highlight)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when (tab) {
                    ListTab.NOTES -> {
                        IconButton(onClick = { viewModel.togglePin(note) }) {
                            Icon(
                                Icons.Outlined.PushPin,
                                contentDescription = stringResource(R.string.pin),
                                tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.duplicate(note) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.archive(note) }) {
                            Icon(Icons.Default.Archive, contentDescription = stringResource(R.string.archive_note), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onTrash(note) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.move_to_trash), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    ListTab.ARCHIVE -> {
                        IconButton(onClick = { viewModel.archive(note) }) {
                            Icon(Icons.Default.Archive, contentDescription = stringResource(R.string.unarchive), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onTrash(note) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.move_to_trash), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    ListTab.TRASH -> {
                        IconButton(onClick = { viewModel.restore(note) }) {
                            Icon(Icons.Default.RestoreFromTrash, contentDescription = stringResource(R.string.restore), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.deleteForever(note) }) {
                            Icon(Icons.Default.DeleteForever, contentDescription = stringResource(R.string.delete_forever), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
