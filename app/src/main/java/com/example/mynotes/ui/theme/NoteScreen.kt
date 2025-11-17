package com.example.mynotes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.mynotes.data.Note
import com.example.mynotes.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteScreen(viewModel: NoteViewModel) {
    val notes by viewModel.notes.collectAsState()
    val scaffoldState = rememberScaffoldState()
    val focusManager = LocalFocusManager.current

    var editingNote by remember { mutableStateOf<Note?>(null) }

    // focus requester used to move keyboard focus to Content field
    val contentFocusRequester = remember { FocusRequester() }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                title = { Text("Material Notes") },
                backgroundColor = Purple500,
                contentColor = MaterialTheme.colors.onPrimary,
                elevation = 6.dp
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colors.background)
                .padding(12.dp)
        ) {
            EditNoteCard(
                editingNote = editingNote,
                onSave = { title, content ->
                    if (editingNote == null) {
                        viewModel.addNote(title, content)
                    } else {
                        val updatedNote = editingNote!!.copy(title = title, content = content)
                        viewModel.updateNote(updatedNote)
                    }
                    editingNote = null // Go back to add mode
                    focusManager.clearFocus()
                },
                onClear = {
                    editingNote = null
                    focusManager.clearFocus()
                },
                contentFocusRequester = contentFocusRequester
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Your Notes", style = MaterialTheme.typography.h6, modifier = Modifier.padding(6.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(notes) { note ->
                    NoteItem(
                        note = note,
                        onNoteClick = { clickedNote -> editingNote = clickedNote },
                        onStar = { viewModel.toggleStar(note) },
                        onDelete = { viewModel.deleteNote(note) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun EditNoteCard(
    editingNote: Note?,
    onSave: (String, String) -> Unit,
    onClear: () -> Unit,
    contentFocusRequester: FocusRequester
) {
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var content by remember { mutableStateOf(TextFieldValue("")) }
    var titleTouched by remember { mutableStateOf(false) }
    var contentTouched by remember { mutableStateOf(false) }

    LaunchedEffect(editingNote) {
        if (editingNote != null) {
            title = TextFieldValue(editingNote.title)
            content = TextFieldValue(editingNote.content)
        } else {
            title = TextFieldValue("")
            content = TextFieldValue("")
        }
        titleTouched = false
        contentTouched = false
    }

    val isEditing = editingNote != null
    val cardTitle = if (isEditing) "Edit Note" else "Create New Note"
    val buttonText = if (isEditing) "Update" else "Add Note"

    val titleError = titleTouched && title.text.isBlank()
    val contentError = contentTouched && content.text.isBlank()

    val isButtonEnabled = title.text.isNotBlank() && content.text.isNotBlank()

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = cardTitle, style = MaterialTheme.typography.h6, modifier = Modifier.align(Alignment.CenterHorizontally))

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleTouched = true
                },
                placeholder = { Text("Title") },
                singleLine = true,
                isError = titleError,
                modifier = Modifier.fillMaxWidth()
            )
            if (titleError) {
                Text("Title cannot be empty", color = MaterialTheme.colors.error, style = MaterialTheme.typography.caption)
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    contentTouched = true
                },
                placeholder = { Text("Content") },
                isError = contentError,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .focusRequester(contentFocusRequester)
            )
            if (contentError) {
                Text("Content cannot be empty", color = MaterialTheme.colors.error, style = MaterialTheme.typography.caption)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        titleTouched = true
                        contentTouched = true
                        if (isButtonEnabled) {
                            onSave(title.text, content.text)
                        }
                    },
                    enabled = isButtonEnabled,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (isButtonEnabled) MaterialTheme.colors.primary else MaterialTheme.colors.onSurface.copy(alpha = 0.12f),
                        contentColor = if (isButtonEnabled) MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface.copy(alpha = 0.38f)
                    )
                ) {
                    Text(buttonText)
                }
                if (isEditing) {
                    TextButton(onClick = onClear) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
fun NoteItem(
    note: Note,
    onNoteClick: (Note) -> Unit,
    onStar: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val bgColor by animateColorAsState(
        targetValue = if (note.isStarred) NoteCardHighlighted else MaterialTheme.colors.surface,
        animationSpec = tween(durationMillis = 300)
    )

    val elevation by animateDpAsState(
        targetValue = if (note.isStarred) 12.dp else 4.dp,
        animationSpec = tween(durationMillis = 300)
    )

    Card(
        backgroundColor = bgColor,
        elevation = elevation,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNoteClick(note) }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = note.title, style = MaterialTheme.typography.subtitle1)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = note.content,
                    maxLines = 4,
                    style = MaterialTheme.typography.body2
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatTimestamp(note.lastUpdated),
                    style = MaterialTheme.typography.caption,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(8.dp))
                Row {
                    IconButton(onClick = { onStar() }) {
                        if (note.isStarred) Icon(Icons.Filled.Star, contentDescription = "starred", tint = StarYellow)
                        else Icon(Icons.Outlined.Star, contentDescription = "not starred")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "delete", tint = MaterialTheme.colors.error)
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Note") },
            text = { Text("Are you sure you want to delete this note: \"${note.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) { Text("Delete", color = MaterialTheme.colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = MaterialTheme.colors.primary) }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return "Last updated: " + sdf.format(Date(timestamp))
}
