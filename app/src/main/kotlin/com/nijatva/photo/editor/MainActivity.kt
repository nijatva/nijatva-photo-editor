package com.nijatva.photo.editor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.nijatva.photo.editor.ui.AboutScreen
import com.nijatva.photo.editor.ui.AmoledBlack
import com.nijatva.photo.editor.ui.EditorScreen
import com.nijatva.photo.editor.ui.HomeScreen
import com.nijatva.photo.editor.ui.NijatvaTheme
import com.nijatva.photo.editor.ui.PhotoBrowserScreen
import com.nijatva.photo.editor.ui.launchPackage

class MainActivity : ComponentActivity() {

    /** The suite's own edit contract, alongside Android's ACTION_EDIT. */
    companion object {
        const val ACTION_EDIT_PHOTO = "in.nijatva.action.EDIT_PHOTO"
    }

    private var incoming by mutableStateOf<Uri?>(null)
    private var editRequest by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incoming = uriFrom(intent)
        editRequest = isEditRequest(intent)
        setContent {
            NijatvaTheme {
                NijatvaApp(
                    initialUri = incoming,
                    onHandBack = { output ->
                        if (editRequest) {
                            setResult(
                                RESULT_OK,
                                Intent().setData(output.uri).putExtra(Intent.EXTRA_STREAM, output.uri)
                            )
                            finish()
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        uriFrom(intent)?.let { incoming = it }
        editRequest = isEditRequest(intent)
    }

    private fun isEditRequest(intent: Intent?): Boolean {
        val action = intent?.action ?: return false
        return action == Intent.ACTION_EDIT || action == ACTION_EDIT_PHOTO
    }

    private fun uriFrom(intent: Intent?): Uri? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_SEND ->
                @Suppress("DEPRECATION") intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            Intent.ACTION_EDIT, Intent.ACTION_VIEW, ACTION_EDIT_PHOTO -> intent.data
            else -> null
        }
    }
}

private enum class Screen { HOME, BROWSER, EDITOR, ABOUT }

@Composable
private fun NijatvaApp(initialUri: Uri?, onHandBack: (com.nijatva.photo.editor.edit.Exporter.Output) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var screen by remember { mutableStateOf(if (initialUri != null) Screen.EDITOR else Screen.HOME) }
    var editUri by remember { mutableStateOf(initialUri) }

    LaunchedEffect(initialUri) {
        if (initialUri != null) {
            editUri = initialUri
            screen = Screen.EDITOR
        }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { picked ->
        if (picked != null) {
            editUri = picked
            screen = Screen.EDITOR
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AmoledBlack)) {
        when (screen) {
            Screen.HOME -> HomeScreen(
                onOpenPhoto = { screen = Screen.BROWSER },
                onSystemPicker = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onOpenApp = { pkg ->
                    if (!launchPackage(context, pkg)) {
                        screen = Screen.BROWSER
                    }
                },
                onAbout = { screen = Screen.ABOUT }
            )

            Screen.BROWSER -> PhotoBrowserScreen(
                onPick = { picked ->
                    editUri = picked
                    screen = Screen.EDITOR
                },
                onBack = { screen = Screen.HOME },
                onSystemPicker = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            Screen.EDITOR -> {
                val current = editUri
                if (current != null) {
                    EditorScreen(
                        uri = current,
                        onBack = { screen = Screen.HOME },
                        onSaved = onHandBack
                    )
                } else {
                    LaunchedEffect(Unit) { screen = Screen.HOME }
                }
            }

            Screen.ABOUT -> AboutScreen(onBack = { screen = Screen.HOME })
        }
    }
}
