package com.example.a220969_rimaniza_project2
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import com.google.firebase.firestore.Blob
import java.io.ByteArrayOutputStream
class CommunityRepository {
    private val collection=FirebaseFirestore.getInstance().collection("community_notes")
    suspend fun share(title:String,content:String,subject:String,imagePath:String?=null){val uid=requireNotNull(FirebaseAuth.getInstance().currentUser?.uid);val photo = withContext(Dispatchers.IO) {
        imagePath?.let { path ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1200) sample *= 2
            val bitmap = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: error("Unable to read attachment")
            val bytes = ByteArrayOutputStream().use { stream -> bitmap.compress(Bitmap.CompressFormat.JPEG, 75, stream); stream.toByteArray() }
            bitmap.recycle()
            require(bytes.size <= 700_000) { "Attachment is too large" }
            Blob.fromBytes(bytes)
        }
    }; collection.add(mapOf("title" to title,"content" to content,"subject" to subject,"userId" to uid,"author" to FirebaseAuth.getInstance().currentUser?.displayName.orEmpty(),"photo" to photo,"createdAt" to FieldValue.serverTimestamp())).await()}
    fun observe(callback:(List<CommunityNote>,String)->Unit)=collection.orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING).limit(100).addSnapshotListener{snapshot,error->if(error!=null)callback(emptyList(),"Unable to load community notes: ${error.message}") else callback(snapshot?.documents?.map{CommunityNote(it.getString("title").orEmpty(),it.getString("content").orEmpty(),it.getString("subject").orEmpty(),it.getBlob("photo"),it.getString("author").orEmpty())}.orEmpty(),"")}
}
data class CommunityNote(val title:String,val content:String,val subject:String,val photo:Blob?=null,val author:String="")
@Composable fun CommunityNotesScreen(back:()->Unit){
    val repo=remember{CommunityRepository()};var notes by remember{mutableStateOf<List<CommunityNote>>(emptyList())};var status by remember{mutableStateOf("Loading...")}
    DisposableEffect(repo){val listener=repo.observe{n,s->notes=n;status=s};onDispose{listener.remove()}}
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<CommunityNote?>(null) }
    val colors=MaterialTheme.colorScheme
    androidx.activity.compose.BackHandler(enabled=selected!=null){selected=null}
    Scaffold(containerColor=colors.background,topBar={NotesTopBar(if(selected==null) "Community Notes" else "Note Details",{if(selected!=null) selected=null else back()})}){padding->
        val note=selected
        if(note!=null) Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(46.dp).background(colors.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.account), contentDescription = null, tint = colors.primary, modifier = Modifier.size(26.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Shared by", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Text(note.author.ifBlank { "Unknown author" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            CommunityReadOnlyField("Note Title", note.title)
            CommunityReadOnlyField("Subject", note.subject)
            CommunityReadOnlyField("Note Content", note.content, multiline = true)
            val bitmap = remember(note.photo) { note.photo?.toBytes()?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
            var enlarged by remember(note) { mutableStateOf(false) }
            if (bitmap != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Attachment", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, colors.outline), color = colors.background) {
                        Column(Modifier.fillMaxWidth().clickable { enlarged = true }.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(bitmap.asImageBitmap(), contentDescription = "Shared note attachment", modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                            Text("View full image", color = colors.primary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                if (enlarged) Dialog(onDismissRequest = { enlarged = false }) {
                    Surface(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(bitmap.asImageBitmap(), contentDescription = "Full attachment", modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp), contentScale = ContentScale.Fit)
                            TextButton(onClick = { enlarged = false }) { Text("Close") }
                        }
                    }
                }
            } else if (note.photo != null) Text("Unable to display attachment", color = colors.error)
        } else LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(vertical=14.dp)){
            item { StudyListSearch(query,{query=it},"Search shared notes...") }
            val visible = notes.filter { it.title.contains(query,true) || it.subject.contains(query,true) || it.author.contains(query,true) || it.content.contains(query,true) }
            if(status.isNotBlank() || visible.isEmpty()) item { Text(status.ifBlank { if(notes.isEmpty()) "No shared notes yet." else "No matching notes" }) }
            itemsIndexed(visible) { _, entry -> StudyListCard(entry.title,R.drawable.notes,{selected=entry},entry.author.ifBlank { "Unknown author" }) }
        }
    }
}
@Composable fun ShareNoteButton(title:String,content:String,subject:String,imagePath:String?=null,snackbar:SnackbarHostState=remember { SnackbarHostState() }) {
    val repo=remember{CommunityRepository()}
    val scope=rememberCoroutineScope()
    var busy by remember{mutableStateOf(false)}
    var confirm by remember{mutableStateOf(false)}
    val teal=Color(0xFF397E75)
    OutlinedButton(onClick={confirm=true},enabled=!busy,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,teal),colors=ButtonDefaults.outlinedButtonColors(contentColor=teal)) {
        Icon(painterResource(R.drawable.studee_share),null,modifier=Modifier.size(18.dp));Spacer(Modifier.width(8.dp));Text(if(busy) "Sharing…" else "Share",fontWeight=FontWeight.Bold)
    }
    if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Share this note?")},text={Text("All signed-in students can read this note and its attached image.")},confirmButton={TextButton(onClick={confirm=false;scope.launch{busy=true;val message=try{repo.share(title,content,subject,imagePath);"Note shared successfully"}catch(e:Exception){"Sharing failed: ${e.message}"}finally{busy=false};snackbar.showSnackbar(message)}}){Text("Share")}},dismissButton={TextButton(onClick={confirm=false}){Text("Cancel")}})
}

@Composable
private fun CommunityReadOnlyField(label: String, value: String, multiline: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().then(if (multiline) Modifier.heightIn(min = 160.dp) else Modifier),
        singleLine = false,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge
    )
}
