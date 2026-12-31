package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterSettingsScreen(viewModel: StudeeViewModel, onBackClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var semester by rememberSaveable { mutableStateOf(viewModel.semester) }
    var week by rememberSaveable { mutableStateOf(viewModel.currentWeek) }
    var total by rememberSaveable { mutableStateOf(viewModel.totalSemesterWeeks) }
    val shape = RoundedCornerShape(16.dp)
    Scaffold(containerColor = colors.background, topBar = {
        CenterAlignedTopAppBar(title = { Text("Semester Settings", color = colors.primary, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBackClick) { Text("‹", fontSize = 30.sp) } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = colors.background))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            SemesterOption("Current Semester", semester, 1..8, { "Semester $it" }) { semester = it }
            SemesterOption("Current Week", week, 1..total, { "Week $it" }) { week = it }
            SemesterOption("Total Semester Weeks", total, 12..14, { "$it Weeks" }) {
                total = it
                week = week.coerceAtMost(total)
            }
            Button(onClick = { viewModel.updateSemester(semester, week, total); onBackClick() },
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = shape) {
                Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth().height(52.dp), shape = shape) { Text("Cancel") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SemesterOption(label: String, value: Int, options: IntRange, format: (Int) -> String, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(value = format(value), onValueChange = {}, readOnly = true,
            label = { Text(label) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true)
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(format(option)) }, onClick = { onSelect(option); expanded = false })
            }
        }
    }
}

// Semester progress card used by Home Screen.
@Composable
fun SemesterProgressCard(semester: Int, week: Int, total: Int) {
    val colors = MaterialTheme.colorScheme
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("WEEK $week", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                Box(Modifier.background(colors.primaryFixed, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("SEMESTER $semester", color = colors.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("YOUR SEMESTER PROGRESS", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                repeat(total) { index ->
                    Box(Modifier.size(11.dp).background(if (index < week) colors.primary else colors.primaryFixedDim, CircleShape))
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("$week of $total weeks completed", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
