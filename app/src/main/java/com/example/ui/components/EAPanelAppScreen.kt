package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.AimTrainerScore
import com.example.data.database.DpiPreset
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

// Beautiful color palette tailored for EAPanel - Dark Metallic, Vivid Red/Orange and neon cyan details
val MetallicGrey = Color(0xFF1E2124)
val CarbonDark = Color(0xFF121417)
val FireRed = Color(0xFFFF3E3E)
val FireOrange = Color(0xFFFF7E3E)
val LightBlue = Color(0xFF00E5FF)
val CardBackground = Color(0xFF1B1D21)

@Composable
fun EAPanelAppScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Optimizer, 1: Aim Trainer, 2: Database / History
    
    val calculatedPreset by viewModel.calculatedPreset.collectAsState()
    val allPresets by viewModel.allPresets.collectAsState()
    val allScores by viewModel.allScores.collectAsState()
    val highScore by viewModel.highScore.collectAsState()

    Scaffold(
        modifier = Modifier,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarbonDark)
                    .statusBarsPadding()
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with custom title logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "Panel Logo",
                        tint = FireRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EA PANEL",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = Color.White
                        )
                    )
                }
                Text(
                    text = "Professional Gaming & Sensitivity Optimizer Tool",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Tab Headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MetallicGrey)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TabItem(
                        title = "SEN SİSTEMLERİ",
                        icon = Icons.Default.Settings,
                        isSelected = selectedTab == 0,
                        modifier = Modifier.weight(1f).testTag("tab_optimizer"),
                        onClick = { selectedTab = 0 }
                    )
                    TabItem(
                        title = "EĞİTİM MODU",
                        icon = Icons.Default.Star,
                        isSelected = selectedTab == 1,
                        modifier = Modifier.weight(1f).testTag("tab_aim_trainer"),
                        onClick = { selectedTab = 1 }
                    )
                    TabItem(
                        title = "GEÇMİŞİM",
                        icon = Icons.Default.List,
                        isSelected = selectedTab == 2,
                        modifier = Modifier.weight(1f).testTag("tab_history"),
                        onClick = { selectedTab = 2 }
                    )
                }
            }
        },
        containerColor = CarbonDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> OptimizerTab(viewModel, calculatedPreset)
                1 -> AimTrainerTab(viewModel, highScore)
                2 -> HistoryTab(viewModel, allPresets, allScores)
            }
        }
    }
}

@Composable
fun TabItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) FireRed else Color.Transparent,
        label = "tab_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.LightGray,
        label = "tab_color"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun OptimizerTab(viewModel: MainViewModel, calculatedPreset: DpiPreset?) {
    val deviceModel by viewModel.deviceModel.collectAsState()
    val selectedTier by viewModel.selectedTier.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var isSubscribed by remember { mutableStateOf(false) }
    var clickedSubscribe by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CarbonDark)
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Cihaza Göre Ayarlama Modülü",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gelişmiş algoritmamızla, telefonunuzun ekran özelliklerine, donanımsal yapısına ve seçtiğiniz oyun moduna uygun DPI ile hassasiyet (Sens) ayarını hesaplayın.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            // Input UI
            Text(
                text = "Cihaz Markası / Modeli",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = deviceModel,
                onValueChange = { viewModel.setDeviceModel(it) },
                placeholder = { Text("Örn: Xiaomi Redmi Note 12, iPhone 14", color = Color.Gray) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_device_model"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FireRed,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedContainerColor = MetallicGrey,
                    unfocusedContainerColor = MetallicGrey
                )
            )

            // Tier Selector
            Text(
                text = "Hassasiyet Seviyesi",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                val tiers = listOf(
                    Triple("LOW_END", "Düşük DPI", "Rahat Kontrol"),
                    Triple("BALANCED", "Önerilen", "Sniper & Tekli"),
                    Triple("PRO_VIP", "VIP DPI", "Tek Tık Kafa")
                )

                tiers.forEach { (tier, name, sub) ->
                    val isSelected = selectedTier == tier
                    val borderAccent = if (isSelected) FireRed else Color.Transparent
                    val bgAccent = if (isSelected) FireRed.copy(alpha = 0.15f) else CardBackground

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tier_$tier")
                            .clickable { viewModel.setSelectedTier(tier) },
                        colors = CardDefaults.cardColors(containerColor = bgAccent),
                        shape = RoundedCornerShape(8.dp),
                        border = if (isSelected) BorderStroke(1.5.dp, FireRed) else BorderStroke(1.dp, Color.DarkGray)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) FireRed else Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = sub,
                                fontSize = 9.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Calculate Button
            Button(
                onClick = {
                    viewModel.calculateSensitivity()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("button_calculate"),
                colors = ButtonDefaults.buttonColors(containerColor = FireRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Sens Hesapla")
                Spacer(modifier = Modifier.width(8.dp))
                Text("OPTIMIZE ET VE HESAPLA", fontWeight = FontWeight.Bold)
            }

            // Calculations Display with animation & subscription wall
            AnimatedVisibility(
                visible = calculatedPreset != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (calculatedPreset != null) {
                    if (!isSubscribed) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, FireRed.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .background(MetallicGrey)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = FireRed,
                                modifier = Modifier.size(54.dp)
                            )
                            
                            Text(
                                text = "HASSASİYET KİLİTLİ! 🔒",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Seçtiğiniz cihaza özel yeni 200'lük güncelleme hasasiyet ve DPI ayarlarını görebilmek için öncelikle kurucunun YouTube kanalına abone olmanız zorunludur.",
                                fontSize = 12.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Button(
                                onClick = {
                                    clickedSubscribe = true
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@ffea57.e?si=E3TsyQwaNGUgL57r"))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("subscribe_youtube_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = FireRed),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "YouTube Channel", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("YOUTUBE KANALINA GİT (ABONE OL)", fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            Button(
                                onClick = {
                                    if (clickedSubscribe) {
                                        isSubscribed = true
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Harika! Tüm kilitler başarıyla açıldı.")
                                        }
                                    } else {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Lütfen öncelikle YouTube kanalına gidip abone olun!")
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_subscription_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (clickedSubscribe) Color(0xFF2E7D32) else Color.DarkGray
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Verify",
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ABONE OLDUM, GÖRÜNTÜLE", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, FireOrange.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .background(MetallicGrey)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "ÖZEL HASSASİYET PANELİ",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FireOrange
                                    )
                                    Text(
                                        text = "Cihaz: ${calculatedPreset.deviceName}",
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        viewModel.saveCurrentPreset()
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Kontrol Ayarı Kaydedildi!")
                                        }
                                    },
                                    modifier = Modifier.testTag("button_save_preset")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Kaydet", tint = LightBlue)
                                }
                            }

                            Divider(color = Color.DarkGray)

                            // DPI & Button size
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SensitivityDisplayItem(
                                    label = "Ekran DPI",
                                    value = calculatedPreset.dpi.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                SensitivityDisplayItem(
                                    label = "Ateş Butonu",
                                    value = "%${calculatedPreset.fireButtonSize}",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Specific sens parameters
                            SensitivityProgressBar(label = "Genel (General)", value = calculatedPreset.general)
                            SensitivityProgressBar(label = "Kırmızı Nokta (Red Dot)", value = calculatedPreset.redDot)
                            SensitivityProgressBar(label = "2X Dürbün", value = calculatedPreset.scope2x)
                            SensitivityProgressBar(label = "4X Dürbün", value = calculatedPreset.scope4x)
                            SensitivityProgressBar(label = "AWM (Sniper)", value = calculatedPreset.sniper)
                            SensitivityProgressBar(label = "Serbest Bakış", value = calculatedPreset.freeLook)

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "💡 Önemli: Ayarları uyguladıktan sonra telefonunuzun ekran yenileme hızını (Hz) 120Hz'e çıkarmak kaydırma duyarlılığını optimize edecektir.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
        
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun SensitivityDisplayItem(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CarbonDark),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LightBlue)
        }
    }
}

@Composable
fun SensitivityProgressBar(label: String, value: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 12.sp, color = Color.White)
            Text(text = value.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FireOrange)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { value / 200f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = FireRed,
            trackColor = Color.DarkGray
        )
    }
}

@Composable
fun AimTrainerTab(viewModel: MainViewModel, highScorePreset: AimTrainerScore?) {
    var isPlaying by remember { mutableStateOf(false) }
    var gameMode by remember { mutableStateOf("DRAG_HEADSHOT") } // SPEED_TAP or DRAG_HEADSHOT
    var score by remember { mutableStateOf(0) }
    var hits by remember { mutableStateOf(0) }
    var headshots by remember { mutableStateOf(0) }
    var targetCount by remember { mutableStateOf(0) }
    var timeLeftMs by remember { mutableStateOf(15000L) } // 15 seconds game

    // Target position states relative (0f to 1f)
    var targetX by remember { mutableStateOf(0.5f) }
    var targetY by remember { mutableStateOf(0.5f) }
    var isTargetHeadshotActive by remember { mutableStateOf(false) }

    // Floating UI hits indicator message for responsive shooter feel!
    var feedbackMessage by remember { mutableStateOf("") }
    var feedbackColor by remember { mutableStateOf(Color.White) }

    // Start Timer
    LaunchedEffect(isPlaying, timeLeftMs) {
        if (isPlaying && timeLeftMs > 0) {
            delay(100)
            timeLeftMs -= 100
            if (timeLeftMs <= 0) {
                isPlaying = false
                viewModel.recordTargetTrainingSession(
                    mode = gameMode,
                    score = score,
                    hits = hits,
                    totalTargets = targetCount,
                    headshots = headshots
                )
            }
        }
    }

    // Function to generate target
    val respawnTarget = {
        targetX = Random.nextFloat().coerceIn(0.15f, 0.85f)
        targetY = Random.nextFloat().coerceIn(0.15f, 0.85f)
        isTargetHeadshotActive = Random.nextFloat() > 0.6f // 40% chance of headshot indicator
        targetCount++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High Score / Instructions Header
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Nişan Alma Antrenmanı",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Kırmızı hedeflere tıklayarak refleksini ve kafa atış oranını geliştir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                highScorePreset?.let {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "EN YÜKSEK SKOR", fontSize = 9.sp, color = FireOrange, fontWeight = FontWeight.Bold)
                        Text(text = "${it.score} pts", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }

        // Mode and Play Controls
        if (!isPlaying) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        gameMode = "SPEED_TAP"
                        score = 0
                        hits = 0
                        headshots = 0
                        targetCount = 0
                        timeLeftMs = 15000L
                        respawnTarget()
                        isPlaying = true
                        feedbackMessage = "BAŞLADI!"
                        feedbackColor = LightBlue
                    },
                    modifier = Modifier.weight(1f).testTag("button_start_speed"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (gameMode == "SPEED_TAP") FireOrange else CardBackground
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Speed Tap Mode")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Refleks Hız", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        gameMode = "DRAG_HEADSHOT"
                        score = 0
                        hits = 0
                        headshots = 0
                        targetCount = 0
                        timeLeftMs = 15000L
                        respawnTarget()
                        isPlaying = true
                        feedbackMessage = "BAŞLADI!"
                        feedbackColor = FireRed
                    },
                    modifier = Modifier.weight(1f).testTag("button_start_drag"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (gameMode == "DRAG_HEADSHOT") FireRed else CardBackground
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Drag Headshot Mode")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hassas Kafa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Live Stats Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MetallicGrey)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Süre: ${"%.1f".format(timeLeftMs / 1000f)}s",
                    color = FireOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Skor: $score",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Habet: $hits / Head: $headshots",
                    color = LightBlue,
                    fontSize = 13.sp
                )
            }
        }

        // Target Canvas Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, if (isPlaying) FireRed else Color.DarkGray, RoundedCornerShape(12.dp))
                .background(CarbonDark)
                .pointerInput(isPlaying) {
                    detectTapGestures(
                        onTap = { offset ->
                            if (isPlaying) {
                                // Background miss logic
                                if (score > 0) score -= 5
                                feedbackMessage = "İSKALADIN!"
                                feedbackColor = Color.DarkGray
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                // Interactive target with precision click checking
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val width = constraints.maxWidth.toFloat()
                    val height = constraints.maxHeight.toFloat()
                    val tX = targetX * width
                    val tY = targetY * height

                    // Target Button
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (targetX * this.maxWidth.value.dp.value - 24).dp,
                                y = (targetY * this.maxHeight.value.dp.value - 24).dp
                            )
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isTargetHeadshotActive) FireRed else FireOrange)
                            .border(2.dp, Color.White, CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                hits++
                                val isHs = isTargetHeadshotActive
                                if (isHs) {
                                    headshots++
                                    score += 25
                                    feedbackMessage = "KAFADAN! (+25)"
                                    feedbackColor = FireRed
                                } else {
                                    score += 10
                                    feedbackMessage = "BAŞARILI (+10)"
                                    feedbackColor = FireOrange
                                }
                                respawnTarget()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Inner ring design
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isTargetHeadshotActive) FireRed else CarbonDark)
                                    .align(Alignment.Center)
                            )
                        }
                    }
                }
            } else {
                // Intro / Offline graphics overlay
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Canvas(modifier = Modifier.size(80.dp)) {
                        drawCircle(
                            color = FireRed,
                            radius = size.minDimension / 2.5f,
                            style = Stroke(width = 4.dp.toPx())
                        )
                        drawLine(
                            color = FireRed,
                            start = androidx.compose.ui.geometry.Offset(x = size.width / 2, y = 0f),
                            end = androidx.compose.ui.geometry.Offset(x = size.width / 2, y = size.height),
                            strokeWidth = 3.dp.toPx()
                        )
                        drawLine(
                            color = FireRed,
                            start = androidx.compose.ui.geometry.Offset(x = 0f, y = size.height / 2),
                            end = androidx.compose.ui.geometry.Offset(x = size.width, y = size.height / 2),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "TETİK PANELİ EĞİTİCİSİ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hassasiyet ayarlarını uygulamadan önce el göz koordinasyonunu geliştirmek için test modunu başlat.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Splash feedback message text anim
            if (feedbackMessage.isNotEmpty()) {
                Text(
                    text = feedbackMessage,
                    color = feedbackColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
                )
                // Clear message shortly
                LaunchedEffect(feedbackMessage) {
                    delay(800)
                    feedbackMessage = ""
                }
            }
        }
    }
}

@Composable
fun HistoryTab(
    viewModel: MainViewModel,
    presets: List<DpiPreset>,
    scores: List<AimTrainerScore>
) {
    var statTab by remember { mutableStateOf(0) } // 0: DPI Kayıtları, 1: Eğitim Geçmişi

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Switch sub history tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MetallicGrey)
                .padding(4.dp)
        ) {
            Button(
                onClick = { statTab = 0 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (statTab == 0) FireOrange else Color.Transparent
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Kayıtlı Senslerim", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { statTab = 1 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (statTab == 1) FireOrange else Color.Transparent
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Eğitim Geçmişi", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (statTab == 0) {
            // Presets view
            if (presets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Kayıtlı ayar bulunamadı.\nÖnce ayar hesaplayıp kaydedin.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(presets.size) { index ->
                        val preset = presets[index]
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = preset.deviceName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(text = "DPI: ${preset.dpi}", color = LightBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { viewModel.deletePreset(preset.id) }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = FireRed)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                // Quick compact sensitivities
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    QuickSensParam(label = "Genel", value = preset.general)
                                    QuickSensParam(label = "RedDot", value = preset.redDot)
                                    QuickSensParam(label = "Scope4X", value = preset.scope4x)
                                    QuickSensParam(label = "AteşB.", value = preset.fireButtonSize)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Training scores view
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Son Antrenman Rekorları", color = Color.Gray, fontSize = 12.sp)
                Text(
                    text = "Sonuçları Temizle",
                    color = FireRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { viewModel.clearScores() }
                        .testTag("clear_history")
                )
            }

            if (scores.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Henüz antrenman kaydı yok.\nYukarıdan test modunu başlatıp skor yapın.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(scores.size) { index ->
                        val score = scores[index]
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (score.mode == "SPEED_TAP") "HIZLI REFLEKS" else "HAREKETLİ KAFA",
                                        color = if (score.mode == "SPEED_TAP") FireOrange else FireRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Doğruluk: %${"%.1f".format(score.accuracy)} | Kafadan: %${"%.1f".format(score.headshotRate)}",
                                        color = Color.LightGray,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = "${score.score} PTS",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickSensParam(label: String, value: Int) {
    Column {
        Text(text = label, color = Color.Gray, fontSize = 9.sp)
        Text(text = value.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
