package com.novawall.wallpapers

import android.app.Activity
import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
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

private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
private const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

data class WallpaperItem(
    val title: String,
    val category: String,
    val imageUrl: String,
    val premium: Boolean = true
)

private fun highResolutionUrl(url: String, width: Int = 3840): String = url.substringBefore("?") + "?auto=format&fit=max&w=$width&q=100"

private val wallpapers = listOf(
    WallpaperItem("Forêt émeraude", "Nature", "https://images.unsplash.com/photo-1448375240586-882707db888b?w=900&q=90", premium = false),
    WallpaperItem("Supercar nocturne", "Luxe", "https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=900&q=90", premium = true),
    WallpaperItem("Ville futuriste", "Gaming", "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=900&q=90", premium = false),
    WallpaperItem("Voie lactée", "Espace", "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=900&q=90", premium = true),
    WallpaperItem("Lion majestueux", "Nature", "https://images.unsplash.com/photo-1546182990-dffeafbe841d?w=900&q=90", premium = false),
    WallpaperItem("Anime néon", "Anime", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=900&q=90", premium = true),
    WallpaperItem("Océan bleu", "Nature", "https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=900&q=90", premium = false),
    WallpaperItem("Galaxy violet", "AMOLED", "https://images.unsplash.com/photo-1534796636912-3b95b3ab5986?w=900&q=90", premium = true),
    WallpaperItem("Ciel romantique", "Amour", "https://images.unsplash.com/photo-1470252649378-9c29740c9fa8?w=900&q=90", premium = false),
    WallpaperItem("Football", "Football", "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=900&q=90", premium = true)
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.novawall_logo),
                contentDescription = "NovaWall",
                modifier = Modifier.size(144.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "by ETIENNE MELANO",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Cursive,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.1.sp
            )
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
    val favorites = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("favorites", emptySet())?.toList() ?: emptyList())
        }
    }
    val activity = context as? Activity
    var interstitialAd by remember { mutableStateOf<InterstitialAd?>(null) }
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var pendingInterstitial by remember { mutableStateOf(false) }
    var showingInterstitial by remember { mutableStateOf(false) }
    val isPremiumSubscriber = false // À connecter à Google Play Billing plus tard.

    fun loadInterstitial() {
        InterstitialAd.load(context, TEST_INTERSTITIAL_AD_UNIT_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { interstitialAd = null }
            })
    }
    fun loadRewarded() {
        RewardedAd.load(context, TEST_REWARDED_AD_UNIT_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { rewardedAd = null }
            })
    }
    fun requestPremiumAction(action: () -> Unit) {
        if (isPremiumSubscriber) { action(); return }
        val ad = rewardedAd
        if (ad == null || activity == null) {
            Toast.makeText(context, "Vidéo récompensée indisponible. Réessaie dans un instant.", Toast.LENGTH_LONG).show()
            loadRewarded()
            return
        }
        rewardedAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { loadRewarded() }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Toast.makeText(context, "Impossible de lancer la vidéo. Réessaie.", Toast.LENGTH_SHORT).show()
                loadRewarded()
            }
        }
        ad.show(activity) { action() } // Le SDK confirme la récompense avant l'action Premium.
    }
    fun recordFreeWallpaperAction(wallpaper: WallpaperItem) {
        if (isPremiumSubscriber || wallpaper.premium) return
        val seen = prefs.getStringSet("free_wallpaper_actions", emptySet())?.toMutableSet() ?: mutableSetOf()
        seen.add(wallpaper.imageUrl)
        prefs.edit().putStringSet("free_wallpaper_actions", seen).apply()
        if (seen.size >= 3) pendingInterstitial = true
    }
    LaunchedEffect(Unit) {
        loadInterstitial()
        loadRewarded()
    }
    LaunchedEffect(pendingInterstitial, interstitialAd, showingInterstitial) {
        val ad = interstitialAd
        if (pendingInterstitial && ad != null && !showingInterstitial && activity != null) {
            interstitialAd = null
            showingInterstitial = true
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    showingInterstitial = false
                    pendingInterstitial = false
                    prefs.edit().remove("free_wallpaper_actions").apply()
                    loadInterstitial()
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    showingInterstitial = false
                    loadInterstitial()
                }
            }
            ad.show(activity)
        }
    }
    fun saveFavorites() {
        prefs.edit().putStringSet("favorites", favorites.toSet()).apply()
    }
    val categories = listOf("Tous", "Anime", "Luxe", "Gaming", "Nature", "AMOLED", "Football", "Amour", "Espace")
    val homeWallpapers = wallpapers.filter {
        (category == "Tous" || it.category == category) &&
            (it.title.contains(search, true) || it.category.contains(search, true))
    }
    val favoriteWallpapers = wallpapers.filter { favorites.contains(it.imageUrl) }

    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Accent)) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            Column(Modifier.fillMaxSize()) {
                if (selected != null) {
                    val current = selected!!
                    WallpaperDetail(
                        wallpaper = current,
                        related = if (tab == "Favoris") emptyList() else wallpapers.filter {
                            it.category == current.category && it.imageUrl != current.imageUrl
                        },
                        isFavorite = favorites.contains(current.imageUrl),
                        onFavorite = {
                            if (favorites.contains(current.imageUrl)) favorites.remove(current.imageUrl)
                            else favorites.add(current.imageUrl)
                            saveFavorites()
                        },
                        onRelated = { selected = it },
                        onToggleFavorite = {
                            if (favorites.contains(current.imageUrl)) favorites.remove(current.imageUrl)
                            else favorites.add(current.imageUrl)
                            saveFavorites()
                        },
                        onDownload = {
                            val result = runCatching {
                                val fileName = "NovaWall_${current.category}_${System.currentTimeMillis()}.jpg".replace(Regex("[^A-Za-z0-9_.-]"), "_")
                                val request = DownloadManager.Request(Uri.parse(highResolutionUrl(current.imageUrl, 1600)))
                                    .setTitle("Téléchargement NovaWall")
                                    .setDescription(current.title)
                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "NovaWall/$fileName")
                                val manager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as DownloadManager
                                manager.enqueue(request)
                            }
                            if (result.isSuccess) {
                                Toast.makeText(context, "Téléchargement lancé.", Toast.LENGTH_SHORT).show()
                                true
                            } else {
                                Toast.makeText(context, "Téléchargement impossible. Réessaie.", Toast.LENGTH_LONG).show()
                                false
                            }
                        },
                        onFreeAction = { recordFreeWallpaperAction(it) },
                        isPremiumSubscriber = isPremiumSubscriber,
                        onRequestPremiumAction = { action -> requestPremiumAction(action) },
                        onBack = { selected = null }
                    )
                } else {
                    when (tab) {
                        "Accueil" -> {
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
                                        modifier = Modifier.weight(1.55f).height(54.dp),
                                        placeholder = { Text("Rechercher un fond 4K", color = SoftText, fontSize = 11.sp, maxLines = 1) },
                                        leadingIcon = { Icon(Icons.Default.Search, null, tint = SoftText, modifier = Modifier.size(19.dp)) },
                                        singleLine = true, shape = CircleShape,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            unfocusedBorderColor = Color(0xFF303340), focusedBorderColor = Accent,
                                            unfocusedContainerColor = Color(0xFF10121B), focusedContainerColor = Color(0xFF10121B),
                                            unfocusedTextColor = Color.White, focusedTextColor = Color.White
                                        )
                                    )
                                    Row(
                                        Modifier.weight(1f).height(50.dp).clip(CircleShape)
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
                                            selected = category == item, onClick = { category = item },
                                            label = { Text(item, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                            shape = CircleShape,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Accent, selectedLabelColor = Color.White,
                                                containerColor = Panel, labelColor = Color.White
                                            ), border = null
                                        )
                                    }
                                }
                            }
                            WallpaperGrid(
                                items = homeWallpapers,
                                isFavorite = { favorites.contains(it.imageUrl) },
                                onOpen = { selected = it },
                                onToggleFavorite = { item ->
                                    if (favorites.contains(item.imageUrl)) favorites.remove(item.imageUrl)
                                    else favorites.add(item.imageUrl)
                                    saveFavorites()
                                },
                                showFavoriteHeart = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        "Favoris" -> {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                                Text("Mes favoris", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("${favoriteWallpapers.size} fond(s) enregistré(s)", color = SoftText, fontSize = 12.sp)
                            }
                            WallpaperGrid(
                                items = favoriteWallpapers,
                                isFavorite = { true },
                                onOpen = { selected = it },
                                onToggleFavorite = { item ->
                                    if (favorites.contains(item.imageUrl)) favorites.remove(item.imageUrl)
                                    else favorites.add(item.imageUrl)
                                    saveFavorites()
                                },
                                showFavoriteHeart = true,
                                modifier = Modifier.weight(1f),
                                emptyMessage = "Tu n’as pas encore ajouté de favoris"
                            )
                        }
                        "Profil" -> {
                            ProfilePage(
                                favoriteCount = favorites.size,
                                onFavorites = { tab = "Favoris" },
                                onPremium = { tab = "Premium" },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        "Premium" -> {
                            PremiumPage(
                                onUnlock = {
                                    Toast.makeText(context, "Les achats Premium seront bientôt disponibles sur Google Play.", Toast.LENGTH_LONG).show()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (selected == null && tab == "Accueil") AdMobTestBanner()
                BottomNavigationBar(tab = tab, onSelect = {
                    selected = null
                    tab = it
                    if (it == "Accueil") { category = "Tous"; search = "" }
                })
            }
        }
    }
}

@Composable
private fun WallpaperGrid(
    items: List<WallpaperItem>,
    isFavorite: (WallpaperItem) -> Boolean,
    onOpen: (WallpaperItem) -> Unit,
    onToggleFavorite: (WallpaperItem) -> Unit,
    showFavoriteHeart: Boolean,
    modifier: Modifier = Modifier,
    emptyMessage: String = "Aucun fond trouvé"
) {
    if (items.isEmpty()) {
        Box(modifier.fillMaxWidth().padding(30.dp), contentAlignment = Alignment.Center) {
            Text(emptyMessage, color = SoftText)
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 9.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            items(items) { wallpaper ->
                Box(
                    Modifier.fillMaxWidth().height(276.dp).clip(RoundedCornerShape(22.dp))
                        .clickable { onOpen(wallpaper) }
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(wallpaper.imageUrl).crossfade(true).build(),
                        contentDescription = wallpaper.title,
                        modifier = Modifier.fillMaxSize().background(Panel),
                        contentScale = ContentScale.Crop,
                        error = painterResource(R.drawable.novawall_logo),
                        placeholder = painterResource(R.drawable.novawall_logo)
                    )
                    IconButton(
                        onClick = { onToggleFavorite(wallpaper) },
                        modifier = Modifier.align(Alignment.TopEnd).padding(7.dp).size(36.dp)
                            .background(Color(0x990A0B12), CircleShape)
                    ) {
                        Icon(
                            if (isFavorite(wallpaper)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite(wallpaper)) "Retirer des favoris" else "Ajouter aux favoris",
                            tint = if (isFavorite(wallpaper)) Pink else Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    if (wallpaper.premium) {
                        Column(
                            Modifier.align(Alignment.TopStart).padding(7.dp).clip(RoundedCornerShape(11.dp))
                                .background(Color(0xCC17131C)).padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFD76B), modifier = Modifier.size(16.dp))
                            Text("Premium", color = Color(0xFFFFD76B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!showFavoriteHeart) {
                        IconButton(
                            onClick = { onOpen(wallpaper) },
                            modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(35.dp)
                                .background(Color(0x990A0B12), CircleShape)
                        ) { Icon(Icons.Default.Download, "Voir le fond", tint = Color.White, modifier = Modifier.size(19.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumPage(onUnlock: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Choisis ton expérience", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color.White)
        Spacer(Modifier.height(5.dp))
        Text("Compare l’accès gratuit et NovaWall Premium.", color = SoftText, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        // Une seule carte regroupe toute la comparaison et l'unique abonnement.
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1B2851), Color(0xFF211A38), Panel)))
                .padding(17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("COMPARATIF", color = SoftText, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("GRATUIT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("PREMIUM", color = Color(0xFFFFD76B), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            Divider(color = Color.White.copy(alpha = 0.16f), modifier = Modifier.padding(top = 10.dp))
            PremiumCompareRow("Publicités", "Avec pubs", "Sans pubs")
            PremiumCompareRow("Fonds", "Sélection gratuite", "Tous les fonds")
            PremiumCompareRow("Téléchargements", "Fonds gratuits", "Tous les fonds")
            PremiumCompareRow("Définir un fond", "Accès gratuit + vidéo", "Accès direct")
            Spacer(Modifier.height(15.dp))
            Divider(color = Color.White.copy(alpha = 0.16f))
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NovaWall Premium", color = Color(0xFFFFD76B), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Un seul abonnement. Tous les avantages.", color = SoftText, fontSize = 10.sp)
                }
                Text("1,99 $", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("par mois", color = SoftText, fontSize = 11.sp, modifier = Modifier.align(Alignment.End))
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onUnlock,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFE08A))
                Spacer(Modifier.width(8.dp))
                Text("Passer en Premium", fontWeight = FontWeight.Bold)
            }
            Text(
                "Les achats Google Play seront activés dans une prochaine mise à jour.",
                color = SoftText, fontSize = 10.sp,
                modifier = Modifier.padding(top = 9.dp).align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun PremiumCompareRow(label: String, free: String, premium: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(free, color = SoftText, fontSize = 10.sp, modifier = Modifier.weight(1f))
        Text(premium, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
    Divider(color = Color.White.copy(alpha = 0.08f))
}

@Composable
private fun ProfilePage(
    favoriteCount: Int,
    onFavorites: () -> Unit,
    onPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAbout by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text("Mon espace", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text("Ton expérience NovaWall, directement sur cet appareil.", color = SoftText, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF202E59), Color(0xFF34204D))))
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.novawall_logo), "NovaWall", Modifier.size(58.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("NovaWall", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("Profil local • Sans compte", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
            }
            Icon(Icons.Default.Person, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Panel).padding(14.dp)
            ) {
                Icon(Icons.Default.FavoriteBorder, null, tint = Pink, modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(8.dp))
                Text("$favoriteCount", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                Text("Favoris enregistrés", color = SoftText, fontSize = 10.sp)
            }
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Panel).padding(14.dp)
            ) {
                Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFD76B), modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(8.dp))
                Text("Gratuit", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("Formule actuelle", color = SoftText, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("MA BIBLIOTHÈQUE", color = SoftText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        ProfileActionRow(
            icon = Icons.Default.FavoriteBorder,
            title = "Mes favoris",
            subtitle = "Retrouver les fonds que tu as enregistrés",
            onClick = onFavorites
        )
        Spacer(Modifier.height(15.dp))
        Text("NOVA WALL", color = SoftText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        ProfileActionRow(
            icon = Icons.Default.WorkspacePremium,
            title = "Découvrir Premium",
            subtitle = "Tous les fonds, sans publicité • 1,99 $/mois",
            onClick = onPremium
        )
        ProfileActionRow(
            icon = Icons.Default.Share,
            title = "Partager NovaWall",
            subtitle = "Faire découvrir l’application",
            onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Découvre NovaWall, tes fonds d’écran préférés réunis au même endroit !")
                }
                context.startActivity(Intent.createChooser(intent, "Partager NovaWall"))
            }
        )
        ProfileActionRow(
            icon = Icons.Default.Info,
            title = "À propos de NovaWall",
            subtitle = "Version 1.0.0 • Application sans compte",
            onClick = { showAbout = true }
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "NovaWall • Des fonds d’écran à ton image",
            color = SoftText, fontSize = 10.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("À propos de NovaWall") },
            text = { Text("NovaWall te permet de découvrir, enregistrer, télécharger et appliquer des fonds d’écran. Aucun compte n’est nécessaire.\n\nVersion 1.0.0") },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("Fermer") }
            },
            containerColor = Panel,
            titleContentColor = Color.White,
            textContentColor = SoftText
        )
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 7.dp).clip(RoundedCornerShape(16.dp))
            .background(Panel).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(23.dp))
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = SoftText, fontSize = 10.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = SoftText, modifier = Modifier.size(20.dp))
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
    onToggleFavorite: () -> Unit,
    onDownload: () -> Boolean,
    onFreeAction: (WallpaperItem) -> Unit,
    isPremiumSubscriber: Boolean,
    onRequestPremiumAction: (() -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var applying by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Night)) {
        Box(Modifier.fillMaxWidth().height(390.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(highResolutionUrl(wallpaper.imageUrl, 1400))
                    .crossfade(true).build(),
                contentDescription = wallpaper.title, modifier = Modifier.fillMaxSize().background(Panel),
                contentScale = ContentScale.Fit,
                error = painterResource(R.drawable.novawall_logo),
                placeholder = painterResource(R.drawable.novawall_logo)
            )
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).background(Color(0x88000000), CircleShape)) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).background(Color(0x88000000), CircleShape)) {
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
                    val applyWallpaper = {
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
                                if (result.isSuccess && !wallpaper.premium) onFreeAction(wallpaper)
                            }
                        }
                    }
                    if (wallpaper.premium && !isPremiumSubscriber) onRequestPremiumAction(applyWallpaper)
                    else applyWallpaper()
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
                onClick = {
                    val downloadWallpaper = {
                        if (onDownload() && !wallpaper.premium) onFreeAction(wallpaper)
                    }
                    if (wallpaper.premium && !isPremiumSubscriber) onRequestPremiumAction(downloadWallpaper)
                    else downloadWallpaper()
                },
                modifier = Modifier.weight(1f).height(45.dp),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Télécharger", fontSize = 11.sp, maxLines = 1)
            }
        }
        if (related.isNotEmpty()) {
            Text(
                "Dans le même style",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 7.dp)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(related) { item ->
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(highResolutionUrl(item.imageUrl, 1200)).crossfade(true).build(),
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(15.dp))
                            .background(Color.Black).clickable { onRelated(item) },
                        contentScale = ContentScale.Fit,
                        error = painterResource(R.drawable.novawall_logo),
                        placeholder = painterResource(R.drawable.novawall_logo)
                    )
                }
            }
        }
    }
}