package com.joha.condominio

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.russhwolf.settings.Settings
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val Blue = Color(0xFF2878FF)
private val Night = Color(0xFF101116)
private val NightSurface = Color(0xFF1B1C23)
private val NightElevated = Color(0xFF292A32)
private const val APP_VERSION = "1.2.0"
private val settings = Settings()

@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
) {
    val language = LocalAppLanguage.current
    MaterialText(
        text = localizedText(text, language),
        modifier = modifier,
        color = if (color == Color.Unspecified) LocalContentColor.current else color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

@Composable
private fun readableTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedLabelColor = Blue,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedBorderColor = Blue,
    unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
    cursorColor = Blue,
)

@Composable
fun App() {
    var language by remember {
        mutableStateOf(AppLanguage.fromCode(settings.getString("app_language", "es")))
    }
    var darkMode by remember {
        mutableStateOf(
            if (settings.getInt("ui_design_version", 0) < 1) {
                settings.putInt("ui_design_version", 1)
                settings.putBoolean("dark_mode", true)
                true
            } else {
                settings.getBoolean("dark_mode", true)
            },
        )
    }
    MaterialTheme(
        colorScheme = if (darkMode) {
            darkColorScheme(
                primary = Blue,
                onPrimary = Color.White,
                background = Night,
                onBackground = Color(0xFFF7F7FA),
                surface = NightSurface,
                onSurface = Color(0xFFF7F7FA),
                surfaceVariant = NightElevated,
                onSurfaceVariant = Color(0xFFA8A9B2),
                secondaryContainer = NightElevated,
                onSecondaryContainer = Color.White,
            )
        } else {
            lightColorScheme(primary = Blue)
        },
    ) {
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
        ) {
            CondoApp(
                darkMode = darkMode,
                language = language,
                onLanguageChange = {
                    language = it
                    settings.putString("app_language", it.code)
                },
                onDarkModeChange = {
                    darkMode = it
                    settings.putBoolean("dark_mode", it)
                },
            )
        }
    }
}

private enum class Tab { HOME, SERVICES, NOTICES, SETTINGS, SEARCH, PROFILE }

private data class NavigationDestination(val tab: Tab, val label: String, val icon: ImageVector)

@Composable
private fun CondoNavigationBar(
    selectedTab: Tab,
    darkMode: Boolean,
    onSelect: (Tab) -> Unit,
) {
    val destinations = listOf(
        NavigationDestination(Tab.HOME, "Inicio", Icons.Default.Home),
        NavigationDestination(Tab.NOTICES, "Avisos", Icons.Default.Notifications),
        NavigationDestination(Tab.SERVICES, "Servicios", Icons.Default.Apartment),
        NavigationDestination(Tab.SEARCH, "Buscar", Icons.Default.Search),
        NavigationDestination(Tab.PROFILE, "Perfil", Icons.Default.Person),
    )
    val barColor = if (darkMode) NightSurface else MaterialTheme.colorScheme.surface

    Box(
        Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(92.dp),
    ) {
        Row(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(72.dp)
                .background(barColor)
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            destinations.forEach { destination ->
                val selected = selectedTab == destination.tab
                val lift by animateDpAsState(
                    targetValue = if (selected) (-12).dp else 0.dp,
                    animationSpec = tween(280),
                    label = "navigationLift",
                )
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 0.94f,
                    animationSpec = tween(280),
                    label = "navigationScale",
                )
                Column(
                    Modifier.weight(1f).fillMaxHeight().clickable { onSelect(destination.tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val iconBox = Modifier
                        .offset(y = lift)
                        .size(if (selected) 54.dp else 40.dp)
                    Box(
                        if (selected) {
                            iconBox.background(barColor, CircleShape)
                                .border(2.dp, Blue, CircleShape)
                                .padding(5.dp)
                                .background(Blue.copy(alpha = 0.16f), CircleShape)
                        } else {
                            iconBox
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            destination.icon,
                            contentDescription = destination.label,
                            tint = if (selected) Blue else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp).scale(scale),
                        )
                    }
                    Text(
                        destination.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CondoApp(
    darkMode: Boolean,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
) {
    val api = remember { CondoApi() }
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<AuthResponse?>(null) }
    var profilePhotoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var guestMode by remember { mutableStateOf(false) }
    var registering by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var noticesError by remember { mutableStateOf("") }
    var pushMessage by remember { mutableStateOf("") }
    var pushEnabled by remember { mutableStateOf(settings.getBoolean("push_enabled", false)) }
    var notificationsOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var requestedService by remember { mutableStateOf<String?>(null) }
    val notices = remember { mutableStateListOf<Notice>() }
    val appNotifications = remember { mutableStateListOf<AppNotification>() }
    val requestNativePushToken = rememberNativePushRegistration(
        onTokenReady = { deviceToken ->
            val authToken = session?.access_token
            if (authToken == null) {
                pushMessage = "Inicia sesión para activar notificaciones."
            } else {
                scope.launch {
                    try {
                        api.registerPushToken(authToken, deviceToken, nativePushPlatform)
                        settings.putString("push_device_token", deviceToken)
                        settings.putBoolean("push_enabled", true)
                        pushEnabled = true
                        pushMessage = "Notificaciones activadas."
                    } catch (e: Exception) {
                        pushMessage = e.message ?: "No se pudo registrar el dispositivo."
                    }
                }
            }
        },
        onError = { pushMessage = it },
    )

    fun togglePush(enabled: Boolean) {
        val authToken = session?.access_token
        if (authToken == null) {
            pushMessage = "Inicia sesión como residente para activar notificaciones."
            return
        }
        if (enabled) {
            scope.launch {
                try {
                    if (!api.pushConfig(authToken).available) {
                        pushMessage = "Configura Firebase en el backend antes de activar push."
                        return@launch
                    }
                    requestNativePushToken()
                } catch (e: Exception) {
                    pushMessage = e.message ?: "No se pudo comprobar la configuración push."
                }
            }
        } else {
            val deviceToken = settings.getString("push_device_token", "")
            if (deviceToken.isBlank()) {
                settings.putBoolean("push_enabled", false)
                pushEnabled = false
                pushMessage = ""
                return
            }
            scope.launch {
                try {
                    api.unregisterPushToken(authToken, deviceToken, nativePushPlatform)
                    settings.putString("push_device_token", "")
                    settings.putBoolean("push_enabled", false)
                    pushEnabled = false
                    pushMessage = ""
                } catch (e: Exception) {
                    pushMessage = e.message ?: "No se pudo desactivar este dispositivo."
                }
            }
        }
    }

    if (session == null && !guestMode) {
        LoginScreen(
            registering = registering,
            busy = busy,
            error = error,
            onToggleMode = { registering = !registering; error = "" },
            onGuest = {
                guestMode = true
                tab = Tab.HOME
                error = ""
            },
            onSubmit = { name, email, apartment, password ->
                scope.launch {
                    busy = true
                    error = ""
                    try {
                        val authenticated = if (registering) {
                            api.register(name, email, apartment, password)
                        } else {
                            api.login(email, password)
                        }
                        guestMode = false
                        session = authenticated
                        profilePhotoBytes = null
                        notices.clear()
                        noticesError = ""
                        try {
                            appNotifications.replaceWith(api.notifications(authenticated.access_token))
                        } catch (e: Exception) {
                            pushMessage = e.message ?: "No se pudieron cargar las notificaciones."
                        }
                        try {
                            notices.addAll(api.notices(authenticated.access_token))
                        } catch (e: Exception) {
                            noticesError = e.message ?: "No se pudieron cargar los avisos."
                        }
                    } catch (e: Exception) {
                        error = e.message ?: "No se pudo conectar con el servidor."
                        session = null
                    } finally {
                        busy = false
                    }
                }
            },
        )
        return
    }

    val resident = session?.resident ?: Resident(
        id = 0,
        full_name = "Invitado",
        email = "",
        apartment = "Visita",
        role = "guest",
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CondoNavigationBar(tab, darkMode) { tab = it } },
    ) { padding ->
        when (tab) {
            Tab.HOME -> HomeScreen(
                resident = resident,
                guestMode = guestMode,
                onServices = { tab = Tab.SERVICES },
                onNotices = { tab = Tab.NOTICES },
                onSearch = { tab = Tab.SEARCH },
                onProfile = { tab = Tab.PROFILE },
                profilePhotoBytes = profilePhotoBytes,
                notices = notices,
                onNotifications = {
                    notificationsOpen = true
                    val authToken = session?.access_token
                    if (authToken != null) {
                        scope.launch {
                            try {
                                appNotifications.replaceWith(api.notifications(authToken))
                            } catch (e: Exception) {
                                pushMessage = e.message ?: "No se pudieron cargar las notificaciones."
                            }
                        }
                    }
                },
                modifier = Modifier.padding(padding),
            )
            Tab.SERVICES -> FeaturesScreen(
                resident = resident,
                token = session?.access_token,
                guestMode = guestMode,
                api = api,
                onLogin = { guestMode = false; tab = Tab.HOME },
                initialService = requestedService,
                onInitialServiceHandled = { requestedService = null },
                modifier = Modifier.padding(padding),
            )
            Tab.NOTICES -> if (guestMode) {
                GuestNoticesScreen(
                    onLogin = { guestMode = false; tab = Tab.HOME },
                    modifier = Modifier.padding(padding),
                )
            } else {
                NoticesScreen(notices, noticesError, api, session?.access_token, Modifier.padding(padding))
            }
            Tab.SEARCH -> SearchScreen(
                role = resident.role,
                onSelect = { serviceId ->
                    if (serviceId == "notices") {
                        tab = Tab.NOTICES
                    } else {
                        requestedService = serviceId
                        tab = Tab.SERVICES
                    }
                },
                modifier = Modifier.padding(padding),
            )
            Tab.PROFILE -> ProfileScreen(
                resident = resident,
                token = session?.access_token,
                api = api,
                profilePhotoBytes = profilePhotoBytes,
                onProfilePhotoChange = { profilePhotoBytes = it },
                onProfileUpdated = { updated -> session = session?.copy(resident = updated) },
                onSettings = { tab = Tab.SETTINGS },
                onLogout = { session = null; guestMode = false; notices.clear(); noticesError = "" },
                modifier = Modifier.padding(padding),
            )
            Tab.SETTINGS -> SettingsScreen(
                resident = resident,
                guestMode = guestMode,
                darkMode = darkMode,
                language = language,
                onDarkModeChange = onDarkModeChange,
                onLanguageChange = onLanguageChange,
                pushEnabled = settings.getBoolean("push_enabled", false),
                pushMessage = pushMessage,
                onPushToggle = { enabled -> togglePush(enabled) },
                onLogout = { session = null; guestMode = false; notices.clear(); noticesError = "" },
                modifier = Modifier.padding(padding),
            )
        }
    }
    if (notificationsOpen) {
        NotificationsBottomSheet(
            notifications = appNotifications,
            guestMode = guestMode,
            message = pushMessage,
            onDismiss = { notificationsOpen = false },
            onRead = { notification ->
                val authToken = session?.access_token ?: return@NotificationsBottomSheet
                scope.launch {
                    try {
                        api.markNotificationRead(authToken, notification.id)
                        val index = appNotifications.indexOfFirst { it.id == notification.id }
                        if (index >= 0) appNotifications[index] = notification.copy(read_at = "read")
                    } catch (e: Exception) {
                        pushMessage = e.message ?: "No se pudo actualizar la notificación."
                    }
                }
            },
        )
    }
}

@Composable
private fun FeaturesScreen(
    resident: Resident,
    token: String?,
    guestMode: Boolean,
    api: CondoApi,
    onLogin: () -> Unit,
    initialService: String?,
    onInitialServiceHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val payments = remember { mutableStateListOf<Payment>() }
    val visits = remember { mutableStateListOf<Visit>() }
    val guardVisitHistory = remember { mutableStateListOf<Visit>() }
    val issues = remember { mutableStateListOf<Issue>() }
    val packages = remember { mutableStateListOf<Package>() }
    val rentalListings = remember { mutableStateListOf<RentalListing>() }
    val rentalChats = remember { mutableStateListOf<RentalChat>() }
    val communityChats = remember { mutableStateListOf<CommunityChat>() }
    val adminResidents = remember { mutableStateListOf<Resident>() }
    val issuePhotos = remember { mutableStateMapOf<Int, ByteArray>() }
    val packagePhotos = remember { mutableStateMapOf<Int, ByteArray>() }
    var selectedService by remember { mutableStateOf<String?>(null) }
    var adminDashboard by remember { mutableStateOf<AdminDashboard?>(null) }
    var noticePhoto by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }
    var rentalPhoto by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }
    var rentalTitle by remember { mutableStateOf("") }
    var rentalDescription by remember { mutableStateOf("") }
    var rentalPrice by remember { mutableStateOf("") }
    var activeChat by remember { mutableStateOf<RentalChat?>(null) }
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    var chatDraft by remember { mutableStateOf("") }
    var chatError by remember { mutableStateOf("") }
    var paymentConfig by remember { mutableStateOf<PaymentConfig?>(null) }
    var maintenanceStatus by remember { mutableStateOf<MaintenanceStatus?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("") }
    var visitor by remember { mutableStateOf("") }
    var scheduledAt by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var parkingSpace by remember { mutableStateOf("") }
    var issueTitle by remember { mutableStateOf("") }
    var issueDetails by remember { mutableStateOf("") }
    var noticeTitle by remember { mutableStateOf("") }
    var noticeBody by remember { mutableStateOf("") }
    var packageApartment by remember { mutableStateOf("") }
    var packageDescription by remember { mutableStateOf("") }
    var issuePhoto by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }
    var packagePhoto by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }
    val pickIssuePhoto = rememberPhotoPicker(
        onPhotoPicked = { bytes, type -> issuePhoto = bytes to type },
        onError = { message = it },
    )
    val pickPackagePhoto = rememberPhotoPicker(
        onPhotoPicked = { bytes, type -> packagePhoto = bytes to type },
        onError = { message = it },
    )
    val pickNoticePhoto = rememberPhotoPicker(
        onPhotoPicked = { bytes, type -> noticePhoto = bytes to type },
        onError = { message = it },
    )

    suspend fun refresh() {
        val authToken = token ?: return
        when (resident.role) {
            "admin" -> {
                adminDashboard = api.adminDashboard(authToken)
                payments.replaceWith(api.adminPayments(authToken))
                issues.replaceWith(api.adminIssues(authToken))
                packages.replaceWith(api.staffPackages(authToken))
                adminResidents.replaceWith(api.adminResidents(authToken))
                communityChats.replaceWith(api.communityChats(authToken))
            }
            "security" -> {
                visits.replaceWith(api.guardVisits(authToken))
                guardVisitHistory.replaceWith(api.guardVisitHistory(authToken))
                packages.replaceWith(api.staffPackages(authToken))
                communityChats.replaceWith(api.communityChats(authToken))
            }
            "plumber" -> {
                issues.replaceWith(api.adminIssues(authToken))
            }
            else -> {
                paymentConfig = api.paymentConfig(authToken)
                maintenanceStatus = api.maintenanceStatus(authToken)
                payments.replaceWith(api.payments(authToken))
                visits.replaceWith(api.visits(authToken))
                issues.replaceWith(api.issues(authToken))
                packages.replaceWith(api.packages(authToken))
                rentalListings.replaceWith(api.rentals(authToken))
                rentalChats.replaceWith(api.rentalChats(authToken))
                communityChats.replaceWith(api.communityChats(authToken))
            }
        }
    }

    LaunchedEffect(token, resident.role, guestMode) {
        if (!guestMode && token != null) {
            try {
                refresh()
            } catch (e: Exception) {
                message = e.message ?: "No se pudieron cargar los servicios."
            }
        }
    }

    LaunchedEffect(initialService) {
        if (initialService != null) {
            selectedService = initialService
            onInitialServiceHandled()
        }
    }

    fun perform(action: suspend () -> Unit) {
        scope.launch {
            busy = true
            message = ""
            try {
                action()
                refresh()
                message = "Cambios guardados."
            } catch (e: Exception) {
                message = e.message ?: "No se pudo completar la operación."
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (guestMode) {
            Text("Servicios", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("Servicios para residentes", fontWeight = FontWeight.SemiBold)
                    Text("Inicia sesión para gestionar pagos, visitas y reportes.", Modifier.padding(top = 6.dp))
                    Button(onClick = onLogin, modifier = Modifier.padding(top = 12.dp)) { Text("Iniciar sesión") }
                }
            }
        } else {
            if (selectedService == null) {
                Text("Servicios", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(serviceOptions(resident.role)) { option ->
                        HomeServiceCard(
                            title = option.title,
                            subtitle = option.subtitle,
                            icon = option.icon,
                            onClick = {
                                selectedService = option.id
                            },
                        )
                    }
                }
                if (resident.role == "admin") adminDashboard?.let { AdminDashboardPanel(it) }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedService = null; activeChat = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                    Text(
                        serviceOptions(resident.role).firstOrNull { it.id == selectedService }?.title ?: "Servicios",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (message.isNotBlank()) {
                Text(message, color = if (message.contains("Error", true) || message.contains("no se pudo", true)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
            when (resident.role) {
                "admin" -> {
                    ServiceCard("Pagos de mantenimiento", "Revisa pagos pendientes y confirma transferencias.", visible = selectedService == "payments") {
                        if (payments.isEmpty()) Text("No hay pagos registrados.")
                        payments.forEach { payment ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${payment.period} · ${payment.status}")
                                    Text("${payment.apartment ?: ""} ${payment.resident_name ?: ""} · ${payment.amount_cents / 100.0} DOP", style = MaterialTheme.typography.bodySmall)
                                }
                                if (payment.status == "pending" && payment.method == "transfer") {
                                    TextButton(enabled = !busy, onClick = {
                                        perform { api.confirmTransfer(token!!, payment.id) }
                                    }) { Text("Confirmar") }
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                    ServiceCard("Publicar aviso", visible = selectedService == "notices") {
                        ServiceField("Título", noticeTitle, { noticeTitle = it })
                        ServiceField("Mensaje", noticeBody, { noticeBody = it }, singleLine = false)
                        OutlinedButton(onClick = pickNoticePhoto, enabled = !busy) {
                            Text(if (noticePhoto == null) "Añadir imagen" else "Cambiar imagen")
                        }
                        noticePhoto?.let { PhotoImage(it.first, Modifier.fillMaxWidth().height(170.dp), "Imagen del aviso") }
                        Button(
                            enabled = !busy && noticeTitle.isNotBlank() && noticeBody.isNotBlank(),
                            onClick = {
                                perform {
                                    api.createNotice(token!!, noticeTitle, noticeBody, noticePhoto?.first, noticePhoto?.second)
                                    noticeTitle = ""
                                    noticeBody = ""
                                    noticePhoto = null
                                }
                            },
                        ) { Text("Publicar para residentes") }
                    }
                    ServiceCard("Reportes de averías", visible = selectedService == "issues") {
                        if (issues.isEmpty()) Text("No hay reportes.")
                        issues.forEach { issue ->
                            Text("${issue.title} · ${issue.status}")
                            Text("${issue.apartment ?: ""} ${issue.details}", style = MaterialTheme.typography.bodySmall)
                            if (issue.has_photo) {
                                if (issuePhotos[issue.id] == null) {
                                    TextButton(enabled = !busy, onClick = {
                                        perform { issuePhotos[issue.id] = api.issuePhoto(token!!, issue.id) }
                                    }) { Text("Ver foto") }
                                } else {
                                    PhotoImage(issuePhotos[issue.id], Modifier.fillMaxWidth().height(170.dp), "Foto de avería")
                                }
                            }
                            Row {
                                TextButton(enabled = !busy, onClick = {
                                    perform { api.updateIssue(token!!, issue.id, "in_progress") }
                                }) { Text("En progreso") }
                                TextButton(enabled = !busy, onClick = {
                                    perform { api.updateIssue(token!!, issue.id, "resolved") }
                                }) { Text("Resolver") }
                            }
                            HorizontalDivider()
                        }
                    }
                    ServiceCard("Paquetería", visible = selectedService == "packages") {
                        if (packages.isEmpty()) Text("No hay paquetes registrados.")
                        packages.forEach { packageItem ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${packageItem.apartment} · ${packageItem.description} · ${packageItem.status}", Modifier.weight(1f))
                                if (packageItem.status == "waiting") {
                                    TextButton(enabled = !busy, onClick = {
                                        perform { api.markPackageReceived(token!!, packageItem.id) }
                                    }) { Text("Recibido") }
                                }
                            }
                            if (packageItem.has_photo) {
                                if (packagePhotos[packageItem.id] == null) {
                                    TextButton(enabled = !busy, onClick = {
                                        perform { packagePhotos[packageItem.id] = api.packagePhoto(token!!, packageItem.id) }
                                    }) { Text("Ver foto") }
                                } else {
                                    PhotoImage(packagePhotos[packageItem.id], Modifier.fillMaxWidth().height(150.dp), "Foto del paquete")
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                    ServiceCard("Equipo del condominio", visible = selectedService == "staff") {
                        adminResidents.forEach { account ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${account.full_name} · ${account.apartment}", fontWeight = FontWeight.SemiBold)
                                Text(account.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("resident", "security", "plumber").forEach { role ->
                                        if (account.role == role) {
                                            Text(roleLabel(role), color = Blue, style = MaterialTheme.typography.labelSmall)
                                        } else {
                                            TextButton(enabled = !busy, onClick = {
                                                perform { api.updateResidentRole(token!!, account.id, role) }
                                            }) { Text(roleLabel(role)) }
                                        }
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                }
                "security" -> {
                    ServiceCard("Visitas de hoy", "Registra la entrada y salida desde garita.", visible = selectedService == "visits") {
                        if (visits.isEmpty()) Text("No hay visitas pendientes para hoy.")
                        visits.forEach { visit ->
                                            Text(
                                                buildString {
                                                    append("${visit.visitor_name} · ${visit.apartment ?: ""} · ${visit.vehicle_plate ?: "Sin placa"}")
                                                    visit.parking_space?.let { append(" · Parqueo: $it") }
                                                },
                                            )
                            Text("${visit.scheduled_at} · ${visit.status}", style = MaterialTheme.typography.bodySmall)
                            if (visit.status == "scheduled") {
                                TextButton(enabled = !busy, onClick = {
                                    perform { api.updateVisit(token!!, visit.id, "check-in") }
                                }) { Text("Registrar entrada") }
                            } else if (visit.status == "checked_in") {
                                TextButton(enabled = !busy, onClick = {
                                    perform { api.updateVisit(token!!, visit.id, "check-out") }
                                }) { Text("Registrar salida") }
                            }
                            HorizontalDivider()
                        }
                        Text("Historial reciente", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        guardVisitHistory.take(20).forEach { visit ->
                            Text(
                                "${visit.visitor_name} · ${visit.apartment ?: ""} · ${visit.status}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(visit.scheduled_at.take(16), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    ServiceCard("Registrar paquete", visible = selectedService == "register-package") {
                        ServiceField("Apartamento / unidad", packageApartment, { packageApartment = it })
                        ServiceField("Descripción", packageDescription, { packageDescription = it })
                        OutlinedButton(onClick = pickPackagePhoto, enabled = !busy) {
                            Text(if (packagePhoto == null) "Adjuntar foto" else "Foto adjunta")
                        }
                        packagePhoto?.let { PhotoImage(it.first, Modifier.fillMaxWidth().height(170.dp), "Foto del paquete") }
                        Button(
                            enabled = !busy && packageApartment.isNotBlank() && packageDescription.isNotBlank(),
                            onClick = {
                                perform {
                                    api.registerPackage(
                                        token!!,
                                        packageApartment,
                                        packageDescription,
                                        packagePhoto?.first,
                                        packagePhoto?.second,
                                    )
                                    packagePhoto = null
                                }
                            },
                        ) { Text("Notificar residente") }
                    }
                    ServiceCard("Paquetes registrados", visible = selectedService == "packages") {
                        packages.forEach { item ->
                            Text("${item.apartment} · ${item.description} · ${item.status}")
                            if (item.has_photo && packagePhotos[item.id] == null) {
                                TextButton(enabled = !busy, onClick = {
                                    perform { packagePhotos[item.id] = api.packagePhoto(token!!, item.id) }
                                }) { Text("Ver foto") }
                            } else if (item.has_photo) {
                                PhotoImage(packagePhotos[item.id], Modifier.fillMaxWidth().height(150.dp), "Foto del paquete")
                            }
                        }
                    }
                }
                "plumber" -> {
                    ServiceCard("Trabajos de plomería", "Averías reportadas por los residentes.", visible = selectedService == "issues") {
                        if (issues.isEmpty()) Text("No hay averías pendientes.")
                        issues.forEach { issue ->
                            Text(issue.title, fontWeight = FontWeight.SemiBold)
                            Text("${issue.apartment ?: ""} ${issue.details}", style = MaterialTheme.typography.bodySmall)
                            if (issue.has_photo) {
                                if (issuePhotos[issue.id] == null) {
                                    TextButton(enabled = !busy, onClick = {
                                        perform { issuePhotos[issue.id] = api.issuePhoto(token!!, issue.id) }
                                    }) { Text("Ver foto") }
                                } else {
                                    PhotoImage(issuePhotos[issue.id], Modifier.fillMaxWidth().height(170.dp), "Foto de avería")
                                }
                            }
                            Row {
                                TextButton(enabled = !busy, onClick = {
                                    perform { api.updateIssue(token!!, issue.id, "in_progress") }
                                }) { Text("En progreso") }
                                TextButton(enabled = !busy, onClick = {
                                    perform { api.updateIssue(token!!, issue.id, "resolved") }
                                }) { Text("Resolver") }
                            }
                            HorizontalDivider()
                        }
                    }
                }
                else -> {
                    ServiceCard("Pagar mantenimiento", "Moneda: DOP. El recibo aparece al confirmarse el pago.", visible = selectedService == "payments") {
                        paymentConfig?.let { config ->
                            if (!config.fee_configured) Text("Los pagos estarán disponibles cuando administración configure la cuota mensual.")
                            config.fee_cents?.let { Text("Cuota mensual: ${it / 100.0} DOP") }
                            maintenanceStatus?.let { status ->
                                if (status.reminder_due) {
                                    Text("Recordatorio: tu cuota vence en ${status.days_remaining} día(s), el ${status.due_date}.", color = MaterialTheme.colorScheme.error)
                                }
                            }
                            ServiceField("Período (AAAA-MM)", period, { period = it })
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    enabled = !busy && config.card_enabled && period.matches(Regex("""\d{4}-(0[1-9]|1[0-2])""")),
                                    onClick = {
                                        perform {
                                            val payment = api.createPayment(token!!, period, "card")
                                            payment.checkout_url?.let(uriHandler::openUri)
                                        }
                                    },
                                ) { Text("Pagar con tarjeta") }
                                OutlinedButton(
                                    enabled = !busy && config.transfer_enabled && period.matches(Regex("""\d{4}-(0[1-9]|1[0-2])""")),
                                    onClick = { perform { api.createPayment(token!!, period, "transfer") } },
                                ) { Text("Registrar transferencia") }
                            }
                        }
                        if (payments.isEmpty()) Text("No tienes pagos registrados.")
                        payments.forEach { payment ->
                            Text("${payment.period} · ${payment.status} · ${payment.amount_cents / 100.0} DOP")
                            payment.receipt_code?.let { Text("Recibo: $it", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    ServiceCard("Registrar una visita", visible = selectedService == "visits") {
                        ServiceField("Nombre del visitante", visitor, { visitor = it })
                        ServiceField("Fecha y hora ISO", scheduledAt, { scheduledAt = it }, placeholder = "2026-12-01T17:00:00-04:00")
                        ServiceField("Placa (opcional)", plate, {
                            plate = it
                            if (it.isBlank()) parkingSpace = ""
                        })
                        if (plate.isNotBlank()) {
                            ServiceField("Espacio de parqueo (opcional)", parkingSpace, { parkingSpace = it })
                        }
                        Button(
                            enabled = !busy && visitor.isNotBlank() && scheduledAt.isNotBlank(),
                            onClick = {
                                perform {
                                    api.createVisit(token!!, visitor, scheduledAt, plate, parkingSpace)
                                    visitor = ""
                                    scheduledAt = ""
                                    plate = ""
                                    parkingSpace = ""
                                }
                            },
                        ) { Text("Registrar visita") }
                        visits.forEach {
                            Text(
                                buildString {
                                    append("${it.visitor_name} · ${it.scheduled_at} · ${it.status}")
                                    it.vehicle_plate?.let { vehicle -> append(" · Placa: $vehicle") }
                                    it.parking_space?.let { space -> append(" · Parqueo: $space") }
                                },
                            )
                        }
                    }
                    ServiceCard("Reportar avería", visible = selectedService == "issues") {
                        ServiceField("Título", issueTitle, { issueTitle = it })
                        ServiceField("Descripción", issueDetails, { issueDetails = it }, singleLine = false)
                        OutlinedButton(onClick = pickIssuePhoto, enabled = !busy) {
                            Text(if (issuePhoto == null) "Adjuntar foto" else "Foto adjunta")
                        }
                        Button(
                            enabled = !busy && issueTitle.isNotBlank() && issueDetails.isNotBlank(),
                            onClick = {
                                perform {
                                    api.createIssue(
                                        token!!,
                                        issueTitle,
                                        issueDetails,
                                        issuePhoto?.first,
                                        issuePhoto?.second,
                                    )
                                    issueTitle = ""
                                    issueDetails = ""
                                    issuePhoto = null
                                }
                            },
                        ) { Text("Enviar reporte") }
                        Text("Fotos de hasta 5 MB en Android. En iOS, el selector aún no está disponible.", style = MaterialTheme.typography.bodySmall)
                        issues.forEach { issue ->
                            Text("${issue.title} · ${issue.status}")
                            if (issue.has_photo) {
                                if (issuePhotos[issue.id] == null) {
                                    TextButton(enabled = !busy, onClick = {
                                        perform { issuePhotos[issue.id] = api.issuePhoto(token!!, issue.id) }
                                    }) { Text("Ver foto") }
                                } else {
                                    PhotoImage(issuePhotos[issue.id], Modifier.fillMaxWidth().height(170.dp), "Foto de avería")
                                }
                            }
                        }
                    }
                    ServiceCard("Paquetería", visible = selectedService == "packages") {
                        if (packages.isEmpty()) Text("Todavía no hay paquetes registrados en garita.")
                        packages.forEach { item ->
                            Text("${item.description} · ${item.status} · ${item.created_at.take(10)}")
                            if (item.has_photo && packagePhotos[item.id] == null) {
                                TextButton(enabled = !busy, onClick = {
                                    perform { packagePhotos[item.id] = api.packagePhoto(token!!, item.id) }
                                }) { Text("Ver foto") }
                            } else if (item.has_photo) {
                                PhotoImage(packagePhotos[item.id], Modifier.fillMaxWidth().height(150.dp), "Foto del paquete")
                            }
                        }
                    }
                }
            }
            if (selectedService == "rentals") {
                RentalListingsScreen(
                    token = token!!,
                    residentId = resident.id,
                    api = api,
                    listings = rentalListings,
                    onRefresh = { scope.launch { refresh() } },
                    onStartChat = { listing ->
                        scope.launch {
                            busy = true
                            try {
                                val chat = api.startRentalChat(token, listing.id)
                                activeChat = RentalChat(
                                    id = chat.id,
                                    listing_id = listing.id,
                                    listing_title = listing.title,
                                    other_name = listing.owner_name,
                                )
                                selectedService = "chats"
                                rentalChats.replaceWith(api.rentalChats(token))
                            } catch (e: Exception) {
                                message = e.message ?: "No se pudo abrir el chat."
                            } finally {
                                busy = false
                            }
                        }
                    },
                )
            }
            if (selectedService == "chats") {
                RentalChatsScreen(
                    token = token!!,
                    residentId = resident.id,
                    api = api,
                    chats = rentalChats,
                    initialChat = activeChat,
                    onRefresh = { scope.launch { rentalChats.replaceWith(api.rentalChats(token)) } },
                )
            }
            if (selectedService == "support-chats") {
                SupportChatsScreen(
                    token = token!!,
                    residentId = resident.id,
                    role = resident.role,
                    api = api,
                    chats = communityChats,
                    onRefresh = { scope.launch { communityChats.replaceWith(api.communityChats(token)) } },
                )
            }
            if (busy) CircularProgressIndicator()
        }
    }
}

@Composable
private fun SupportChatsScreen(
    token: String,
    residentId: Int,
    role: String,
    api: CondoApi,
    chats: List<CommunityChat>,
    onRefresh: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var activeChat by remember { mutableStateOf<CommunityChat?>(null) }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var kind by remember { mutableStateOf("security") }
    var deliveryPerson by remember { mutableStateOf("") }
    var deliveryCompany by remember { mutableStateOf("") }
    var tower by remember { mutableStateOf("") }
    var floor by remember { mutableStateOf("") }
    var openingMessage by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(token, activeChat?.id) {
        val chatId = activeChat?.id ?: return@LaunchedEffect
        while (true) {
            try {
                messages.replaceWith(api.communityChatMessages(token, chatId))
                error = ""
            } catch (e: Exception) {
                error = e.message ?: "No se pudo actualizar la conversación."
                break
            }
            delay(4000)
        }
    }

    if (activeChat == null) {
        Column(
            Modifier.fillMaxWidth().imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (role == "resident") "Habla con seguridad" else "Bandeja de seguridad",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            if (role == "resident") {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Iniciar conversación", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (kind == "security") {
                                Button(onClick = { kind = "security" }) { Text("Seguridad") }
                            } else {
                                OutlinedButton(onClick = { kind = "security" }) { Text("Seguridad") }
                            }
                            if (kind == "delivery") {
                                Button(onClick = { kind = "delivery" }) { Text("Avisar delivery") }
                            } else {
                                OutlinedButton(onClick = { kind = "delivery" }) { Text("Avisar delivery") }
                            }
                        }
                        if (kind == "delivery") {
                            Text(
                                "El guardia recibirá el nombre del repartidor y el destino. Tu apartamento y nombre se incluirán automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ServiceField("Nombre de quien entrega", deliveryPerson, { deliveryPerson = it })
                            ServiceField("Empresa o servicio (opcional)", deliveryCompany, { deliveryCompany = it })
                            ServiceField("Torre o edificio", tower, { tower = it })
                            ServiceField("Piso", floor, { floor = it })
                        }
                        ServiceField(
                            if (kind == "delivery") "Mensaje para seguridad" else "Mensaje",
                            openingMessage,
                            { openingMessage = it },
                            singleLine = false,
                        )
                        Button(
                            enabled = !busy && openingMessage.isNotBlank() &&
                                (kind != "delivery" || (deliveryPerson.isNotBlank() && tower.isNotBlank() && floor.isNotBlank())),
                            onClick = {
                                scope.launch {
                                    busy = true
                                    error = ""
                                    try {
                                        val chat = api.createCommunityChat(
                                            token = token,
                                            kind = kind,
                                            message = openingMessage.trim(),
                                            deliveryPersonName = deliveryPerson.trim().takeIf { kind == "delivery" },
                                            deliveryCompany = deliveryCompany.trim().takeIf { kind == "delivery" && it.isNotEmpty() },
                                            tower = tower.trim().takeIf { kind == "delivery" },
                                            floor = floor.trim().takeIf { kind == "delivery" },
                                        )
                                        activeChat = chat
                                        messages.replaceWith(api.communityChatMessages(token, chat.id))
                                        openingMessage = ""
                                        deliveryPerson = ""
                                        deliveryCompany = ""
                                        tower = ""
                                        floor = ""
                                        onRefresh()
                                    } catch (e: Exception) {
                                        error = e.message ?: "No se pudo iniciar el chat."
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                        ) {
                            Text(if (kind == "delivery") "Enviar aviso a seguridad" else "Abrir chat con seguridad")
                        }
                    }
                }
            }
            Text(
                if (role == "resident") "Tus conversaciones" else "Mensajes de residentes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (chats.isEmpty()) {
                Text(
                    if (role == "resident") "Aún no tienes conversaciones con seguridad."
                    else "No hay conversaciones pendientes.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                chats.forEach { chat ->
                    Card(
                        Modifier.fillMaxWidth().clickable { activeChat = chat; error = "" },
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                if (chat.kind == "delivery") "Delivery · ${chat.delivery_person_name.orEmpty()}"
                                else "Chat con seguridad",
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "${chat.resident_name} · Apto. ${chat.resident_apartment}" +
                                    (chat.tower?.let { " · Torre $it" } ?: "") +
                                    (chat.floor?.let { " · Piso $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                chat.last_message ?: "Sin mensajes",
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            if (busy) CircularProgressIndicator()
        }
    } else {
        val chat = activeChat!!
        Column(
            Modifier.fillMaxWidth().imePadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { activeChat = null; onRefresh() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a conversaciones")
                }
                Column {
                    Text(
                        if (chat.kind == "delivery") "Delivery" else "Chat con seguridad",
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        if (role == "resident") chat.security_name ?: "Seguridad del condominio"
                        else "${chat.resident_name} · Apto. ${chat.resident_apartment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (chat.kind == "delivery") {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Datos de entrega", fontWeight = FontWeight.SemiBold)
                        Text("Repartidor: ${chat.delivery_person_name.orEmpty()}")
                        if (!chat.delivery_company.isNullOrBlank()) Text("Servicio: ${chat.delivery_company}")
                        Text("Destino: Torre ${chat.tower}, piso ${chat.floor}, apartamento ${chat.resident_apartment}")
                        Text("Residente: ${chat.resident_name}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            Column(
                Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                messages.forEach { item ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (item.sender_id == residentId) Arrangement.End else Arrangement.Start,
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.sender_id == residentId) Blue else MaterialTheme.colorScheme.surfaceVariant,
                            ),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    item.body,
                                    color = if (item.sender_id == residentId) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    "${item.sender_name} · ${item.created_at.take(16)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.sender_id == residentId) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe un mensaje") },
                    singleLine = true,
                    colors = readableTextFieldColors(),
                )
                IconButton(
                    enabled = !busy && draft.isNotBlank(),
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                api.sendCommunityChatMessage(token, chat.id, draft.trim())
                                draft = ""
                                messages.replaceWith(api.communityChatMessages(token, chat.id))
                                onRefresh()
                            } catch (e: Exception) {
                                error = e.message ?: "No se pudo enviar el mensaje."
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Icon(Icons.Default.Send, contentDescription = "Enviar mensaje", tint = Blue) }
            }
            if (busy) CircularProgressIndicator()
        }
    }
}

@Composable
private fun ServiceCard(
    title: String,
    subtitle: String? = null,
    visible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (visible) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            HorizontalDivider()
            content()
        }
    }
}

@Composable
private fun ServiceField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    placeholder: String = "",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { if (placeholder.isNotBlank()) Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        colors = readableTextFieldColors(),
    )
}

private fun <T> MutableList<T>.replaceWith(values: List<T>) {
    clear()
    addAll(values)
}

@Composable
private fun LoginScreen(
    registering: Boolean,
    busy: Boolean,
    error: String,
    onToggleMode: () -> Unit,
    onGuest: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var apartment by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.background),
            ),
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).background(Blue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Apartment, "Condominio", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("CONDOMINIO", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("Portal de residentes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
                Spacer(Modifier.height(24.dp))
                WelcomeHero()
            Spacer(Modifier.height(30.dp))
            Text(
                if (registering) "Crear cuenta" else "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (registering) "Registra tus datos para unirte a la comunidad."
                else "Al ingresar, aceptas los términos de uso del condominio.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(26.dp))

            if (registering) {
                Text("Nombre completo", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Tu nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = readableTextFieldColors(),
                )
                Spacer(Modifier.height(14.dp))
                Text("Apartamento / unidad", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = apartment,
                    onValueChange = { apartment = it },
                    placeholder = { Text("Ej. A-101") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = readableTextFieldColors(),
                )
                Spacer(Modifier.height(14.dp))
            }

            Text("Correo electrónico", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("tu@correo.com") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = readableTextFieldColors(),
            )
            Spacer(Modifier.height(14.dp))
            Text("Contraseña", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Tu contraseña") },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = readableTextFieldColors(),
            )
            if (error.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = { onSubmit(name.trim(), email.trim(), apartment.trim(), password) },
                enabled = !busy && email.isNotBlank() && password.length >= 8 &&
                    (!registering || (name.isNotBlank() && apartment.isNotBlank())),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue),
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(if (registering) "Crear cuenta" else "Iniciar sesión")
                }
            }
            TextButton(onClick = onToggleMode, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (registering) "Ya tengo cuenta · Iniciar sesión" else "¿Nuevo residente? Crear cuenta")
            }
            if (!registering) {
                TextButton(onClick = onGuest, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Continuar como invitado")
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Acceso seguro · Versión $APP_VERSION",
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HomeScreen(
    resident: Resident,
    guestMode: Boolean,
    onServices: () -> Unit,
    onNotices: () -> Unit,
    onSearch: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    profilePhotoBytes: ByteArray?,
    notices: List<Notice>,
    modifier: Modifier = Modifier,
) {
    var category by remember { mutableStateOf("Todo") }
    val categories = listOf("Todo", "Comunidad", "Servicios", "Avisos")
    val showHome = category == "Todo" || category == "Comunidad"
    val showServices = category == "Todo" || category == "Servicios"
    val showNotices = category == "Todo" || category == "Avisos"
    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .clickable(onClick = onProfile),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!guestMode && profilePhotoBytes != null) {
                            PhotoImage(
                                bytes = profilePhotoBytes,
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = "Foto de perfil",
                            )
                        } else {
                            Text(
                                if (guestMode) "G" else resident.full_name.split(" ")
                                    .take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString(""),
                                color = Blue,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            if (guestMode) "Bienvenido" else "Hola, ${resident.full_name.substringBefore(" ")}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            if (guestMode) "Modo de exploración" else "Tu espacio, tu comunidad",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircleIconButton(Icons.Default.Search, "Buscar", onSearch)
                    CircleIconButton(Icons.Default.Notifications, "Notificaciones", onNotifications)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "Vive. Conecta.\nDisfruta tu hogar.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    lineHeight = MaterialTheme.typography.headlineMedium.lineHeight,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Apartment, null, tint = Blue, modifier = Modifier.size(16.dp))
                    Text(
                        "  ${if (guestMode) "Tu comunidad residencial" else "Unidad ${resident.apartment} · Tu comunidad"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                categories.forEach { option ->
                    CategoryChip(option, selected = category == option) { category = option }
                }
            }
        }
        if (showHome) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onServices),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Blue),
                ) {
                    Box(Modifier.fillMaxWidth().height(205.dp)) {
                        ArchitectureArtwork(
                            modifier = Modifier.align(Alignment.BottomEnd).size(width = 185.dp, height = 172.dp),
                        )
                        Column(
                            Modifier.align(Alignment.CenterStart).fillMaxWidth(0.62f).padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                if (guestMode) "BIENVENIDO A" else "TU RESIDENCIA",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.76f),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                if (guestMode) "Condominio" else resident.apartment,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                if (guestMode) "Explora tu comunidad" else "Hogar, seguridad y comunidad.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                            Box(
                                Modifier.size(36.dp).background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Blue, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
        if (showServices) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Tu comunidad", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Todo lo que necesitas, a un toque", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onServices) { Text("Ver todo") }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        HomeServiceCard(
                            title = "Visitas",
                            subtitle = "Invita y registra",
                            icon = Icons.Default.PersonAdd,
                            onClick = onServices,
                        )
                    }
                    item {
                        HomeServiceCard(
                            title = "Mantenimiento",
                            subtitle = "Pagos y recibos",
                            icon = Icons.Default.CreditCard,
                            onClick = onServices,
                        )
                    }
                    item {
                        HomeServiceCard(
                            title = "Averías",
                            subtitle = "Reporta y consulta",
                            icon = Icons.Default.Build,
                            onClick = onServices,
                        )
                    }
                    item {
                        HomeServiceCard(
                            title = "Paquetería",
                            subtitle = "Avisos de garita",
                            icon = Icons.Default.Inventory2,
                            onClick = onServices,
                        )
                    }
                }
            }
        }
        if (showNotices) {
            if (notices.isNotEmpty()) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Avisos de la comunidad", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onNotices) { Text("Ver todo") }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(notices) { notice ->
                            AnnouncementCard(notice, onClick = onNotices)
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNotices),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, null, tint = Blue)
                            Column(Modifier.weight(1f).padding(horizontal = 13.dp)) {
                                Text("Novedades de tu comunidad", fontWeight = FontWeight.SemiBold)
                                Text("Avisos importantes y noticias", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun WelcomeHero() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Blue),
    ) {
        Box(Modifier.fillMaxWidth().height(208.dp)) {
            ArchitectureArtwork(
                modifier = Modifier.align(Alignment.BottomEnd).size(width = 205.dp, height = 154.dp),
            )
            Column(
                Modifier.align(Alignment.TopStart).fillMaxWidth(0.68f).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Tu hogar.\nTu comunidad.",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = MaterialTheme.typography.headlineSmall.lineHeight,
                )
                Text(
                    "Todo lo que necesitas, justo a la vuelta de tu puerta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f),
                )
            }
        }
    }
}

@Composable
private fun ArchitectureArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val wall = Color(0xFFF4F3EF)
        val shadow = Color(0xFFD8E1ED)
        val glass = Color(0xFF22334B)
        drawCircle(Color.White.copy(alpha = 0.12f), radius = w * 0.47f, center = Offset(w * 0.57f, h * 0.62f))
        drawRoundRect(
            color = wall,
            topLeft = Offset(w * 0.16f, h * 0.39f),
            size = Size(w * 0.55f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.025f),
        )
        val roof = Path().apply {
            moveTo(w * 0.13f, h * 0.41f)
            lineTo(w * 0.43f, h * 0.12f)
            lineTo(w * 0.75f, h * 0.40f)
            close()
        }
        drawPath(roof, color = shadow)
        drawRoundRect(
            color = Color(0xFFE9EDF2),
            topLeft = Offset(w * 0.56f, h * 0.19f),
            size = Size(w * 0.28f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.02f),
        )
        drawRect(glass, topLeft = Offset(w * 0.60f, h * 0.25f), size = Size(w * 0.20f, h * 0.70f))
        for (row in 0..4) {
            val y = h * (0.31f + row * 0.12f)
            drawRect(Color(0xFFB7D4F5), topLeft = Offset(w * 0.63f, y), size = Size(w * 0.05f, h * 0.06f))
            drawRect(Color(0xFFB7D4F5), topLeft = Offset(w * 0.72f, y), size = Size(w * 0.05f, h * 0.06f))
        }
        for (row in 0..2) {
            val y = h * (0.54f + row * 0.13f)
            for (column in 0..1) {
                drawRoundRect(
                    color = glass,
                    topLeft = Offset(w * (0.24f + column * 0.20f), y),
                    size = Size(w * 0.10f, h * 0.075f),
                    cornerRadius = CornerRadius(w * 0.008f),
                )
            }
        }
        drawRoundRect(
            color = Color(0xFF9DB9D9),
            topLeft = Offset(w * 0.11f, h * 0.93f),
            size = Size(w * 0.78f, h * 0.055f),
            cornerRadius = CornerRadius(h * 0.03f),
        )
    }
}

@Composable
private fun CircleIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(46.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val isDark = MaterialTheme.colorScheme.background == Night
    Box(
        Modifier
            .background(
                when {
                    selected && isDark -> Color.White
                    selected -> Blue
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                RoundedCornerShape(24.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 19.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = when {
                selected && isDark -> Night
                selected -> Color.White
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun HomeServiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.size(width = 176.dp, height = 130.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(
                    Modifier.size(38.dp).background(Blue.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, null, tint = Blue, modifier = Modifier.size(20.dp))
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AnnouncementCard(notice: Notice, onClick: () -> Unit) {
    Card(
        Modifier.width(270.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(
                Modifier.fillMaxWidth().height(116.dp)
                    .background(Blue.copy(alpha = 0.18f), RoundedCornerShape(16.dp)),
            ) {
                ArchitectureArtwork(Modifier.align(Alignment.BottomEnd).size(width = 170.dp, height = 110.dp))
                Icon(Icons.Default.Campaign, null, tint = Blue, modifier = Modifier.padding(12.dp).size(27.dp))
            }
            Text(notice.title, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(notice.body, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(notice.created_at.take(10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NoticesScreen(
    notices: List<Notice>,
    error: String,
    api: CondoApi,
    token: String?,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var selectedPhoto by remember { mutableStateOf<Pair<Int, ByteArray>?>(null) }
    var photoError by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(22.dp)) {
        Text("Avisos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Comunicaciones de la administración")
        Spacer(Modifier.height(18.dp))
        if (error.isNotBlank()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        } else if (notices.isEmpty()) {
            Card(shape = RoundedCornerShape(18.dp)) {
                Text("Todavía no hay avisos.", Modifier.padding(18.dp))
            }
        } else {
            if (photoError.isNotBlank()) Text(photoError, color = MaterialTheme.colorScheme.error)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(notices) { notice ->
                    Card(Modifier.width(290.dp), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                Modifier.fillMaxWidth().height(125.dp)
                                    .background(Blue.copy(alpha = 0.18f), RoundedCornerShape(16.dp)),
                            ) {
                                ArchitectureArtwork(Modifier.align(Alignment.BottomEnd).size(width = 160.dp, height = 120.dp))
                                Icon(Icons.Default.Campaign, null, tint = Blue, modifier = Modifier.padding(14.dp).size(28.dp))
                            }
                            Text(notice.title, fontWeight = FontWeight.Bold)
                            Text(notice.body, maxLines = 5, overflow = TextOverflow.Ellipsis)
                            Text(notice.created_at.take(10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (notice.has_photo) {
                                if (selectedPhoto?.first == notice.id) {
                                    PhotoImage(selectedPhoto?.second, Modifier.fillMaxWidth().height(170.dp), "Imagen del aviso")
                                } else {
                                    TextButton(
                                        enabled = token != null,
                                        onClick = {
                                            val authToken = token ?: return@TextButton
                                            scope.launch {
                                                try {
                                                    selectedPhoto = notice.id to api.noticePhoto(authToken, notice.id)
                                                    photoError = ""
                                                } catch (e: Exception) {
                                                    photoError = e.message ?: "No se pudo cargar la imagen del aviso."
                                                }
                                            }
                                        },
                                    ) { Text("Ver imagen") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestNoticesScreen(onLogin: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp)) {
        Text("Avisos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Contenido para residentes", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Inicia sesión para consultar los avisos privados de tu comunidad.")
                Spacer(Modifier.height(14.dp))
                Button(onClick = onLogin, shape = RoundedCornerShape(14.dp)) {
                    Text("Iniciar sesión")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    resident: Resident,
    guestMode: Boolean,
    darkMode: Boolean,
    language: AppLanguage,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    pushEnabled: Boolean,
    pushMessage: String,
    onPushToggle: (Boolean) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(22.dp)) {
        Text("Configuración", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text("CUENTA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(if (guestMode) "Invitado" else resident.full_name, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        guestMode -> "Modo de solo lectura"
                        resident.role == "admin" -> "Administrador · ${resident.email}"
                        else -> "Unidad ${resident.apartment} · ${resident.email}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("PREFERENCIAS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode, null, tint = Blue)
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(if (darkMode) "Fondo oscuro" else "Fondo claro", fontWeight = FontWeight.Medium)
                Text("Cambia el tema de la aplicación", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
        }
        HorizontalDivider()
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
            Text("Idioma", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppLanguage.entries.forEach { option ->
                    if (language == option) {
                        Button(onClick = { onLanguageChange(option) }) { Text(option.label) }
                    } else {
                        OutlinedButton(onClick = { onLanguageChange(option) }) { Text(option.label) }
                    }
                }
            }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Notifications, null, tint = Blue)
            Column(Modifier.weight(1f).padding(start = 14.dp, end = 8.dp)) {
                Text("Notificaciones push", fontWeight = FontWeight.Medium)
                Text(
                    when {
                        guestMode -> "Inicia sesión como residente para activar notificaciones."
                        pushMessage.isNotBlank() -> pushMessage
                        pushEnabled -> "Notificaciones nativas activas en este dispositivo."
                        else -> "Activa las notificaciones nativas en este dispositivo."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (pushMessage.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = pushEnabled, onCheckedChange = onPushToggle, enabled = !guestMode)
        }
        Text("Versión $APP_VERSION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Text(if (guestMode) "Salir del modo invitado" else "Cerrar sesión")
        }
    }
}

        private data class ServiceOption(
            val id: String,
            val title: String,
            val subtitle: String,
            val icon: ImageVector,
        )

        private fun serviceOptions(role: String): List<ServiceOption> = when (role) {
            "admin" -> listOf(
                ServiceOption("payments", "Pagos", "Pendientes y recibos", Icons.Default.CreditCard),
                ServiceOption("notices", "Avisos", "Publica novedades", Icons.Default.Campaign),
                ServiceOption("issues", "Averías", "Seguimiento del equipo", Icons.Default.Build),
                ServiceOption("packages", "Paquetería", "Control de entregas", Icons.Default.Inventory2),
                ServiceOption("staff", "Personal", "Roles del condominio", Icons.Default.Person),
                ServiceOption("support-chats", "Chats", "Mensajes de residentes", Icons.Default.ChatBubbleOutline),
            )
            "security" -> listOf(
                ServiceOption("visits", "Visitas", "Entradas y salidas", Icons.Default.PersonAdd),
                ServiceOption("register-package", "Registrar paquete", "Avisar al residente", Icons.Default.Inventory2),
                ServiceOption("packages", "Historial", "Paquetes en garita", Icons.Default.Home),
                ServiceOption("support-chats", "Chats", "Responde a residentes y deliveries", Icons.Default.ChatBubbleOutline),
            )
            "plumber" -> listOf(
                ServiceOption("issues", "Trabajos", "Averías por resolver", Icons.Default.Build),
            )
            else -> listOf(
                ServiceOption("payments", "Mantenimiento", "Pagos y recibos", Icons.Default.CreditCard),
                ServiceOption("visits", "Visitas", "Invita y registra", Icons.Default.PersonAdd),
                ServiceOption("issues", "Averías", "Reporta y consulta", Icons.Default.Build),
                ServiceOption("packages", "Paquetería", "Avisos de garita", Icons.Default.Inventory2),
                ServiceOption("rentals", "Alquileres", "Apartamentos disponibles", Icons.Default.Apartment),
                ServiceOption("chats", "Mensajes", "Habla con el dueño", Icons.Default.ChatBubbleOutline),
                ServiceOption("support-chats", "Seguridad / delivery", "Chat directo con garita", Icons.Default.ChatBubbleOutline),
            )
        }

        @Composable
        private fun SearchScreen(
            role: String,
            onSelect: (String) -> Unit,
            modifier: Modifier = Modifier,
        ) {
            var query by remember { mutableStateOf("") }
            val entries = remember(role) {
                serviceOptions(role) + if (role == "resident") {
                    listOf(ServiceOption("notices", "Avisos", "Noticias de tu comunidad", Icons.Default.Campaign))
                } else {
                    emptyList()
                }
            }
            val filtered = entries.filter {
                query.isBlank() || "${it.title} ${it.subtitle}".contains(query.trim(), ignoreCase = true)
            }
            Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Buscar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Servicios, pagos, visitas...") },
                    colors = readableTextFieldColors(),
                )
                if (filtered.isEmpty()) {
                    Text("No hay resultados para «$query».", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filtered) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onSelect(item.id) },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(item.icon, contentDescription = null, tint = Blue, modifier = Modifier.size(28.dp))
                                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                                        Text(item.title, fontWeight = FontWeight.SemiBold)
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
        }

        @Composable
        private fun AdminDashboardPanel(dashboard: AdminDashboard) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Resumen de pagos · ${dashboard.period}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardMetric("Cobrado", "${dashboard.collected_cents / 100.0} DOP", Modifier.weight(1f))
                    DashboardMetric("Pendientes", dashboard.pending_payments.toString(), Modifier.weight(1f))
                    DashboardMetric("Por pagar", dashboard.residents_owing.toString(), Modifier.weight(1f))
                }
                if (dashboard.owing_residents.isNotEmpty()) {
                    Text("Residentes con cuota pendiente", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    dashboard.owing_residents.take(8).forEach { resident ->
                        Text("${resident.apartment} · ${resident.full_name}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (dashboard.pending_payment_records.isNotEmpty()) {
                    Text("Pagos enviados para confirmar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    dashboard.pending_payment_records.take(8).forEach { payment ->
                        Text(
                            "${payment.apartment} · ${payment.full_name} · ${payment.period} · ${payment.amount_cents / 100.0} DOP",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        @Composable
        private fun DashboardMetric(label: String, value: String, modifier: Modifier = Modifier) {
            Card(modifier, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        @Composable
        @OptIn(ExperimentalMaterial3Api::class)
        private fun NotificationsBottomSheet(
            notifications: List<AppNotification>,
            guestMode: Boolean,
            message: String,
            onDismiss: () -> Unit,
            onRead: (AppNotification) -> Unit,
        ) {
            ModalBottomSheet(onDismissRequest = onDismiss) {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 620.dp).padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Notificaciones", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    when {
                        guestMode -> Text("Inicia sesión para ver tus notificaciones.")
                        message.isNotBlank() -> Text(message, color = MaterialTheme.colorScheme.error)
                        notifications.isEmpty() -> Text("No tienes notificaciones nuevas.")
                        else -> LazyColumn(
                            Modifier.weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            items(notifications, key = { it.id }) { notification ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { onRead(notification) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (notification.read_at == null) {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                    ),
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(notification.title, fontWeight = FontWeight.SemiBold)
                                        Text(notification.body, style = MaterialTheme.typography.bodySmall)
                                        Text(notification.created_at.take(16), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        @Composable
        private fun ProfileScreen(
            resident: Resident,
            token: String?,
            api: CondoApi,
            profilePhotoBytes: ByteArray?,
            onProfilePhotoChange: (ByteArray?) -> Unit,
            onProfileUpdated: (Resident) -> Unit,
            onSettings: () -> Unit,
            onLogout: () -> Unit,
            modifier: Modifier = Modifier,
        ) {
            val scope = rememberCoroutineScope()
            var fullName by remember(resident.full_name) { mutableStateOf(resident.full_name) }
            var busy by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf("") }
            val pickPhoto = rememberPhotoPicker(
                onPhotoPicked = { bytes, contentType ->
                    val authToken = token
                    if (authToken == null) {
                        message = "Inicia sesión para actualizar tu perfil."
                    } else {
                        scope.launch {
                            busy = true
                            try {
                                api.uploadProfilePhoto(authToken, bytes, contentType)
                                onProfilePhotoChange(bytes)
                                message = "Foto de perfil actualizada."
                            } catch (e: Exception) {
                                message = e.message ?: "No se pudo guardar la foto."
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                onError = { message = it },
            )
            LaunchedEffect(token, resident.has_profile_photo) {
                if (token != null && resident.has_profile_photo && profilePhotoBytes == null) {
                    busy = true
                    try {
                        onProfilePhotoChange(api.profilePhoto(token))
                    } catch (e: Exception) {
                        message = e.message ?: "No se pudo cargar la foto del perfil."
                    } finally {
                        busy = false
                    }
                }
            }
            Column(
                modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Mi perfil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Configuración")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (profilePhotoBytes != null) {
                        PhotoImage(profilePhotoBytes, Modifier.size(92.dp), "Foto de perfil")
                    } else {
                        Box(
                            Modifier.size(92.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                resident.full_name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString(""),
                                color = Blue,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(resident.full_name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(roleLabel(resident.role), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(onClick = pickPhoto, enabled = !busy) { Text("Cambiar foto") }
                        if (profilePhotoBytes != null) {
                            TextButton(
                                enabled = !busy && token != null,
                                onClick = {
                                    scope.launch {
                                        busy = true
                                        try {
                                            api.deleteProfilePhoto(token!!)
                                            onProfilePhotoChange(null)
                                            onProfileUpdated(resident.copy(has_profile_photo = false))
                                            message = "Foto eliminada."
                                        } catch (e: Exception) {
                                            message = e.message ?: "No se pudo eliminar la foto."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                            ) { Text("Quitar foto") }
                        }
                    }
                }
                HorizontalDivider()
                Text("Información de la cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                ServiceField("Nombre completo", fullName, { fullName = it })
                Text("Correo: ${resident.email}")
                Text("Apartamento: ${resident.apartment}")
                Button(
                    enabled = !busy && token != null && fullName.trim().length >= 2,
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                val updated = api.updateProfile(token!!, fullName.trim())
                                onProfileUpdated(updated)
                                message = "Perfil actualizado."
                            } catch (e: Exception) {
                                message = e.message ?: "No se pudo actualizar el perfil."
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text("Guardar cambios") }
                if (busy) CircularProgressIndicator()
                if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
            }
        }

        private fun roleLabel(role: String): String = when (role) {
            "admin" -> "Administrador"
            "security" -> "Guachimán / Seguridad"
            "plumber" -> "Plomero"
            else -> "Residente"
        }

        @Composable
        private fun RentalListingsScreen(
            token: String,
            residentId: Int,
            api: CondoApi,
            listings: List<RentalListing>,
            onRefresh: () -> Unit,
            onStartChat: (RentalListing) -> Unit,
        ) {
            val scope = rememberCoroutineScope()
            val photos = remember { mutableStateMapOf<Int, ByteArray>() }
            var title by remember { mutableStateOf("") }
            var description by remember { mutableStateOf("") }
            var price by remember { mutableStateOf("") }
            var selectedPhoto by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }
            var busy by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf("") }
            val pickPhoto = rememberPhotoPicker(
                onPhotoPicked = { bytes, type -> selectedPhoto = bytes to type },
                onError = { message = it },
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Apartamentos disponibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Consulta la oferta y escribe directamente al propietario.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ServiceField("Título del anuncio", title, { title = it })
                ServiceField("Precio mensual (DOP)", price, { price = it })
                ServiceField("Descripción", description, { description = it }, singleLine = false)
                OutlinedButton(onClick = pickPhoto, enabled = !busy) {
                    Text(if (selectedPhoto == null) "Añadir fotos del apartamento" else "Cambiar foto")
                }
                selectedPhoto?.let { PhotoImage(it.first, Modifier.fillMaxWidth().height(190.dp), "Foto del apartamento") }
                Button(
                    enabled = !busy && title.isNotBlank() && description.isNotBlank() && price.isNotBlank(),
                    onClick = {
                        scope.launch {
                            busy = true
                            message = ""
                            try {
                                api.createRental(token, title, description, price, selectedPhoto?.first, selectedPhoto?.second)
                                title = ""
                                description = ""
                                price = ""
                                selectedPhoto = null
                                onRefresh()
                                message = "Anuncio publicado."
                            } catch (e: Exception) {
                                message = e.message ?: "No se pudo publicar el apartamento."
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text("Publicar apartamento") }
                if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                if (listings.isEmpty()) Text("Todavía no hay apartamentos disponibles.")
                listings.forEach { listing ->
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (listing.has_photo) {
                                if (photos[listing.id] == null) {
                                    PhotoImage(null, Modifier.fillMaxWidth().height(160.dp))
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                try {
                                                    photos[listing.id] = api.rentalPhoto(token, listing.id)
                                                } catch (e: Exception) {
                                                    message = e.message ?: "No se pudo cargar la foto del anuncio."
                                                }
                                            }
                                        },
                                    ) { Text("Mostrar foto") }
                                } else {
                                    PhotoImage(photos[listing.id], Modifier.fillMaxWidth().height(190.dp), "Apartamento en alquiler")
                                }
                            }
                            Text(listing.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${listing.apartment} · ${listing.owner_name}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${listing.monthly_price_cents / 100.0} DOP / mes", color = Blue, fontWeight = FontWeight.SemiBold)
                            Text(listing.description)
                            if (listing.owner_id != residentId) {
                                Button(onClick = { onStartChat(listing) }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null)
                                    Text("  Hablar con el dueño")
                                }
                            }
                        }
                    }
                }
                if (busy) CircularProgressIndicator()
            }
        }

        @Composable
        private fun RentalChatsScreen(
            token: String,
            residentId: Int,
            api: CondoApi,
            chats: List<RentalChat>,
            initialChat: RentalChat?,
            onRefresh: () -> Unit,
        ) {
            val scope = rememberCoroutineScope()
            var activeChat by remember(initialChat?.id) { mutableStateOf(initialChat) }
            val messages = remember { mutableStateListOf<ChatMessage>() }
            var draft by remember { mutableStateOf("") }
            var busy by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf("") }

            LaunchedEffect(token, activeChat?.id) {
                val chatId = activeChat?.id ?: return@LaunchedEffect
                while (true) {
                    try {
                        messages.replaceWith(api.chatMessages(token, chatId))
                    } catch (e: Exception) {
                        error = e.message ?: "No se pudo actualizar la conversación."
                        break
                    }
                    delay(4000)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (activeChat == null) {
                    if (chats.isEmpty()) {
                        Text("Tus conversaciones con propietarios aparecerán aquí.")
                    } else {
                        chats.forEach { chat ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { activeChat = chat; error = "" },
                                shape = RoundedCornerShape(18.dp),
                            ) {
                                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(chat.listing_title, fontWeight = FontWeight.SemiBold)
                                    Text(chat.other_name.orEmpty(), style = MaterialTheme.typography.bodySmall)
                                    Text(chat.last_message ?: "Inicia la conversación", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { activeChat = null; onRefresh() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a conversaciones")
                        }
                        Column {
                            Text(activeChat!!.listing_title, fontWeight = FontWeight.SemiBold)
                            Text(activeChat!!.other_name.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                    Column(
                        Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 420.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        messages.forEach { item ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = if (item.sender_id == residentId) Arrangement.End else Arrangement.Start,
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (item.sender_id == residentId) Blue else MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(item.body, color = if (item.sender_id == residentId) Color.White else MaterialTheme.colorScheme.onSurface)
                                        Text(item.created_at.take(16), style = MaterialTheme.typography.labelSmall, color = if (item.sender_id == residentId) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Escribe un mensaje") },
                            singleLine = true,
                            colors = readableTextFieldColors(),
                        )
                        IconButton(
                            enabled = !busy && draft.isNotBlank(),
                            onClick = {
                                val chatId = activeChat!!.id
                                scope.launch {
                                    busy = true
                                    try {
                                        api.sendChatMessage(token, chatId, draft.trim())
                                        draft = ""
                                        messages.replaceWith(api.chatMessages(token, chatId))
                                        onRefresh()
                                    } catch (e: Exception) {
                                        error = e.message ?: "No se pudo enviar el mensaje."
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                        ) { Icon(Icons.Default.Send, contentDescription = "Enviar mensaje", tint = Blue) }
                    }
                }
                if (busy) CircularProgressIndicator()
            }
        }
