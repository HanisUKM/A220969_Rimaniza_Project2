package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a220969_rimaniza_project2.data.SubjectEntity

@Composable
fun AddNoteScreen(viewModel: StudeeViewModel, subjectId: Int, onBackClick: () -> Unit) {
    val subject = viewModel.subjectForId(subjectId)
    var photo by rememberSaveable { mutableStateOf<String?>(null) }
    NoteForm("Add Note", subject, "", "", onBackClick, subject != null,
        onSave = { title, content -> viewModel.addNote(subjectId, title, content, photo); onBackClick() },
        attachment = { NoteCamera(photo) { photo = it } })
}

@Composable
internal fun NoteForm(screenTitle: String, subject: SubjectEntity?, initialTitle: String,
                      initialContent: String, onBackClick: () -> Unit, valid: Boolean,
                      onSave: (String, String) -> Unit, isEditing: Boolean = false, attachment: @Composable () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var content by rememberSaveable { mutableStateOf(initialContent) }
    val shape = RoundedCornerShape(16.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outlineVariant, focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface)
    Scaffold(containerColor = colors.background, topBar = { NotesTopBar(screenTitle, onBackClick) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (!valid) Text("Note or subject not found")
            OutlinedTextField(title, { title = it }, label = { Text("Note Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = shape, colors = fieldColors)
            OutlinedTextField(content, { content = it }, label = { Text("Note Content") }, modifier = Modifier.fillMaxWidth(), minLines = 8, shape = shape, colors = fieldColors)
            attachment()
            Button(onClick = { onSave(title, content) }, enabled = valid && title.isNotBlank() && content.isNotBlank(), modifier = Modifier.fillMaxWidth().height(56.dp), shape = shape) {
                Text(if (isEditing) "Save Changes" else "Add Note", fontWeight = FontWeight.Bold)
            }
            if (isEditing) {
                OutlinedButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth().height(52.dp), shape = shape) { Text("Cancel") }
            }
        }
    }
}
