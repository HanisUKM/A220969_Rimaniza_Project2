package com.example.a220969_rimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a220969_rimaniza_project2.ui.theme.AppTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme(darkTheme = StudeePreferences.darkMode, dynamicColor = false) {
                AuthGate()
            }
        }
    }
}

// Navigation routes
object StudeeRoutes {
    const val NOTES = "notes/{subjectId}"
    const val ADD_NOTE = "add_note/{subjectId}"
    const val NOTE_DETAILS = "note_details/{noteId}"
    const val EDIT_NOTE = "edit_note/{noteId}"
    const val HOME = "home"
    const val TASKS = "tasks"
    const val ADD_TASK = "add_task"
    const val STUDY = "study"
    const val ADD_SUBJECT = "add_subject"
    const val TIMETABLE = "timetable"
    const val ADD_CLASS = "add_class/{day}"
    const val SETTINGS = "settings"
    const val SEMESTER_SETTINGS = "semester_settings"
    const val STUDY_STATISTICS = "study_statistics"
    const val EDIT_PROFILE = "edit_profile"
    const val DETAILS = "details/{taskIndex}"
    const val SUBJECT_DETAILS = "subject_details/{subjectIndex}"
    const val CLASS_DETAILS = "class_details/{classIndex}"

    fun taskDetails(index: Int) = "details/$index"
    fun subjectDetails(index: Int) = "subject_details/$index"
    fun classDetails(index: Int) = "class_details/$index"
    fun addClass(day: String) = "add_class/$day"
}

@Composable
fun StudeeApp(studeeViewModel: StudeeViewModel, onLogout: () -> Unit) {
    val navController = rememberNavController()
    val settingsClick: () -> Unit = { navController.navigate(StudeeRoutes.SETTINGS) { launchSingleTop = true } }

    NavHost(navController = navController, startDestination = StudeeRoutes.HOME) {
        composable("flashcards") { FlashcardScreen(studeeViewModel) { navController.popBackStack() } }
        composable("resources") { StudyResourcesScreen { navController.popBackStack() } }
        composable("community") { CommunityNotesScreen { navController.popBackStack() } }
        composable(StudeeRoutes.HOME) {
            StudeeHomeScreen(
                viewModel = studeeViewModel,
                onTasksClick = { navController.navigate(StudeeRoutes.TASKS) },
                onStudyClick = { navController.navigate(StudeeRoutes.STUDY) { launchSingleTop = true } },
                onTimetableClick = { navController.navigate(StudeeRoutes.TIMETABLE) { launchSingleTop = true } },
                onSettingsClick = settingsClick
            )
        }
        composable(StudeeRoutes.TASKS) {
            TasksScreen(
                viewModel = studeeViewModel,
                onTaskClick = { index -> navController.navigate(StudeeRoutes.taskDetails(index)) }, //onTaskClick receives the index of the selected task, StudeeRoutes.taskDetails(index) creates a navigation route containing that index.
                onHomeClick = { navController.popBackStack(StudeeRoutes.HOME, false) },
                onAddTaskClick = { navController.navigate(StudeeRoutes.ADD_TASK) },
                onStudyClick = { navController.navigate(StudeeRoutes.STUDY) { launchSingleTop = true } },
                onTimetableClick = { navController.navigate(StudeeRoutes.TIMETABLE) { launchSingleTop = true } },
                onSettingsClick = settingsClick
            )
        }
        composable(StudeeRoutes.ADD_TASK) {
            AddTaskScreen(
                viewModel = studeeViewModel,
                onBackClick = { navController.popBackStack() },
                onHomeClick = { navController.popBackStack(StudeeRoutes.HOME, false) },
                onStudyClick = { navController.navigate(StudeeRoutes.STUDY) { launchSingleTop = true } },
                onTimetableClick = { navController.navigate(StudeeRoutes.TIMETABLE) { launchSingleTop = true } },
                onSettingsClick = settingsClick
            )
        }
        composable(StudeeRoutes.DETAILS) { entry ->
            val index = entry.arguments //to retrieve the task index
                ?.getString("taskIndex") //retrieves the selected task information from StudeeViewModel
                ?.toIntOrNull() ?: -1 //converts string into an integer, and -1 is used when the argument is invalid
            TaskDetailsScreen(
                viewModel = studeeViewModel,
                taskIndex = index,
                onBackClick = { navController.popBackStack() },
                onHomeClick = { navController.popBackStack(StudeeRoutes.HOME, false) },
                onStudyClick = { navController.navigate(StudeeRoutes.STUDY) { launchSingleTop = true } },
                onTimetableClick = { navController.navigate(StudeeRoutes.TIMETABLE) { launchSingleTop = true } },
                onSettingsClick = settingsClick
            )
        }
        composable(StudeeRoutes.STUDY) {
            StudyScreen(
                onFlashcards = { navController.navigate("flashcards") },
                onResources = { navController.navigate("resources") },
                onCommunity = { navController.navigate("community") },
                viewModel = studeeViewModel,
                onSubjectClick = { index -> navController.navigate(StudeeRoutes.subjectDetails(index)) },
                onNotesClick = { id -> navController.navigate("notes/$id") },
                onAddSubjectClick = { navController.navigate(StudeeRoutes.ADD_SUBJECT) },
                onTasksClick = { navController.navigate(StudeeRoutes.TASKS) { launchSingleTop = true } },
                onHomeClick = { navController.popBackStack(StudeeRoutes.HOME, false) },
                onTimetableClick = { navController.navigate(StudeeRoutes.TIMETABLE) { launchSingleTop = true } },
                onSettingsClick = settingsClick
            )
        }
        composable(StudeeRoutes.NOTES) { entry ->
            val id = entry.arguments?.getString("subjectId")?.toIntOrNull() ?: -1
            StudyNotesScreen(studeeViewModel, id, { navController.popBackStack() },
                { navController.navigate("add_note/$id") },
                { noteId -> navController.navigate("note_details/$noteId") })
        }
        composable(StudeeRoutes.ADD_NOTE) { entry ->
            val id = entry.arguments?.getString("subjectId")?.toIntOrNull() ?: -1
            AddNoteScreen(studeeViewModel, id) { navController.popBackStack() }
        }
        composable(StudeeRoutes.NOTE_DETAILS) { entry ->
            val id = entry.arguments?.getString("noteId")?.toIntOrNull() ?: -1
            NoteDetailsScreen(studeeViewModel, id,
                onBackClick = { navController.popBackStack() },
                onEditClick = { navController.navigate("edit_note/$id") })
        }
        composable(StudeeRoutes.EDIT_NOTE) { entry ->
            val id = entry.arguments?.getString("noteId")?.toIntOrNull() ?: -1
            EditNoteScreen(studeeViewModel, id) { navController.popBackStack() }
        }
        composable(StudeeRoutes.ADD_SUBJECT) {
            AddSubjectScreen(
                viewModel = studeeViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(StudeeRoutes.SUBJECT_DETAILS) { entry ->
            val index = entry.arguments?.getString("subjectIndex")?.toIntOrNull() ?: -1
            SubjectDetailsScreen(
                viewModel = studeeViewModel,
                subjectIndex = index,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(StudeeRoutes.SETTINGS) {
            SettingsScreen(
                onLogout = onLogout,
                viewModel = studeeViewModel,
                onSemesterClick = { navController.navigate(StudeeRoutes.SEMESTER_SETTINGS) },
                onStatisticsClick = { navController.navigate(StudeeRoutes.STUDY_STATISTICS) },
                onEditProfileClick = { navController.navigate(StudeeRoutes.EDIT_PROFILE) },
                onTasksClick = { navController.navigate(StudeeRoutes.TASKS) { launchSingleTop = true } },
                onStudyClick = { navController.navigate(StudeeRoutes.STUDY) { launchSingleTop = true } },
                onHomeClick = { navController.popBackStack(StudeeRoutes.HOME, false) },
                onTimetableClick = { navController.navigate(StudeeRoutes.TIMETABLE) { launchSingleTop = true } }
            )
        }
        composable(StudeeRoutes.SEMESTER_SETTINGS) {
            SemesterSettingsScreen(studeeViewModel) { navController.popBackStack() }
        }
        composable(StudeeRoutes.STUDY_STATISTICS) {
            StudyStatisticsScreen(studeeViewModel) { navController.popBackStack() }
        }
        composable(StudeeRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                viewModel = studeeViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(StudeeRoutes.TIMETABLE) {
            TimetableScreen(
                viewModel = studeeViewModel,
                onClassClick = { index -> navController.navigate(StudeeRoutes.classDetails(index)) },
                onAddClassClick = { day -> navController.navigate(StudeeRoutes.addClass(day)) },
                onTasksClick = { navController.navigate(StudeeRoutes.TASKS) { launchSingleTop = true } },
                onStudyClick = { navController.navigate(StudeeRoutes.STUDY) { launchSingleTop = true } },
                onHomeClick = { navController.popBackStack(StudeeRoutes.HOME, false) },
                onSettingsClick = settingsClick
            )
        }
        composable(StudeeRoutes.ADD_CLASS) { entry ->
            val day = entry.arguments?.getString("day") ?: "Mon"
            AddClassScreen(
                viewModel = studeeViewModel,
                selectedDay = day,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(StudeeRoutes.CLASS_DETAILS) { entry ->
            val index = entry.arguments?.getString("classIndex")?.toIntOrNull() ?: -1
            ClassDetailsScreen(
                viewModel = studeeViewModel,
                classIndex = index,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun StudeeHomeScreen(viewModel: StudeeViewModel, onTasksClick: () -> Unit, onStudyClick: () -> Unit, onTimetableClick: () -> Unit, onSettingsClick: () -> Unit) {

    val colors = MaterialTheme.colorScheme

    // Show the closest unfinished task with a valid due date.
    val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH).apply {
        isLenient = false
    }
    val today = dateFormat.parse(dateFormat.format(Date())) ?: Date()
    val closestTask = viewModel.tasks.withIndex()
        .filter { (index, task) -> !viewModel.isCompleted(index) && task.dueDate.isNotBlank() }
        .mapNotNull { (_, task) ->
            val due = runCatching { dateFormat.parse(task.dueDate) }.getOrNull()
            if (due == null) null else task to due
        }
        .minByOrNull { (_, due) -> kotlin.math.abs(due.time - today.time) }

    val focusStatus = when {
        closestTask == null -> "Upcoming"
        closestTask.second.before(today) -> "Overdue"
        closestTask.second.time == today.time -> "Due today"
        else -> "Upcoming"
    }
    val focusTask = closestTask?.first

    // MAIN SCREEN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {

        // SCROLLABLE CONTENT
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            // HEADER SECTION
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

                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {

                    // GREETING
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Hello, ${viewModel.accountName.substringBefore(" ").ifBlank { "Student" }}!",
                            color = colors.onPrimary,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Welcome back to Studee",
                            color = colors.onPrimary.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )

                    }


                }

                // STUDY ILLUSTRATION
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Image(
                        painter = painterResource(
                            id = R.drawable.studee
                        ),
                        contentDescription = "Student studying with laptop",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                SemesterProgressCard(viewModel.semester, viewModel.currentWeek, viewModel.totalSemesterWeeks)

            }

            // MAIN CONTENT
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp
                    )
            ) {

                // TODAY'S FOCUS
                Text(
                    text = "Today's Focus",
                    color = colors.primary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Your most important task for today",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(14.dp))

                // TODAY'S FOCUS CARD (DYNAMIC)
                if (focusTask != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colors.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            // TOP ROW: Title and Dynamic Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {

                                Text(
                                    text = focusTask.taskName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                // DYNAMIC BADGE
                                val badgeColor = when (focusStatus) {
                                    "Overdue", "Due today" -> Color(0xFFC62828)
                                    else -> colors.onSurfaceVariant
                                }
                                val badgeBackground = when (focusStatus) {
                                    "Overdue", "Due today" -> Color(0xFFFFEBEE)
                                    else -> colors.surfaceVariant
                                }

                                Box(
                                    modifier = Modifier
                                        .background(
                                            badgeBackground,
                                            RoundedCornerShape(50.dp)
                                        )
                                        .padding(
                                            horizontal = 10.dp,
                                            vertical = 4.dp
                                        )
                                ) {
                                    Text(
                                        text = focusStatus,
                                        color = badgeColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = focusTask.taskDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // DATE AND TIME PILLS WITH ICONS
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // DATE CHIP
                                Surface(
                                    color = colors.surfaceVariant.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.due_date),
                                            contentDescription = "Date",
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = focusTask.dueDate,
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                // TIME CHIP
                                Surface(
                                    color = colors.surfaceVariant.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.due_time),
                                            contentDescription = "Time",
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = focusTask.dueTime,
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Fallback if no tasks exist
                    Text(
                        text = "No tasks available.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // UPCOMING SECTION
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Upcoming",
                    color = colors.primary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Stay on track with your study plan",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(14.dp))

                // UPCOMING TASKS CARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.primaryFixed
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTasksClick() },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = "${viewModel.tasks.size} Tasks",
                                color = colors.primary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "See all",
                                    color = colors.primary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Icon(
                                    painter = painterResource(id = R.drawable.see_all),
                                    contentDescription = "See all",
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        viewModel.tasks.forEach { task ->
                            UpcomingTaskCard(
                                title = task.taskName,
                                description = task.taskDescription
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // BOTTOM NAVIGATION
        FloatingBottomNavigation(
            selectedTab = 2, // Home is index 2
            onTasksClick = onTasksClick,
            onHomeClick = { /* Already on Home */ },
            onStudyClick = onStudyClick,
            onTimetableClick = onTimetableClick,
            onSettingsClick = onSettingsClick
        )
    }
}

@Composable
fun UpcomingTaskCard(
    title: String,
    description: String
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (expanded) "▲" else "▼",
                    color = colors.primary,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FloatingBottomNavigation(
    selectedTab: Int,
    onTasksClick: () -> Unit,
    onHomeClick: () -> Unit,
    onStudyClick: () -> Unit = {},
    onTimetableClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .height(76.dp)
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FloatingNavItem(R.drawable.nav_tasks, "Tasks", selectedTab == 0, onClick = onTasksClick)
        FloatingNavItem(R.drawable.nav_study, "Study", selectedTab == 1, onClick = onStudyClick)
        FloatingNavItem(R.drawable.nav_home, "Home", selectedTab == 2, onClick = onHomeClick)
        FloatingNavItem(R.drawable.nav_timetable, "Timetable", selectedTab == 3, onClick = onTimetableClick)
        FloatingNavItem(R.drawable.settings, "Settings", selectedTab == 4, onClick = onSettingsClick)
    }
}

@Composable
fun RowScope.FloatingNavItem(
    imageId: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.weight(1f).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    if (selected) colors.primary else Color.Transparent,
                    RoundedCornerShape(50)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = imageId),
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(
                    if (selected) colors.onPrimary else colors.onSurfaceVariant
                )
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}