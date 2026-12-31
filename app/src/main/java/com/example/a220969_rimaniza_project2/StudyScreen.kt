package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudyScreen(
    viewModel: StudeeViewModel,
    onSubjectClick: (Int) -> Unit,
    onNotesClick: (Int) -> Unit,
    onAddSubjectClick: () -> Unit,
    onTasksClick: () -> Unit,
    onHomeClick: () -> Unit,
    onTimetableClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onFlashcards: () -> Unit = {},
    onResources: () -> Unit = {},
    onCommunity: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    var showNotes by rememberSaveable { mutableStateOf(false) }
    if(showNotes) { androidx.activity.compose.BackHandler { showNotes=false }; ChooseSubjectScreen(viewModel, {showNotes=false}) { id -> onNotesClick(id) }; return }

    Scaffold(
        containerColor = colors.background,
        floatingActionButton = { FloatingActionButton(onClick=onAddSubjectClick,containerColor=colors.primary,contentColor=colors.onPrimary,shape=CircleShape,modifier=Modifier.size(58.dp)){Icon(painterResource(R.drawable.studee_add), contentDescription="Add subject", modifier=Modifier.size(28.dp))} },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(colors.surface)
                    .height(76.dp)
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingNavItem(R.drawable.nav_tasks, "Tasks", false, onClick = onTasksClick)
                FloatingNavItem(R.drawable.nav_study, "Study", true)
                FloatingNavItem(R.drawable.nav_home, "Home", false, onClick = onHomeClick)
                FloatingNavItem(R.drawable.nav_timetable, "Timetable", false, onClick = onTimetableClick)
                FloatingNavItem(R.drawable.settings, "Settings", false, onClick = onSettingsClick)
            }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(start=20.dp,end=20.dp,top=20.dp,bottom=90.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item { Column { Text("My Study",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold,color=colors.primary); Text("Organize, learn and achieve.",color=colors.onSurfaceVariant,fontSize=13.sp); Spacer(Modifier.height(8.dp)) } }
            item { Card(colors=CardDefaults.cardColors(containerColor=colors.primary,contentColor=colors.onPrimary),shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text("Keep up the great work!",fontSize=16.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(6.dp));Text("Every study session brings you closer to your goals.",fontSize=13.sp)}} }
            item {Text("Study Tools",fontWeight=FontWeight.SemiBold)}
            item {Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){StudyToolCard("Flashcards","Revise and memorize",R.drawable.studee_cards,Color(0xFFE7DDF8),Color(0xFF65518D),Modifier.weight(1f),onFlashcards);StudyToolCard("Study Resources","Explore online books",R.drawable.book,Color(0xFFDDE9FA),Color(0xFF2864A0),Modifier.weight(1f),onResources)}}
            item {Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){StudyToolCard("Community Notes","Learn together",R.drawable.account,Color(0xFFDCEEE4),Color(0xFF23734F),Modifier.weight(1f),onCommunity);StudyToolCard("Study Notes","Capture and organize",R.drawable.notes,Color(0xFFF7E5D5),Color(0xFFB56535),Modifier.weight(1f)){showNotes=true}}}
            item {Row(verticalAlignment=Alignment.CenterVertically){Text("My Subjects",modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold);}}
            items(viewModel.subjects.size){index->val subject=viewModel.subjects[index];Card(Modifier.fillMaxWidth().clickable{onSubjectClick(index)},shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=colors.surface),elevation=CardDefaults.cardElevation(2.dp)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(painterResource(R.drawable.book),null,tint=colors.primary,modifier=Modifier.size(24.dp));Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(subject.code,style=MaterialTheme.typography.labelMedium);Text(subject.name,style=MaterialTheme.typography.labelMedium.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize))};Icon(painterResource(R.drawable.studee_right),contentDescription=null,tint=colors.onSurfaceVariant,modifier=Modifier.size(24.dp))}}}
        }
    }
}
@Composable
private fun StudyToolCard(
    title: String, description: String, icon: Int,
    backgroundColor: Color, iconColor: Color, modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier.height(128.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor, contentColor = Color(0xFF24212A))
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center) {
            Icon(painterResource(icon), null, tint = iconColor, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(description, fontSize = 12.sp)
        }
    }
}
