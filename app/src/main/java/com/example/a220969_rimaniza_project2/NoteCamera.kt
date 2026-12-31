package com.example.a220969_rimaniza_project2
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
@Composable fun NoteCamera(path:String?, onPhoto:(String?)->Unit){
    val context=LocalContext.current
    var pending by rememberSaveable{mutableStateOf<String?>(null)}
    var status by remember{mutableStateOf("")}
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ok->val file=pending; if(ok&&file!=null)onPhoto(file) else file?.let{File(it).delete()};pending=null}
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    IconButton(onClick={try{val folder=File(context.filesDir,"note_photos").apply{mkdirs()};val file=File(folder,UUID.randomUUID().toString()+".jpg");file.createNewFile();pending=file.absolutePath;launcher.launch(FileProvider.getUriForFile(context,context.packageName+".fileprovider",file));status=""}catch(e:Exception){pending?.let{File(it).delete()};pending=null;status="Camera unavailable."}}){Icon(painterResource(R.drawable.studee_camera),"Capture photo",tint=MaterialTheme.colorScheme.primary)}
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null){try{val folder=File(context.filesDir,"note_photos").apply{mkdirs()};val file=File(folder,UUID.randomUUID().toString()+".jpg");context.contentResolver.openInputStream(uri)?.use{input->file.outputStream().use{input.copyTo(it)}} ?: error("Cannot read image");onPhoto(file.absolutePath);status=""}catch(e:Exception){status="Unable to attach image."}}}
    IconButton(onClick={picker.launch("image/*")}){Icon(painterResource(R.drawable.studee_attach),"Attach image",tint=MaterialTheme.colorScheme.primary)}
    Spacer(Modifier.weight(1f));Text(if(path==null) "Add attachment" else "1 attachment",style=MaterialTheme.typography.bodySmall)
    }
    if(status.isNotBlank()) Text(status)
    if(path!=null) Box(Modifier.fillMaxWidth()){NotePhoto(path);Surface(modifier=Modifier.align(Alignment.TopEnd).padding(8.dp),shape=CircleShape,color=MaterialTheme.colorScheme.surface){IconButton(onClick={onPhoto(null)}){Icon(painterResource(R.drawable.studee_close),"Remove attachment")}}}
}
@Composable fun NotePhoto(path:String?){
    val bitmap=remember(path){path?.let{runCatching{BitmapFactory.decodeFile(it,BitmapFactory.Options().apply{inSampleSize=4})}.getOrNull()}}
    if(bitmap!=null)Image(bitmap.asImageBitmap(),contentDescription="Captured study note",modifier=Modifier.fillMaxWidth().heightIn(max=300.dp))
}
