package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotesTopBar(title: String, back: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    CenterAlignedTopAppBar(title = { Text(title, color = colors.primary, fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = back) { Icon(painterResource(R.drawable.studee_back), contentDescription = "Back", modifier = Modifier.size(24.dp)) } },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = colors.background))
}

@Composable
fun StudyNotesScreen(viewModel: StudeeViewModel, subjectId: Int, onBackClick: () -> Unit,
                     onAddClick: () -> Unit, onNoteClick: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val subject = viewModel.subjectForId(subjectId)
    val notes = viewModel.notesForSubject(subjectId)
    var query by remember(subjectId) { mutableStateOf("") }
    val visible = notes.filter { it.title.contains(query, true) || it.content.contains(query, true) }
    Scaffold(containerColor = colors.background, topBar = { NotesTopBar("Study Notes", onBackClick) },
        floatingActionButton = {
            if (subject != null) FloatingActionButton(
                onClick = onAddClick,
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                shape = CircleShape,
                modifier = Modifier.size(58.dp)
            ) {
                Text(text = "+", fontSize = 32.sp, fontWeight = FontWeight.Light)
            }
        }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 90.dp, top = 14.dp)) {
            if (subject == null) item { Text("Subject not found") }
            else {
                item {
                    StudyPreviewHeader(subject.name, R.drawable.book, code = subject.code)
                }
                item { StudyListSearch(query, { query = it }, "Search notes...") }
                item { StudyPreviewCount("All Notes", "${notes.size} ${if (notes.size == 1) "note" else "notes"}") }
                if (notes.isNotEmpty() && visible.isEmpty()) item { Text("No notes found") }
                if (notes.isEmpty()) item {
                    val dark = StudeePreferences.darkMode
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF302838) else Color(0xFFF4EDF9)),
                        border = BorderStroke(1.dp, if (dark) Color(0xFF48375E) else Color(0xFFE6DCEF))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(painterResource(R.drawable.notes_illustration), contentDescription = null,
                                modifier = Modifier.size(width = 155.dp, height = 120.dp))
                            Text("Start your first note", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
                            Text("Keep your ideas, lecture notes and important reminders in one place.",
                                modifier = Modifier.widthIn(max = 245.dp), textAlign = TextAlign.Center,
                                fontSize = 14.sp, color = colors.onSurfaceVariant)
                            Text("Tap + to add your first note.", fontSize = 12.sp,
                                fontWeight = FontWeight.Medium, color = colors.primary, textAlign = TextAlign.Center)
                        }
                    }
                }
                items(visible, key = { it.id }) { note ->
                    StudyPreviewRow(note.title, R.drawable.notes) { onNoteClick(note.id) }
                }
            }
        }
    }
}

@Composable
internal fun StudyListSearch(query: String, onQueryChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(value = query, onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        shape = RoundedCornerShape(16.dp), placeholder = { Text(placeholder) },
        leadingIcon = { Icon(painterResource(R.drawable.search), contentDescription = null, modifier = Modifier.size(24.dp)) })
}

@Composable
internal fun StudyListCard(title: String, icon: Int, onClick: () -> Unit, subtitle: String = "") {
    val colors = MaterialTheme.colorScheme
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, colors.outlineVariant)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(icon), null, tint = colors.primary, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
                if (subtitle.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(painterResource(R.drawable.studee_user), null, modifier = Modifier.size(14.dp), tint = colors.onSurfaceVariant)
                    Text(subtitle, fontSize = 12.sp, color = colors.onSurfaceVariant)
                }
            }
            Icon(painterResource(R.drawable.studee_right), null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun StudyPreviewHeader(name: String, icon: Int, revision: (() -> Unit)? = null, enabled: Boolean = true, code: String = "") {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF5946A3))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = Color(0xFF7966BA), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(painterResource(icon), null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                }
                Column(Modifier.weight(1f).heightIn(min = 44.dp), verticalArrangement = Arrangement.Center) {
                    if (code.isNotBlank()) {
                        Text(code, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFFE6DDF8))
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(name, fontSize = MaterialTheme.typography.titleMedium.fontSize, fontWeight = FontWeight.Medium, color = Color(0xFFE6DDF8))
                }
            }
            if (revision != null) Button(onClick = revision, enabled = enabled, modifier = Modifier.fillMaxWidth(), shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2EAFB), contentColor = Color(0xFF5946A3), disabledContainerColor = Color(0xFF7966BA), disabledContentColor = Color(0xFFE6DDF8))) {
                Icon(painterResource(R.drawable.studee_cards), null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp)); Text("Start Revision")
            }
        }
    }
}
@Composable
internal fun StudyPreviewCount(label: String, count: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, fontSize = 16.sp)
        Text(count, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}
@Composable
internal fun StudyPreviewRow(title: String, icon: Int, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(icon), null, tint = c.primary, modifier = Modifier.size(24.dp))
            Text(title, Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
            Icon(painterResource(R.drawable.studee_right), null, tint = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}
