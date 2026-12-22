package com.lumenlabs.notes.ui.editor

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.lumenlabs.notes.R
import com.lumenlabs.notes.data.NoteColors
import com.lumenlabs.notes.ui.components.MarkdownText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditorScreen(
    viewModel: NoteEditorViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showColorDialog by remember { mutableStateOf(false) }
    var tagInput by remember { mutableStateOf("") }
    val note = state.note ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                title = {
                    Text(
                        stringResource(R.string.words, note.wordCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.togglePreview() }) {
                        Icon(
                            if (state.isPreview) Icons.Default.TextFields else Icons.Default.Title,
                            contentDescription = if (state.isPreview) stringResource(R.string.edit) else stringResource(R.string.preview)
                        )
                    }
                    IconButton(onClick = { showColorDialog = true }) {
                        Icon(Icons.Default.Palette, contentDescription = stringResource(R.string.choose_color))
                    }
                    IconButton(onClick = { viewModel.togglePin() }) {
                        Icon(
                            Icons.Outlined.PushPin,
                            contentDescription = stringResource(R.string.pin),
                            tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        if (note.isTrashed) viewModel.restore() else if (note.isArchived) viewModel.toggleArchive() else viewModel.toggleArchive()
                    }) {
                        Icon(Icons.Default.Archive, contentDescription = stringResource(R.string.archive_note))
                    }
                    IconButton(onClick = {
                        if (note.isTrashed) viewModel.deleteForever() else viewModel.moveToTrash()
                        onBack()
                    }) {
                        Icon(
                            if (note.isTrashed) Icons.Default.Delete else Icons.Default.Delete,
                            contentDescription = stringResource(R.string.move_to_trash)
                        )
                    }
                    IconButton(onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, note.title)
                            putExtra(Intent.EXTRA_TEXT, "${note.title}\n\n${note.body}")
                        }
                        context.startActivity(Intent.createChooser(share, stringResource(R.string.share)))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (state.isPreview) {
                MarkdownText(
                    text = buildString {
                        if (note.title.isNotBlank()) append("# ${note.title}\n\n")
                        append(note.body)
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                OutlinedTextField(
                    value = note.title,
                    onValueChange = viewModel::updateTitle,
                    placeholder = { Text(stringResource(R.string.note_title_hint), fontWeight = FontWeight.Bold) },
                    textStyle = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                FormattingToolbar(
                    onAction = { snippet -> viewModel.updateBody(note.body + snippet) }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note.body,
                    onValueChange = viewModel::updateBody,
                    placeholder = { Text(stringResource(R.string.note_body_hint)) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                )
            }

            if (state.checklist.isNotEmpty() || !state.isPreview) {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.checklist_hint).replace("…", ""), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                state.checklist.forEachIndexed { index, item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.toggleChecklistItem(item) }) {
                            Icon(
                                if (item.isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null
                            )
                        }
                        OutlinedTextField(
                            value = item.text,
                            onValueChange = { viewModel.updateChecklistText(item, it) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent
                            )
                        )
                        IconButton(
                            onClick = { viewModel.moveChecklistItem(item, -1) },
                            enabled = index > 0
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move up")
                        }
                        IconButton(
                            onClick = { viewModel.moveChecklistItem(item, 1) },
                            enabled = index < state.checklist.size - 1
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move down")
                        }
                        IconButton(onClick = { viewModel.removeChecklistItem(item) }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                }
                if (!state.isPreview) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val text = tagInput.ifBlank { "task ${state.checklist.size + 1}" }
                            viewModel.addChecklistItem(text)
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                        }
                        Text(stringResource(R.string.checklist_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            ReminderRow(note = note, viewModel = viewModel)
            Spacer(Modifier.height(16.dp))
            Text("Tags", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                note.tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable {
                                viewModel.updateTags(note.tags - tag)
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("#$tag ✕", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
            if (!state.isPreview) {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { value ->
                        tagInput = value
                        if (value.endsWith(" ") || value.endsWith(",")) {
                            val tag = value.trim().trimEnd(',').trim()
                            if (tag.isNotBlank()) viewModel.updateTags(note.tags + tag)
                            tagInput = ""
                        }
                    },
                    placeholder = { Text(stringResource(R.string.tags_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showColorDialog) {
        AlertDialog(
            onDismissRequest = { showColorDialog = false },
            title = { Text(stringResource(R.string.choose_color)) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NoteColors.palette.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (color == 0) MaterialTheme.colorScheme.surfaceVariant else Color(color))
                                .clickable {
                                    viewModel.updateColor(color)
                                    showColorDialog = false
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showColorDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun ReminderRow(note: com.lumenlabs.notes.data.Note, viewModel: NoteEditorViewModel) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (note.reminderAt != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "⏰ " + SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                        .format(Date(note.reminderAt!!)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            IconButton(onClick = { viewModel.setReminder(null) }) {
                Icon(Icons.Default.AlarmOff, contentDescription = "Remove reminder")
            }
        } else {
            IconButton(onClick = {
                val calendar = Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        calendar.set(year, month, day)
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                calendar.set(Calendar.HOUR_OF_DAY, hour)
                                calendar.set(Calendar.MINUTE, minute)
                                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                                    Toast.makeText(context, "Pick a time in the future", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.setReminder(calendar.timeInMillis)
                                }
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }) {
                Icon(Icons.Default.Alarm, contentDescription = "Set reminder")
            }
            Text("Set reminder", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FormattingToolbar(onAction: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = { onAction("**bold**") }) { Icon(Icons.Default.FormatBold, contentDescription = "Bold") }
        IconButton(onClick = { onAction("*italic*") }) { Icon(Icons.Default.FormatItalic, contentDescription = "Italic") }
        IconButton(onClick = { onAction("~~strike~~") }) { Icon(Icons.Default.FormatStrikethrough, contentDescription = "Strike") }
        IconButton(onClick = { onAction("\n# ") }) { Icon(Icons.Default.Title, contentDescription = "Heading") }
        IconButton(onClick = { onAction("\n- ") }) { Icon(Icons.Default.CheckBoxOutlineBlank, contentDescription = "List") }
    }
}
