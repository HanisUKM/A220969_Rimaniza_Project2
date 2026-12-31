package com.example.a220969_rimaniza_project2
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a220969_rimaniza_project2.data.FlashcardEntity
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
@Composable fun ChooseSubjectScreen(vm: StudeeViewModel, back: () -> Unit, choose: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Scaffold(topBar={NotesTopBar("Choose Subject",back)},containerColor=colors.background){ padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(vertical=14.dp)) {
            if(vm.subjects.isEmpty()) item { Text("Create a subject in My Study first.") }
            items(vm.subjects){ subject ->
                Card(onClick={choose(subject.id)},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=colors.surface),elevation=CardDefaults.cardElevation(2.dp)){
                    Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(painterResource(R.drawable.book),null,tint=colors.primary,modifier=Modifier.size(24.dp));Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(subject.code,style=MaterialTheme.typography.labelMedium);Text(subject.name,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)};StudeeLineIcon("right",colors.onSurfaceVariant)}
                }
            }
        }
    }
}
