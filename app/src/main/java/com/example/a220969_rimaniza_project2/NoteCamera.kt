
package com.example.a220969_rimaniza_project2

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

@Composable
fun NoteCamera(
    path: String?,
    onPhoto: (String?) -> Unit
) {
    val context = LocalContext.current

    var pending by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var status by remember {
        mutableStateOf("")
    }

    // Camera launcher
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        val file = pending

        if (ok && file != null) {
            onPhoto(file)
        } else {
            file?.let {
                File(it).delete()
            }
        }

        pending = null
    }

    // Image picker launcher
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val folder = File(
                    context.filesDir,
                    "note_photos"
                ).apply {
                    mkdirs()
                }

                val file = File(
                    folder,
                    UUID.randomUUID().toString() + ".jpg"
                )

                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Cannot read image")

                onPhoto(file.absolutePath)
                status = ""

            } catch (e: Exception) {
                status = "Unable to attach image."
            }
        }
    }

    // Attachment options
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Capture photo button
        IconButton(
            onClick = {
                try {
                    val folder = File(
                        context.filesDir,
                        "note_photos"
                    ).apply {
                        mkdirs()
                    }

                    val file = File(
                        folder,
                        UUID.randomUUID().toString() + ".jpg"
                    )

                    file.createNewFile()
                    pending = file.absolutePath

                    val uri = FileProvider.getUriForFile(
                        context,
                        context.packageName + ".fileprovider",
                        file
                    )

                    launcher.launch(uri)
                    status = ""

                } catch (e: Exception) {
                    pending?.let {
                        File(it).delete()
                    }

                    pending = null
                    status = "Camera unavailable."
                }
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.studee_camera),
                contentDescription = "Capture photo",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        // Attach image button
        IconButton(
            onClick = {
                picker.launch("image/*")
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.studee_attach),
                contentDescription = "Attach image",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = if (path == null) {
                "Add attachment"
            } else {
                "1 attachment"
            },
            style = MaterialTheme.typography.bodySmall
        )
    }

    // Error message
    if (status.isNotBlank()) {
        Text(text = status)
    }

    // Attached image preview
    if (path != null) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            NotePhoto(path)

            // Remove attachment button
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                IconButton(
                    onClick = {
                        onPhoto(null)
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.studee_close),
                        contentDescription = "Remove attachment"
                    )
                }
            }
        }
    }
}

// Display attached image
@Composable
fun NotePhoto(path: String?) {
    val bitmap = remember(path) {
        path?.let {
            runCatching {
                BitmapFactory.decodeFile(
                    it,
                    BitmapFactory.Options().apply {
                        inSampleSize = 4
                    }
                )
            }.getOrNull()
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Captured study note",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp)
        )
    }
}
