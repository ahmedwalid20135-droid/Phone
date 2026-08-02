package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

// Sealed routes for simulated app UI navigation
sealed class SimulatedScreen {
    object LockScreen : SimulatedScreen()
    object HomeScreen : SimulatedScreen()
    object PhoneApp : SimulatedScreen()
    object MessagesApp : SimulatedScreen()
    object AssistantApp : SimulatedScreen()
    object ChromeApp : SimulatedScreen()
    object CameraApp : SimulatedScreen()
    object PhotosApp : SimulatedScreen()
    object SettingsApp : SimulatedScreen()
    object MapsApp : SimulatedScreen()
    object AppStoreApp : SimulatedScreen()
}

data class ActiveCall(
    val phoneNumber: String,
    val contactName: String = "",
    val isIncoming: Boolean = false,
    val isConnected: Boolean = false,
    val startTime: Long = 0,
    val durationSeconds: Int = 0,
    val simSlot: Int = 1,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false
)

class PhoneViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PhoneRepository

    // Settings
    val settingsState = MutableStateFlow<PhoneSettings>(PhoneSettings())
    
    // Contacts, Messages, Call Logs from Room
    val contactsList = MutableStateFlow<List<Contact>>(emptyList())
    val messagesList = MutableStateFlow<List<SmsMessage>>(emptyList())
    val callLogsList = MutableStateFlow<List<CallLog>>(emptyList())

    // Simulated Phone operating state
    val currentScreen = MutableStateFlow<SimulatedScreen>(SimulatedScreen.HomeScreen)
    val unlocked = MutableStateFlow(true) // Is simulated device unlocked?
    val unlockPinInput = MutableStateFlow("")
    val isPinError = MutableStateFlow(false)

    // Sim Tray / Notification info
    val activeSimTrayOpen = MutableStateFlow(false)

    // Current app status / tab status
    val activePhoneTab = MutableStateFlow(0) // 0 = Dialer, 1 = History, 2 = Contacts
    val dialedNumber = MutableStateFlow("")

    // Call state variables
    val activeCall = MutableStateFlow<ActiveCall?>(value = null)
    private var callTimerJob: kotlinx.coroutines.Job? = null

    // Messaging state variables
    val selectedChatNumber = MutableStateFlow<String?>(value = null)
    val smsInputText = MutableStateFlow("")
    val preferredSimSlot = MutableStateFlow(1) // Preferred sending sim: 1 or 2

    // Assistant App state
    val assistantConversation = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf("Hello! I am your visual Google Assistant powered by Gemini API. Ask me anything!" to false)
    )
    val assistantLoading = MutableStateFlow(false)
    val assistantInput = MutableStateFlow("")

    // Web navigation
    val searchInputWeb = MutableStateFlow("")
    val activeWebUrl = MutableStateFlow("google.com")
    val webHistoryStack = MutableStateFlow<List<String>>(listOf("google.com"))

    // Camera values
    val cameraZoom = MutableStateFlow(1.0f)
    val cameraFilter = MutableStateFlow("Normal") // Normal, Retro, Emerald, Mono
    val snappedPictures = MutableStateFlow<List<String>>(emptyList()) // Simulated picture categories or visual descriptions

    // Navigation Drawer / Play Store downloads
    val downloadedApps = MutableStateFlow<Set<String>>(setOf("Phone", "Messages", "Google Assistant", "Chrome", "Camera", "Photos", "Settings", "Maps", "Play Store"))

    // Map navigation
    val mapStartPoint = MutableStateFlow("Your Location")
    val mapEndPoint = MutableStateFlow("")
    val mapNavigating = MutableStateFlow(false)
    val mapDistanceMsg = MutableStateFlow<String>("")

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = PhoneRepository(database.phoneDao())

        // Connect flows to Database changes
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                if (settings != null) {
                    settingsState.value = settings
                    if (settings.screenLockPin.isNotEmpty() && settings.isDeviceLocked) {
                        unlocked.value = false
                        currentScreen.value = SimulatedScreen.LockScreen
                    }
                } else {
                    // Pre-seed a default row if database is empty or not yet completed callback
                    val initSet = PhoneSettings()
                    repository.saveSettings(initSet)
                    settingsState.value = initSet
                }
            }
        }

        viewModelScope.launch {
            repository.allContacts.collect { contacts ->
                contactsList.value = contacts
            }
        }

        viewModelScope.launch {
            repository.allMessages.collect { messages ->
                messagesList.value = messages
            }
        }

        viewModelScope.launch {
            repository.allCallLogs.collect { logs ->
                callLogsList.value = logs
            }
        }

        // Initialize snapped stock images
        snappedPictures.value = listOf(
            "Retro Sunset Beach",
            "ColorOS Abstract Green",
            "Misty Mountain Peaks",
            "Cosmic Neon Grid"
        )
    }

    // --- Wallpaper / Themes ---
    fun selectWallpaper(index: Int) {
        viewModelScope.launch {
            val updated = settingsState.value.copy(wallpaperIndex = index)
            repository.saveSettings(updated)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val updated = settingsState.value.copy(isDarkTheme = !settingsState.value.isDarkTheme)
            repository.saveSettings(updated)
        }
    }

    // --- Lock Screen ---
    fun toggleDeviceLock(lock: Boolean) {
        viewModelScope.launch {
            val updated = settingsState.value.copy(isDeviceLocked = lock)
            repository.saveSettings(updated)
            if (lock) {
                unlocked.value = false
                currentScreen.value = SimulatedScreen.LockScreen
            }
        }
    }

    fun setLockCode(pin: String) {
        viewModelScope.launch {
            val updated = settingsState.value.copy(screenLockPin = pin, isDeviceLocked = pin.isNotEmpty())
            repository.saveSettings(updated)
        }
    }

    fun handleUnlockPinValue(pin: String) {
        if (unlockPinInput.value.length < 4) {
            unlockPinInput.value += pin
        }
        if (unlockPinInput.value.length == 4) {
            if (unlockPinInput.value == settingsState.value.screenLockPin) {
                unlocked.value = true
                currentScreen.value = SimulatedScreen.HomeScreen
                unlockPinInput.value = ""
                isPinError.value = false
            } else {
                isPinError.value = true
                viewModelScope.launch {
                    delay(1200)
                    unlockPinInput.value = ""
                    isPinError.value = false
                }
            }
        }
    }

    // --- Settings / Hardware controls ---
    fun toggleSimSlot(slot: Int, insert: Boolean) {
        viewModelScope.launch {
            val current = settingsState.value
            val updated = if (slot == 1) {
                current.copy(isSim1Inserted = insert)
            } else {
                current.copy(isSim2Inserted = insert)
            }
            repository.saveSettings(updated)
        }
    }

    fun updateCarrierName(slot: Int, name: String) {
        viewModelScope.launch {
            val current = settingsState.value
            val updated = if (slot == 1) {
                current.copy(carrier1Name = name)
            } else {
                current.copy(carrier2Name = name)
            }
            repository.saveSettings(updated)
        }
    }

    fun updateSimPhoneNumber(slot: Int, number: String) {
        viewModelScope.launch {
            val current = settingsState.value
            val updated = if (slot == 1) {
                current.copy(phoneNumber1 = number)
            } else {
                current.copy(phoneNumber2 = number)
            }
            repository.saveSettings(updated)
        }
    }

    fun toggleWifi() {
        viewModelScope.launch {
            val updated = settingsState.value.copy(isWifiEnabled = !settingsState.value.isWifiEnabled)
            repository.saveSettings(updated)
        }
    }

    fun toggleMobileData() {
        viewModelScope.launch {
            val updated = settingsState.value.copy(isMobileDataEnabled = !settingsState.value.isMobileDataEnabled)
            repository.saveSettings(updated)
        }
    }

    fun toggleAirplane() {
        viewModelScope.launch {
            val updated = settingsState.value.copy(
                isAirplaneMode = !settingsState.value.isAirplaneMode,
                // Automatically toggle wifi/data in airplane if true
                isWifiEnabled = if (!settingsState.value.isAirplaneMode) false else settingsState.value.isWifiEnabled,
                isMobileDataEnabled = if (!settingsState.value.isAirplaneMode) false else settingsState.value.isMobileDataEnabled
            )
            repository.saveSettings(updated)
        }
    }

    // --- Dialer & Simulated Calls ---
    fun appendDialValue(char: String) {
        dialedNumber.value += char
    }

    fun deleteDialDigit() {
        if (dialedNumber.value.isNotEmpty()) {
            dialedNumber.value = dialedNumber.value.dropLast(1)
        }
    }

    fun startOutgoingCall(number: String) {
        if (number.isEmpty()) return
        
        // Find if contact exists
        viewModelScope.launch {
            val contact = repository.getContactByNumber(number)
            val name = contact?.name ?: "Unknown Number"
            val targetSim = if (settingsState.value.isSim1Inserted) 1 else if (settingsState.value.isSim2Inserted) 2 else 0

            if (targetSim == 0 && !settingsState.value.isAirplaneMode) {
                // If no sim, print notice then dismiss
                activeCall.value = ActiveCall(number, name, isIncoming = false, isConnected = false, simSlot = 1)
                delay(3000)
                endActiveCall()
                return@launch
            }

            activeCall.value = ActiveCall(
                phoneNumber = number,
                contactName = name,
                isIncoming = false,
                isConnected = false,
                startTime = System.currentTimeMillis(),
                simSlot = if (targetSim == 0) 1 else targetSim
            )

            // Ringing simulation for 2 seconds, then connects
            delay(2000)
            activeCall.value = activeCall.value?.copy(isConnected = true, startTime = System.currentTimeMillis())
            
            // Add outgoing log
            repository.insertCallLog(
                CallLog(
                    phoneNumber = number,
                    contactName = name,
                    type = "OUTGOING",
                    simSlot = targetSim
                )
            )

            // Start ticking duration
            startCallTimer()

            // Trigger random automated conversation simulation when active
            simulateIncomingCallAnswerFlow(number)
        }
    }

    private fun startCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (activeCall.value?.isConnected == true) {
                delay(1000)
                activeCall.value = activeCall.value?.let {
                    it.copy(durationSeconds = it.durationSeconds + 1)
                }
            }
        }
    }

    private fun simulateIncomingCallAnswerFlow(number: String) {
        viewModelScope.launch {
            delay(4000) // 4 seconds into conversation
            val current = activeCall.value
            if (current != null && current.isConnected) {
                // If calling support or mom or custom numbers
                val textResponse = when {
                    number.contains("OPPO") || number.contains("1800") -> "Hello and thank you for calling Oppo Technical Support. Ready to guide your device setup!"
                    number.contains("123") || number.lowercase().contains("mom") -> "Oh honey, thanks for calling! How's your digital simulator running?"
                    number.contains("GOOGLE") || number.contains("999") -> "Google Assistant Voice Response: Connection established. Try our UI Assistant App!"
                    else -> "Simulated Operator: The party you dialed is currently testing their simulator and cannot reply."
                }
                // Log can be monitored or printed
            }
        }
    }

    fun acceptIncomingCall() {
        val current = activeCall.value ?: return
        viewModelScope.launch {
            activeCall.value = current.copy(isConnected = true, startTime = System.currentTimeMillis())
            repository.insertCallLog(
                CallLog(
                    phoneNumber = current.phoneNumber,
                    contactName = current.contactName,
                    type = "INCOMING",
                    simSlot = current.simSlot
                )
            )
            startCallTimer()
            simulateIncomingCallAnswerFlow(current.phoneNumber)
        }
    }

    fun endActiveCall() {
        callTimerJob?.cancel()
        activeCall.value = null
    }

    fun triggerSimulatedIncomingCall(phoneNumber: String, name: String) {
        viewModelScope.launch {
            val targetSim = if (settingsState.value.isSim1Inserted) 1 else if (settingsState.value.isSim2Inserted) 2 else 0
            if (targetSim == 0) {
                // No SIM card, cannot accept
                return@launch
            }
            activeCall.value = ActiveCall(
                phoneNumber = phoneNumber,
                contactName = name,
                isIncoming = true,
                isConnected = false,
                simSlot = targetSim
            )
        }
    }

    fun toggleMuteCall() {
        activeCall.value = activeCall.value?.let {
            it.copy(isMuted = !it.isMuted)
        }
    }

    fun toggleSpeakerCall() {
        activeCall.value = activeCall.value?.let {
            it.copy(isSpeakerOn = !it.isSpeakerOn)
        }
    }

    fun clearCallLogs() {
        viewModelScope.launch {
            repository.clearCallLogs()
        }
    }

    // --- Contacts Logic ---
    fun addContact(name: String, number: String, email: String, isSim: Boolean) {
        viewModelScope.launch {
            val defaultColors = listOf(0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5, 0xFF2196F3, 0xFF009688, 0xFF4CAF50, 0xFFFF9800)
            val randomColor = defaultColors[Random.nextInt(defaultColors.size)].toInt()
            repository.insertContact(
                Contact(
                    name = name,
                    phoneNumber = number,
                    email = email,
                    isSimContact = isSim,
                    simSlot = preferredSimSlot.value,
                    avatarColor = randomColor
                )
            )
        }
    }

    fun removeContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    // --- SMS / Text messages app ---
    fun selectActiveChat(number: String) {
        selectedChatNumber.value = number
    }

    fun deleteConversation(number: String) {
        viewModelScope.launch {
            repository.deleteConversation(number)
        }
    }

    fun sendSmsMessage(recipientNumber: String, body: String) {
        if (body.trim().isEmpty()) return
        
        viewModelScope.launch {
            val targetSlot = preferredSimSlot.value
            val isSimActive = if (targetSlot == 1) settingsState.value.isSim1Inserted else settingsState.value.isSim2Inserted

            if (!isSimActive && !settingsState.value.isAirplaneMode) {
                // Out of network error
                repository.insertMessage(
                    SmsMessage(
                        contactNumber = recipientNumber,
                        body = "⚠️ Network Error: SIM slot $targetSlot is empty. Message sending failed.",
                        isIncoming = true,
                        simSlot = targetSlot
                    )
                )
                return@launch
            }
            if (settingsState.value.isAirplaneMode) {
                repository.insertMessage(
                    SmsMessage(
                        contactNumber = recipientNumber,
                        body = "⚠️ Message failed: Airplane mode is active.",
                        isIncoming = true,
                        simSlot = targetSlot
                    )
                )
                return@launch
            }

            // Insert sent message
            val msg = SmsMessage(
                contactNumber = recipientNumber,
                body = body,
                isIncoming = false,
                simSlot = targetSlot
            )
            repository.insertMessage(msg)
            smsInputText.value = ""

            // Trigger Simulated Auto-reply based on whom we message
            delay(1500)
            val replyBody = when {
                recipientNumber.contains("123") || recipientNumber.lowercase().contains("mom") -> {
                    val momReplies = listOf(
                        "Ok darling, talk to you soon!",
                        "Aww, love your simulator!",
                        "Have a beautiful day sweetie, did you eat?",
                        "That sounds fancy! Call me later."
                    )
                    momReplies[Random.nextInt(momReplies.size)]
                }
                recipientNumber.contains("OPPO") || recipientNumber.contains("1800") -> {
                    "Oppo Automated Agent: Thank you for your feedback. We are pleased to support your ColorOS virtual experience!"
                }
                recipientNumber.contains("GOOGLE") || recipientNumber.contains("999") -> {
                    "Google Assistant Gateway: Command received. Running tests."
                }
                else -> {
                    "Simulated Echo Service: Message received: \"$body\". SIM slot $targetSlot is connected with excellent LTE signal."
                }
            }

            repository.insertMessage(
                SmsMessage(
                    contactNumber = recipientNumber,
                    body = replyBody,
                    isIncoming = true,
                    simSlot = targetSlot
                )
            )
        }
    }

    // --- Google Assistant Widget / App ---
    fun triggerAssistantQuery() {
        val query = assistantInput.value.trim()
        if (query.isEmpty()) return

        assistantConversation.value = assistantConversation.value + (query to true)
        assistantInput.value = ""
        assistantLoading.value = true

        viewModelScope.launch {
            val networkState = "SIM1: ${if (settingsState.value.isSim1Inserted) settingsState.value.carrier1Name else "Empty"}, SIM2: ${if (settingsState.value.isSim2Inserted) settingsState.value.carrier2Name else "Empty"}, Wi-Fi: ${if (settingsState.value.isWifiEnabled) "On" else "Off"}, Wallpaper: ${settingsState.value.wallpaperIndex}"
            val responseText = GeminiService.getAssistantResponse(query, networkState)
            
            assistantConversation.value = assistantConversation.value + (responseText to false)
            assistantLoading.value = false
        }
    }

    fun quickSearch(query: String) {
        if (query.trim().isEmpty()) return
        searchInputWeb.value = query
        activeWebUrl.value = "google.com/search?q=${query.replace(" ", "+")}"
        webHistoryStack.value = webHistoryStack.value + activeWebUrl.value
        currentScreen.value = SimulatedScreen.ChromeApp
    }

    fun changeWebUrl(url: String) {
        activeWebUrl.value = url
        webHistoryStack.value = webHistoryStack.value + url
    }

    fun goBackWeb() {
        val currentStack = webHistoryStack.value
        if (currentStack.size > 1) {
            val poppedStack = currentStack.dropLast(1)
            webHistoryStack.value = poppedStack
            activeWebUrl.value = poppedStack.last()
        }
    }

    // --- Camera Snaps ---
    fun capturePhoto() {
        val count = snappedPictures.value.size + 1
        val newPhotoTitle = when (cameraFilter.value) {
            "Retro" -> "Retro Creamy Shot #$count"
            "Emerald" -> "Emerald Forest Snap #$count"
            "Mono" -> "Classic Noir Portrait #$count"
            else -> "Super Quad-cam Snap #$count"
        }
        val currentZoom = cameraZoom.value
        val fullTitle = "$newPhotoTitle (${currentZoom}x Zoom)"
        
        snappedPictures.value = snappedPictures.value + fullTitle
    }

    fun clearPhotos() {
        snappedPictures.value = emptyList()
    }

    // --- Google Maps Navigation ---
    fun startMapsNavigation() {
        val end = mapEndPoint.value.trim()
        if (end.isEmpty()) return

        mapNavigating.value = true
        mapDistanceMsg.value = "Calculating best route..."

        viewModelScope.launch {
            delay(1500)
            val distances = listOf("5.4 miles via Google Hwy (12 mins)", "7.2 miles via ColorOS Ave (16 mins)", "4.8 miles via SIM Bypass (10 mins)")
            mapDistanceMsg.value = "Route found! ${distances[Random.nextInt(distances.size)]}"
        }
    }

    fun cancelMapsNavigation() {
        mapNavigating.value = false
        mapDistanceMsg.value = ""
        mapEndPoint.value = ""
    }

    // --- Play Store / Install System apps ---
    fun installAppFromStore(appName: String) {
        downloadedApps.value = downloadedApps.value + appName
    }

    fun uninstallAppFromStore(appName: String) {
        if (appName !in listOf("Phone", "Messages", "Play Store", "Settings")) {
            downloadedApps.value = downloadedApps.value - appName
        }
    }
}
