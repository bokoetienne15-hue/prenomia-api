package com.forgix.ai

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
    var prompt by rememberSaveable { mutableStateOf("") }
    var showAccountDialog by rememberSaveable { mutableStateOf(false) }
    val appPrompt = stringResource(R.string.suggestion_app_prompt)
    val gamePrompt = stringResource(R.string.suggestion_game_prompt)
    val codePrompt = stringResource(R.string.suggestion_code_prompt)
    val fixPrompt = stringResource(R.string.suggestion_fix_prompt)

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.forgix_logo),
                            contentDescription = stringResource(R.string.app_name),
                            tint = Ink,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("FORGIX IA", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = { prompt = ""; showAccountDialog = false },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Text("+", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Light)
                    }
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
                            symbol = "▣",
                            title = stringResource(R.string.suggestion_app),
                            subtitle = stringResource(R.string.suggestion_app_desc),
                            onClick = { prompt = appPrompt }
                        )
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            symbol = "⌘",
                            title = stringResource(R.string.suggestion_game),
                            subtitle = stringResource(R.string.suggestion_game_desc),
                            onClick = { prompt = gamePrompt }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            symbol = "</>",
                            title = stringResource(R.string.suggestion_code),
                            subtitle = stringResource(R.string.suggestion_code_desc),
                            onClick = { prompt = codePrompt }
                        )
                        SuggestionCard(
                            modifier = Modifier.weight(1f),
                            symbol = "⌕",
                            title = stringResource(R.string.suggestion_fix),
                            subtitle = stringResource(R.string.suggestion_fix_desc),
                            onClick = { prompt = fixPrompt }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Soft, RoundedCornerShape(25.dp))
                        .border(1.dp, Line, RoundedCornerShape(25.dp))
                        .padding(start = 17.dp, end = 9.dp, top = 13.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    BasicTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier.weight(1f).padding(top = 8.dp, bottom = 10.dp, end = 8.dp),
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
                        onClick = { if (prompt.isNotBlank()) showAccountDialog = true },
                        modifier = Modifier.size(46.dp).background(Ink, CircleShape)
                    ) {
                        Text("↑", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Medium)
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
    symbol: String,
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
        Text(symbol, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(9.dp))
        Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
    }
}
