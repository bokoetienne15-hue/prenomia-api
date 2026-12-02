package com.novawall.wallpapers

import android.app.DownloadManager
import android.app.WallpaperManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

private fun highResolutionUrl(url: String, width: Int = 3840): String = url.substringBefore("?") + "?auto=format&fit=max&w=$width&q=100"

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
        setContent {
            // Afficher le logo pendant environ 2 secondes, puis ouvrir directement l'accueil.
            var showLaunchScreen by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                androidx.compose.runtime.withFrameNanos { }
                com.google.android.gms.ads.MobileAds.initialize(this@MainActivity) {}
                kotlinx.coroutines.delay(2_000)
                showLaunchScreen = false
            }
            if (showLaunchScreen) {
                NovaWallLaunchScreen()
            } else {
                NovaWallApp()
            }
        }
    }
}

@Composable
private fun NovaWallLaunchScreen() {
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.novawall_logo),
            contentDescription = "NovaWall",
            modifier = Modifier.size(144.dp)
        )
    }
}

@Composable
private fun WelcomeScreen(onStart: () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(background = Color.Black, surface = Panel, primary = Accent)) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.novawall_logo), null, Modifier.fillMaxWidth(.94f).aspectRatio(1f).graphicsLayer { alpha = .12f })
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

@Composable
private fun NovaWallApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("novawall_user", android.content.Context.MODE_PRIVATE) }
    var selected by remember { mutableStateOf<WallpaperItem?>(null) }
    var category by remember { mutableStateOf("Tous") }
    var search by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Accueil") }
    var premiumInfo by remember { mutableStateOf(false) }
    val favorites = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("favorites", emptySet())?.toList() ?: emptyList())
        }
    }
    val todayKey = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }
    var downloadsToday by remember {
        mutableIntStateOf(if (prefs.getString("download_day", "") == todayKey) prefs.getInt("downloads_today", 0) else 0)
    }
    fun saveFavorites() {
        prefs.edit().putStringSet("favorites", favorites.toSet()).apply()
    }

    val categories = listOf("Tous", "Anime", "Luxe", "Gaming", "Nature", "AMOLED", "Football", "Amour", "Espace")
    val filtered = wallpapers.filter {
        (category == "Tous" || it.category == category) &&
            (it.title.contains(search, true) || it.category.contains(search, true)) &&
            (tab != "Favoris" || favorites.contains(it.imageUrl))
    }

    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Accent)) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            if (selected != null) {
                val current = selected!!
                WallpaperDetail(
                    wallpaper = current,
                    related = wallpapers.filter { it.category == current.category && it.imageUrl != current.imageUrl },
                    isFavorite = favorites.contains(current.imageUrl),
                    onFavorite = {
                        if (favorites.contains(current.imageUrl)) favorites.remove(current.imageUrl)
                        else favorites.add(current.imageUrl)
                        saveFavorites()
                    },
                    onRelated = { selected = it },
                    downloadsToday = downloadsToday,
                    onDownload = {
                        val dayAtTap = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                        if (prefs.getString("download_day", "") != dayAtTap) {
                            downloadsToday = 0
                            prefs.edit().putString("download_day", dayAtTap).putInt("downloads_today", 0).apply()
                        }
                        if (downloadsToday >= 5) {
                            Toast.makeText(context, "Limite gratuite atteinte : 5 téléchargements par jour.", Toast.LENGTH_LONG).show()
                            false
                        } else {
                            val result = runCatching {
                                val fileName = "NovaWall_${current.category}_${System.currentTimeMillis()}.jpg".replace(Regex("[^A-Za-z0-9_.-]"), "_")
                                val request = DownloadManager.Request(Uri.parse(highResolutionUrl(current.imageUrl)))
                                    .setTitle("Téléchargement NovaWall")
                                    .setDescription(current.title)
                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "NovaWall/$fileName")
                                val manager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as DownloadManager
                                manager.enqueue(request)
                            }
                            if (result.isSuccess) {
                                downloadsToday += 1
                                prefs.edit().putString("download_day", dayAtTap).putInt("downloads_today", downloadsToday).apply()
                                Toast.makeText(context, "Téléchargement lancé ($downloadsToday/5).", Toast.LENGTH_SHORT).show()
                                true
                            } else {
                                Toast.makeText(context, "Téléchargement impossible. Réessaie.", Toast.LENGTH_LONG).show()
                                false
                            }
                        }
                    },
                    onBack = { selected = null }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Image(painterResource(R.drawable.novawall_logo), "NovaWall", Modifier.size(44.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("NovaWall", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { tab = "Profil" }) {
                                Icon(Icons.Default.Person, contentDescription = "Profil", tint = Accent, modifier = Modifier.size(28.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = search, onValueChange = { search = it },
                                modifier = Modifier.weight(1.55f).height(52.dp),
                                placeholder = { Text("Rechercher un fond 4K", color = SoftText, fontSize = 11.sp, maxLines = 1) },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = SoftText, modifier = Modifier.size(19.dp)) },
                                singleLine = true, shape = RoundedCornerShape(15.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color(0xFF303340), focusedBorderColor = Accent,
                                    unfocusedContainerColor = Color(0xFF10121B), focusedContainerColor = Color(0xFF10121B),
                                    unfocusedTextColor = Color.White, focusedTextColor = Color.White
                                )
                            )
                            Row(
                                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(14.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF1464D9), Color(0xFF753DE2), Pink)))
                                    .clickable { tab = "Premium" }.padding(horizontal = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFE08A), modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Premium", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp), contentPadding = PaddingValues(end = 3.dp)) {
                            items(categories) { item ->
                                FilterChip(
                                    selected = category == item, onClick = { category = item; tab = "Accueil" },
                                    label = { Text(item, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Accent, selectedLabelColor = Color.White,
                                        containerColor = Panel, labelColor = Color.White
                                    ), border = null
                                )
                            }
                        }
                    }

                    when (tab) {
                        "Premium" -> PremiumPage(onBack = { tab = "Accueil" })
                        "Profil" -> ProfilePage(favoriteCount = favorites.size, onFavorites = { tab = "Favoris" })
                        else -> {
                            if (tab == "Favoris") {
                                Text("Mes favoris", modifier = Modifier.padding(start = 18.dp, top = 8.dp), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            }
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 9.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                items(filtered) { wallpaper ->
                                    Box(
                                        Modifier.fillMaxWidth().height(276.dp).clip(RoundedCornerShape(22.dp))
                                            .clickable { selected = wallpaper }
                                    ) {
                                        AsyncImage(
                                            model = wallpaper.imageUrl, contentDescription = null,
                                            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                                        )
                                        if (wallpaper.premium) {
                                            Column(
                                                Modifier.align(Alignment.TopEnd).padding(7.dp).clip(RoundedCornerShape(11.dp))
                                                    .background(Color(0xCC17131C)).padding(horizontal = 6.dp, vertical = 3.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFD76B), modifier = Modifier.size(16.dp))
                                                Text("Premium", color = Color(0xFFFFD76B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        IconButton(
                                            onClick = { selected = wallpaper },
                                            modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(35.dp)
                                                .background(Color(0x990A0B12), CircleShape)
                                        ) { Icon(Icons.Default.Download, "Voir le fond", tint = Color.White, modifier = Modifier.size(19.dp)) }
                                    }
                                }
                                if (filtered.isEmpty()) {
                                    item {
                                        Text(if (tab == "Favoris") "Aucun favori pour le moment" else "Aucun fond trouvé", color = SoftText)
                                    }
                                }
                            }
                        }
                    }

                    AdMobTestBanner()
                    BottomNavigationBar(tab = tab, onSelect = {
                        tab = it
                        if (it == "Accueil") { category = "Tous"; search = "" }
                    })
                }
            }
        }
    }
}

@Composable
private fun PremiumPage(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text("Choisir une formule", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text("Choisis ton expérience NovaWall", color = SoftText, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        PlanCard(
            title = "Gratuit", price = "0 FCFA",
            features = listOf("Publicités affichées", "5 téléchargements par jour", "Définition de fond illimitée", "Accès aux fonds gratuits"),
            premium = false
        )
        Spacer(Modifier.height(14.dp))
        PlanCard(
            title = "Premium", price = "\$1.99 / mois",
            features = listOf("Aucune publicité", "Téléchargements illimités", "Définition de fonds illimitée", "Accès aux fonds Premium"),
            premium = true
        )
        Spacer(Modifier.height(14.dp))
        Text("1,99 $ par mois. L’activation du paiement sera ajoutée séparément.", color = SoftText, fontSize = 11.sp)
    }
}

@Composable
private fun PlanCard(title: String, price: String, features: List<String>, premium: Boolean) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(if (premium) Brush.horizontalGradient(listOf(Color(0xFF182D62), Color(0xFF39205E))) else Brush.horizontalGradient(listOf(Panel, Panel)))
            .padding(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White, modifier = Modifier.weight(1f))
            if (premium) Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFD76B), modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(price, color = if (premium) Color(0xFFFFD76B) else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        features.forEach { feature ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                Text("✓", color = if (premium) Color(0xFF8BE0B0) else Accent, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(9.dp))
                Text(feature, color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ProfilePage(favoriteCount: Int, onFavorites: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Mon profil", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel).padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.novawall_logo), null, Modifier.size(58.dp))
            Spacer(Modifier.width(13.dp))
            Column {
                Text("Utilisateur NovaWall", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Compte local • Formule Gratuit", color = SoftText, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(13.dp))
        ProfileRow("Mes favoris", "$favoriteCount fond(s) enregistré(s)", onFavorites)
        ProfileRow("Formule actuelle", "Gratuit • Publicités activées", {})
        ProfileRow("Préférences", "Personnalisation et expérience", {})
        ProfileRow("À propos de NovaWall", "Version 1.0.0", {})
        Spacer(Modifier.weight(1f))
        Text("NovaWall • Des fonds d’écran à ton image", color = SoftText, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ProfileRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(15.dp))
            .background(Panel).clickable(onClick = onClick).padding(horizontal = 15.dp, vertical = 13.dp)
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(subtitle, color = SoftText, fontSize = 11.sp)
    }
}

@Composable
private fun AdMobTestBanner() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(50.dp).background(Color(0xFF090B13)),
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
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(28.dp)).background(Color(0xFF111522))
            .padding(vertical = 8.dp),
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
                Modifier.weight(1f).clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onSelect(destination) }.padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = if (tab == destination) Accent else SoftText, modifier = Modifier.size(26.dp))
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
    onRelated: (WallpaperItem) -> Unit,
    downloadsToday: Int,
    onDownload: () -> Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var applying by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Night)) {
        Box(Modifier.fillMaxWidth().height(250.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(highResolutionUrl(wallpaper.imageUrl))
                    .crossfade(true).build(),
                contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit
            )
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).background(Color(0x88000000), CircleShape)) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            IconButton(onClick = onFavorite, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).background(Color(0x88000000), CircleShape)) {
                Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (isFavorite) Pink else Color.White)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (!applying) {
                        applying = true
                        scope.launch {
                            val result = runCatching {
                                withContext(Dispatchers.IO) {
                                    val bitmap = URL(highResolutionUrl(wallpaper.imageUrl)).openStream()
                                        .use { android.graphics.BitmapFactory.decodeStream(it) }
                                    requireNotNull(bitmap) { "Image impossible à charger" }
                                    WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                                }
                            }
                            applying = false
                            Toast.makeText(context, if (result.isSuccess) "Fond d’écran appliqué !" else "Impossible d’appliquer ce fond d’écran.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = !applying,
                modifier = Modifier.weight(1.2f).height(45.dp),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                if (applying) CircularProgressIndicator(Modifier.size(17.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Définir comme fond", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
            }
            OutlinedButton(
                onClick = { onDownload() },
                modifier = Modifier.weight(1f).height(45.dp),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Télécharger $downloadsToday/5", fontSize = 11.sp, maxLines = 1)
            }
        }
        Text(
            "Dans le même style",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 7.dp)
        )
        if (related.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Text("D'autres fonds arrivent bientôt", color = SoftText, modifier = Modifier.padding(18.dp))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(related) { item ->
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(highResolutionUrl(item.imageUrl, 1600)).crossfade(true).build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(15.dp))
                            .clickable { onRelated(item) },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
