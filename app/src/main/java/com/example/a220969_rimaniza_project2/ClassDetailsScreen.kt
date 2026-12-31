package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDetailsScreen(
    viewModel: StudeeViewModel,
    classIndex: Int,
    onBackClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val classItem = viewModel.classes.getOrNull(classIndex)

    var isEditing by remember(classIndex) { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Dialog visibility states
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    var code by remember(classIndex, classItem) { mutableStateOf(classItem?.subjectCode ?: "") }
    var name by remember(classIndex, classItem) { mutableStateOf(classItem?.subjectName ?: "") }
    var startTime by remember(classIndex, classItem) { mutableStateOf(classItem?.startTime ?: "") }
    var endTime by remember(classIndex, classItem) { mutableStateOf(classItem?.endTime ?: "") }
    var location by remember(classIndex, classItem) { mutableStateOf(classItem?.location ?: "") }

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
                        text = if (isEditing) "Edit Class" else "Class Details",
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isEditing) {
                                isEditing = false
                                code = classItem?.subjectCode ?: ""
                                name = classItem?.subjectName ?: ""
                                startTime = classItem?.startTime ?: ""
                                endTime = classItem?.endTime ?: ""
                                location = classItem?.location ?: ""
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
        if (classItem == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Class not found")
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

                // Start and End Time Row
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // START TIME FIELD
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Start Time") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors
                        )
                        if (isEditing) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showStartTimePicker = true }
                            )
                        }
                    }

                    // END TIME FIELD
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("End Time") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors
                        )
                        if (isEditing) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showEndTimePicker = true }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    readOnly = !isEditing,
                    label = { Text("Location") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors
                )

                Spacer(Modifier.height(4.dp))

                if (isEditing) {
                    Button(
                        onClick = {
                            viewModel.updateClass(classIndex, classItem.day, code, name, startTime, endTime, location)
                            isEditing = false
                        },
                        enabled = code.isNotBlank() && name.isNotBlank() && startTime.isNotBlank() && endTime.isNotBlank() && location.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            isEditing = false
                            code = classItem.subjectCode
                            name = classItem.subjectName
                            startTime = classItem.startTime
                            endTime = classItem.endTime
                            location = classItem.location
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

    // DELETE CONFIRMATION
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Class?") },
            text = { Text("Are you sure you want to delete this class from your timetable?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteClass(classIndex)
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

    // START TIME PICKER DIALOG
    if (showStartTimePicker) {
        val timeState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            title = { Text("Select Start Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        startTime = "%02d:%02d".format(Locale.US, timeState.hour, timeState.minute)
                        showStartTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    // END TIME PICKER DIALOG
    if (showEndTimePicker) {
        val timeState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            title = { Text("Select End Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        endTime = "%02d:%02d".format(Locale.US, timeState.hour, timeState.minute)
                        showEndTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}