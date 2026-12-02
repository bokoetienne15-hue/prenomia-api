package com.novawall.wallpapers

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

private val Night = Color(0xFF080B14)
private val Panel = Color(0xFF121827)
private val Accent = Color(0xFF8B7CFF)
private val SoftText = Color(0xFF9CA8BD)

data class WallpaperItem(
    val title: String,
    val category: String,
    val imageUrl: String
)

private val wallpapers = listOf(
    WallpaperItem("Nébuleuse", "Espace", "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=900&q=90"),
    WallpaperItem("Montagnes bleues", "Nature", "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=900&q=90"),
    WallpaperItem("Ville nocturne", "Ville", "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=900&q=90"),
    WallpaperItem("Océan profond", "Nature", "https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=900&q=90"),
    WallpaperItem("Minimal violet", "Abstrait", "https://images.unsplash.com/photo-1550850492-d5da5c5b8b8a?w=900&q=90"),
    WallpaperItem("Ciel étoilé", "Espace", "https://images.unsplash.com/photo-1475274047050-1d0c0975c63e?w=900&q=90"),
    WallpaperItem("Désert doré", "Nature", "https://images.unsplash.com/photo-1509316785289-025f5b846b35?w=900&q=90"),
    WallpaperItem("Architecture", "Ville", "https://images.unsplash.com/photo-1511818966892-d7d671e672a2?w=900&q=90")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent {
            var showWelcome by remember {
                mutableStateOf(!getSharedPreferences("novawall", MODE_PRIVATE).getBoolean("welcome_seen", false))
            }
            if (showWelcome) {
                WelcomeScreen(onStart = {
                    getSharedPreferences("novawall", MODE_PRIVATE).edit().putBoolean("welcome_seen", true).apply()
                    showWelcome = false
                })
            } else {
                NovaWallApp()
            }
        }
    }
}


@Composable
private fun WelcomeScreen(onStart: () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Color(0xFF030208),
        surface = Color(0xFF12091D),
        primary = Color(0xFF8C38F5),
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xFF080611), Color(0xFF10051C), Color(0xFF030207))
                )
            )
        ) {
            val logoSize = minOf(maxWidth * 0.78f, maxHeight * 0.32f, 310.dp)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x664B35B9), Color(0x33201858), Color.Transparent),
                        radius = maxWidth.value * 1.25f
                    )
                )
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.weight(0.55f))
                Image(
                    painter = painterResource(R.drawable.nova_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(logoSize),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "NovaWall",
                    fontSize = 54.sp,
                    lineHeight = 60.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-1.8).sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.welcome_tagline),
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFF0B9F3),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.weight(0.72f))
                Box(
                    modifier = Modifier.fillMaxWidth().height(72.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF236BFF), Color(0xFF783BFA), Color(0xFFE52CA8))
                            )
                        )
                        .clickable(onClick = onStart),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.welcome_start),
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(Modifier.weight(0.35f))
                Text(
                    text = stringResource(R.string.welcome_signature),
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFE4B4F2),
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NovaWallApp() {
    var selected by remember { mutableStateOf<WallpaperItem?>(null) }
    var category by remember { mutableStateOf("Tout") }
    var search by remember { mutableStateOf("") }
    val categories = listOf("Tout", "Nature", "Espace", "Abstrait", "Ville")
    val filtered = wallpapers.filter {
        (category == "Tout" || it.category == category) &&
            (it.title.contains(search, ignoreCase = true) || it.category.contains(search, ignoreCase = true))
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Night,
            surface = Panel,
            primary = Accent,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            if (selected == null) {
                Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                    Spacer(Modifier.height(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.nova_logo),
                            contentDescription = "Logo officiel NovaWall",
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("NovaWall", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Text("TON ÉCRAN, TON UNIVERS", fontSize = 9.sp, color = SoftText, letterSpacing = 1.5.sp)
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    Text("Trouve ton", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("prochain fond d’écran.", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Accent)
                    Spacer(Modifier.height(8.dp))
                    Text("Des images qui donnent du style à ton téléphone.", color = SoftText, fontSize = 13.sp)
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Rechercher un fond d’écran…", color = SoftText) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Rechercher", tint = SoftText) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Panel,
                            focusedBorderColor = Accent,
                            unfocusedContainerColor = Panel,
                            focusedContainerColor = Panel
                        )
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { item ->
                            FilterChip(
                                selected = category == item,
                                onClick = { category = item },
                                label = { Text(item) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Accent,
                                    selectedLabelColor = Color.White,
                                    containerColor = Panel,
                                    labelColor = SoftText
                                ),
                                border = null
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("À découvrir", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("4K • HD", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered) { wallpaper ->
                            Column(Modifier.clickable { selected = wallpaper }) {
                                AsyncImage(
                                    model = wallpaper.imageUrl,
                                    contentDescription = wallpaper.title,
                                    modifier = Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(18.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(7.dp))
                                Text(wallpaper.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(wallpaper.category, color = SoftText, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                WallpaperDetail(wallpaper = selected!!, onBack = { selected = null })
            }
        }
    }
}

@Composable
private fun WallpaperDetail(wallpaper: WallpaperItem, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var applying by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(wallpaper.imageUrl).crossfade(true).build(),
            contentDescription = wallpaper.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            Modifier.fillMaxWidth().height(220.dp).align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .65f), Color.Transparent)))
        )
        Box(
            Modifier.fillMaxWidth().height(260.dp).align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .85f))))
        )
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 24.dp, start = 12.dp).align(Alignment.TopStart)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(wallpaper.title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Fond d’écran haute qualité", color = Color.White.copy(alpha = .8f))
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    if (!applying) {
                        applying = true
                        scope.launch {
                            val result = runCatching {
                                withContext(Dispatchers.IO) {
                                    val bitmap = URL(wallpaper.imageUrl).openStream().use {
                                        android.graphics.BitmapFactory.decodeStream(it)
                                    }
                                    requireNotNull(bitmap) { "Image impossible à charger" }
                                    WallpaperManager.getInstance(context).setBitmap(
                                        bitmap, null, true, WallpaperManager.FLAG_SYSTEM
                                    )
                                }
                            }
                            applying = false
                            Toast.makeText(
                                context,
                                if (result.isSuccess) "Fond d’écran appliqué !" else "Impossible d’appliquer ce fond d’écran.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                enabled = !applying,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                if (applying) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Application…")
                } else {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Définir comme fond d’écran", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
