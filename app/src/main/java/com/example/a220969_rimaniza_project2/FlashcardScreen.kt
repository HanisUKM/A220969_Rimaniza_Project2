package com.example.a220969_rimaniza_project2
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.res.painterResource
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
@Composable fun FlashcardScreen(vm: StudeeViewModel, back: () -> Unit) {
    var subjectId by remember { mutableStateOf<Int?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var revision by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var form by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FlashcardEntity?>(null) }
    var deleting by remember { mutableStateOf<FlashcardEntity?>(null) }
    val subject=vm.subjects.find{it.id==subjectId}
    val cards=vm.flashcards.filter{it.subjectId==subject?.id}
    val i=index.coerceIn(0,cards.lastIndex.coerceAtLeast(0))
    val current=cards.getOrNull(i)
    val colors = MaterialTheme.colorScheme
    val goBack: () -> Unit = { when { form -> form=false; revision -> revision=false; subjectId!=null -> { subjectId=null; search="" }; else -> back() } }
    androidx.activity.compose.BackHandler(enabled=form || revision || subjectId!=null){goBack()}
    if(form){AddFlashcardScreen(vm,subject?.id,editing,{form=false}){subjectId=it;index=0;flipped=false;form=false};return}
    Scaffold(containerColor=colors.background, topBar={FlashcardDrawableTopBar(if(subject==null) "Choose Subject" else if(revision) "Revision Session" else "Flashcards",goBack)},
        floatingActionButton={if(subject!=null && !revision) FloatingActionButton(onClick={editing=null;form=true},containerColor=colors.primary,contentColor=colors.onPrimary,shape=CircleShape,modifier=Modifier.size(58.dp)){Icon(painterResource(R.drawable.studee_add), contentDescription = "Add flashcard", modifier = Modifier.size(28.dp))}}){padding->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            if(subject==null){
                if(vm.subjects.isEmpty()) Text("Create a subject first.")
                vm.subjects.forEach { s -> FlashcardSubjectRow(s.code,s.name){subjectId=s.id;search="";index=0;flipped=false} }
            } else if (!revision) {
                FlashcardHeader(subject.code, subject.name, cards.isNotEmpty()) { revision=true;index=0;flipped=false }
                FlashcardDrawableSearch(search,{search=it},"Search flashcards...")
                StudyPreviewCount("All Flashcards","${cards.size} ${if(cards.size==1) "flashcard" else "flashcards"}")
                val visible=cards.filter{it.question.contains(search,true)||it.answer.contains(search,true)}
                if(cards.isEmpty()) FlashcardEmptyState() else if(visible.isEmpty()) Text("No flashcards found")
                visible.forEach{card-> FlashcardListRow(card.question){editing=card;form=true} }
                Spacer(Modifier.height(90.dp))
            } else {
            if(current==null) Text(if(subject==null) "Create a subject first." else "No flashcards yet. Add your first flashcard.") else {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text((i + 1).toString().padStart(2, '0'), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                        Text("/ ${cards.size.toString().padStart(2, '0')}", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = colors.onSurfaceVariant)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(cards.size.coerceAtMost(20)) { segment ->
                            val filled = (segment + 1).toFloat() / cards.size.coerceAtMost(20) <= (i + 1).toFloat() / cards.size
                            Surface(modifier = Modifier.weight(1f).height(6.dp), shape = CircleShape, color = if (filled || segment == 0) colors.primary else colors.primary.copy(alpha = 0.18f)) {}
                        }
                    }
                }
                Card(Modifier.fillMaxWidth().clickable{flipped=!flipped},shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=if(flipped) Color(0xFFDCEEE4) else Color(0xFFE7DFF5),contentColor=Color(0xFF49386E))){Column(Modifier.fillMaxWidth().heightIn(min=210.dp).padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text(if(flipped) "ANSWER" else "QUESTION",fontSize=12.sp);Spacer(Modifier.height(22.dp));Text(if(flipped) current.answer else current.question,fontSize=18.sp,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center);Spacer(Modifier.height(24.dp));Row(verticalAlignment=Alignment.CenterVertically){Icon(painterResource(R.drawable.studee_flip), null, tint=Color(0xFF7563A6), modifier=Modifier.size(14.dp));Spacer(Modifier.width(6.dp));Text("Tap to flip",fontSize=13.sp)}}}
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){OutlinedButton(modifier=Modifier.weight(1f),enabled=i>0,border=BorderStroke(1.dp, colors.outline.copy(alpha=0.45f)),onClick={index=i-1;flipped=false}){Icon(painterResource(R.drawable.studee_left), null, tint=LocalContentColor.current, modifier=Modifier.size(16.dp));Text("Previous")};Button(modifier=Modifier.weight(1f),enabled=i<cards.lastIndex,colors=ButtonDefaults.buttonColors(containerColor=colors.primary,contentColor=colors.onPrimary),onClick={index=i+1;flipped=false}){Text("Next");Icon(painterResource(R.drawable.studee_right), null, tint=LocalContentColor.current, modifier=Modifier.size(16.dp))}}
                OutlinedButton(modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=colors.primary),onClick={index=0;flipped=false}){Icon(painterResource(R.drawable.studee_restart), null, tint=LocalContentColor.current, modifier=Modifier.size(16.dp));Spacer(Modifier.width(6.dp));Text("Restart Revision")}
            }
            }
        }
    }
    deleting?.let{card->AlertDialog(onDismissRequest={deleting=null},title={Text("Delete flashcard?")},text={Text("This flashcard will be permanently removed.")},confirmButton={TextButton(onClick={vm.deleteFlashcard(card);deleting=null;index=0;flipped=false}){Text("Delete")}},dismissButton={TextButton(onClick={deleting=null}){Text("Cancel")}})}
}

@Composable
private fun FlashcardSubjectRow(code: String, name: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.book), null, tint = c.primary, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(code, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                Text(name, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            }
            Icon(painterResource(R.drawable.studee_right), null, tint = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun FlashcardHeader(code: String, name: String, enabled: Boolean, onRevision: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF5946A3))) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Surface(color = Color(0xFF7966BA), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(painterResource(R.drawable.studee_cards), null, tint = Color.White, modifier = Modifier.size(22.dp)) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.heightIn(min = 44.dp), verticalArrangement = Arrangement.Center) {
                    Text(code, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFFE6DDF8))
                    Spacer(Modifier.height(2.dp))
                    Text(name, fontSize = MaterialTheme.typography.titleMedium.fontSize, fontWeight = FontWeight.Medium, color = Color(0xFFE6DDF8))
                }
            }
        }
                Button(onClick = onRevision, enabled = enabled, modifier = Modifier.fillMaxWidth(), shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2EAFB), contentColor = Color(0xFF5946A3), disabledContainerColor = Color(0xFF7966BA), disabledContentColor = Color(0xFFE6DDF8))) {
                    Icon(painterResource(R.drawable.studee_start), contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp)); Text("Start Revision")
                }
        }
    }
}

@Composable
private fun FlashcardEmptyState() {
    val c = MaterialTheme.colorScheme
    val dark = StudeePreferences.darkMode
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (dark) Color(0xFF302838) else Color(0xFFF4EDF9)),
        border = BorderStroke(1.dp, if (dark) Color(0xFF48375E) else Color(0xFFE6DCEF))) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.flashcards_illustration), contentDescription = null, modifier = Modifier.size(width = 155.dp, height = 120.dp))
            Text("Start your first flashcard", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.onSurface, textAlign = TextAlign.Center)
            Text("Create questions and answers to make revision easier.", modifier = Modifier.widthIn(max = 245.dp), textAlign = TextAlign.Center, fontSize = 14.sp, color = c.onSurfaceVariant)
            Text("Tap + to add your first flashcard.", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.primary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun FlashcardListRow(title: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.studee_cards), null, tint = c.primary, modifier = Modifier.size(24.dp))
            Text(title, Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
            Icon(painterResource(R.drawable.studee_right), null, tint = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashcardDrawableTopBar(title: String, back: () -> Unit) {
    val c = MaterialTheme.colorScheme
    CenterAlignedTopAppBar(title = { Text(title, color = c.primary, fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = back) { Icon(painterResource(R.drawable.studee_back), contentDescription = "Back") } },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = c.background))
}

@Composable
private fun FlashcardDrawableSearch(value: String, onChange: (String) -> Unit, hint: String) {
    OutlinedTextField(value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(hint) }, singleLine = true, shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(painterResource(R.drawable.search), contentDescription = null) })
}
