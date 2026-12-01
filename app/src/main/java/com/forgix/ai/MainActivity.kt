package com.forgix.ai

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF151515)
private val Muted = Color(0xFF777777)
private val Canvas = Color(0xFFFFFFFF)
private val Soft = Color(0xFFF5F5F6)
private val Line = Color(0xFFE9E9EB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { ForgixApp() }
    }
}

@Composable
private fun ForgixApp() {
    val context = LocalContext.current
    var prompt by rememberSaveable { mutableStateOf("") }
    var showAccountDialog by rememberSaveable { mutableStateOf(false) }
    var selectedFileName by rememberSaveable { mutableStateOf<String?>(null) }

    val appPrompt = stringResource(R.string.suggestion_app_prompt)
    val gamePrompt = stringResource(R.string.suggestion_game_prompt)
    val codePrompt = stringResource(R.string.suggestion_code_prompt)
    val fixPrompt = stringResource(R.string.suggestion_fix_prompt)

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            selectedFileName = it.lastPathSegment?.substringAfterLast('/') ?: context.getString(R.string.file_selected)
            // Keep read access to the selected document for a future upload flow.
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                prompt = if (prompt.isBlank()) spoken else "$prompt $spoken"
            }
        }
    }

    fun startSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.speech_prompt))
        }
        runCatching { speechLauncher.launch(intent) }
    }

    val microphonePermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeechRecognition()
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("FORGIX IA", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 18.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier.size(70.dp).background(Ink, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.forgix_logo),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(43.dp)
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = stringResource(R.string.welcome_title),
                        color = Ink,
                        fontSize = 25.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = stringResource(R.string.welcome_subtitle),
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        modifier = Modifier.fillMaxWidth(0.94f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(30.dp))
                    Text(
                        text = stringResource(R.string.suggestions_heading),
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Apps,
                            title = stringResource(R.string.suggestion_app),
                            subtitle = stringResource(R.string.suggestion_app_desc),
                            onClick = { prompt = appPrompt }
                        )
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.SportsEsports,
                            title = stringResource(R.string.suggestion_game),
                            subtitle = stringResource(R.string.suggestion_game_desc),
                            onClick = { prompt = gamePrompt }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Code,
                            title = stringResource(R.string.suggestion_code),
                            subtitle = stringResource(R.string.suggestion_code_desc),
                            onClick = { prompt = codePrompt }
                        )
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Build,
                            title = stringResource(R.string.suggestion_fix),
                            subtitle = stringResource(R.string.suggestion_fix_desc),
                            onClick = { prompt = fixPrompt }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (selectedFileName != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Muted, modifier = Modifier.size(16.dp))
                        Text(
                            text = selectedFileName ?: "",
                            color = Muted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { selectedFileName = null }) {
                            Text(stringResource(R.string.remove_file), color = Muted)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Soft, RoundedCornerShape(25.dp))
                        .border(1.dp, Line, RoundedCornerShape(25.dp))
                        .padding(start = 7.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    IconButton(
                        onClick = { filePicker.launch(arrayOf("*/*")) },
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_file), tint = Ink, modifier = Modifier.size(25.dp))
                    }
                    BasicTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier.weight(1f).padding(top = 10.dp, bottom = 10.dp, start = 5.dp, end = 5.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, lineHeight = 22.sp),
                        minLines = 1,
                        maxLines = 5,
                        decorationBox = { inner ->
                            Box {
                                if (prompt.isEmpty()) {
                                    Text(stringResource(R.string.message_hint), color = Muted, fontSize = 14.sp)
                                }
                                inner()
                            }
                        }
                    )
                    IconButton(
                        onClick = {
                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                startSpeechRecognition()
                            } else {
                                microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = stringResource(R.string.voice_input), tint = Ink, modifier = Modifier.size(23.dp))
                    }
                    Spacer(Modifier.width(3.dp))
                    IconButton(
                        onClick = { if (prompt.isNotBlank()) showAccountDialog = true },
                        modifier = Modifier.size(46.dp).background(Ink, CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.send_message), tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text(stringResource(R.string.sign_in_title)) },
            text = { Text(stringResource(R.string.sign_in_message)) },
            confirmButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text(stringResource(R.string.continue_label), color = Ink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text(stringResource(R.string.later), color = Muted)
                }
            },
            containerColor = Canvas
        )
    }
}

@Composable
private fun SuggestionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(17.dp))
            .border(1.dp, Line, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(9.dp))
        Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
    }
}
