package com.example.a220969_rimaniza_project2

import androidx.compose.foundation.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.UserProfileChangeRequest
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable fun AuthGate() {
    val auth = remember { FirebaseAuth.getInstance() }
    var uid by remember { mutableStateOf(auth.currentUser?.uid) }
    var authenticating by remember { mutableStateOf(false) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { uid = it.currentUser?.uid }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    val user = uid
    if (user == null || authenticating) LoginScreen(auth) { authenticating = it } else key(user) {
        val owner = remember { object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() } }
        DisposableEffect(owner) { onDispose { owner.viewModelStore.clear(); StudeePreferences.darkMode = false } }
        val context = androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application
        val vm: StudeeViewModel = viewModel(viewModelStoreOwner = owner, factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(context))
        LaunchedEffect(user) { vm.refreshAccountName() }
        StudeeApp(vm) { auth.signOut() }
    }
}

@Composable fun LoginScreen(auth: FirebaseAuth, onAuthenticating: (Boolean) -> Unit = {}) {
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val purple = MaterialTheme.colorScheme.primary
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(status) { if(status.isNotBlank()) { snackbar.showSnackbar(status); status="" } }
    Scaffold(snackbarHost={SnackbarHost(snackbar)}) { inner ->
    Surface(color=MaterialTheme.colorScheme.background, contentColor=MaterialTheme.colorScheme.onBackground, modifier=Modifier.fillMaxSize().padding(inner)) {
        Column(Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal=16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(32.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally) {
                StudeeGraduationIcon(purple, Modifier.size(40.dp))
                Text("Studee", fontSize=28.sp, fontWeight=FontWeight.Bold, color=purple)
                Text(if(register) "Start your learning journey" else "Your study companion", color=Color(0xFF66616C))
            }
            Spacer(Modifier.height(20.dp))
            Text(if(register) "Create account" else "Welcome back!", fontSize=22.sp, fontWeight=FontWeight.SemiBold)
            if(!register) Text("Sign in to continue learning.")
            if(register) ReferenceAuthField(name,{name=it},"Full name","user",false)
            ReferenceAuthField(email,{email=it},"Email address","mail",false)
            Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
            ReferenceAuthField(password,{password=it},"Password","lock",false,true)
            if(register) ReferenceAuthField(confirm,{confirm=it},"Confirm password","lock",false,true)

            }
            Button(modifier=Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=purple,contentColor=MaterialTheme.colorScheme.onPrimary),enabled=!busy,onClick={
                if(!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() || password.length<6 || (register && (name.isBlank() || password!=confirm))) status="Check your name, email and matching passwords (minimum 6 characters)."
                else scope.launch {onAuthenticating(true);busy=true;status="";try {if(register){val result=auth.createUserWithEmailAndPassword(email.trim(),password).await();result.user?.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build())?.await(); auth.currentUser?.reload()?.await()}else auth.signInWithEmailAndPassword(email.trim(),password).await()}catch(e:Exception){status="Authentication failed. Check your details and connection."}finally{busy=false;onAuthenticating(false)}}
            }){if(busy) CircularProgressIndicator(Modifier.size(24.dp),color=Color.White) else Text(if(register) "Register" else "Login")}
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){Text(if(register) "Already have an account?" else "Don't have an account?",fontSize=13.sp);Spacer(Modifier.width(5.dp)); val interaction = remember { MutableInteractionSource() }; val hovered by interaction.collectIsHoveredAsState(); Text(if(register) "Login" else "Register", fontSize=13.sp, color=purple, fontWeight=FontWeight.SemiBold, textDecoration=if(hovered) TextDecoration.Underline else TextDecoration.None, modifier=Modifier.hoverable(interaction).clickable(enabled=!busy){register=!register;status="";password="";confirm=""})}

        }
    }
}
}
@Composable internal fun StudeeGraduationIcon(color: Color, modifier: Modifier = Modifier) {
    Icon(painterResource(R.drawable.studee_graduation), contentDescription = "Studee", tint = color, modifier = modifier)
}

@Composable private fun ReferenceAuthField(value:String, change:(String)->Unit, label:String, symbol:String, stacked:Boolean, secret:Boolean=false) {
    var visible by remember { mutableStateOf(false) }
    val border=Color(0xFFDAD6E2)
    val ink=Color(0xFF211F26)
    Column(Modifier.fillMaxWidth().then(if(stacked) Modifier.border(1.dp,border,RoundedCornerShape(10.dp)).padding(top=10.dp) else Modifier)) {
        if(stacked) Text(label,Modifier.padding(horizontal=12.dp),color=Color(0xFF625E68),fontSize=15.sp)
        OutlinedTextField(value,change,modifier=Modifier.fillMaxWidth(),placeholder={if(!stacked) Text(label,color=Color(0xFF625E68))},leadingIcon={StudeeLineIcon(symbol)},trailingIcon={if(secret) IconButton(onClick={visible=!visible}){StudeeLineIcon(if(visible) "eye" else "eye-off",Color(0xFF625E68))}},singleLine=true,shape=RoundedCornerShape(10.dp),visualTransformation=if(secret&&!visible) PasswordVisualTransformation() else VisualTransformation.None,keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=if(secret) androidx.compose.ui.text.input.KeyboardType.Password else if(symbol=="mail") androidx.compose.ui.text.input.KeyboardType.Email else androidx.compose.ui.text.input.KeyboardType.Text),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=if(stacked) Color.Transparent else MaterialTheme.colorScheme.primary,unfocusedBorderColor=if(stacked) Color.Transparent else border,focusedTextColor=ink,unfocusedTextColor=ink))
    }
}

@Composable
internal fun StudeeLineIcon(name: String, color: Color = Color(0xFF625E68), modifier: Modifier = Modifier.size(20.dp)) {
    val drawable = when (name) {
        "mail" -> R.drawable.studee_mail
        "user" -> R.drawable.studee_user
        "lock" -> R.drawable.studee_lock
        "eye" -> R.drawable.studee_eye
        "eye-off" -> R.drawable.studee_eye_off
        "back" -> R.drawable.studee_back
        "left" -> R.drawable.studee_left
        "right" -> R.drawable.studee_right
        "down" -> R.drawable.studee_down
        "cards" -> R.drawable.studee_cards
        "restart" -> R.drawable.studee_restart
        "flip" -> R.drawable.studee_flip
        else -> R.drawable.studee_graduation
    }
    Icon(painterResource(drawable), contentDescription = when(name) {
        "eye" -> "Hide password"
        "eye-off" -> "Show password"
        "back" -> "Back"
        "cards" -> "Add flashcard"
        else -> null
    }, tint = color, modifier = modifier)
}
@Composable
internal fun StudeeReferenceBar(title:String, back:()->Unit, action:(()->Unit)?=null) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically) {
        IconButton(onClick=back){ StudeeLineIcon("back",MaterialTheme.colorScheme.onSurface) }
        Text(title,Modifier.weight(1f),fontSize=18.sp,fontWeight=FontWeight.Medium)
        if(action!=null) IconButton(onClick=action){ StudeeLineIcon("cards",Color(0xFF7563A6)) }
    }
}
