package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun TasksScreen(
    viewModel: StudeeViewModel,
    onTaskClick: (Int) -> Unit,
    onHomeClick: () -> Unit = {},
    onAddTaskClick: () -> Unit = {},
    onStudyClick: () -> Unit = {},
    onTimetableClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    var search by rememberSaveable {
        mutableStateOf("")
    }

    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    // DYNAMIC PROGRESS COUNTER
    val totalTasks = viewModel.tasks.size

    val completedCount = viewModel.completedCount

    val progress = if (totalTasks > 0) {
        completedCount.toFloat() / totalTasks
    } else {
        0f
    }

    val todayText = remember {
        SimpleDateFormat(
            "EEEE, dd MMMM yyyy",
            Locale.ENGLISH
        ).format(Date())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {

        Scaffold(
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),

            // BOTTOM NAVIGATION
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface)
                        .height(76.dp)
                        .padding(
                            start = 8.dp,
                            end = 8.dp,
                            top = 4.dp,
                            bottom = 6.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FloatingNavItem(
                        R.drawable.nav_tasks,
                        "Tasks",
                        true
                    )

                    FloatingNavItem(
                        R.drawable.nav_study,
                        "Study",
                        false,
                        onClick = onStudyClick
                    )

                    FloatingNavItem(
                        R.drawable.nav_home,
                        "Home",
                        false,
                        onClick = onHomeClick
                    )

                    FloatingNavItem(
                        R.drawable.nav_timetable,
                        "Timetable",
                        false,
                        onClick = onTimetableClick
                    )

                    FloatingNavItem(
                        R.drawable.settings,
                        "Settings",
                        false,
                        onClick = onSettingsClick
                    )
                }
            },

            // ADD TASK BUTTON
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddTaskClick,
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(58.dp)
                ) {
                    Text(
                        text = "+",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }

        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {

                // HEADER — same background and status bar treatment as HomeScreen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.primary)
                        .statusBarsPadding()
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = 20.dp,
                            bottom = 20.dp
                        )
                ) {

                    Text(
                        text = "My Tasks",
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    

                    Text(
                        text = "Manage your daily tasks",
                        color = colors.onPrimary.copy(alpha = 0.82f),
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Your progress",
                            color = colors.onPrimary.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )

                        Text(
                            text = "$completedCount/$totalTasks Tasks completed",
                            color = colors.onPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = {
                            progress.coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = colors.onPrimary,
                        trackColor = colors.onPrimary.copy(alpha = 0.28f),
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }

                // MAIN CONTENT
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = padding.calculateBottomPadding())
                ) {

                    Spacer(Modifier.height(12.dp))

                    // SEARCH BAR
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        placeholder = {
                            Text("Search tasks")
                        },
                        leadingIcon = {
                            // CHANGED TO R.drawable.search
                            Icon(
                                painter = painterResource(id = R.drawable.search),
                                contentDescription = "Search",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.surface,
                            unfocusedContainerColor = colors.surface,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant
                        )
                    )

                    Spacer(Modifier.height(16.dp))

                    // FILTER TABS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        listOf(
                            "All tasks",
                            "In progress",
                            "Completed"
                        ).forEachIndexed { index, label ->

                            Surface(
                                modifier = Modifier.clickable {
                                    selectedTab = index
                                },
                                color = if (selectedTab == index)
                                    colors.primary
                                else
                                    colors.primaryFixed,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(
                                        horizontal = 13.dp,
                                        vertical = 9.dp
                                    ),
                                    color = if (selectedTab == index)
                                        colors.onPrimary
                                    else
                                        colors.primary,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedTab == index)
                                        FontWeight.Bold
                                    else
                                        FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(15.dp))

                    // FILTER TASKS
                    val visible = viewModel.tasks
                        .withIndex()
                        .filter { (index, task) ->

                            val matchesSearch =
                                task.taskName.contains(search, true) ||
                                        task.taskDescription.contains(search, true)

                            val done = viewModel.isCompleted(index)

                            val matchesStatus = when (selectedTab) {
                                1 -> !done
                                2 -> done
                                else -> true
                            }

                            matchesSearch && matchesStatus
                        }

                    // TASK LIST
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        if (visible.isEmpty()) {
                            item {
                                Text(
                                    text = "No tasks found",
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 18.dp)
                                )
                            }
                        }

                        items(
                            items = visible,
                            key = { it.value.id }
                        ) { indexed ->

                            val index = indexed.index
                            val task = indexed.value
                            val isCompleted = viewModel.isCompleted(index)

                            // DYNAMIC DUE STATUS
                            val dueStatus = if (isCompleted) {
                                "Completed"
                            } else if (task.dueDate.isBlank()) {
                                "No due date"
                            } else {
                                val dateFormatter = SimpleDateFormat(
                                    "dd-MM-yyyy",
                                    Locale.ENGLISH
                                ).apply {
                                    isLenient = false
                                }

                                val todayFormatter = SimpleDateFormat(
                                    "dd-MM-yyyy",
                                    Locale.ENGLISH
                                )

                                val due = runCatching {
                                    dateFormatter.parse(task.dueDate)
                                }.getOrNull()

                                val today = todayFormatter.parse(
                                    todayFormatter.format(Date())
                                )

                                when {
                                    due == null -> "No due date"
                                    today == null -> "Upcoming"
                                    due.before(today) -> "Overdue"
                                    due.time == today.time -> "Due today"
                                    else -> "Upcoming"
                                }
                            }

                            val badgeColor = when (dueStatus) {
                                "Completed" -> colors.primary
                                "Overdue" -> Color(0xFFC62828)
                                "Due today" -> Color(0xFFC62828)
                                else -> colors.onSurfaceVariant
                            }

                            val badgeBackground = when (dueStatus) {
                                "Completed" -> colors.primary.copy(alpha = 0.10f)
                                "Overdue", "Due today" -> Color(0xFFFFEBEE)
                                else -> colors.surfaceVariant
                            }

                            // TASK CARD
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        3.dp,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .border(
                                        1.dp,
                                        colors.outlineVariant.copy(alpha = 0.7f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        onTaskClick(task.id)
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surface
                            ) {

                                Row(
                                    modifier = Modifier.padding(15.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                                ) {

                                    // COMPLETION CIRCLE
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(25.dp)
                                            .border(
                                                1.8.dp,
                                                if (isCompleted)
                                                    colors.primary
                                                else
                                                    colors.outline,
                                                CircleShape
                                            )
                                            .background(
                                                if (isCompleted)
                                                    colors.primary
                                                else
                                                    Color.Transparent,
                                                CircleShape
                                            )
                                            .clickable {
                                                viewModel.toggleCompleted(index)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {

                                        if (isCompleted) {
                                            // CHANGED TO R.drawable.tick
                                            Icon(
                                                painter = painterResource(id = R.drawable.tick),
                                                contentDescription = "Completed",
                                                tint = colors.onPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        // TOP ROW
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {

                                            // TASK NAME
                                            Text(
                                                text = task.taskName,
                                                modifier = Modifier.weight(1f),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.onSurface,
                                                fontSize = 15.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            // STATUS BADGE
                                            Surface(
                                                color = badgeBackground,
                                                shape = RoundedCornerShape(50.dp)
                                            ) {
                                                Text(
                                                    text = dueStatus,
                                                    modifier = Modifier.padding(
                                                        horizontal = 10.dp,
                                                        vertical = 5.dp
                                                    ),
                                                    color = badgeColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(5.dp))

                                        // TASK DESCRIPTION
                                        Text(
                                            text = task.taskDescription,
                                            color = colors.onSurfaceVariant,
                                            fontSize = 13.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(Modifier.height(14.dp))

                                        // DATE AND TIME PILLS WITH ICONS
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {

                                            // DUE DATE CONTAINER
                                            Surface(
                                                color = colors.surfaceVariant.copy(
                                                    alpha = 0.55f
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(
                                                        horizontal = 8.dp,
                                                        vertical = 5.dp
                                                    ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.due_date),
                                                        contentDescription = "Due Date",
                                                        tint = colors.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = task.dueDate.ifBlank {
                                                            "No due date"
                                                        },
                                                        color = colors.onSurfaceVariant,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }

                                            // DUE TIME CONTAINER
                                            Surface(
                                                color = colors.surfaceVariant.copy(
                                                    alpha = 0.55f
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(
                                                        horizontal = 8.dp,
                                                        vertical = 5.dp
                                                    ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.due_time),
                                                        contentDescription = "Due Time",
                                                        tint = colors.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = task.dueTime.ifBlank {
                                                            "No time"
                                                        },
                                                        color = colors.onSurfaceVariant,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}