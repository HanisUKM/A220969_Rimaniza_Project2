package com.example.a220969_rimaniza_project2

import kotlinx.coroutines.tasks.await
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Shared in-memory preferences. Dark mode updates AppTheme for every screen.
object StudeePreferences {
    var darkMode by mutableStateOf(false)
    var notificationsEnabled by mutableStateOf(true)
}

@Composable
fun SettingsScreen(
    viewModel: StudeeViewModel,
    onEditProfileClick: () -> Unit,
    onSemesterClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onTasksClick: () -> Unit,
    onStudyClick: () -> Unit,
    onHomeClick: () -> Unit,
    onTimetableClick: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val iconBackground = if (StudeePreferences.darkMode)
        Color(0xFF48375E)
    else
        Color(0xFFE9DAFC)
    var showAbout by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }
    val auth = remember { com.google.firebase.auth.FirebaseAuth.getInstance() }
    var accountName by remember { mutableStateOf(auth.currentUser?.displayName.orEmpty()) }
    LaunchedEffect(auth.currentUser?.uid) { try { auth.currentUser?.reload()?.let { it.await() } } catch (_: Exception) {} ; accountName = auth.currentUser?.displayName.orEmpty() }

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
                FloatingNavItem(R.drawable.nav_timetable, "Timetable", false, onClick = onTimetableClick)
                FloatingNavItem(R.drawable.settings, "Settings", true)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // TOP HEADER
            Text(
                "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
            Text(
                "Manage your app preferences",
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // PROFILE CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.primary)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp)
                                .background(colors.onPrimary.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(painterResource(R.drawable.account), "Profile",
                                tint = colors.onPrimary, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(viewModel.accountName.ifBlank { "Add your name" }, fontWeight = FontWeight.Bold,
                                fontSize = 18.sp, color = colors.onPrimary)
                            Text(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email.orEmpty(), color = colors.onPrimary, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onEditProfileClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.onPrimary.copy(alpha = 0.18f), contentColor = colors.onPrimary)
                    ) {
                        Icon(painterResource(R.drawable.edit_task), null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Profile")
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            // PREFERENCES SECTION
            Text(
                "Preferences",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    // Notifications Row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(42.dp).background(iconBackground, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(
                            painter = painterResource(id = R.drawable.notification),
                            contentDescription = "Notifications",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Notifications", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = colors.onSurface)
                            Text("Enable study reminders", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Switch(
                            checked = StudeePreferences.notificationsEnabled,
                            onCheckedChange = { viewModel.setNotifications(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = colors.primary)
                        )
                    }

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                    // Dark Mode Row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(42.dp).background(iconBackground, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(
                            painter = painterResource(id = R.drawable.dark_mode),
                            contentDescription = "Dark Mode",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Dark Mode", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = colors.onSurface)
                            Text("Switch app appearance", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Switch(
                            checked = StudeePreferences.darkMode,
                            onCheckedChange = { viewModel.setDarkMode(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = colors.primary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PERSONALISATION SECTION
            Text("Personalisation", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = colors.onBackground)
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                SettingsLink(R.drawable.nav_timetable, "Semester Settings",
                    "Semester ${viewModel.semester} · Week ${viewModel.currentWeek}", onClick = onSemesterClick)
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = colors.outlineVariant)
                SettingsLink(R.drawable.nav_tasks, "Study Statistics",
                    "Track your academic journey", onClick = onStatisticsClick)
            }
            Spacer(Modifier.height(24.dp))

            // ABOUT SECTION
            Text(
                "About",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    // About Studee Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAbout = true }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(42.dp).background(iconBackground, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(
                            painter = painterResource(id = R.drawable.about),
                            contentDescription = "About Studee",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("About Studee", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = colors.onSurface, modifier = Modifier.weight(1f))
                        Text("›", fontSize = 20.sp, color = colors.onSurfaceVariant)
                    }

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                    // App Version Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(42.dp).background(iconBackground, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(
                            painter = painterResource(id = R.drawable.app),
                            contentDescription = "App Version",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("App Version", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = colors.onSurface, modifier = Modifier.weight(1f))
                        Text("1.0.0", color = colors.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onBackground)
            Spacer(Modifier.height(8.dp))
            Card(modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=colors.surface)) {
                Row(Modifier.fillMaxWidth().clickable { showLogout=true }.padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(iconBackground,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){Icon(painterResource(R.drawable.studee_logout),null,tint=colors.primary,modifier=Modifier.size(22.dp))}
                    Spacer(Modifier.width(16.dp)); Text("Logout",Modifier.weight(1f),fontWeight=FontWeight.Medium,fontSize=14.sp); Icon(painterResource(R.drawable.studee_right),null,tint=colors.onSurfaceVariant,modifier=Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("studee.", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Study smart. Stay motivated.", color = colors.onSurfaceVariant, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if(showLogout) AlertDialog(onDismissRequest={showLogout=false},title={Text("Logout?")},text={Text("Do you want to log out of Studee?")},confirmButton={TextButton(onClick={showLogout=false;onLogout()}){Text("Logout")}},dismissButton={TextButton(onClick={showLogout=false}){Text("Cancel")}})
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("About Studee") },
            text = { Text("Studee is a study planner app that helps students organize tasks, subjects and class schedules.") },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun SettingsLink(iconId: Int, title: String, subtitle: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val iconBackground = if (StudeePreferences.darkMode)
        Color(0xFF48375E)
    else
        Color(0xFFE9DAFC)
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).background(iconBackground, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) {
            Icon(painterResource(iconId), null, tint = colors.primary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium, color = colors.onSurface, fontSize = 14.sp)
            Text(subtitle, color = colors.onSurfaceVariant, fontSize = 12.sp)
        }
        Text("›", color = colors.onSurfaceVariant, fontSize = 20.sp)
    }
}
