package com.novawall.wallpapers

import android.app.WallpaperManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

private val Night = Color(0xFF05060D)
private val Panel = Color(0xFF151722)
private val Accent = Color(0xFF8877FF)
private val SoftText = Color(0xFF9CA3B5)
private val Pink = Color(0xFFE34BD0)

data class WallpaperItem(
    val title: String,
    val category: String,
    val imageUrl: String,
    val premium: Boolean = true
)

private val wallpapers = listOf(
    WallpaperItem("Forêt émeraude", "Nature", "https://images.unsplash.com/photo-1448375240586-882707db888b?w=900&q=90"),
    WallpaperItem("Supercar nocturne", "Luxe", "https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=900&q=90"),
    WallpaperItem("Ville futuriste", "Gaming", "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=900&q=90"),
    WallpaperItem("Voie lactée", "Espace", "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=900&q=90"),
    WallpaperItem("Lion majestueux", "Nature", "https://images.unsplash.com/photo-1546182990-dffeafbe841d?w=900&q=90"),
    WallpaperItem("Anime néon", "Anime", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=900&q=90"),
    WallpaperItem("Océan bleu", "Nature", "https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=900&q=90"),
    WallpaperItem("Galaxy violet", "AMOLED", "https://images.unsplash.com/photo-1534796636912-3b95b3ab5986?w=900&q=90"),
    WallpaperItem("Ciel romantique", "Amour", "https://images.unsplash.com/photo-1470252649378-9c29740c9fa8?w=900&q=90"),
    WallpaperItem("Football", "Football", "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=900&q=90")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        com.google.android.gms.ads.MobileAds.initialize(this) {}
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
    MaterialTheme(colorScheme = darkColorScheme(background = Color.Black, surface = Panel, primary = Accent)) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.novawall_logo),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(.94f).aspectRatio(1f).graphicsLayerAlpha(.12f)
            )
            Column(
                Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(painterResource(R.drawable.novawall_logo), "NovaWall", Modifier.size(118.dp))
                Spacer(Modifier.height(20.dp))
                Text("NovaWall", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(10.dp))
                Text(androidx.compose.ui.res.stringResource(R.string.welcome_tagline), color = Color.White.copy(.78f), fontSize = 15.sp)
                Spacer(Modifier.height(76.dp))
                Box(
                    Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF236BFF), Color(0xFF783BFA), Color(0xFFE52CA8))))
                        .clickable(onClick = onStart),
                    contentAlignment = Alignment.Center
                ) { Text(androidx.compose.ui.res.stringResource(R.string.welcome_start), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                Spacer(Modifier.height(22.dp))
                Text(androidx.compose.ui.res.stringResource(R.string.welcome_signature), color = SoftText, fontSize = 10.sp, letterSpacing = 2.sp)
            }
        }
    }
}

private fun Modifier.graphicsLayerAlpha(alpha: Float) = this.then(
    Modifier.graphicsLayer { this.alpha = alpha }
)

@Composable
private fun NovaWallApp() {
    var selected by remember { mutableStateOf<WallpaperItem?>(null) }
    var category by remember { mutableStateOf("Tous") }
    var search by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Accueil") }
    var premiumInfo by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val categories = listOf("Tous", "Anime", "Luxe", "Gaming", "Nature", "AMOLED", "Football", "Amour", "Espace")
    val favorites = remember { mutableStateListOf<String>() }
    val filtered = wallpapers.filter {
        (category == "Tous" || it.category == category) &&
            (it.title.contains(search, true) || it.category.contains(search, true)) &&
            (tab != "Favoris" || favorites.contains(it.imageUrl))
    }

    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Accent)) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            if (selected != null) {
                WallpaperDetail(
                    wallpaper = selected!!,
                    related = wallpapers.filter { it.category == selected!!.category && it.imageUrl != selected!!.imageUrl },
                    isFavorite = favorites.contains(selected!!.imageUrl),
                    onFavorite = {
                        if (favorites.contains(selected!!.imageUrl)) favorites.remove(selected!!.imageUrl)
                        else favorites.add(selected!!.imageUrl)
                    },
                    onBack = { selected = null }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Image(painterResource(R.drawable.novawall_logo), "NovaWall", Modifier.size(48.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("NovaWall", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { tab = "Profil" }) {
                                Icon(Icons.Default.Person, contentDescription = "Profil", tint = Accent, modifier = Modifier.size(29.dp))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth().height(54.dp),
                            placeholder = { Text("Rechercher un fond d’écran 4K", color = SoftText) },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = SoftText) }, singleLine = true,
                            shape = RoundedCornerShape(15.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color(0xFF303340), focusedBorderColor = Accent,
                                unfocusedContainerColor = Color(0xFF10121B), focusedContainerColor = Color(0xFF10121B)
                            )
                        )
                        Spacer(Modifier.height(14.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 4.dp)) {
                            items(categories.size) { index ->
                                val item = categories[index]
                                FilterChip(
                                    selected = category == item, onClick = { category = item; tab = "Accueil" },
                                    label = { Text(item, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Accent, selectedLabelColor = Color.White,
                                        containerColor = Panel, labelColor = Color.White
                                    ), border = null
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF1464D9), Color(0xFF753DE2), Pink)))
                                .clickable { premiumInfo = true }.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👑", fontSize = 22.sp)
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Passe en Premium", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Sans pubs • Téléchargements illimités", fontSize = 10.sp, color = Color.White.copy(.9f))
                            }
                            Text("Premium", modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp), color = Color(0xFF292238), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    if (tab == "Profil" || tab == "Premium") {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(if (tab == "Premium") Icons.Default.WorkspacePremium else Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(54.dp))
                                Text(if (tab == "Premium") "NovaWall Premium" else "Profil", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text(if (tab == "Premium") "Bientôt disponible" else "Ton espace personnel arrive bientôt", color = SoftText)
                            }
                        }
                    } else {
                        if (tab == "Favoris") {
                            Text("Favoris", modifier = Modifier.padding(start = 20.dp, top = 10.dp), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(filtered) { wallpaper ->
                                Box(
                                    Modifier.fillMaxWidth().height(248.dp).clip(RoundedCornerShape(23.dp))
                                        .clickable { selected = wallpaper }
                                ) {
                                    AsyncImage(
                                        model = wallpaper.imageUrl, contentDescription = null,
                                        modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                                    )
                                    if (wallpaper.premium) {
                                        Column(
                                            Modifier.align(Alignment.TopEnd).padding(8.dp).clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xCC17131C)).padding(horizontal = 7.dp, vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFD76B), modifier = Modifier.size(17.dp))
                                            Text("Premium", color = Color(0xFFFFD76B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    IconButton(
                                        onClick = { selected = wallpaper },
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp).size(40.dp)
                                            .background(Color(0x990A0B12), CircleShape)
                                    ) { Icon(Icons.Default.Download, "Voir le fond", tint = Color.White) }
                                }
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    Text(if (tab == "Favoris") "Aucun favori pour le moment" else "Aucun fond trouvé", color = SoftText)
                                }
                            }
                        }
                    }

                    AdMobTestBanner()
                    BottomNavigationBar(tab = tab, onSelect = {
                        tab = it
                        if (it != "Accueil") { category = "Tous"; search = "" }
                    })
                }
            }
        }
    }
    if (premiumInfo) {
        AlertDialog(
            onDismissRequest = { premiumInfo = false },
            title = { Text("NovaWall Premium") },
            text = { Text("L’espace Premium sera bientôt disponible.") },
            confirmButton = { TextButton(onClick = { premiumInfo = false }) { Text("OK") } },
            containerColor = Panel, titleContentColor = Color.White, textContentColor = SoftText
        )
    }
}

@Composable
private fun AdMobTestBanner() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(58.dp).background(Color(0xFF090B13)),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = "ca-app-pub-3940256099942544/9214589741"
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

@Composable
private fun BottomNavigationBar(tab: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(28.dp)).background(Color(0xFF111522))
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val items = listOf(
            Triple("Accueil", Icons.Default.Home, "Accueil"),
            Triple("Favoris", Icons.Default.FavoriteBorder, "Favoris"),
            Triple("Premium", Icons.Default.WorkspacePremium, "Premium"),
            Triple("Profil", Icons.Default.Person, "Profil")
        )
        items.forEach { (label, icon, destination) ->
            Column(
                Modifier.weight(1f).clickable { onSelect(destination) }.padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = if (tab == destination) Accent else SoftText, modifier = Modifier.size(27.dp))
                Text(label, fontSize = 11.sp, color = if (tab == destination) Accent else SoftText, fontWeight = if (tab == destination) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun WallpaperDetail(
    wallpaper: WallpaperItem,
    related: List<WallpaperItem>,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var applying by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Night)) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(wallpaper.imageUrl).crossfade(true).build(),
                contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).background(Color(0x88000000), CircleShape)) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            IconButton(onClick = onFavorite, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).background(Color(0x88000000), CircleShape)) {
                Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (isFavorite) Pink else Color.White)
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text("Dans le même style", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(9.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(related) { item ->
                    AsyncImage(
                        model = item.imageUrl, contentDescription = null,
                        modifier = Modifier.size(width = 88.dp, height = 104.dp).clip(RoundedCornerShape(13.dp)).clickable {
                            Toast.makeText(context, "Ouvre cette image depuis l’accueil pour la prévisualiser.", Toast.LENGTH_SHORT).show()
                        }, contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    if (!applying) {
                        applying = true
                        scope.launch {
                            val result = runCatching {
                                withContext(Dispatchers.IO) {
                                    val bitmap = URL(wallpaper.imageUrl).openStream().use { android.graphics.BitmapFactory.decodeStream(it) }
                                    requireNotNull(bitmap) { "Image impossible à charger" }
                                    WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                                }
                            }
                            applying = false
                            Toast.makeText(context, if (result.isSuccess) "Fond d’écran appliqué !" else "Impossible d’appliquer ce fond d’écran.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = !applying, modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                if (applying) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Définir comme fond d’écran", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
