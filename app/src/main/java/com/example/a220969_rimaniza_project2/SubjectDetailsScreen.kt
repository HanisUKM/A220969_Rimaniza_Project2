package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailsScreen(
    viewModel: StudeeViewModel,
    subjectIndex: Int,
    onBackClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val subject = viewModel.subjects.getOrNull(subjectIndex)

    var isEditing by remember(subjectIndex) { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var code by remember(subjectIndex, subject) { mutableStateOf(subject?.code ?: "") }
    var name by remember(subjectIndex, subject) { mutableStateOf(subject?.name ?: "") }

    val fieldShape = RoundedCornerShape(16.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outlineVariant,
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface
    )

    Scaffold(
        containerColor = colors.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Subject" else "Subject Details",
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isEditing) {
                                isEditing = false
                                code = subject?.code ?: ""
                                name = subject?.name ?: ""
                            } else {
                                onBackClick()
                            }
                        }
                    ) {
                        Text(text = "‹", fontSize = 30.sp, color = colors.onBackground)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground
                )
            )
        }
    ) { padding ->
        if (subject == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Subject not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    readOnly = !isEditing,
                    label = { Text("Subject Code") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    readOnly = !isEditing,
                    label = { Text("Subject Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors
                )

                Spacer(Modifier.height(4.dp))

                if (isEditing) {
                    Button(
                        onClick = {
                            viewModel.updateSubject(subjectIndex, code, name)
                            isEditing = false
                        },
                        enabled = code.isNotBlank() && name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            isEditing = false
                            code = subject.code
                            name = subject.name
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.primary)
                        ) {
                            Icon(painter = painterResource(id = R.drawable.edit_task), contentDescription = "Edit", tint = colors.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit", color = colors.primary, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.error)
                        ) {
                            Icon(painter = painterResource(id = R.drawable.delete_task), contentDescription = "Delete", tint = colors.error, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete", color = colors.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Subject?") },
            text = { Text("Are you sure you want to delete this subject?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSubject(subjectIndex)
                        showDeleteDialog = false
                        onBackClick()
                    }
                ) { Text("Delete", color = colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}