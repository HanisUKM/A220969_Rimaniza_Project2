package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TimetableScreen(
    viewModel: StudeeViewModel,
    onClassClick: (Int) -> Unit,
    onAddClassClick: (String) -> Unit, // Added this parameter
    onTasksClick: () -> Unit,
    onStudyClick: () -> Unit,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
    var selectedDay by rememberSaveable { mutableStateOf("Mon") }

    val dailyClasses = viewModel.classes.withIndex().filter { it.value.day == selectedDay }
    val fullDay = mapOf("Mon" to "Monday", "Tue" to "Tuesday", "Wed" to "Wednesday", "Thu" to "Thursday", "Fri" to "Friday")

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(colors.surface).height(76.dp)
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingNavItem(R.drawable.nav_tasks, "Tasks", false, onClick = onTasksClick)
                FloatingNavItem(R.drawable.nav_study, "Study", false, onClick = onStudyClick)
                FloatingNavItem(R.drawable.nav_home, "Home", false, onClick = onHomeClick)
                FloatingNavItem(R.drawable.nav_timetable, "Timetable", true)
                FloatingNavItem(R.drawable.settings, "Settings", false, onClick = onSettingsClick)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddClassClick(selectedDay) }, // Navigates to AddClassScreen
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                shape = CircleShape,
                modifier = Modifier.size(58.dp)
            ) { Text("+", fontSize = 32.sp, fontWeight = FontWeight.Light) }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text("My Timetable", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold, color = colors.primary)
            Text("Plan your weekly classes", color = colors.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                days.forEach { day ->
                    Surface(
                        modifier = Modifier.weight(1f).clickable { selectedDay = day },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedDay == day) colors.primary else colors.surface
                    ) {
                        Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                            Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = if (selectedDay == day) colors.onPrimary else colors.onSurface)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("${fullDay[selectedDay]} Classes", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Surface(color = colors.primaryFixed, shape = RoundedCornerShape(20.dp)) {
                    Text("${dailyClasses.size} Classes", modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = colors.primary, style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                if (dailyClasses.isEmpty()) {
                    item { Text("No classes scheduled for ${fullDay[selectedDay]}.",
                        color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp)) }
                }
                items(dailyClasses) { indexed ->
                    val index = indexed.index
                    val entry = indexed.value
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onClassClick(index) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {

                            // Replaced emoji with an icon
                            Box(modifier = Modifier.size(48.dp).background(colors.primaryFixed,
                                RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.classes), // Change to your preferred book/calendar icon
                                    contentDescription = "Class",
                                    tint = colors.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${entry.startTime} - ${entry.endTime}", color = colors.primary, fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(entry.subjectName, color = colors.onSurface,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${entry.subjectCode} • ${entry.location}", color = colors.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Text("›", fontSize = 24.sp, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}