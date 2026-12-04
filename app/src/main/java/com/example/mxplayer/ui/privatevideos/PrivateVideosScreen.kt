package com.example.mxplayer.ui.privatevideos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mxplayer.data.AuthPreferences
import com.example.mxplayer.data.VideoItem

enum class PinFlowState {
    NEW_USER_REGISTER,
    ENTER_PIN,
    SET_PIN,
    CONFIRM_PIN,
    SECURITY_SETUP,
    FORGOT_PIN,
    UNLOCKED_GALLERY
}

@Composable
fun PrivateVideosScreen(
    authPrefs: AuthPreferences,
    allVideos: List<VideoItem>,
    privateVideoUris: Set<String>,
    onTogglePrivateVideo: (VideoItem) -> Unit,
    onPlayVideo: (VideoItem, List<VideoItem>) -> Unit,
    onBack: () -> Unit,
    isPlayerActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    var flowState by remember {
        mutableStateOf(
            if (!authPrefs.isRegisteredUser) PinFlowState.NEW_USER_REGISTER
            else if (authPrefs.isPinSet) PinFlowState.ENTER_PIN
            else PinFlowState.SET_PIN
        )
    }

    var enteredPin by remember { mutableStateOf("") }
    var tempPin by remember { mutableStateOf("") }
    var pinSetFromForgot by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showAddVideoDialog by remember { mutableStateOf(false) }

    // State for New User Registration
    var regTab by remember { mutableStateOf(0) } // 0 = Email, 1 = Phone
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPetName by remember { mutableStateOf("") }
    var regDob by remember { mutableStateOf("") }

    // State for Security Setup & Forgot PIN
    var securityPetName by remember { mutableStateOf("") }
    var securityDob by remember { mutableStateOf("") }

    // Combine manually added private videos and sample private videos
    val privateVideos = remember(allVideos, privateVideoUris) {
        allVideos.filter { video ->
            privateVideoUris.contains(video.uri.toString()) || video.title.contains("private", ignoreCase = true)
        }
    }

    val availableToAddVideos = remember(allVideos, privateVideos) {
        allVideos.filter { video -> !privateVideos.contains(video) }
    }

    fun navigateBackStep() {
        enteredPin = ""
        errorMessage = null
        when (flowState) {
            PinFlowState.FORGOT_PIN -> {
                securityPetName = ""
                securityDob = ""
                flowState = PinFlowState.ENTER_PIN
            }
            PinFlowState.CONFIRM_PIN, PinFlowState.SECURITY_SETUP -> {
                flowState = PinFlowState.SET_PIN
            }
            PinFlowState.SET_PIN -> {
                if (pinSetFromForgot) {
                    pinSetFromForgot = false
                    flowState = PinFlowState.ENTER_PIN
                } else {
                    onBack()
                }
            }
            else -> onBack()
        }
    }

    BackHandler(enabled = !isPlayerActive) {
        navigateBackStep()
    }

    fun handleNumpadPress(digit: String) {
        errorMessage = null
        if (digit == "DEL") {
            if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
            return
        }
        if (enteredPin.length < 4) {
            enteredPin += digit
            if (enteredPin.length == 4) {
                when (flowState) {
                    PinFlowState.ENTER_PIN -> {
                        if (authPrefs.verifyPin(enteredPin)) {
                            flowState = PinFlowState.UNLOCKED_GALLERY
                            enteredPin = ""
                        } else {
                            errorMessage = "Incorrect PIN. Please try again."
                            enteredPin = ""
                        }
                    }
                    PinFlowState.SET_PIN -> {
                        tempPin = enteredPin
                        enteredPin = ""
                        flowState = PinFlowState.CONFIRM_PIN
                    }
                    PinFlowState.CONFIRM_PIN -> {
                        if (enteredPin == tempPin) {
                            authPrefs.setPin(enteredPin)
                            enteredPin = ""
                            pinSetFromForgot = false
                            flowState = if (authPrefs.hasSecurityDetails) {
                                PinFlowState.UNLOCKED_GALLERY
                            } else {
                                securityPetName = ""
                                securityDob = ""
                                PinFlowState.SECURITY_SETUP
                            }
                        } else {
                            errorMessage = "PINs do not match. Set PIN again."
                            enteredPin = ""
                            flowState = PinFlowState.SET_PIN
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF00E5FF),
        unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(16.dp)
    ) {
        when (flowState) {
            PinFlowState.NEW_USER_REGISTER -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { navigateBackStep() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Private Videos Registration", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("New User Access", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Register and set recovery details to protect your private videos", color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)

                            Spacer(modifier = Modifier.height(16.dp))

                            TabRow(
                                selectedTabIndex = regTab,
                                containerColor = Color(0xFF2A2A2A),
                                contentColor = Color(0xFF00E5FF)
                            ) {
                                Tab(
                                    selected = regTab == 0,
                                    onClick = { regTab = 0 },
                                    text = { Text("Email Sign Up", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                                )
                                Tab(
                                    selected = regTab == 1,
                                    onClick = { regTab = 1 },
                                    text = { Text("Phone Sign Up", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (regTab == 0) {
                                OutlinedTextField(
                                    value = regEmail,
                                    onValueChange = { regEmail = it; errorMessage = null },
                                    label = { Text("Email Address") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF00E5FF)) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = { regPhone = it; errorMessage = null },
                                    label = { Text("Mobile Phone Number") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF00E5FF)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it; errorMessage = null },
                                label = { Text("Account Password") },
                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = Color(0xFF00E5FF)) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = regPetName,
                                onValueChange = { regPetName = it; errorMessage = null },
                                label = { Text("Pet Name") },
                                leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null, tint = Color(0xFF00E5FF)) },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = regDob,
                                onValueChange = { regDob = it; errorMessage = null },
                                label = { Text("Date of Birth (DD/MM/YYYY)") },
                                leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null, tint = Color(0xFF00E5FF)) },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            errorMessage?.let { err ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(err, color = Color.Red, fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    when {
                                        regTab == 0 && !regEmail.contains("@") -> {
                                            errorMessage = "Enter a valid email address"
                                        }
                                        regTab == 1 && regPhone.trim().length < 8 -> {
                                            errorMessage = "Enter a valid phone number"
                                        }
                                        regPassword.length < 4 -> {
                                            errorMessage = "Password must be at least 4 characters"
                                        }
                                        regPetName.isBlank() -> {
                                            errorMessage = "Enter your pet name for PIN recovery"
                                        }
                                        regDob.isBlank() -> {
                                            errorMessage = "Enter your date of birth for PIN recovery"
                                        }
                                        else -> {
                                            if (regTab == 0) {
                                                val name = regEmail.trim().substringBefore("@")
                                                authPrefs.register(regEmail.trim(), name, regPetName.trim(), regDob.trim())
                                            } else {
                                                authPrefs.loginWithPhone(regPhone.trim())
                                                authPrefs.saveSecurityDetails(regPetName.trim(), regDob.trim())
                                            }
                                            enteredPin = ""
                                            pinSetFromForgot = false
                                            flowState = PinFlowState.SET_PIN
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Register & Set New PIN", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
            PinFlowState.ENTER_PIN -> {
                PinNumpadView(
                    title = "Private Videos",
                    subtitle = "Enter your 4-digit PIN to access private videos",
                    enteredPin = enteredPin,
                    errorMessage = errorMessage,
                    onBack = { navigateBackStep() },
                    onKeyPress = { handleNumpadPress(it) },
                    onForgotPinClick = {
                        securityPetName = ""
                        securityDob = ""
                        errorMessage = null
                        flowState = PinFlowState.FORGOT_PIN
                    }
                )
            }
            PinFlowState.SET_PIN -> {
                PinNumpadView(
                    title = "Set New PIN",
                    subtitle = "Create a 4-digit PIN for your Private Videos",
                    enteredPin = enteredPin,
                    errorMessage = errorMessage,
                    onBack = { navigateBackStep() },
                    onKeyPress = { handleNumpadPress(it) },
                    onForgotPinClick = null
                )
            }
            PinFlowState.CONFIRM_PIN -> {
                PinNumpadView(
                    title = "Confirm New PIN",
                    subtitle = "Confirm your 4-digit PIN",
                    enteredPin = enteredPin,
                    errorMessage = errorMessage,
                    onBack = { navigateBackStep() },
                    onKeyPress = { handleNumpadPress(it) },
                    onForgotPinClick = null
                )
            }
            PinFlowState.SECURITY_SETUP -> {
                SecurityDetailsView(
                    title = "Security Details",
                    subtitle = "Add your Pet Name and Date of Birth so you can recover your PIN if forgotten",
                    buttonText = "Save & Open Private Folder",
                    petName = securityPetName,
                    dateOfBirth = securityDob,
                    errorMessage = errorMessage,
                    onPetNameChange = { securityPetName = it; errorMessage = null },
                    onDobChange = { securityDob = it; errorMessage = null },
                    onBack = { navigateBackStep() },
                    onSubmit = {
                        when {
                            securityPetName.isBlank() -> errorMessage = "Please enter your pet name"
                            securityDob.isBlank() -> errorMessage = "Please enter your date of birth"
                            else -> {
                                authPrefs.saveSecurityDetails(securityPetName, securityDob)
                                errorMessage = null
                                flowState = PinFlowState.UNLOCKED_GALLERY
                            }
                        }
                    },
                    secondaryActionText = null,
                    onSecondaryAction = null
                )
            }
            PinFlowState.FORGOT_PIN -> {
                SecurityDetailsView(
                    title = "Forgot PIN",
                    subtitle = "Enter your security details to reset your Private Folder PIN",
                    buttonText = "Verify & Reset PIN",
                    petName = securityPetName,
                    dateOfBirth = securityDob,
                    errorMessage = errorMessage,
                    onPetNameChange = { securityPetName = it; errorMessage = null },
                    onDobChange = { securityDob = it; errorMessage = null },
                    onBack = { navigateBackStep() },
                    onSubmit = {
                        when {
                            !authPrefs.hasSecurityDetails -> {
                                errorMessage = "No security details saved for this account."
                            }
                            securityPetName.isBlank() || securityDob.isBlank() -> {
                                errorMessage = "Please enter both Pet Name and Date of Birth"
                            }
                            authPrefs.verifySecurityDetails(securityPetName, securityDob) -> {
                                securityPetName = ""
                                securityDob = ""
                                enteredPin = ""
                                errorMessage = null
                                pinSetFromForgot = true
                                flowState = PinFlowState.SET_PIN
                            }
                            else -> {
                                errorMessage = "Pet Name or Date of Birth does not match"
                            }
                        }
                    },
                    secondaryActionText = "Back to PIN Screen",
                    onSecondaryAction = { navigateBackStep() }
                )
            }
            PinFlowState.UNLOCKED_GALLERY -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        IconButton(onClick = { navigateBackStep() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Private Videos",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { showAddVideoDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Videos", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    if (privateVideos.isEmpty()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No Private Videos Added Yet", color = Color.Gray, fontSize = 16.sp)
                                Text("Tap '+ Add Videos' above to select videos for your private folder.", color = Color.Gray.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { showAddVideoDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Videos Now", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(privateVideos) { video ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(50.dp)
                                                .background(Color(0xFF8B5CF6).copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                                                .clickable { onPlayVideo(video, privateVideos) }
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8B5CF6))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onPlayVideo(video, privateVideos) }
                                        ) {
                                            Text(video.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                                            Text("${video.formattedSize} • ${video.formattedDuration}", color = Color.Gray, fontSize = 12.sp)
                                        }
                                        IconButton(onClick = { onPlayVideo(video, privateVideos) }) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Play Video", tint = Color(0xFF00E5FF))
                                        }
                                        IconButton(onClick = { onTogglePrivateVideo(video) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove from Private", tint = Color.Red.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddVideoDialog) {
            AlertDialog(
                onDismissRequest = { showAddVideoDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = {
                    Text("Add Videos to Private Folder", color = Color.White, fontWeight = FontWeight.Bold)
                },
                text = {
                    Box(modifier = Modifier.height(320.dp)) {
                        if (availableToAddVideos.isEmpty()) {
                            Text("No videos available to add.", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(availableToAddVideos) { vid ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF2A2A2A), shape = RoundedCornerShape(8.dp))
                                            .padding(10.dp)
                                    ) {
                                        Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFF00E5FF))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(vid.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                            Text("${vid.formattedSize} • ${vid.formattedDuration}", color = Color.Gray, fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = {
                                                onTogglePrivateVideo(vid)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("+ Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showAddVideoDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
fun PinNumpadView(
    title: String,
    subtitle: String,
    enteredPin: String,
    errorMessage: String?,
    onBack: () -> Unit,
    onKeyPress: (String) -> Unit,
    onForgotPinClick: (() -> Unit)?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .background(Color(0xFF00E5FF).copy(alpha = 0.15f), shape = CircleShape)
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(36.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(subtitle, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(20.dp))

        // 4 PIN Dots
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(4) { idx ->
                val filled = idx < enteredPin.length
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(16.dp)
                        .background(if (filled) Color(0xFF00E5FF) else Color.Transparent, shape = CircleShape)
                        .border(2.dp, Color(0xFF00E5FF), shape = CircleShape)
                )
            }
        }

        errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(err, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3x4 Numpad
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL")
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            keys.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    row.forEach { k ->
                        if (k.isEmpty()) {
                            Spacer(modifier = Modifier.size(64.dp))
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .size(60.dp)
                                    .background(Color(0xFF1E1E1E), shape = CircleShape)
                                    .border(1.dp, Color.Gray.copy(alpha = 0.3f), shape = CircleShape)
                                    .clickable { onKeyPress(k) }
                            ) {
                                if (k == "DEL") {
                                    Icon(Icons.Default.Backspace, contentDescription = "Delete", tint = Color.White)
                                } else {
                                    Text(k, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (onForgotPinClick != null) {
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onForgotPinClick) {
                Text("Forgot PIN?", color = Color(0xFF00E5FF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SecurityDetailsView(
    title: String,
    subtitle: String,
    buttonText: String,
    petName: String,
    dateOfBirth: String,
    errorMessage: String?,
    onPetNameChange: (String) -> Unit,
    onDobChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    secondaryActionText: String?,
    onSecondaryAction: (() -> Unit)?
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF00E5FF),
        unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(56.dp))

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = subtitle,
            color = Color.Gray,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = petName,
            onValueChange = onPetNameChange,
            label = { Text("Pet Name") },
            leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null, tint = Color(0xFF00E5FF)) },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = dateOfBirth,
            onValueChange = onDobChange,
            label = { Text("Date of Birth (DD/MM/YYYY)") },
            leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null, tint = Color(0xFF00E5FF)) },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(err, color = Color.Red, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onSubmit,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        if (secondaryActionText != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onSecondaryAction) {
                Text(secondaryActionText, color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}
