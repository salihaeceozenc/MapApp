package com.example.mapapp

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.itemsIndexed
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberView
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.rememberUpdatedState
import kotlin.math.roundToInt
// Yeni Figma Renk Paleti
val CreamBg = Color(0xFFF8F6F0)
val SurfaceCardBg = Color(0xFFF0EDE5)
val YeditepeNavy = Color(0xFF2B499B)
val TextDarkBlue = Color(0xFF1E3268)
val MutedText = Color(0xFF8A8A8E)
val LogoutRed = Color(0xFFD32F2F)

data class HukukPlace(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String
)

object CampusMockData {
    // Hukuk Fakültesi iç mekan noktaları (3. kişiyle ortaklaşacak isimler)
    val hukukPlaces = listOf(
        HukukPlace("hukuk_amfi1", "Amfi 1", "Zemin kat", "Amfi Derslik"),
        HukukPlace("hukuk_kantin", "Kantin", "Zemin kat", "Sosyal Alan"),
        HukukPlace("hukuk_kutuphane", "Hukuk Kütüphanesi", "2. kat", "Çalışma Alanı"),
        HukukPlace("hukuk_dekanlik", "Dekanlık", "3. kat", "İdari Birim"),
        HukukPlace("hukuk_wc", "Tuvalet", "1. kat", "Bina")
    )
}

@Composable
fun SearchAndOfflineMapsModule(
    onOpenBuildingDetails: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("yeditepe_prefs", Context.MODE_PRIVATE) }

    // 0: Keşfet, 1: Haritalar, 2: Profil
    var selectedTab by remember { mutableIntStateOf(0) }
    var showOfflineMaps by remember { mutableStateOf(false) }
    var showSettingsSupport by remember { mutableStateOf(false) }

    // Sadece Hukuk Fakültesi indirme durumu (18 MB)
    var isHukukDownloaded by remember { mutableStateOf(prefs.getBoolean("dl_hukuk", true)) }

    val userName = remember { prefs.getString("user_name", "Öğrenci hesabı") ?: "Öğrenci hesabı" }
    val userEmail = remember { prefs.getString("user_email", "ogrenci@std.yeditepe.edu.tr") ?: "ogrenci@std.yeditepe.edu.tr" }

    when {
        showOfflineMaps -> {
            OfflineMapsScreen(
                isHukukDownloaded = isHukukDownloaded,
                onToggleHukuk = {
                    isHukukDownloaded = !isHukukDownloaded
                    prefs.edit().putBoolean("dl_hukuk", isHukukDownloaded).apply()
                },
                onBack = { showOfflineMaps = false }
            )
        }
        showSettingsSupport -> {
            AyarlarVeDestekScreen(
                onBack = { showSettingsSupport = false }
            )
        }
        else -> {
            Scaffold(
                containerColor = CreamBg,
                bottomBar = {
                    NewFigmaBottomNav(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        0 -> KesfetScreen(
                            onOpenProfile = { selectedTab = 2 },
                            onOpenMap = { selectedTab = 1 },
                            onOpenOfflineMaps = { showOfflineMaps = true },
                            onSelectPlace = { place ->
                                onOpenBuildingDetails(place.title)
                                Toast.makeText(context, "${place.title} (${place.subtitle}) seçildi", Toast.LENGTH_SHORT).show()
                            }
                        )
                        1 -> HaritalarScreen(
                            onBack = { selectedTab = 0 },
                            onOpenHukukDetails = { target ->
                                onOpenBuildingDetails(target)
                            }
                        )
                        2 -> ProfilScreen(
                            userName = userName,
                            userEmail = userEmail,
                            onBack = { selectedTab = 0 },
                            onOpenOfflineMaps = { showOfflineMaps = true },
                            onOpenSettingsSupport = { showSettingsSupport = true }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. EKRAN: KEŞFET (yeditepe map. - Bugün nereye?)
// ==========================================
@Composable
fun KesfetScreen(
    onOpenProfile: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onSelectPlace: (HukukPlace) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredPlaces = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else CampusMockData.hukukPlaces.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.subtitle.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "yeditepe map.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText
                )
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(YeditepeNavy)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profil",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(text = "Kampüs seninle.", fontSize = 13.sp, color = MutedText)
            Text(
                text = "Bugün nereye?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = YeditepeNavy
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Fakülte, oda veya yer ara", color = MutedText, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MutedText) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Temizle", tint = MutedText)
                        }
                    } else {
                        Icon(Icons.Default.Mic, contentDescription = "Sesli arama", tint = MutedText)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YeditepeNavy,
                    unfocusedBorderColor = YeditepeNavy.copy(alpha = 0.6f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        if (searchQuery.isNotBlank()) {
            items(filteredPlaces) { place ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable { onSelectPlace(place) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(place.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDarkBlue)
                            Text("Hukuk Fakültesi • ${place.subtitle}", fontSize = 12.sp, color = MutedText)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = YeditepeNavy)
                    }
                }
            }
        } else {
            item {
                // Not: drawable içine hukuk_photo eklediğinde R.drawable.hukuk_photo yapabilirsin
                Image(
                    painter = painterResource(id = R.drawable.gsf_photo),
                    contentDescription = "Hukuk Fakültesi",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Hukuk Fakültesi",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkBlue
                )
                Text(
                    text = "Fakülteni keşfet",
                    fontSize = 12.sp,
                    color = MutedText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onOpenMap,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YeditepeNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Haritayı aç", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Önerilen yerler",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkBlue
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SuggestedPlaceCard(
                        icon = Icons.Outlined.DoorFront,
                        title = "Amfi 1",
                        subtitle = "Zemin kat",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectPlace(CampusMockData.hukukPlaces[0]) }
                    )
                    SuggestedPlaceCard(
                        icon = Icons.Outlined.LocalCafe,
                        title = "Kantin",
                        subtitle = "Zemin kat",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectPlace(CampusMockData.hukukPlaces[1]) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCardBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenOfflineMaps)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, tint = TextDarkBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Çevrimdışı haritalar", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextDarkBlue)
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestedPlaceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardBg,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = TextDarkBlue, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
            Text(subtitle, fontSize = 12.sp, color = MutedText)
        }
    }
}

// ==========================================
// 2. EKRAN: HARİTALAR (3 Aşamalı Akış: Genel -> Hukuk Seçili -> Bina Detayları)
// ==========================================
data class MapBuildingLabel(
    val id: String,
    val title: String,
    val baseOffsetX: Float, // Başlangıç X konumu (dp)
    val baseOffsetY: Float, // Başlangıç Y konumu (dp)
    val isClickable: Boolean = false
)

@Composable
fun HaritalarScreen(
    onBack: () -> Unit,
    onOpenHukukDetails: (String) -> Unit
) {
    val context = LocalContext.current
    var mapStep by remember { mutableIntStateOf(0) }

    // Harita kaydırma (pan) durumu artık burada tutuluyor ki etiketler de beraber kaysın
    var panX by remember { mutableFloatStateOf(0f) }
    var panZ by remember { mutableFloatStateOf(0f) }

    // 1 birim panX/panZ değişiminde etiketlerin ekranda kaç dp kayacağını belirler
    val panToDpScale = 520f

    // İşaretlediğin görsele göre 6 etiketin başlangıç konumları
    val buildingLabels = remember {
        listOf(
            // En soldaki uzun bina
            MapBuildingLabel("bbf", "Bilgisayar ve Bilişim\nFakültesi", -870f, -100f),
            // Rektörlük: yarım daire binanın tam ortasına alındı (daha aşağı)
            MapBuildingLabel("rektorluk", "Rektörlük", -550f, -20f),
            // Mühendislik: Rektörlük'ün altındaki binanın ortasına alındı (daha aşağı)
            MapBuildingLabel("muhendislik", "Mühendislik\nFakültesi", -620f, 230f),
            // Hukuk Fakültesi: sola ve aşağı çekildi
            MapBuildingLabel("hukuk", "Hukuk\nFakültesi", -220f, 85f, isClickable = true),
            // Sosyal alan: Hukuk'un hemen altındaki binanın ortasına alındı
            MapBuildingLabel("sosyal", "Sosyal alan", -170f, 225f),
            // Güzel Sanatlar Fakültesi: aşağı ve hafif sola çekildi
            MapBuildingLabel("gsf", "Güzel Sanatlar\nFakültesi", 190f, 175f)
        )
    }

    if (mapStep == 2) {
        BinaDetaylariScreen(
            onBackToSelectedMap = { mapStep = 0 },
            onOpenFloorPlan = { destination ->
                onOpenHukukDetails(destination)
                Toast.makeText(context, "$destination için Hukuk kat planı açılıyor...", Toast.LENGTH_SHORT).show()
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3E9DF))
    ) {
        // 1. KATMAN: KAYDIRILABİLİR 3D HARİTA
        CampusMap3D(
            panX = panX,
            panZ = panZ,
            onPanChange = { newX, newZ ->
                panX = newX
                panZ = newZ
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. KATMAN: ÜST BAR VE HARİTAYLA BİRLİKTE KAYAN ETİKETLER
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(10f)
        ) {
            // Fakülte ve Alan Etiketleri
            buildingLabels.forEach { item ->
                val dx = (item.baseOffsetX - panX * panToDpScale)
                val dy = (item.baseOffsetY - panZ * panToDpScale)

                MapPinChip(
                    label = item.title,
                    isSelected = item.isClickable,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(dx.dp.roundToPx(), dy.dp.roundToPx()) },
                    onClick = {
                        if (item.isClickable) {
                            mapStep = 2
                        } else {
                            Toast.makeText(context, "Sadece Hukuk Fakültesi aktiftir", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            // Üst Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.95f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = YeditepeNavy
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.95f)
                ) {
                    Text(
                        text = "Kampüs haritası",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = YeditepeNavy,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. AŞAMA EKRANI: HUKUK BİNA DETAYLARI
// ==========================================
@Composable
fun BinaDetaylariScreen(
    onBackToSelectedMap: () -> Unit,
    onOpenFloorPlan: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            // Üst Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToSelectedMap,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceCardBg)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.Black)
                }
                Spacer(modifier = Modifier.width(48.dp))
                Text("Bina detayları", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = YeditepeNavy)
            }

            // Breadcrumb
            Text(
                text = "Kampüs / Hukuk",
                fontSize = 12.sp,
                color = YeditepeNavy,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Büyük Bina Fotoğrafı
            Image(
                painter = painterResource(id = R.drawable.gsf_photo),
                contentDescription = "Hukuk Fakültesi",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Hukuk Fakültesi", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = YeditepeNavy)
            Text("Yeditepe Üniversitesi · 26 Ağustos Yerleşimi", fontSize = 12.sp, color = MutedText)

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Layers, contentDescription = null, tint = YeditepeNavy, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("İç mekân haritası mevcut", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = YeditepeNavy)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bina İçi Kartı (Amfi 1, Hukuk Kantin + Kat planını aç butonu)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Bina İçi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = YeditepeNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Mevcut Hukuk kat planında oda ve yer ara; bina içi yol tariflerini incele.",
                        fontSize = 12.sp,
                        color = MutedText,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Örnek Bina İçi Noktalar
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            modifier = Modifier.clickable { onOpenFloorPlan("Amfi 1") }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.DoorFront, contentDescription = null, tint = YeditepeNavy, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Amfi 1", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDarkBlue)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            modifier = Modifier.clickable { onOpenFloorPlan("Hukuk Kantin") }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.LocalCafe, contentDescription = null, tint = YeditepeNavy, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hukuk Kantin", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDarkBlue)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { onOpenFloorPlan("Hukuk Fakültesi") },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YeditepeNavy),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Kat planını aç", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Kampüs haritasına dön bağlantısı
            Row(
                modifier = Modifier
                    .clickable(onClick = onBackToSelectedMap)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = YeditepeNavy, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kampüs haritasına dön", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = YeditepeNavy)
            }

            Text(
                text = "Kampüs: binalar ve ulaşım · Bina içi: Hukuk kat planı",
                fontSize = 11.sp,
                color = MutedText
            )
        }
    }
}

@Composable
fun MapPinChip(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) YeditepeNavy else Color.White.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.White else YeditepeNavy,
            lineHeight = 13.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun CampusMap3D(
    panX: Float,
    panZ: Float,
    onPanChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val engine = rememberEngine()
    val view = rememberView(engine)
    val modelLoader = rememberModelLoader(engine)

    // pointerInput'un sürekli sıfırlanmasını engellemek için güncel değerleri burada tutuyoruz
    val currentPanX by rememberUpdatedState(panX)
    val currentPanZ by rememberUpdatedState(panZ)
    val currentOnPanChange by rememberUpdatedState(onPanChange)

    val cameraHeight = 2.0f
    val cameraTiltZ = 0.6f

    val cameraNode = rememberCameraNode(engine) {
        position = Position(x = 0.0f, y = cameraHeight, z = cameraTiltZ)
        lookAt(Position(x = 0.0f, y = 0.0f, z = 0.0f))
    }

    LaunchedEffect(panX, panZ) {
        cameraNode.position = Position(x = panX, y = cameraHeight, z = cameraTiltZ + panZ)
        cameraNode.lookAt(Position(x = panX, y = 0.0f, z = panZ))
    }

    Box(
        modifier = modifier
            .zIndex(0f)
            // Unit kullanarak sürükleme işleminin hiç kesilmemesini sağlıyoruz
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val sensitivity = 0.004f // Daha akıcı olması için biraz artırdık
                    val newX = (currentPanX - dragAmount.x * sensitivity).coerceIn(-1.8f, 1.2f)
                    val newZ = (currentPanZ - dragAmount.y * sensitivity).coerceIn(-0.4f, 0.4f)
                    currentOnPanChange(newX, newZ)
                }
            }
    ) {
        Scene(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            view = view,
            modelLoader = modelLoader,
            cameraNode = cameraNode,
            cameraManipulator = null,
            isOpaque = false,
            onViewCreated = {
                // 3D sahnenin Compose etiketlerinin ve butonlarının ARKASINDA kalmasını garantiler
                this.setZOrderMediaOverlay(false)
                this.setZOrderOnTop(false)
            },
            childNodes = rememberNodes {
                val modelInstance = modelLoader.createModelInstance(
                    assetFileLocation = "map.glb"
                )
                add(
                    ModelNode(
                        modelInstance = modelInstance,
                        scaleToUnits = 4.5f
                    ).apply {
                        centerOrigin()
                    }
                )
            }
        )
    }
}
// ==========================================
// 3. EKRAN: PROFİL
// ==========================================
// ==========================================
// 3. EKRAN: PROFİL
// ==========================================
@Composable
fun ProfilScreen(
    userName: String,
    userEmail: String,
    onBack: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onOpenSettingsSupport: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(YeditepeNavy)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White.copy(alpha = 0.8f))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text("Profil", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = YeditepeNavy)
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF2F0F7),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceCardBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = MutedText)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(userName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = YeditepeNavy)
                    Text(userEmail, fontSize = 12.sp, color = MutedText)
                    Text("Yeditepe Üniversitesi", fontSize = 12.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { Toast.makeText(context, "Profil düzenleme yakında", Toast.LENGTH_SHORT).show() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YeditepeNavy),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.fillMaxWidth().height(34.dp)
                    ) {
                        Text("Profili düzenle", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text("Kampüs ve tercihler", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = YeditepeNavy)

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                ProfileListRow(Icons.Outlined.AltRoute, "Rota tercihleri") {
                    Toast.makeText(context, "Rota tercihleri", Toast.LENGTH_SHORT).show()
                }
                HorizontalDivider(color = CreamBg)
                ProfileListRow(Icons.Outlined.Download, "Çevrimdışı haritalar", onClick = onOpenOfflineMaps)
                HorizontalDivider(color = CreamBg)
                ProfileListRow(Icons.Outlined.WbSunny, "Ayarlar ve destek", onClick = onOpenSettingsSupport)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .clickable { Toast.makeText(context, "Çıkış yapıldı", Toast.LENGTH_SHORT).show() }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = LogoutRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Çıkış yap", color = LogoutRed, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        }
    }
}

@Composable
fun ProfileListRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = YeditepeNavy, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 14.sp, color = YeditepeNavy, fontWeight = FontWeight.Medium)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MutedText)
    }
}

// ==========================================
// 4. EKRAN: ÇEVRİMDIŞI HARİTALAR (Sadece Hukuk Fakültesi)
// ==========================================
@Composable
fun OfflineMapsScreen(
    isHukukDownloaded: Boolean,
    onToggleHukuk: () -> Unit,
    onBack: () -> Unit
) {
    val hukukSizeMb = 18
    val usedMb = if (isHukukDownloaded) hukukSizeMb else 0
    val downloadedCount = if (isHukukDownloaded) 1 else 0
    val totalCapacityMb = 1218f

    Surface(
        color = CreamBg,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCardBg)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = MutedText
                    )
                }
                Spacer(modifier = Modifier.width(24.dp))
                Text(
                    text = "Çevrimdışı haritalar",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceCardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$usedMb MB kullanılıyor",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = YeditepeNavy
                        )
                        Text(
                            text = "1,2 GB boş",
                            fontSize = 12.sp,
                            color = MutedText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (usedMb / totalCapacityMb).coerceIn(0.01f, 1f) },
                        color = YeditepeNavy,
                        trackColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "İndirilen haritalar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
                Text(
                    text = "$downloadedCount fakülte",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = YeditepeNavy
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            OfflineFacultyCardItem(
                title = "Hukuk Fakültesi",
                imageRes = R.drawable.gsf_photo,
                isActive = true,
                sizeText = "$hukukSizeMb MB · Güncel",
                isDownloaded = isHukukDownloaded,
                onToggleDownload = onToggleHukuk
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "İndirilen haritalar internet olmadan kullanılabilir.",
                fontSize = 11.sp,
                color = MutedText
            )
        }
    }
}

@Composable
fun OfflineFacultyCardItem(
    title: String,
    imageRes: Int,
    isActive: Boolean,
    sizeText: String,
    isDownloaded: Boolean,
    onToggleDownload: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDFF3E8)
                    ) {
                        Text(
                            text = "Aktif",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E7E34),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Text(
                        text = sizeText,
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onToggleDownload,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDownloaded) Color(0xFFFCE8EC) else YeditepeNavy
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    Text(
                        text = if (isDownloaded) "İndirilenlerden kaldır" else "Çevrimdışı haritayı indir",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDownloaded) Color(0xFFC62828) else Color.White
                    )
                }
            }
        }
    }
}

// ==========================================
// ORTAK ALT NAVİGASYON BARI
// ==========================================
@Composable
fun NewFigmaBottomNav(selectedTab: Int, onSelectTab: (Int) -> Unit) {
    val tabs = listOf(
        Triple(0, "Keşfet", Icons.Outlined.Explore),
        Triple(1, "Haritalar", Icons.Outlined.Map),
        Triple(2, "Profil", Icons.Outlined.Person)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(SurfaceCardBg)
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEach { (index, label, icon) ->
                val isSelected = selectedTab == index
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (isSelected) YeditepeNavy else Color.Transparent)
                        .clickable { onSelectTab(index) }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color.White else MutedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else MutedText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. EKRAN: DİĞER (Ayarlar ve Destek)
// ==========================================

@Composable
fun AyarlarVeDestekScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("yeditepe_prefs", Context.MODE_PRIVATE) }

    var notificationsEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var darkThemeEnabled by remember { mutableStateOf(prefs.getBoolean("dark_theme", false)) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showAboutScreen by remember { mutableStateOf(false) }
    var showTermsScreen by remember { mutableStateOf(false) }
    var reportText by remember { mutableStateOf("") }

    // Hakkında tam sayfa ekranı açıksa onu göster
    if (showAboutScreen) {
        HakkindaScreen(onBack = { showAboutScreen = false })
        return
    }

    // Kullanım koşulları tam sayfa ekranı açıksa onu göster
    if (showTermsScreen) {
        KullanimKosullariScreen(onBack = { showTermsScreen = false })
        return
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Sorun bildir", color = YeditepeNavy, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "Hukuk Fakültesi haritası veya rota ile ilgili karşılaştığınız hatayı kısaca yazın:",
                        fontSize = 13.sp,
                        color = MutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reportText,
                        onValueChange = { reportText = it },
                        placeholder = { Text("Örn: Amfi 1 giriş yönü güncellenmeli", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reportText.isNotBlank()) {
                            Toast.makeText(context, "Bildiriminiz iletildi, teşekkürler!", Toast.LENGTH_SHORT).show()
                            reportText = ""
                            showReportDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = YeditepeNavy)
                ) {
                    Text("Gönder", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("İptal", color = MutedText)
                }
            }
        )
    }

    Surface(
        color = CreamBg,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                // Üst Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceCardBg)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            tint = MutedText
                        )
                    }
                    Spacer(modifier = Modifier.width(64.dp))
                    Text(
                        text = "Diğer",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = YeditepeNavy
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // BÖLÜM 1: Uygulama ayarları
                Text(
                    text = "Uygulama ayarları",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Dil Kartı (Sadece Türkçe)
                SettingsActionCard(
                    icon = Icons.Outlined.Translate,
                    title = "Dil",
                    subtitle = "Türkçe",
                    onClick = {
                        Toast.makeText(context, "Uygulama dili: Türkçe", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bildirimler Switch Kartı
                SettingsSwitchCard(
                    title = "Bildirimler",
                    subtitle = "Harita güncellemelerinden haberdar ol.",
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        notificationsEnabled = it
                        prefs.edit().putBoolean("notif_enabled", it).apply()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Koyu tema Switch Kartı
                SettingsSwitchCard(
                    title = "Koyu tema",
                    subtitle = null,
                    checked = darkThemeEnabled,
                    onCheckedChange = {
                        darkThemeEnabled = it
                        prefs.edit().putBoolean("dark_theme", it).apply()
                        Toast.makeText(context, "Tema tercihi kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // BÖLÜM 2: Yardım ve destek
                Text(
                    text = "Yardım ve destek",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionCard(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    title = "Sorun bildir",
                    subtitle = "Harita veya rota hatasını bize ilet",
                    onClick = { showReportDialog = true }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // BÖLÜM 3: Gizlilik ve uygulama
                Text(
                    text = "Gizlilik ve uygulama",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionCard(
                    icon = Icons.Outlined.VerifiedUser,
                    title = "Gizlilik ve izinler",
                    subtitle = null,
                    onClick = {
                        Toast.makeText(context, "Konum ve sensör izinleri aktif", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionCard(
                    icon = Icons.Outlined.Description,
                    title = "Kullanım koşulları",
                    subtitle = null,
                    onClick = {
                        showTermsScreen = true
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionCard(
                    icon = Icons.Outlined.Info,
                    title = "Hakkında",
                    subtitle = "Kampüs navigasyonu · Sürüm 1.0.0",
                    onClick = { showAboutScreen = true }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Alt Bilgi
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Yeditepe Üniversitesi · Kampüs içi navigasyon",
                        fontSize = 11.sp,
                        color = MutedText
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardBg,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = YeditepeNavy,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = YeditepeNavy
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
fun SettingsSwitchCard(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = YeditepeNavy
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = YeditepeNavy,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MutedText.copy(alpha = 0.45f),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

// ==========================================
// 6. EKRAN: HAKKINDA (Tam Sayfa)
// ==========================================
@Composable
fun HakkindaScreen(
    onBack: () -> Unit
) {
    Surface(
        color = CreamBg,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
        ) {
            // Üst Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCardBg)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = MutedText
                    )
                }
                Spacer(modifier = Modifier.width(64.dp))
                Text(
                    text = "Hakkında",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Üst Bilgi Kartı (Yeditepe Map + Sürüm 1.0.0)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFEEF3FC)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = YeditepeNavy,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Yeditepe Map",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = YeditepeNavy
                            )
                            Text(
                                text = "Yeditepe Üniversitesi kampüsü",
                                fontSize = 12.sp,
                                color = MutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEEF3FC)
                        ) {
                            Text(
                                text = "Sürüm 1.0.0",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = YeditepeNavy,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "İlk sürüm · Örnek bilgiler",
                            fontSize = 12.sp,
                            color = MutedText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Açıklama Metni
            Text(
                text = "Kampüs Navigasyonu; bina, sınıf ve ortak alanları bulmayı, kampüs içinde yol tarifi almayı ve harita sorunlarını bildirmeyi kolaylaştırmak için tasarlanmış bir uygulama deneyimidir.",
                fontSize = 14.sp,
                color = MutedText,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Alt Kart: v1.0.0 · İlk sürüm ve Yenilikler
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "v1.0.0 · İlk sürüm",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = YeditepeNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bu sürüm için örnek yenilikler:",
                        fontSize = 12.sp,
                        color = MutedText
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val bullets = listOf(
                        "Kampüs haritası ve yer bulma akışı",
                        "Rota tercihleri ve yol tarifi deneyimi",
                        "Sorun bildirme ve fotoğraf ekleme akışı"
                    )

                    bullets.forEachIndexed { index, text ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(YeditepeNavy)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = text,
                                fontSize = 13.sp,
                                color = YeditepeNavy,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (index < bullets.lastIndex) {
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. EKRAN: KULLANIM KOŞULLARI (Kaydırılabilir Tam Sayfa)
// ==========================================
@Composable
fun KullanimKosullariScreen(
    onBack: () -> Unit
) {
    val terms = listOf(
        Triple(
            "01",
            "Uygulamanın amacı",
            "Kampüs Navigasyonu, üniversite yerleşkesindeki binaları, sınıfları ve ortak alanları bulmayı kolaylaştırmak için tasarlanmıştır. Harita ve rota bilgileri yardımcı bilgi niteliğindedir."
        ),
        Triple(
            "02",
            "Harita ve rota bilgileri",
            "Bina girişleri, yollar, merdivenler veya asansörler değişebilir. Kampüsteki resmî yönlendirmeler, güvenlik uyarıları ve erişim kısıtlamaları uygulamadaki bilgilerden önceliklidir."
        ),
        Triple(
            "03",
            "Güvenli kullanım",
            "Uygulamayı kullanırken çevrenize dikkat edin. Yetkisiz alanlara girmeyin. Acil bir durumda uygulamadaki rotalar yerine resmî çıkış işaretlerini ve görevlilerin talimatlarını izleyin."
        ),
        Triple(
            "04",
            "Sorun bildirme",
            "Yanlış konum, eksik yer veya hatalı yol tarifi fark ederseniz Sorun Bildir alanını kullanabilirsiniz. Sorunu açıklamanız ve isteğe bağlı bir fotoğraf eklemeniz incelemeyi kolaylaştırabilir."
        ),
        Triple(
            "05",
            "Kullanıcı sorumluluğu",
            "Uygulamayı amacına uygun kullanın. Yanıltıcı bildirimler göndermeyin ve başka kişilere ait özel bilgileri izinsiz paylaşmayın."
        ),
        Triple(
            "06",
            "Güncellemeler ve iletişim",
            "Uygulama özellikleri, haritalar ve bu koşullar zaman zaman güncellenebilir. Görüş ve önerilerinizi uygulama içindeki Sorun Bildir bölümünden paylaşabilirsiniz."
        )
    )

    Surface(
        color = CreamBg,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // SABİT ÜST BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCardBg)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = MutedText
                    )
                }
                Spacer(modifier = Modifier.width(36.dp))
                Text(
                    text = "Kullanım koşulları",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = YeditepeNavy
                )
            }

            // KAYDIRILABİLİR İÇERİK
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "KAMPÜS NAVİGASYONU",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = YeditepeNavy
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Uygulamayı kullanırken\nbilmeniz gerekenler",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = YeditepeNavy,
                        lineHeight = 30.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Bu sayfa, kampüs içi harita ve yol tarifi hizmetinin kullanımına ilişkin temel bilgileri açıklar.",
                        fontSize = 14.sp,
                        color = MutedText,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mavi Bilgi Kutusu
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEEF3FC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Bu metin tasarım amaçlı örnektir",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = YeditepeNavy,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }

                // 01 - 06 Maddeleri
                itemsIndexed(terms) { index, (number, title, body) ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEEF3FC)
                            ) {
                                Text(
                                    text = number,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = YeditepeNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = YeditepeNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = body,
                            fontSize = 13.sp,
                            color = MutedText,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        if (index < terms.lastIndex) {
                            HorizontalDivider(color = MutedText.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(18.dp))
                        }
                    }
                }

                // En Alttaki Not
                item {
                    HorizontalDivider(color = MutedText.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Yayın öncesinde koşulların kurum tarafından gözden geçirilmesi ve onaylanması gerekir.",
                        fontSize = 12.sp,
                        color = MutedText,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}