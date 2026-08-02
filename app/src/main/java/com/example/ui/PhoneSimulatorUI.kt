package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Wallpapers modeled procedurally using Gradients
val WallpaperBrushes = listOf(
    // Oppo Aurora Premium Mint (Deep Teal)
    Brush.verticalGradient(
        colors = listOf(Color(0xFF03141F), Color(0xFF0C243B), Color(0xFF00B4D8), Color(0xFF90E0EF))
    ),
    // Cosmic Neon Grid (Midnight Pink)
    Brush.radialGradient(
        colors = listOf(Color(0xFFDE1A6E), Color(0xFF5D11D1), Color(0xFF0A0214))
    ),
    // Emerald Forest (Oppo Signature Green)
    Brush.linearGradient(
        colors = listOf(Color(0xFF0F2B15), Color(0xFF1E5228), Color(0xFF52B788), Color(0xFF1F4E3A))
    ),
    // Sunset Amber (Golden Horizon)
    Brush.verticalGradient(
        colors = listOf(Color(0xFF150A24), Color(0xFF6B1D2F), Color(0xFFE36414), Color(0xFFFB8B24))
    )
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun PhoneSimulatorUI(viewModel: PhoneViewModel, modifier: Modifier = Modifier) {
    val settingsState = viewModel.settingsState.collectAsState().value
    val unlocked = viewModel.unlocked.collectAsState().value
    val currentScreen = viewModel.currentScreen.collectAsState().value

    // Simulated system clock
    var currentTimeString by remember { mutableStateOf("10:45 AM") }
    var currentDateString by remember { mutableStateOf("Friday, May 22") }

    LaunchedEffect(Unit) {
        while (true) {
            val sdfTime = SimpleDateFormat("h:mm a", Locale.getDefault())
            val sdfDate = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
            val now = Date()
            currentTimeString = sdfTime.format(now)
            currentDateString = sdfDate.format(now)
            delay(1000)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Physical Device Bezel Frame (Oppo A9 Inspired Form Factor with metallic lining)
        Card(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxHeight()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(32.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1D1E)),
            border = BorderStroke(4.dp, Brush.sweepGradient(
                colors = listOf(Color(0xFF8E9AAF), Color(0xFF3A405A), Color(0xFF8E9AAF))
            ))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Interactive Side Buttons (Trigger Volume & Lock Screen feedback)
                // Left simulated Volume Buttons
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (-8).dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(50.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                            .background(Color(0xFF4A4E69))
                            .clickable { /* Sim Volume Up Action */ }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(50.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                            .background(Color(0xFF4A4E69))
                            .clickable { /* Sim Volume Down Action */ }
                    )
                }

                // Right simulated Power Button
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = 8.dp)
                        .width(8.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                        .background(Color(0xFF00B4D8))
                        .clickable {
                            if (unlocked) {
                                viewModel.toggleDeviceLock(true)
                            } else if (settingsState.screenLockPin.isEmpty()) {
                                viewModel.unlocked.value = true
                                viewModel.currentScreen.value = SimulatedScreen.HomeScreen
                            } else {
                                viewModel.currentScreen.value = SimulatedScreen.LockScreen
                            }
                        }
                )

                // Main Phone Screen Area
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp) // screen frame offset
                        .clip(RoundedCornerShape(26.dp))
                        .background(WallpaperBrushes[settingsState.wallpaperIndex.coerceIn(0, 3)])
                ) {
                    // Simulated Screen Canvas Grid overlay for lock screen style
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0xFFFFFFFF),
                            radius = 400f,
                            center = Offset(size.width * 0.8f, size.height * 0.15f),
                            alpha = 0.05f
                        )
                        drawCircle(
                            color = Color(0xFF00B4D8),
                            radius = 600f,
                            center = Offset(size.width * 0.2f, size.height * 0.85f),
                            alpha = 0.03f
                        )
                    }

                    // Simulated System Top Status Bar
                    SimulatedStatusBar(
                        viewModel = viewModel,
                        timeString = currentTimeString,
                        settings = settingsState
                    )

                    // Core Operating App Screen Routing Block
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 34.dp, bottom = 48.dp) // Safe bounds excluding status & back navigation
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn(animationSpec = spring()) with fadeOut(animationSpec = spring())
                            }
                        ) { screen ->
                            when (screen) {
                                is SimulatedScreen.LockScreen -> {
                                    LockScreenUI(
                                        viewModel = viewModel,
                                        timeString = currentTimeString,
                                        dateString = currentDateString,
                                        settings = settingsState
                                    )
                                }
                                is SimulatedScreen.HomeScreen -> {
                                    HomeScreenUI(viewModel = viewModel, dateString = currentDateString)
                                }
                                is SimulatedScreen.PhoneApp -> {
                                    PhoneAppScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.MessagesApp -> {
                                    MessagesAppScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.AssistantApp -> {
                                    AssistantAppScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.ChromeApp -> {
                                    ChromeAppScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.CameraApp -> {
                                    CameraSimulationScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.PhotosApp -> {
                                    PhotosSimulationScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.SettingsApp -> {
                                    SettingsSimulationScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.MapsApp -> {
                                    MapsAppScreen(viewModel = viewModel)
                                }
                                is SimulatedScreen.AppStoreApp -> {
                                    AppStoreAppScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }

                    // Waterdrop Notch container: Camera Notch of Oppo A9
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .width(80.dp)
                            .height(24.dp)
                            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        // Tiny lens circle
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF03224B))
                                .border(1.dp, Color(0xFF114175), CircleShape)
                        )
                    }

                    // Simulated Active Voice Call Floating Toast (if a call is active in background!)
                    val activeCallState = viewModel.activeCall.collectAsState().value
                    if (activeCallState != null && currentScreen !is SimulatedScreen.PhoneApp) {
                        val activeCallNumberStr = if (activeCallState.contactName.isNotEmpty()) activeCallState.contactName else activeCallState.phoneNumber
                        Card(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 40.dp, start = 16.dp, end = 16.dp)
                                .fillMaxWidth()
                                .clickable { viewModel.currentScreen.value = SimulatedScreen.PhoneApp },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xEE2E7D32)),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.PhoneInTalk,
                                        contentDescription = "Active Call",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "In active call: $activeCallNumberStr",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = String.format("%02d:%02d", activeCallState.durationSeconds / 60, activeCallState.durationSeconds % 60),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Bottom Simulated Android 3-Button Navigation Bar
                    BottomNavigationBarSimulated(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        unlocked = unlocked,
                        currentScreen = currentScreen,
                        onBack = {
                            if (currentScreen is SimulatedScreen.HomeScreen) {
                                viewModel.toggleDeviceLock(true)
                            } else {
                                if (currentScreen == SimulatedScreen.ChromeApp) {
                                    viewModel.goBackWeb()
                                }
                                if (viewModel.selectedChatNumber.value != null && currentScreen == SimulatedScreen.MessagesApp) {
                                    viewModel.selectedChatNumber.value = null
                                } else {
                                    viewModel.currentScreen.value = SimulatedScreen.HomeScreen
                                }
                            }
                        },
                        onHome = {
                            if (unlocked) {
                                viewModel.currentScreen.value = SimulatedScreen.HomeScreen
                            }
                        },
                        onRecents = {
                            if (unlocked) {
                                viewModel.currentScreen.value = SimulatedScreen.AppStoreApp
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SimulatedStatusBar(
    viewModel: PhoneViewModel,
    timeString: String,
    settings: PhoneSettings
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(Color(0x33000000))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side clock and network signal names
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = timeString.substringBefore(" "),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (!settings.isAirplaneMode) {
                if (settings.isSim1Inserted) {
                    Text(
                        text = settings.carrier1Name,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 60.dp)
                    )
                }
                if (settings.isSim2Inserted) {
                    Text(
                        text = " | " + settings.carrier2Name,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 60.dp)
                    )
                }
            } else {
                Icon(
                    Icons.Default.AirplanemodeActive,
                    contentDescription = "Airplane mode",
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }

        // Right side indicators (Wifi, mobile signals, battery icon)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (settings.isWifiEnabled) {
                Icon(
                    Icons.Default.Wifi,
                    contentDescription = "Wifi Active",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            if (settings.isBluetoothEnabled) {
                Icon(
                    Icons.Default.Bluetooth,
                    contentDescription = "Bluetooth Active",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }

            // SIM Slot 1 Bars
            if (settings.isSim1Inserted && !settings.isAirplaneMode) {
                Icon(
                    Icons.Filled.SignalCellular4Bar,
                    contentDescription = "Sim Slot 1 signal",
                    tint = Color(0xFF00FF66),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "1",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.offset(x = (-3).dp, y = (-4).dp)
                )
            }
            // SIM Slot 2 Bars
            if (settings.isSim2Inserted && !settings.isAirplaneMode) {
                Icon(
                    Icons.Filled.SignalCellular4Bar,
                    contentDescription = "Sim Slot 2 signal",
                    tint = Color(0xFF00B4D8),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "2",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.offset(x = (-3).dp, y = (-4).dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "89%",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(2.dp))
                // Battery cell drawing
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(8.dp)
                        .border(1.dp, Color.White, RoundedCornerShape(1f))
                        .padding(1.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.89f)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
fun LockScreenUI(
    viewModel: PhoneViewModel,
    timeString: String,
    dateString: String,
    settings: PhoneSettings
) {
    val inputPin = viewModel.unlockPinInput.collectAsState().value
    val isPinError = viewModel.isPinError.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Modern OS Lock screen clock
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Text(
                text = timeString.substringBefore(" "),
                color = Color.White,
                fontSize = 58.sp,
                fontWeight = FontWeight.W200
            )
            Text(
                text = dateString,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Notification summary
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x33000000)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Device Secured",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (settings.screenLockPin.isEmpty()) "Tap Power button or swipe to unlock" else "Enter PIN to access Android apps",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        // PIN Keypad or simple Slider
        if (settings.screenLockPin.isNotEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isPinError -> Color.Red
                                        idx < inputPin.length -> Color(0xFF00FFCC)
                                        else -> Color.White.copy(alpha = 0.4f)
                                    }
                                )
                        )
                    }
                }

                if (isPinError) {
                    Text(
                        text = "Incorrect Lock PIN",
                        color = Color.Red,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                val buttons = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "◀")
                )

                Column {
                    for (row in buttons) {
                        Row(horizontalArrangement = Arrangement.Center) {
                            for (cell in row) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .clickable {
                                            when (cell) {
                                                "C" -> viewModel.unlockPinInput.value = ""
                                                "◀" -> {
                                                    val curr = viewModel.unlockPinInput.value
                                                    if (curr.isNotEmpty()) viewModel.unlockPinInput.value = curr.dropLast(1)
                                                }
                                                else -> {
                                                    viewModel.handleUnlockPinValue(cell)
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cell,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = {
                    viewModel.unlocked.value = true
                    viewModel.currentScreen.value = SimulatedScreen.HomeScreen
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("swipe_unlock_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SWIPE UP TO UNLOCK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun HomeScreenUI(
    viewModel: PhoneViewModel,
    dateString: String
) {
    val downloadedApps = viewModel.downloadedApps.collectAsState().value
    val settingsState = viewModel.settingsState.collectAsState().value
    var searchInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Clock / Weather widget
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 10.dp)
        ) {
            Text(
                text = "24°C",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.W100
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.WbSunny,
                    contentDescription = null,
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sunny • Oppo Home",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = dateString,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 10.sp,
                fontWeight = FontWeight.W300
            )
        }

        // Google Capsule Search Widget
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xBEFFFFFF)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 2.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Multi-color Google logo
                Text(
                    text = "G",
                    color = Color(0xFF4285F4),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.width(10.dp))
                TextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    placeholder = { Text("Search virtual web or Assistant...", color = Color.Gray, fontSize = 11.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                IconButton(
                    onClick = {
                        if (searchInput.trim().isNotEmpty()) {
                            viewModel.quickSearch(searchInput)
                            searchInput = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Google Search", tint = Color.DarkGray)
                }
                IconButton(
                    onClick = {
                        viewModel.currentScreen.value = SimulatedScreen.AssistantApp
                    }
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Google Assistant", tint = Color(0xFF4285F4))
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val itemsPerRow = 4
                val rawApps = listOf(
                    AppDef("Phone", Icons.Default.Phone, Color(0xFF2EC4B6)) { viewModel.currentScreen.value = SimulatedScreen.PhoneApp },
                    AppDef("Messages", Icons.Default.Sms, Color(0xFF0077B6)) { viewModel.currentScreen.value = SimulatedScreen.MessagesApp },
                    AppDef("Assistant", Icons.Default.ChatBubble, Color(0xFFE63946)) { viewModel.currentScreen.value = SimulatedScreen.AssistantApp },
                    AppDef("Chrome", Icons.Default.Language, Color(0xFFFB5607)) { viewModel.currentScreen.value = SimulatedScreen.ChromeApp },
                    AppDef("Camera", Icons.Default.PhotoCamera, Color(0xFF4A4E69)) { viewModel.currentScreen.value = SimulatedScreen.CameraApp },
                    AppDef("Photos", Icons.Default.Collections, Color(0xFF7209B7)) { viewModel.currentScreen.value = SimulatedScreen.PhotosApp },
                    AppDef("Settings", Icons.Default.Settings, Color(0xFF6C757D)) { viewModel.currentScreen.value = SimulatedScreen.SettingsApp },
                    AppDef("Maps", Icons.Default.Map, Color(0xFF38B000)) { viewModel.currentScreen.value = SimulatedScreen.MapsApp },
                    AppDef("Play Store", Icons.Default.Shop, Color(0xFFFFB703)) { viewModel.currentScreen.value = SimulatedScreen.AppStoreApp }
                )
                
                val appsList = rawApps.filter { it.name in downloadedApps }

                val rows = appsList.chunked(itemsPerRow)
                for (row in rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (app in row) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { app.onLaunch() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(app.color)
                                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = app.icon,
                                        contentDescription = app.name,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = app.name,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Carrier notification indicator footer
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xAA111F24)),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (settingsState.isSim1Inserted || settingsState.isSim2Inserted) Color.Green else Color.Red)
                )
                Spacer(modifier = Modifier.width(6.dp))
                val carrierStr = when {
                    settingsState.isSim1Inserted && settingsState.isSim2Inserted -> "Dual SIM active [${settingsState.carrier1Name}, ${settingsState.carrier2Name}]"
                    settingsState.isSim1Inserted -> "SIM 1 active: ${settingsState.carrier1Name}"
                    settingsState.isSim2Inserted -> "SIM 2 active: ${settingsState.carrier2Name}"
                    else -> "No SIM Card Inserted"
                }
                Text(
                    text = carrierStr,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SimulatedAppHeader(
    title: String,
    tintColor: Color,
    onBack: () -> Unit,
    trailingActions: @Composable (RowScope.() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F22)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go back", tint = tintColor)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (trailingActions != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    trailingActions()
                }
            }
        }
    }
}

@Composable
fun PhoneAppScreen(viewModel: PhoneViewModel) {
    val activeTab = viewModel.activePhoneTab.collectAsState().value
    val dialedNumber = viewModel.dialedNumber.collectAsState().value
    val activeCallState = viewModel.activeCall.collectAsState().value

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF12131C))) {
        Column(modifier = Modifier.fillMaxSize()) {
            SimulatedAppHeader(
                title = "Carrier Phone",
                tintColor = Color(0xFF2EC4B6),
                onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    0 -> DialerTabUI(
                        dialedNumber = dialedNumber,
                        onDigitClick = { viewModel.appendDialValue(it) },
                        onDeleteClick = { viewModel.deleteDialDigit() },
                        onCallClick = { viewModel.startOutgoingCall(dialedNumber) }
                    )
                    1 -> CallHistoryTabUI(viewModel = viewModel)
                    2 -> ContactsTabUI(viewModel = viewModel)
                }
            }

            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color(0xFF1E1F22),
                contentColor = Color(0xFF2EC4B6)
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { viewModel.activePhoneTab.value = 0 },
                    text = { Text("Dialer", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.DialerSip, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { viewModel.activePhoneTab.value = 1 },
                    text = { Text("Recents", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { viewModel.activePhoneTab.value = 2 },
                    text = { Text("Contacts", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.PeopleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        if (activeCallState != null) {
            ActiveCallOverlay(viewModel = viewModel, activeCall = activeCallState)
        }
    }
}

@Composable
fun DialerTabUI(
    dialedNumber: String,
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onCallClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.2f),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dialedNumber.ifEmpty { "Enter Number" },
                    color = if (dialedNumber.isEmpty()) Color.Gray else Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (dialedNumber.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Backspace, contentDescription = "Delete Digit", tint = Color.LightGray)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f),
            verticalArrangement = Arrangement.SpaceAround
        ) {
            val keypad = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("*", "0", "#")
            )

            for (row in keypad) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (digit in row) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E1F2E))
                                .border(1.dp, Color(0xFF33354A), CircleShape)
                                .clickable { onDigitClick(digit) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2EC4B6))
                        .clickable { onCallClick() }
                        .testTag("dialer_call_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Call,
                        contentDescription = "Place call",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CallHistoryTabUI(viewModel: PhoneViewModel) {
    val logs = viewModel.callLogsList.collectAsState().value

    if (logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.History, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your Call History is empty", color = Color.Gray, fontSize = 12.sp)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Calls", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { viewModel.clearCallLogs() }) {
                        Text("Clear All", color = Color(0xFF2EC4B6), fontSize = 11.sp)
                    }
                }
            }
            items(logs) { log ->
                val logNameDisplay = if (log.contactName.isNotEmpty()) log.contactName else log.phoneNumber
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.startOutgoingCall(log.phoneNumber) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F2E))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = when (log.type) {
                                "INCOMING" -> Icons.Default.CallReceived
                                "OUTGOING" -> Icons.Default.CallMade
                                else -> Icons.Default.CallMissed
                            }
                            val color = when (log.type) {
                                "INCOMING" -> Color.Green
                                "OUTGOING" -> Color(0xFF00B4D8)
                                else -> Color.Red
                            }
                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = logNameDisplay,
                                    color = if (log.type == "MISSED") Color.Red else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${log.phoneNumber} • SIM Slot ${log.simSlot}",
                                    color = Color.Gray,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Text(
                            text = if (log.durationSeconds > 0) "${log.durationSeconds}s" else "Missed",
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactsTabUI(viewModel: PhoneViewModel) {
    val contacts = viewModel.contactsList.collectAsState().value
    var showAddDialog by remember { mutableStateOf(false) }

    var formName by remember { mutableStateOf("") }
    var formNumber by remember { mutableStateOf("") }
    var formEmail by remember { mutableStateOf("") }
    var formIsSim by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (contacts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No Contacts populated yet", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                items(contacts) { contact ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F2E))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(10.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(contact.avatarColor)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = contact.name.take(1).uppercase(Locale.ROOT),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = contact.name,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (contact.isSimContact) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFF00B4D8)),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "SIM",
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = contact.phoneNumber,
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Row {
                                IconButton(onClick = { viewModel.startOutgoingCall(contact.phoneNumber) }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call Contact", tint = Color.Green, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = {
                                    viewModel.selectedChatNumber.value = contact.phoneNumber
                                    viewModel.currentScreen.value = SimulatedScreen.MessagesApp
                                }) {
                                    Icon(Icons.Default.Sms, contentDescription = "Sms Contact", tint = Color(0xFF00B4D8), modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { viewModel.removeContact(contact) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Contact", tint = Color.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(60.dp))
                }
            }
        }

        // Floating Action Button to add contact
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = Color(0xFF2EC4B6),
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Contact")
        }

        if (showAddDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .clickable { showAddDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp)
                        .clickable(enabled = false) {},
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F2E)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Add New Contact",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = formName,
                            onValueChange = { formName = it },
                            label = { Text("Full Name", color = Color.Gray, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF2EC4B6)
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = formNumber,
                            onValueChange = { formNumber = it },
                            label = { Text("Phone Number", color = Color.Gray, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF2EC4B6)
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = formEmail,
                            onValueChange = { formEmail = it },
                            label = { Text("E-mail Address", color = Color.Gray, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF2EC4B6)
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Checkbox(
                                checked = formIsSim,
                                onCheckedChange = { formIsSim = it },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF2EC4B6))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Save to SIM Card slot",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showAddDialog = false }) {
                                Text("Cancel", color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (formName.trim().isNotEmpty() && formNumber.trim().isNotEmpty()) {
                                        viewModel.addContact(formName, formNumber, formEmail, formIsSim)
                                        formName = ""
                                        formNumber = ""
                                        formEmail = ""
                                        formIsSim = false
                                        showAddDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EC4B6))
                            ) {
                                Text("Save Contact", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveCallOverlay(viewModel: PhoneViewModel, activeCall: ActiveCall) {
    val displayCallName = if (activeCall.contactName.isNotEmpty()) activeCall.contactName else activeCall.phoneNumber
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF03141F).copy(alpha = 0.98f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF00B4D8).copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "CALL VIA SIM SLOT ${activeCall.simSlot}",
                        color = Color(0xFF00B4D8),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = displayCallName,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activeCall.phoneNumber,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (activeCall.isConnected) "Connected" else "Ringing...",
                    color = if (activeCall.isConnected) Color.Green else Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                if (activeCall.isConnected) {
                    Text(
                        text = String.format("%02d:%02d", activeCall.durationSeconds / 60, activeCall.durationSeconds % 60),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2EC4B6).copy(alpha = 0.2f))
                )

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2EC4B6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { viewModel.toggleMuteCall() }) {
                        Icon(
                            imageVector = if (activeCall.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Mute",
                            tint = if (activeCall.isMuted) Color.Red else Color.White
                        )
                    }
                    IconButton(onClick = { viewModel.toggleSpeakerCall() }) {
                        Icon(
                            imageVector = if (activeCall.isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                            contentDescription = "Speaker",
                            tint = if (activeCall.isSpeakerOn) Color(0xFF00B5D8) else Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (activeCall.isIncoming && !activeCall.isConnected) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = { viewModel.endActiveCall() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = CircleShape,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Icon(Icons.Default.CallEnd, contentDescription = "Decline", tint = Color.White)
                        }
                        Button(
                            onClick = { viewModel.acceptIncomingCall() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                            shape = CircleShape,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Accept", tint = Color.White)
                        }
                    }
                } else {
                    Button(
                        onClick = { viewModel.endActiveCall() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = CircleShape,
                        modifier = Modifier.size(54.dp).testTag("end_call_button")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "End call", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}


@Composable
fun MessagesAppScreen(viewModel: PhoneViewModel) {
    val messages = viewModel.messagesList.collectAsState().value
    val activeChatNumber = viewModel.selectedChatNumber.collectAsState().value
    val smsInput = viewModel.smsInputText.collectAsState().value
    val preferredSimSlot = viewModel.preferredSimSlot.collectAsState().value
    val contacts = viewModel.contactsList.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111422))
    ) {
        if (activeChatNumber == null) {
            SimulatedAppHeader(
                title = "SIM Messages",
                tintColor = Color(0xFF0077B6),
                onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
            )

            val grouped = messages.sortedByDescending { it.timestamp }.groupBy { it.contactNumber }

            if (grouped.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Sms, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No discussions active yet", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    item {
                        Text(
                            text = "Conversations",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    items(grouped.keys.toList()) { number ->
                        val chatMsgs = grouped[number] ?: emptyList()
                        val lastMsg = chatMsgs.first()
                        val matchingContact = contacts.find { it.phoneNumber == number }
                        val nameStr = matchingContact?.name ?: number

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.selectActiveChat(number) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1D2A))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(matchingContact?.avatarColor ?: 0xFF3F51B5.toInt())),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = nameStr.take(1).uppercase(Locale.ROOT),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = nameStr, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "SIM Slot ${lastMsg.simSlot}", color = Color(0xFF0077B6), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = lastMsg.body,
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val activeContact = contacts.find { it.phoneNumber == activeChatNumber }
            val nameDisplay = activeContact?.name ?: activeChatNumber
            val conversationFeed = messages.filter { it.contactNumber == activeChatNumber }

            SimulatedAppHeader(
                title = nameDisplay,
                tintColor = Color(0xFF0077B6),
                onBack = { viewModel.selectedChatNumber.value = null },
                trailingActions = {
                    IconButton(onClick = { viewModel.startOutgoingCall(activeChatNumber) }) {
                        Icon(Icons.Default.Call, contentDescription = "Dial", tint = Color.Green)
                    }
                    IconButton(onClick = {
                        viewModel.deleteConversation(activeChatNumber)
                        viewModel.selectedChatNumber.value = null
                    }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = Color.Red)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(8.dp),
                reverseLayout = false
            ) {
                items(conversationFeed) { msg ->
                    val isMe = !msg.isIncoming
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isMe) 12.dp else 2.dp,
                                bottomEnd = if (isMe) 2.dp else 12.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) Color(0xFF0077B6) else Color(0xFF1E2030)
                            ),
                            modifier = Modifier.widthIn(max = 240.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = msg.body, color = Color.White, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "SIM ${msg.simSlot} • Text",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2030))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        modifier = Modifier
                            .clickable {
                                viewModel.preferredSimSlot.value = if (preferredSimSlot == 1) 2 else 1
                            }
                            .padding(end = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0496FF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "SIM $preferredSimSlot",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    TextField(
                        value = smsInput,
                        onValueChange = { viewModel.smsInputText.value = it },
                        placeholder = { Text("Compose network text...", color = Color.Gray, fontSize = 11.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    IconButton(
                        onClick = {
                            viewModel.sendSmsMessage(activeChatNumber, smsInput)
                        },
                        modifier = Modifier.testTag("send_sms_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF0077B6))
                    }
                }
            }
        }
    }
}


@Composable
fun AssistantAppScreen(viewModel: PhoneViewModel) {
    val conversation = viewModel.assistantConversation.collectAsState().value
    val loading = viewModel.assistantLoading.collectAsState().value
    val inputText = viewModel.assistantInput.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0214))
    ) {
        SimulatedAppHeader(
            title = "Google Assistant",
            tintColor = Color(0xFFDE1A6E),
            onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1033)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Powered natively by live Gemini-3.5-Flash API!",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            items(conversation) { chat ->
                val isUser = chat.second
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) Color(0xFF5D11D1) else Color(0xFF1C132E)
                        ),
                        modifier = Modifier.widthIn(max = 240.dp)
                    ) {
                        Text(
                            text = chat.first,
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            if (loading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFFDE1A6E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1028))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { viewModel.assistantInput.value = it },
                    placeholder = { Text("Ask Assistant anything...", color = Color.Gray, fontSize = 11.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = { viewModel.triggerAssistantQuery() },
                    modifier = Modifier.testTag("assistant_ask_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Query", tint = Color(0xFFDE1A6E))
                }
            }
        }
    }
}


@Composable
fun ChromeAppScreen(viewModel: PhoneViewModel) {
    val searchInputWeb = viewModel.searchInputWeb.collectAsState().value
    val activeUrl = viewModel.activeWebUrl.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SimulatedAppHeader(
            title = "Google Chrome",
            tintColor = Color(0xFFFB5607),
            onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE9ECEF))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, contentDescription = "Secure", tint = Color.Gray, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "https://$activeUrl",
                    color = Color.DarkGray,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { viewModel.changeWebUrl("google.com") },
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.DarkGray, modifier = Modifier.size(12.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (activeUrl.contains("search?q=")) {
                val query = activeUrl.substringAfter("=").replace("+", " ")
                Text(
                    text = "Google Search results for:",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"$query\"",
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                SearchWebResultCard(
                    title = "Oppo A9 Smartphone - Main specs and review",
                    snippet = "The Oppo A9 features a gorgeous dynamic 5000mAh battery block paired with Snapdragon processing and built-in premium ColorOS system overlays...",
                    onClick = { viewModel.changeWebUrl("oppo.com/a9") }
                )
                SearchWebResultCard(
                    title = "How to configure SIM Cards - Android Setup guide",
                    snippet = "Tweak SIM settings, lock codes, and cellular mobile data profiles inside the settings menu profile easily to establish secure network signal flows...",
                    onClick = { viewModel.changeWebUrl("wikipedia.org/sim_card") }
                )
                SearchWebResultCard(
                    title = "Google assistant setup in AI Studio Builder",
                    snippet = "Connect your direct REST Gemini server logic cleanly to simulate virtual Android applications effortlessly on-the-fly today!",
                    onClick = { viewModel.currentScreen.value = SimulatedScreen.AssistantApp }
                )
            } else if (activeUrl.contains("oppo.com")) {
                OppoWebPageSimulation(viewModel = viewModel)
            } else if (activeUrl.contains("wikipedia")) {
                WikipediaWebPageSimulation()
            } else {
                Text(
                    text = "chrome",
                    color = Color.Black,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.padding(top = 30.dp)
                )
                
                Row(
                    modifier = Modifier.padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold)
                    Text("o", color = Color(0xFFEA4335), fontWeight = FontWeight.Bold)
                    Text("o", color = Color(0xFFFBBC05), fontWeight = FontWeight.Bold)
                    Text("g", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold)
                    Text("l", color = Color(0xFF34A853), fontWeight = FontWeight.Bold)
                    Text("e", color = Color(0xFFEA4335), fontWeight = FontWeight.Bold)
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = BorderStroke(1.dp, Color.LightGray)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Search the web directly of what you want:", color = Color.Gray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        listOf("Oppo A9 specs", "Sim Card integration", "Google Android devices", "Gemini AI model").forEach { txt ->
                            Button(
                                onClick = { viewModel.quickSearch(txt) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE9ECEF), contentColor = Color.DarkGray),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Text(txt, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CameraSimulationScreen(viewModel: PhoneViewModel) {
    val zoom = viewModel.cameraZoom.collectAsState().value
    val filter = viewModel.cameraFilter.collectAsState().value
    var flashFlashState by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        SimulatedAppHeader(
            title = "Oppo Quad Camera",
            tintColor = Color.White,
            onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    when (filter) {
                        "Retro" -> Color(0xFFFFD166).copy(alpha = 0.3f)
                        "Emerald" -> Color(0x3300FF66)
                        "Mono" -> Color.Gray.copy(alpha = 0.4f)
                        else -> Color(0xFF03224B).copy(alpha = 0.2f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridAlpha = 0.15f
                drawLine(Color.White, Offset(size.width * 0.33f, 0f), Offset(size.width * 0.33f, size.height), strokeWidth = 2f, alpha = gridAlpha)
                drawLine(Color.White, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.66f, size.height), strokeWidth = 2f, alpha = gridAlpha)
                drawLine(Color.White, Offset(0f, size.height * 0.33f), Offset(size.width, size.height * 0.33f), strokeWidth = 2f, alpha = gridAlpha)
                drawLine(Color.White, Offset(0f, size.height * 0.66f), Offset(size.width, size.height * 0.66f), strokeWidth = 2f, alpha = gridAlpha)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, Color(0xFF00FFCC), CircleShape)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("FOCUS LOCK SPEED - FAST", color = Color(0xFF00FFCC), fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "${zoom}x Zoom",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(4.dp)
            )

            if (flashFlashState) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.5f, 1.0f, 2.0f, 5.0f).forEach { zoomTag ->
                    Card(
                        modifier = Modifier
                            .clickable { viewModel.cameraZoom.value = zoomTag },
                        colors = CardDefaults.cardColors(
                            containerColor = if (zoom == zoomTag) Color(0xFF00FFCC) else Color(0xFF1C1D1E)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${zoomTag}X",
                            color = if (zoom == zoomTag) Color.Black else Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Normal", "Retro", "Emerald", "Mono").forEach { filt ->
                    Text(
                        text = filt,
                        color = if (filter == filt) Color(0xFF00FFCC) else Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.cameraFilter.value = filt }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.currentScreen.value = SimulatedScreen.PhotosApp }
                ) {
                    Icon(Icons.Default.Collections, contentDescription = "Open Gallery", tint = Color.LightGray)
                }

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(3.dp, Color.White, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            coroutineScope.launch {
                                flashFlashState = true
                                viewModel.capturePhoto()
                                delay(100)
                                flashFlashState = false
                            }
                        }
                        .testTag("shutter_button")
                )

                IconButton(
                    onClick = { viewModel.clearPhotos() }
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Clear Gallery storage", tint = Color.LightGray)
                }
            }
        }
    }
}


@Composable
fun PhotosSimulationScreen(viewModel: PhoneViewModel) {
    val photos = viewModel.snappedPictures.collectAsState().value
    var selectedPhoto by remember { mutableStateOf<String?>(value = null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0B10))
    ) {
        SimulatedAppHeader(
            title = "Oppo Gallery",
            tintColor = Color(0xFF7209B7),
            onBack = {
                if (selectedPhoto != null) {
                    selectedPhoto = null
                } else {
                    viewModel.currentScreen.value = SimulatedScreen.HomeScreen
                }
            }
        )

        if (selectedPhoto == null) {
            if (photos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Your Gallery is currently empty.", color = Color.Gray)
                }
            } else {
                Text(
                    text = "Albums: All Captures (${photos.size} images)",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    photos.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { photoTitle ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.2f)
                                        .clickable { selectedPhoto = photoTitle },
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F2A)),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(
                                                            Color(0xFF3F37C9),
                                                            Color(0xFF7209B7),
                                                            Color(0xFF110324)
                                                        )
                                                    )
                                                )
                                        )
                                        Text(
                                            text = photoTitle,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                }
                            }
                            if (rowItems.size < 2) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedPhoto!!,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.7f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF7209B7), Color(0xFFDE1A6E), Color(0xFF1B263B))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Collections, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Dynamic 48MP HD Capture representation", color = Color.White.copy(0.8f), fontSize = 10.sp)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.2f),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { viewModel.selectWallpaper(1) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7209B7))
                    ) {
                        Text("Set as Wallpaper", color = Color.White)
                    }
                    Button(
                        onClick = { selectedPhoto = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Text("Go Back", color = Color.White)
                    }
                }
            }
        }
    }
}


@Composable
fun SettingsSimulationScreen(viewModel: PhoneViewModel) {
    val settings = viewModel.settingsState.collectAsState().value

    var editingCarrier1 by remember { mutableStateOf(false) }
    var carrier1Input by remember { mutableStateOf(settings.carrier1Name) }

    var editingCarrier2 by remember { mutableStateOf(false) }
    var carrier2Input by remember { mutableStateOf(settings.carrier2Name) }

    var formPinCodeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1D1E))
            .verticalScroll(rememberScrollState())
    ) {
        SimulatedAppHeader(
            title = "Device Settings",
            tintColor = Color(0xFF6C757D),
            onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
        )

        CategoryLabel(title = "SIM CARD & OPERATOR MANAGEMENT")

        CardSettingItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SIM CARD SLOT 1 (Nano-SIM)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Number: ${settings.phoneNumber1}", color = Color.Gray, fontSize = 10.sp)
                    if (editingCarrier1) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = carrier1Input,
                                onValueChange = { carrier1Input = it },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.width(120.dp).height(48.dp)
                            )
                            IconButton(onClick = {
                                viewModel.updateCarrierName(1, carrier1Input)
                                editingCarrier1 = false
                            }) {
                                Icon(Icons.Default.Check, contentDescription = "Accept", tint = Color.Green)
                            }
                        }
                    } else {
                        Text("Operator: ${settings.carrier1Name} (Tap to edit)", color = Color(0xFF00B4D8), fontSize = 10.sp, modifier = Modifier.clickable { editingCarrier1 = true })
                    }
                }
                Switch(
                    checked = settings.isSim1Inserted,
                    onCheckedChange = { viewModel.toggleSimSlot(1, it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00B4D8))
                )
            }
        }

        CardSettingItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SIM CARD SLOT 2 (Nano-SIM)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Number: ${settings.phoneNumber2}", color = Color.Gray, fontSize = 10.sp)
                    if (editingCarrier2) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = carrier2Input,
                                onValueChange = { carrier2Input = it },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.width(120.dp).height(48.dp)
                            )
                            IconButton(onClick = {
                                viewModel.updateCarrierName(2, carrier2Input)
                                editingCarrier2 = false
                            }) {
                                Icon(Icons.Default.Check, contentDescription = "Accept", tint = Color.Green)
                            }
                        }
                    } else {
                        Text("Operator: ${settings.carrier2Name} (Tap to edit)", color = Color(0xFF00B4D8), fontSize = 10.sp, modifier = Modifier.clickable { editingCarrier2 = true })
                    }
                }
                Switch(
                    checked = settings.isSim2Inserted,
                    onCheckedChange = { viewModel.toggleSimSlot(2, it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00B4D8))
                )
            }
        }

        CategoryLabel(title = "WIRELESS NETWORK TOGGLES")

        CardSettingItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Wi-Fi Wireless Connectivity", color = Color.White, fontSize = 12.sp)
                Switch(checked = settings.isWifiEnabled, onCheckedChange = { viewModel.toggleWifi() })
            }
        }

        CardSettingItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cellular Mobile Data (LTE/4G)", color = Color.White, fontSize = 12.sp)
                Switch(checked = settings.isMobileDataEnabled, onCheckedChange = { viewModel.toggleMobileData() })
            }
        }

        CardSettingItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Simulated Airplane Mode", color = Color.White, fontSize = 12.sp)
                Switch(checked = settings.isAirplaneMode, onCheckedChange = { viewModel.toggleAirplane() })
            }
        }

        CategoryLabel(title = "LOCK SCREEN PIN CODE SECURITY")

        CardSettingItem {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Status: ${if (settings.screenLockPin.isEmpty()) "UNSECURED (No PIN)" else "SECURED with Pin"}",
                    color = if (settings.screenLockPin.isEmpty()) Color.Red else Color.Green,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = formPinCodeInput,
                        onValueChange = {
                            if (it.all { it.isDigit() } && it.length <= 4) formPinCodeInput = it
                        },
                        label = { Text("Set 4-digit PIN", color = Color.Gray, fontSize = 10.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            viewModel.setLockCode(formPinCodeInput)
                            formPinCodeInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C757D))
                    ) {
                        Text("Save PIN", fontSize = 10.sp)
                    }
                    if (settings.screenLockPin.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = {
                            viewModel.setLockCode("")
                            viewModel.unlockPinInput.value = ""
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove PIN", tint = Color.Red)
                        }
                    }
                }
            }
        }

        CategoryLabel(title = "PERSONALIZATION WALLPAPERS")

        CardSettingItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                val previewStyles = listOf("Teal", "Pink", "Green", "Sunset")
                for (idx in 0..3) {
                    Card(
                        modifier = Modifier
                            .size(54.dp)
                            .border(
                                width = if (settings.wallpaperIndex == idx) 2.dp else 0.dp,
                                color = Color.White,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { viewModel.selectWallpaper(idx) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(WallpaperBrushes[idx]),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(previewStyles[idx], color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        CategoryLabel(title = "ABOUT ABOUT OPPO A9 SIMULATOR")

        CardSettingItem {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Model: OPPO A9 HD (Virtual Phone)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Processor: Qualcomm Snapdragon virtual core", color = Color.White, fontSize = 10.sp)
                Text("Operating System: ColorOS 7.2 (Android 10 Base)", color = Color.White, fontSize = 10.sp)
                Text("Simulated Storage: 128 GB", color = Color.White, fontSize = 10.sp)
                Text("Memory RAM: 8 GB", color = Color.White, fontSize = 10.sp)
                Text("Gemini Assistant Model: gemini-3.5-flash", color = Color.White, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MapsAppScreen(viewModel: PhoneViewModel) {
    val endPoint = viewModel.mapEndPoint.collectAsState().value
    val navigating = viewModel.mapNavigating.collectAsState().value
    val distanceMsg = viewModel.mapDistanceMsg.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE5E5E5))
    ) {
        SimulatedAppHeader(
            title = "Google Maps",
            tintColor = Color(0xFF38B000),
            onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color.Blue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Your Active Location (SIM GPS coordinates)", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PinDrop, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        value = endPoint,
                        onValueChange = { viewModel.mapEndPoint.value = it },
                        placeholder = { Text("Search endpoint e.g., Oppo Shop...", fontSize = 10.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                }

                if (!navigating) {
                    Button(
                        onClick = { viewModel.startMapsNavigation() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38B000)),
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    ) {
                        Text("Start simulated Navigation", color = Color.White)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(distanceMsg, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                        Button(
                            onClick = { viewModel.cancelMapsNavigation() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Stop", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(4.dp)
                .background(Color(0xFFE5E5E5)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(Color(0xFFE9F7EF)) // park backdrop

                // Roads
                drawLine(Color.White, Offset(0f, size.height * 0.4f), Offset(size.width, size.height * 0.4f), strokeWidth = 36f)
                drawLine(Color.White, Offset(size.width * 0.3f, 0f), Offset(size.width * 0.3f, size.height), strokeWidth = 28f)
                drawLine(Color.White, Offset(size.width * 0.7f, 0f), Offset(size.width * 0.7f, size.height), strokeWidth = 28f)

                if (navigating) {
                    drawLine(
                        color = Color(0xFF4285F4),
                        start = Offset(size.width * 0.3f, size.height * 0.6f),
                        end = Offset(size.width * 0.3f, size.height * 0.4f),
                        strokeWidth = 14f
                    )
                    drawLine(
                        color = Color(0xFF4285F4),
                        start = Offset(size.width * 0.3f, size.height * 0.4f),
                        end = Offset(size.width * 0.7f, size.height * 0.4f),
                        strokeWidth = 14f
                    )
                    drawLine(
                        color = Color(0xFF4285F4),
                        start = Offset(size.width * 0.7f, size.height * 0.4f),
                        end = Offset(size.width * 0.7f, size.height * 0.2f),
                        strokeWidth = 14f
                    )

                    drawCircle(Color.Blue, radius = 10f, center = Offset(size.width * 0.3f, size.height * 0.6f))
                    drawCircle(Color.Red, radius = 12f, center = Offset(size.width * 0.7f, size.height * 0.2f))
                }
            }

            if (!navigating) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.9f))) {
                    Text("Interactive Blue Path finding will render\nhere once you choose endpoint destination.", color = Color.DarkGray, fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp))
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF263238)),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = Color(0xFF00FFCC), modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Active GPS Guidance: Turn Left on Oppo Highway in 400 yards", color = Color.White, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}


@Composable
fun AppStoreAppScreen(viewModel: PhoneViewModel) {
    val downloadedApps = viewModel.downloadedApps.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F3F5))
    ) {
        SimulatedAppHeader(
            title = "Google Play Store",
            tintColor = Color(0xFFFFB703),
            onBack = { viewModel.currentScreen.value = SimulatedScreen.HomeScreen }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            item {
                Text(
                    text = "SIM-Compatible Installer Hub",
                    color = Color.DarkGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
            }

            val marketApps = listOf(
                MarketAppDef("Phone", "Essential dialer communication platform.", Icons.Default.Phone, Color(0xFF2EC4B6)),
                MarketAppDef("Messages", "Full network cellular SMS messaging.", Icons.Default.Sms, Color(0xFF0077B6)),
                MarketAppDef("Google Assistant", "Interactive chatbot assistant by Gemini.", Icons.Default.ChatBubble, Color(0xFFE63946)),
                MarketAppDef("Chrome", "Browse wikipedia, search Google indexes.", Icons.Default.Language, Color(0xFFFB5607)),
                MarketAppDef("Camera", "Dynamic super high-res portrait snaps.", Icons.Default.PhotoCamera, Color(0xFF4A4E69)),
                MarketAppDef("Photos", "Review Albums, set custom wallpapers.", Icons.Default.Collections, Color(0xFF7209B7)),
                MarketAppDef("Maps", "Simulate GPS navigation with visual path tracking.", Icons.Default.Map, Color(0xFF38B000))
            )

            items(marketApps) { mApp ->
                val installed = mApp.name in downloadedApps
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(mApp.color),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(mApp.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = mApp.name, color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = mApp.desc, color = Color.Gray, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                if (installed) {
                                    viewModel.uninstallAppFromStore(mApp.name)
                                } else {
                                    viewModel.installAppFromStore(mApp.name)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (installed) Color.LightGray else Color(0xFFFFB703),
                                contentColor = if (installed) Color.DarkGray else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = if (installed) "Uninstall" else "Install", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun BottomNavigationBarSimulated(
    modifier: Modifier = Modifier,
    unlocked: Boolean,
    currentScreen: SimulatedScreen,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit
) {
    if (!unlocked) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Color(0xBB000000))
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.scale(0.8f).testTag("sim_back_button")
        ) {
            Icon(
                Icons.Default.ArrowBackIos,
                contentDescription = "Simulated Back Button",
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(
            onClick = onHome,
            modifier = Modifier.scale(1.1f).testTag("sim_home_button")
        ) {
            Icon(
                Icons.Default.RadioButtonChecked,
                contentDescription = "Simulated Home Button",
                tint = Color.White.copy(alpha = 0.95f),
                modifier = Modifier.size(24.dp)
            )
        }

        IconButton(
            onClick = onRecents,
            modifier = Modifier.scale(0.8f).testTag("sim_recents_button")
        ) {
            Icon(
                Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = "Simulated Recents Button",
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// --- Support Data and Composable Helpers ---

data class AppDef(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val onLaunch: () -> Unit
)

data class MarketAppDef(
    val name: String,
    val desc: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun CategoryLabel(title: String) {
    Text(
        text = title,
        color = Color(0xFF00B4D8),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 6.dp)
    )
}

@Composable
fun CardSettingItem(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF25282A)),
        border = BorderStroke(1.dp, Color.White.copy(0.04f))
    ) {
        content()
    }
}

@Composable
fun SearchWebResultCard(title: String, snippet: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2B15).copy(0.05f)),
        border = BorderStroke(1.dp, Color.LightGray.copy(0.4f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, color = Color(0xFF1A0DAB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = snippet, color = Color(0xFF4D5156), fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun OppoWebPageSimulation(viewModel: PhoneViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2B15).copy(alpha = 0.05f)),
        modifier = Modifier.fillMaxWidth().padding(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Welcome to OPPO Official Profile", color = Color(0xFF1E5228), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("The modern Oppo A9 offers premium Quad-Camera sensors, an elegant visual Waterdrop notch, ultra-resilient 5000 mAh battery backup, and dynamic dual SIM network integration powered by Snapdragon performance.", color = Color.DarkGray, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { viewModel.currentScreen.value = SimulatedScreen.AppStoreApp },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E5228))
            ) {
                Text("Explore Custom System Apps on Play Store", color = Color.White)
            }
        }
    }
}

@Composable
fun WikipediaWebPageSimulation() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        modifier = Modifier.fillMaxWidth().padding(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Subscriber Identity Module (SIM) - Wikipedia", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("A subscriber identity module or subscriber identification module (SIM) is an integrated circuit running a card operating system (COS) that is intended to securely store the international mobile subscriber identity (IMSI) number and its key...", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
