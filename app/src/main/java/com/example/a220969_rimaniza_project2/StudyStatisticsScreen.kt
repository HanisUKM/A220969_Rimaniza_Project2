package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyStatisticsScreen(viewModel: StudeeViewModel, onBackClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val total = viewModel.tasks.size
    val completed = viewModel.completedCount
    val progress = if (total > 0) completed.toFloat() / total else 0f
    val lavender = if (StudeePreferences.darkMode) Color(0xFF48375E) else Color(0xFFE9DAFC)
    Scaffold(containerColor = colors.background, topBar = {
        CenterAlignedTopAppBar(title = { Text("Study Statistics", color = colors.primary, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBackClick) { Text("‹", fontSize = 30.sp) } },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = colors.background))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Track your academic journey", color = colors.onSurfaceVariant, fontSize = 13.sp)
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.primary)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Overall Task Progress", color = colors.onPrimary, fontWeight = FontWeight.Bold)
                    Text("${(progress * 100).roundToInt()}%", color = colors.onPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    StatisticsBar(progress, colors.onPrimary, colors.onPrimary.copy(alpha = 0.28f))
                    Text("$completed of $total tasks completed", color = colors.onPrimary, fontSize = 13.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatisticCard("Completed", completed, R.drawable.tick, lavender, Modifier.weight(1f))
                StatisticCard("Pending", total - completed, R.drawable.due_time, lavender, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatisticCard("Subjects", viewModel.subjects.size, R.drawable.book, lavender, Modifier.weight(1f))
                StatisticCard("Classes", viewModel.classes.size, R.drawable.nav_timetable, lavender, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text("Subject Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (viewModel.subjects.isEmpty()) Text("No subjects available", color = colors.onSurfaceVariant)
            viewModel.subjects.forEach { subject ->
                val count = viewModel.getSubjectTaskCount(subject.name)
                val done = viewModel.getSubjectCompletedCount(subject.name)
                val fraction = viewModel.getSubjectProgress(subject.name)
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(subject.code, color = colors.primary, fontSize = 12.sp)
                        Text(subject.name, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$done of $count tasks completed", fontSize = 12.sp, color = colors.onSurfaceVariant)
                            Text("${(fraction * 100).roundToInt()}%", color = colors.primary, fontWeight = FontWeight.Bold)
                        }
                        StatisticsBar(fraction, colors.primary, lavender)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticCard(label: String, count: Int, icon: Int, background: Color, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Card(modifier, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = background)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(painterResource(icon), null, tint = colors.primary, modifier = Modifier.size(20.dp))
            Text(count.toString(), color = colors.primary, fontSize = 26.sp, fontWeight = FontWeight.Medium)
            Text(label, color = colors.primary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun StatisticsBar(progress: Float, fill: Color, track: Color) {
    LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
        color = fill, trackColor = track)
}
