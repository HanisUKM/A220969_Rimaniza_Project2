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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailsScreen(
    viewModel: StudeeViewModel,
    taskIndex: Int,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onStudyClick: () -> Unit = {},
    onTimetableClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val taskId = taskIndex
    val currentIndex = viewModel.tasks.indexOfFirst { it.id == taskId }
    val task = viewModel.tasks.getOrNull(currentIndex)

    var isEditing by remember(taskIndex) { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var taskName by remember(taskIndex, task) { mutableStateOf(task?.taskName ?: "") }
    var description by remember(taskIndex, task) { mutableStateOf(task?.taskDescription ?: "") }
    var dueDate by remember(taskIndex, task) { mutableStateOf(task?.dueDate ?: "") }
    var dueTime by remember(taskIndex, task) { mutableStateOf(task?.dueTime ?: "") }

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
                        text = if (isEditing) "Edit Task" else "Task Details",
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isEditing) {
                                isEditing = false
                                taskName = task?.taskName ?: ""
                                description = task?.taskDescription ?: ""
                                dueDate = task?.dueDate ?: ""
                                dueTime = task?.dueTime ?: ""
                            } else {
                                onBackClick()
                            }
                        }
                    ) {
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
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .height(76.dp)
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingNavItem(R.drawable.nav_tasks, "Tasks", true, onClick = onBackClick)
                FloatingNavItem(R.drawable.nav_study, "Study", false, onClick = onStudyClick)
                FloatingNavItem(R.drawable.nav_home, "Home", false, onClick = onHomeClick)
                FloatingNavItem(R.drawable.nav_timetable, "Timetable", false, onClick = onTimetableClick)
                FloatingNavItem(R.drawable.settings, "Settings", false, onClick = onSettingsClick)
            }
        }
    ) { padding ->

        if (task == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Task not found")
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
                // TASK NAME
                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    readOnly = !isEditing,
                    label = { Text("Task Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors
                )

                // DESCRIPTION
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    readOnly = !isEditing,
                    label = { Text("Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 125.dp),
                    minLines = 3,
                    maxLines = 5,
                    shape = fieldShape,
                    colors = fieldColors
                )

                // DATE AND TIME
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // DUE DATE
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = dueDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Due Date") },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.due_date),
                                    contentDescription = "Due Date",
                                    tint = colors.primary
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = fieldShape,
                            colors = fieldColors,
                            singleLine = true
                        )
                        if (isEditing) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showDatePicker = true }
                            )
                        }
                    }

                    // DUE TIME
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = dueTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Time") },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.due_time),
                                    contentDescription = "Due Time",
                                    tint = colors.primary
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = fieldShape,
                            colors = fieldColors,
                            singleLine = true
                        )
                        if (isEditing) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showTimePicker = true }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (isEditing) {
                    // SAVE CHANGES
                    Button(
                        onClick = {
                            viewModel.updateTask(
                                index = currentIndex,
                                name = taskName,
                                description = description,
                                dueDate = dueDate,
                                dueTime = dueTime
                            )
                            isEditing = false
                        },
                        enabled = taskName.isNotBlank() && dueDate.isNotBlank() && dueTime.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            isEditing = false
                            taskName = task.taskName
                            description = task.taskDescription
                            dueDate = task.dueDate
                            dueTime = task.dueTime
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel")
                    }
                } else {
                    // MARK AS COMPLETED
                    Button(
                        onClick = { viewModel.toggleCompleted(currentIndex) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.tick),
                                contentDescription = "Tick",
                                tint = colors.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (viewModel.isCompleted(currentIndex)) "Mark as Incomplete" else "Mark as Completed",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // EDIT AND DELETE BUTTONS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isEditing = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.primary)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.edit_task),
                                contentDescription = "Edit",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Edit",
                                color = colors.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.error)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.delete_task),
                                contentDescription = "Delete",
                                tint = colors.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Delete",
                                color = colors.error,
                                fontWeight = FontWeight.Bold
                            )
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
            title = { Text("Delete Task?") },
            text = { Text("Are you sure you want to delete this task? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTask(currentIndex)
                        showDeleteDialog = false
                        onBackClick()
                    }
                ) {
                    Text("Delete", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // DATE PICKER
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
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    // TIME PICKER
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
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}