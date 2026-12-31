package com.example.a220969_rimaniza_project2
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a220969_rimaniza_project2.data.FlashcardEntity
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AddFlashcardScreen(vm: StudeeViewModel, initialSubjectId: Int?, existingCard: FlashcardEntity?=null, onBack:()->Unit,onSaved:(Int)->Unit){
    if (existingCard != null) {
        FlashcardDetailsForm(vm, existingCard, onBack, onSaved)
        return
    }
    val colors = MaterialTheme.colorScheme
    var question by rememberSaveable { mutableStateOf("") }
    var answer by rememberSaveable { mutableStateOf("") }
    val subject = vm.subjects.find { it.id == initialSubjectId }
    val shape = RoundedCornerShape(16.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary, unfocusedBorderColor = colors.outlineVariant,
        focusedContainerColor = colors.surface, unfocusedContainerColor = colors.surface)
    Scaffold(containerColor = colors.background, topBar = { NotesTopBar("Add Flashcard", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (subject == null) Text("Subject not found")
            OutlinedTextField(question, { question = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = shape, colors = fieldColors)
            OutlinedTextField(answer, { answer = it }, label = { Text("Answer") }, modifier = Modifier.fillMaxWidth(), minLines = 8, shape = shape, colors = fieldColors)
            Button(onClick = { subject?.let { s ->
                vm.saveFlashcard(FlashcardEntity(id = 0, subjectId = s.id, question = question.trim(), answer = answer.trim()))
                onSaved(s.id)
            } }, enabled = subject != null && question.isNotBlank() && answer.isNotBlank(), modifier = Modifier.fillMaxWidth().height(56.dp), shape = shape) {
                Text("Add Flashcard", fontWeight = FontWeight.Bold)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashcardDetailsForm(vm: StudeeViewModel, card: FlashcardEntity, onBack: () -> Unit, onSaved: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var saved by remember(card.id) { mutableStateOf(card) }
    var isEditing by remember(card.id) { mutableStateOf(false) }
    var question by remember(card.id) { mutableStateOf(card.question) }
    var answer by remember(card.id) { mutableStateOf(card.answer) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outlineVariant,
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface
    )
    val cancelEdit: () -> Unit = {
        question = saved.question
        answer = saved.answer
        isEditing = false
    }
    val goBack: () -> Unit = { if (isEditing) cancelEdit() else onBack() }
    androidx.activity.compose.BackHandler { goBack() }
    Scaffold(containerColor = colors.background, topBar = {
        CenterAlignedTopAppBar(
            title = { Text("Flashcard Details", fontWeight = FontWeight.Bold, color = colors.primary) },
            navigationIcon = { IconButton(onClick = goBack) { Text("‹", fontSize = 30.sp, color = colors.onBackground) } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = colors.background)
        )
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            OutlinedTextField(value = vm.subjects.find { it.id == saved.subjectId }?.name.orEmpty(),
                onValueChange = {}, readOnly = true, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), shape = shape, colors = fieldColors)
            OutlinedTextField(value = question, onValueChange = { question = it }, readOnly = !isEditing,
                label = { Text("Question") }, modifier = Modifier.fillMaxWidth(), minLines = 2, shape = shape, colors = fieldColors)
            OutlinedTextField(value = answer, onValueChange = { answer = it }, readOnly = !isEditing,
                label = { Text("Answer") }, modifier = Modifier.fillMaxWidth(), minLines = 2, shape = shape, colors = fieldColors)
            Spacer(Modifier.height(4.dp))
            if (isEditing) {
                Button(onClick = {
                    saved = saved.copy(question = question.trim(), answer = answer.trim())
                    vm.saveFlashcard(saved)
                    question = saved.question
                    answer = saved.answer
                    isEditing = false
                }, enabled = question.isNotBlank() && answer.isNotBlank(), modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = shape, colors = ButtonDefaults.buttonColors(containerColor = colors.primary)) {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = cancelEdit, modifier = Modifier.fillMaxWidth().height(52.dp), shape = shape) { Text("Cancel") }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { isEditing = true }, modifier = Modifier.weight(1f).height(54.dp), shape = shape,
                        border = BorderStroke(1.dp, colors.primary)) {
                        Icon(painterResource(R.drawable.edit_task), "Edit", tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp)); Text("Edit", color = colors.primary, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { showDeleteDialog = true }, modifier = Modifier.weight(1f).height(54.dp), shape = shape,
                        border = BorderStroke(1.dp, colors.error)) {
                        Icon(painterResource(R.drawable.delete_task), "Delete", tint = colors.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp)); Text("Delete", color = colors.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    if (showDeleteDialog) AlertDialog(onDismissRequest = { showDeleteDialog = false }, title = { Text("Delete Flashcard?") },
        text = { Text("Are you sure you want to delete this flashcard?") }, confirmButton = {
            TextButton(onClick = { vm.deleteFlashcard(saved); showDeleteDialog = false; onSaved(saved.subjectId) }) { Text("Delete", color = colors.error) }
        }, dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } })
}
