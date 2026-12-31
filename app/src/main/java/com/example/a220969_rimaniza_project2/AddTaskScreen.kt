package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    viewModel: StudeeViewModel,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onStudyClick: () -> Unit = {},
    onTimetableClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    var taskName by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dueDate by rememberSaveable { mutableStateOf("") }
    var dueTime by rememberSaveable { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val fieldShape = RoundedCornerShape(16.dp)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outlineVariant,
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface
    )

    val canCreateTask = taskName.isNotBlank() && dueDate.isNotBlank() && dueTime.isNotBlank()

    Scaffold(
        containerColor = colors.background,
        // TOP BAR
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Add New Task",
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "‹",
                            fontSize = 30.sp,
                            color = colors.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground
                )
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding() // Prevents keyboard from hiding the button
        ) {
            // TASK FORM
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // TASK NAME
                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = { Text("Task Name") },
                    placeholder = { Text("e.g. Mobile Application Programming") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors
                )

                // DESCRIPTION
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("e.g. Complete Lab 4") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 125.dp),
                    minLines = 3,
                    maxLines = 5,
                    shape = fieldShape,
                    colors = fieldColors
                )

                // DATE AND TIME
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // DUE DATE
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = dueDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Due Date") },
                            placeholder = { Text("Select date") },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.due_date),
                                    contentDescription = "Select Date",
                                    tint = colors.primary
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = fieldShape,
                            colors = fieldColors,
                            singleLine = true
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showDatePicker = true }
                        )
                    }

                    // DUE TIME
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = dueTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Time") },
                            placeholder = { Text("Select time") },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.due_time),
                                    contentDescription = "Select Time",
                                    tint = colors.primary
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = fieldShape,
                            colors = fieldColors,
                            singleLine = true
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showTimePicker = true }
                        )
                    }
                }

                // Extra gap between fields and button
                Spacer(modifier = Modifier.height(10.dp))

                // CREATE TASK BUTTON
                Button(
                    onClick = {
                        viewModel.addTask(taskName, description, dueDate, dueTime)
                        onBackClick()
                    },
                    enabled = canCreateTask,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                ) {
                    Text("Create Task", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Spacer to push content up
            Spacer(modifier = Modifier.weight(1f))
        }
    }

    // DATE PICKER DIALOG
    if (showDatePicker) {
        val dateState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let {
                            val formatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                            formatter.timeZone = TimeZone.getTimeZone("UTC")
                            dueDate = formatter.format(Date(it))
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    // TIME PICKER DIALOG
    if (showTimePicker) {
        val timeState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        dueTime = "%02d:%02d".format(Locale.US, timeState.hour, timeState.minute)
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}