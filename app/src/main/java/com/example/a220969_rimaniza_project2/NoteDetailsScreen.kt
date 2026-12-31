package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun NoteDetailsScreen(
    viewModel: StudeeViewModel,
    noteId: Int,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val note = viewModel.notes.firstOrNull { it.id == noteId }
    var showDeleteDialog by rememberSaveable(noteId) { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outlineVariant,
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface
    )
    val snackbar = remember { SnackbarHostState() }
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }, containerColor = colors.background,
        topBar = { NotesTopBar("Note Details", onBackClick) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (note == null) {
                Text("Note not found")
            } else {
                OutlinedTextField(value = note.title, onValueChange = {},
                    readOnly = true, label = { Text("Note Title") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = shape, colors = fieldColors)
                OutlinedTextField(value = note.content, onValueChange = {},
                    readOnly = true, label = { Text("Note Content") },
                    modifier = Modifier.fillMaxWidth(), minLines = 8,
                    shape = shape, colors = fieldColors)
                NotePhoto(note.imagePath)
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onEditClick,
                        modifier = Modifier.weight(1f).height(54.dp), shape = shape,
                        border = BorderStroke(1.dp, colors.primary)) {
                        Icon(painterResource(R.drawable.edit_task), null,
                            tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit", color = colors.primary, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f).height(54.dp), shape = shape,
                        border = BorderStroke(1.dp, colors.error)) {
                        Icon(painterResource(R.drawable.delete_task), null,
                            tint = colors.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Delete", color = colors.error, fontWeight = FontWeight.Bold)
                    }
                }
                ShareNoteButton(note.title, note.content, viewModel.subjectForId(note.subjectId)?.name.orEmpty(), note.imagePath, snackbar)
            }
        }
    }
    if (showDeleteDialog && note != null) {
        AlertDialog(onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Note?") },
            text = { Text("Are you sure you want to delete this note?") },
            confirmButton = { TextButton(onClick = {
                showDeleteDialog = false
                viewModel.deleteNote(noteId)
                onBackClick()
            }) { Text("Delete", color = colors.error) } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } })
    }
}
