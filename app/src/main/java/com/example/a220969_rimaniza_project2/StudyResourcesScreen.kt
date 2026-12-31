package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import java.net.URL

@Composable fun StudyResourcesScreen(back:()->Unit) {
    var query by remember { mutableStateOf("") }
    var books by remember { mutableStateOf<List<Book>>(emptyList()) }
    var selected by remember { mutableStateOf<Book?>(null) }
    var status by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val colors=MaterialTheme.colorScheme
    LaunchedEffect(query) {
        books=emptyList(); status=""; loading=false
        if(query.isNotBlank()) {
            delay(400); loading=true
            try { books=BookRepository().search(query.trim()); if(books.isEmpty()) status="No books found." }
            catch(e:CancellationException){throw e}
            catch(e:Exception){status="Unable to load books. Check your internet connection."}
            finally { loading=false }
        }
    }
    androidx.activity.compose.BackHandler(enabled=selected!=null){selected=null}
    val book=selected
    if(book!=null){ ResourceBookDetails(book){selected=null}; return }
    Scaffold(containerColor=colors.background,topBar={NotesTopBar("Study Resources",back)}){padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=20.dp),contentPadding=PaddingValues(vertical=14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item { StudyListSearch(query,{query=it},"Search books...") }
            if(loading) item { CircularProgressIndicator() }
            if(status.isNotBlank()) item { Text(status) }
            items(books){ entry -> StudyListCard(entry.title.orEmpty().ifBlank { "Untitled" },R.drawable.book,{selected=entry}) }
        }
    }
}

@Composable private fun ResourceBookDetails(book:Book,back:()->Unit){
    val colors=MaterialTheme.colorScheme
    val uriHandler=LocalUriHandler.current
    val key=book.key?.takeIf { it.matches(Regex("/works/OL[0-9]+W")) }
    var description by remember(book) { mutableStateOf("Loading description...") }
    var cover by remember(book) { mutableStateOf<Bitmap?>(null) }
    var linkError by remember { mutableStateOf(false) }
    LaunchedEffect(key){
        description=try {
            val d=key?.let { RetrofitInstance.api.work(it.substringAfterLast('/')).description }
            when { d==null || d.isJsonNull -> "No description available."; d.isJsonPrimitive -> d.asString; d.isJsonObject -> d.asJsonObject.get("value")?.asString ?: "No description available."; else -> "No description available." }
        } catch(e:CancellationException){throw e} catch(e:Exception){"Unable to load description."}
    }
    LaunchedEffect(book.cover_i){
        cover=withContext(Dispatchers.IO){ book.cover_i?.let { id -> runCatching { val connection=URL("https://covers.openlibrary.org/b/id/$id-M.jpg").openConnection(); connection.connectTimeout=8000; connection.readTimeout=8000; connection.getInputStream().use { BitmapFactory.decodeStream(it) } }.getOrNull() } }
    }
    Scaffold(containerColor=colors.background,topBar={NotesTopBar("Book Details",back)}){padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){
            Row(horizontalArrangement=Arrangement.spacedBy(16.dp)){
                val image=cover
                if(image!=null) Image(image.asImageBitmap(),"Book cover",Modifier.width(105.dp).height(150.dp))
                else Surface(shape=RoundedCornerShape(8.dp),color=colors.surfaceVariant,modifier=Modifier.width(105.dp).height(150.dp)){Box(contentAlignment=androidx.compose.ui.Alignment.Center){Icon(painterResource(R.drawable.book),"Cover unavailable",modifier=Modifier.size(40.dp),tint=colors.primary)}}
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Text(book.title.orEmpty(),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
                    Text("Author: ${book.author_name?.joinToString().orEmpty().ifBlank { "Unknown" }}")
                    Text("Source: Open Library")
                }
            }
            Text("Description",fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
            Text(description)
            Button(onClick={if(key!=null) try{uriHandler.openUri("https://openlibrary.org$key")}catch(e:Exception){linkError=true}},enabled=key!=null,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(16.dp)){Icon(painterResource(R.drawable.studee_external_link), contentDescription=null, modifier=Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("View Online")}
            if(linkError) Text("Unable to open browser",color=colors.error)
        }
    }
}
