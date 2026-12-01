package com.forgix.ai

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.runtime.remember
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
private val Soft = Color(0xFFF4F4F5)
private val Line = Color(0xFFE7E7E9)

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

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.forgix_logo),
                            contentDescription = "FORGIX IA",
                            tint = Ink,
                            modifier = Modifier.size(27.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("FORGIX IA", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { prompt = ""; showAccountDialog = false }) {
                        Text("+", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Light)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(R.drawable.forgix_logo),
                        contentDescription = null,
                        tint = Ink,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = stringResource(R.string.welcome_title),
                        color = Ink,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = stringResource(R.string.welcome_subtitle),
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(Soft, RoundedCornerShape(24.dp))
                            .padding(start = 17.dp, end = 10.dp, top = 15.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        BasicTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            modifier = Modifier.weight(1f).padding(bottom = 10.dp),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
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
                            modifier = Modifier.size(42.dp).background(Ink, CircleShape)
                        ) {
                            Text("↑", color = Color.White, fontSize = 23.sp)
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = "FORGIX IA",
                        color = Muted,
                        fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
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
