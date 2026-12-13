package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GeminiReceptionistService
import com.example.data.GlowDeskRepository
import com.example.data.ParlourProfile
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.ParlourOnboardingScreen
import com.example.ui.auth.signOutUser
import com.example.ui.automations.AutomationsScreen
import com.example.ui.bookings.BookingsAndAiScreen
import com.example.ui.components.StatusPill
import com.example.ui.crm.CrmAndGrowthScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.studio.StudioAndAdminScreen
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.GlowDeskTheme
import com.example.ui.theme.MintGlow
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SoftMist
import com.example.ui.theme.StatusRose
import com.example.ui.theme.WarmSand
import com.example.ui.viewmodel.GlowDeskViewModel
import com.example.util.WhatsAppBridge
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainActivity : ComponentActivity() {
    private val _incomingWhatsAppShare = MutableStateFlow<String?>(null)
    val incomingWhatsAppShare: StateFlow<String?> = _incomingWhatsAppShare.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any UI or ViewModels
        configureAppCheck(this, intent)

        // Capture any customer message shared directly from real WhatsApp
        WhatsAppBridge.extractSharedWhatsAppText(intent)?.let { shared ->
            _incomingWhatsAppShare.value = shared
        }

        enableEdgeToEdge()

        setContent {
            GlowDeskTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val sharedText by incomingWhatsAppShare.collectAsStateWithLifecycle()
                    AppContent(
                        incomingSharedMessage = sharedText,
                        onConsumeSharedMessage = { _incomingWhatsAppShare.value = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        WhatsAppBridge.extractSharedWhatsAppText(intent)?.let { shared ->
            _incomingWhatsAppShare.value = shared
        }
    }
}

private enum class GlowTab(
    val label: String,
    val wideLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    OVERVIEW("Home", "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BOOKINGS("Bookings", "AI & Bookings", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    AUTOMATE("Autopilot", "Autopilot", Icons.Filled.AutoMode, Icons.Outlined.AutoMode),
    GROWTH("Clients", "Clients & Offers", Icons.Filled.Groups, Icons.Outlined.Groups),
    STUDIO("Profile", "Profile & Studio", Icons.Filled.Storefront, Icons.Outlined.Storefront),
}

@Composable
private fun AppContent(
    incomingSharedMessage: String? = null,
    onConsumeSharedMessage: () -> Unit = {},
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedGlowDeskShell(
                currentUserId = uid,
                userName = user.displayName.orEmpty(),
                userEmail = user.email.orEmpty(),
                emailVerified = user.isEmailVerified,
                incomingSharedMessage = incomingSharedMessage,
                onConsumeSharedMessage = onConsumeSharedMessage,
                onSignedOut = { currentUser = null },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedGlowDeskShell(
    currentUserId: String,
    userName: String,
    userEmail: String,
    emailVerified: Boolean,
    incomingSharedMessage: String?,
    onConsumeSharedMessage: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GlowDeskViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GlowDeskViewModel(
                    repository = GlowDeskRepository(db),
                    aiService = GeminiReceptionistService(),
                    currentUserId = currentUserId,
                    currentUserEmail = userEmail,
                    currentUserEmailVerified = emailVerified,
                )
            }
        },
    )

    val parlourState by viewModel.parlourState.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val staff by viewModel.staff.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val missedCalls by viewModel.missedCalls.collectAsStateWithLifecycle()
    val automations by viewModel.automations.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val adminParlours by viewModel.adminParlours.collectAsStateWithLifecycle()

    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isSubmittingOnboarding by viewModel.isSubmittingOnboarding.collectAsStateWithLifecycle()
    val onboardingError by viewModel.onboardingError.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiStreaming by viewModel.isAiStreaming.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val humanHandoverActive by viewModel.humanHandoverActive.collectAsStateWithLifecycle()
    val extractedDraft by viewModel.extractedDraft.collectAsStateWithLifecycle()
    val isExtractingBooking by viewModel.isExtractingBooking.collectAsStateWithLifecycle()
    val isGeneratingCopy by viewModel.isGeneratingCopy.collectAsStateWithLifecycle()
    val hinglishMode by viewModel.hinglishMode.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    // Launch real WhatsApp / WhatsApp Business app whenever an outbound message is triggered
    LaunchedEffect(viewModel, context) {
        viewModel.whatsappLaunchEvents.collect { req ->
            val autoOpen = WhatsAppBridge.loadAutoOpen(context)
            if (req.forceLaunch || autoOpen) {
                val result = WhatsAppBridge.openWhatsAppChat(
                    context = context,
                    phone = req.phone,
                    message = req.message,
                )
                if (!result.launched && !result.errorMessage.isNullOrBlank()) {
                    viewModel.showStatusMessage(result.errorMessage)
                }
            }
        }
    }

    val performSignOut: () -> Unit = {
        signOutUser(credentialManager, scope) {
            onSignedOut()
        }
    }

    when (val state = parlourState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = ForestGreen)
                    Text("Loading your salon workspace...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Unable to load parlour account", style = MaterialTheme.typography.headlineSmall)
                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Button(onClick = performSignOut) {
                        Text("Sign Out & Retry")
                    }
                }
            }
        }

        is UiState.Success -> {
            val parlour: ParlourProfile? = state.data
            if (parlour == null || !parlour.onboardingComplete) {
                ParlourOnboardingScreen(
                    defaultOwnerName = userName,
                    defaultEmail = userEmail,
                    isSubmitting = isSubmittingOnboarding,
                    errorMessage = onboardingError,
                    onCompleteOnboarding = { pName, oName, phone, addr, city, hrs, logo, waNum, webhook, tel, r24, r2, seed ->
                        viewModel.completeOnboarding(
                            pName, oName, phone, addr, city, hrs, logo, waNum, webhook, tel, r24, r2, seed,
                        )
                    },
                    onSignOut = performSignOut,
                )
            } else {
                var activeTab by remember { mutableStateOf(GlowTab.OVERVIEW) }
                var automationsSubTab by remember { mutableIntStateOf(0) }
                var autopilotPillar by remember { mutableIntStateOf(0) }
                var studioSubTab by remember { mutableIntStateOf(0) }
                var newBookingSignal by remember { mutableIntStateOf(0) }
                var showAccountSheet by remember { mutableStateOf(false) }

                // Route messages shared from real WhatsApp straight into Gemini AI Receptionist
                LaunchedEffect(incomingSharedMessage) {
                    val shared = incomingSharedMessage
                    if (!shared.isNullOrBlank()) {
                        activeTab = GlowTab.BOOKINGS
                        viewModel.sendChatMessage(shared)
                        viewModel.showStatusMessage("Drafting AI reply for shared WhatsApp message...")
                        onConsumeSharedMessage()
                    }
                }

                BackHandler(enabled = activeTab != GlowTab.OVERVIEW) {
                    activeTab = GlowTab.OVERVIEW
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isExpandedTablet = maxWidth >= 900.dp
                    val isWideScreen = maxWidth >= 680.dp

                    val triggerNewBooking: () -> Unit = {
                        activeTab = GlowTab.BOOKINGS
                        newBookingSignal += 1
                    }

                    val screenHost: @Composable (Modifier) -> Unit = { contentMod ->
                        Box(modifier = contentMod.fillMaxSize()) {
                            when (activeTab) {
                                GlowTab.OVERVIEW -> DashboardScreen(
                                    parlour = parlour,
                                    appointments = appointments,
                                    customers = customers,
                                    missedCalls = missedCalls,
                                    services = services,
                                    automations = automations,
                                    hinglishMode = hinglishMode,
                                    isWideScreen = isWideScreen,
                                    onOpenAutopilotPillar = { pillarIdx ->
                                        autopilotPillar = pillarIdx
                                        automationsSubTab = 0
                                        activeTab = GlowTab.AUTOMATE
                                    },
                                    onOpenAiReceptionist = { activeTab = GlowTab.BOOKINGS },
                                    onOpenMissedCalls = {
                                        autopilotPillar = 0
                                        automationsSubTab = 0
                                        activeTab = GlowTab.AUTOMATE
                                    },
                                    onOpenCustomers = { activeTab = GlowTab.GROWTH },
                                    onOpenAutomations = {
                                        automationsSubTab = 1
                                        activeTab = GlowTab.AUTOMATE
                                    },
                                    onSimulateMissedCall = { viewModel.simulateMissedCall("+91 98207 55109") },
                                    onSendBirthdayWish = { cust ->
                                        viewModel.sendManualWhatsAppMessage(
                                            cust.name,
                                            cust.phone,
                                            "Happy Birthday ${cust.name}! 🎉 Aaj ke liye special: ₹150 off at ${parlour.parlourName}. Code: BDAY150.",
                                        )
                                    },
                                )

                                GlowTab.BOOKINGS -> BookingsAndAiScreen(
                                    chatMessages = chatMessages,
                                    isAiStreaming = isAiStreaming,
                                    aiError = aiError,
                                    humanHandoverActive = humanHandoverActive,
                                    extractedDraft = extractedDraft,
                                    isExtractingBooking = isExtractingBooking,
                                    appointments = appointments,
                                    services = services,
                                    staff = staff,
                                    isWideScreen = isWideScreen,
                                    openNewBookingSignal = newBookingSignal,
                                    hasConflict = viewModel::hasSlotConflict,
                                    onSendChat = viewModel::sendChatMessage,
                                    onResetChat = viewModel::resetAiChat,
                                    onToggleHandover = viewModel::toggleHumanHandover,
                                    onExtractBooking = viewModel::extractBookingFromChat,
                                    onDismissDraft = viewModel::clearExtractedDraft,
                                    onConfirmBook = { name, phone, srv, stf, date, slot, source, notes ->
                                        viewModel.bookAppointment(name, phone, srv, stf, date, slot, source, notes)
                                    },
                                    onUpdateStatus = viewModel::updateAppointmentStatus,
                                    onReschedule = viewModel::rescheduleAppointment,
                                    onSendReminder = viewModel::sendAppointmentReminder,
                                    onSendAiReplyToWhatsApp = { replyText ->
                                        viewModel.launchWhatsAppDirect(
                                            customerName = "WhatsApp Guest",
                                            phone = "",
                                            message = replyText,
                                            forceLaunch = true,
                                        )
                                    },
                                    onOpenWhatsAppChat = { apt ->
                                        val greeting = if (hinglishMode) {
                                            "Namaste ${apt.customerName} ji! ${parlour.parlourName} se message hai — aapka ${apt.serviceName} slot (${apt.dateIso}, ${apt.timeSlot}) ready hai."
                                        } else {
                                            "Hi ${apt.customerName}! Checking in from ${parlour.parlourName} about your ${apt.serviceName} appointment (${apt.dateIso} at ${apt.timeSlot})."
                                        }
                                        viewModel.launchWhatsAppDirect(
                                            customerName = apt.customerName,
                                            phone = apt.customerPhone,
                                            message = greeting,
                                            forceLaunch = true,
                                        )
                                    },
                                )

                                GlowTab.AUTOMATE -> AutomationsScreen(
                                    parlour = parlour,
                                    appointments = appointments,
                                    customers = customers,
                                    automations = automations,
                                    missedCalls = missedCalls,
                                    messages = messages,
                                    hinglishMode = hinglishMode,
                                    isGeneratingCopy = isGeneratingCopy,
                                    isWideScreen = isWideScreen,
                                    initialSubTab = automationsSubTab,
                                    initialPillar = autopilotPillar,
                                    onToggleHinglish = viewModel::toggleHinglishMode,
                                    onToggleAutomation = viewModel::toggleAutomation,
                                    onSaveAutomationTemplate = viewModel::saveAutomationTemplate,
                                    onImproveTemplateWithAi = { rule, onResult ->
                                        viewModel.generateAiCopy(
                                            "Rewrite and improve this beauty salon WhatsApp automation template for '${rule.title}' (trigger: ${rule.triggerCondition}). Keep placeholders like {{name}} intact. Current template: ${rule.messageTemplate}",
                                            onResult,
                                        )
                                    },
                                    onSimulateMissedCall = viewModel::simulateMissedCall,
                                    onTriggerMissedCallFollowUp = viewModel::triggerMissedCallFollowUp,
                                    onMarkMissedCallStatus = viewModel::markMissedCallStatus,
                                    onSendManualWhatsApp = viewModel::sendManualWhatsAppMessage,
                                    onOpenMessageInWhatsApp = { msg ->
                                        viewModel.launchWhatsAppDirect(
                                            customerName = msg.customerName,
                                            phone = msg.customerPhone,
                                            message = msg.body,
                                            forceLaunch = true,
                                        )
                                    },
                                    onBookMissedCallCombo = viewModel::bookMissedCallWithCombo,
                                    onUpdateAppointmentStatus = viewModel::updateAppointmentStatus,
                                    onRescheduleAppointment = viewModel::rescheduleAppointment,
                                    onPromoteWaitlist = viewModel::promoteWaitlistIntoSlot,
                                    onBookRepeatOrWinBack = viewModel::bookRepeatOrWinBack,
                                    onLaunchFestivalOffer = { title, tag, discount, body ->
                                        viewModel.createAndLaunchCampaign(
                                            title = title,
                                            type = "FESTIVAL",
                                            festivalTag = tag,
                                            segment = "All Customers",
                                            discountOffer = discount,
                                            messageBody = body,
                                            scheduleLabel = "Sent now",
                                            sendNow = true,
                                        )
                                    },
                                    onSendBirthdayWish = { cust, body ->
                                        viewModel.sendManualWhatsAppMessage(cust.name, cust.phone, body)
                                    },
                                    onSendStarReview = viewModel::sendQuickStarReviewLink,
                                )

                                GlowTab.GROWTH -> CrmAndGrowthScreen(
                                    parlour = parlour,
                                    customers = customers,
                                    appointments = appointments,
                                    staff = staff,
                                    campaigns = campaigns,
                                    reviews = reviews,
                                    isGeneratingCopy = isGeneratingCopy,
                                    isWideScreen = isWideScreen,
                                    onAddCustomer = viewModel::addCustomer,
                                    onUpdateCustomer = viewModel::updateCustomer,
                                    onCreateCampaign = viewModel::createAndLaunchCampaign,
                                    onGenerateAiCopy = viewModel::generateAiCopy,
                                    onAddReview = viewModel::addReview,
                                    onDraftReviewReply = viewModel::draftAiReviewReply,
                                    onResolveReview = viewModel::resolveReviewFollowUp,
                                    onSendWinBackMessage = { cust, body ->
                                        viewModel.sendManualWhatsAppMessage(cust.name, cust.phone, body)
                                    },
                                )

                                GlowTab.STUDIO -> StudioAndAdminScreen(
                                    parlour = parlour,
                                    services = services,
                                    staff = staff,
                                    isPlatformAdmin = viewModel.isPlatformAdmin,
                                    adminParlours = adminParlours,
                                    isWideScreen = isWideScreen,
                                    initialSubTab = studioSubTab,
                                    onAddService = viewModel::addService,
                                    onToggleService = viewModel::toggleServiceAvailability,
                                    onDeleteService = viewModel::deleteService,
                                    onAddStaff = viewModel::addStaff,
                                    onToggleStaff = viewModel::toggleStaffActive,
                                    onUpdateParlourSettings = viewModel::updateParlourConfig,
                                    onAdminUpdateParlour = viewModel::updateParlourSubscriptionAdmin,
                                    onSignOut = performSignOut,
                                )
                            }
                        }
                    }

                    if (isExpandedTablet) {
                        // Native Android Expanded Tablet Shell: Permanent Material 3 Navigation Sidebar + Full-Bleed Multi-Pane Workspace
                        Row(modifier = Modifier.fillMaxSize()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .width(244.dp)
                                    .fillMaxHeight(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 14.dp, vertical = 16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        // App Brand Lockup
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_glowdesk_emblem_clean),
                                                contentDescription = "GlowDesk emblem",
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp)),
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("GlowDesk", style = MaterialTheme.typography.titleLarge, color = ForestGreen)
                                                Text(
                                                    text = parlour.parlourName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }

                                        // Sleek Obsidian Dark Primary Action Pill
                                        ExtendedFloatingActionButton(
                                            onClick = triggerNewBooking,
                                            containerColor = ObsidianDark,
                                            contentColor = Color.White,
                                            shape = RoundedCornerShape(16.dp),
                                            icon = { Icon(Icons.Default.Add, contentDescription = null) },
                                            text = { Text("New Booking", style = MaterialTheme.typography.labelLarge) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("tablet_new_booking_fab"),
                                        )

                                        Spacer(Modifier.height(2.dp))

                                        // Minimalist Drawer Destinations
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            GlowTab.entries.forEach { tab ->
                                                val selected = activeTab == tab
                                                NavigationDrawerItem(
                                                    selected = selected,
                                                    onClick = { activeTab = tab },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.wideLabel,
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = tab.wideLabel,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            maxLines = 1,
                                                        )
                                                    },
                                                    colors = NavigationDrawerItemDefaults.colors(
                                                        selectedContainerColor = SoftMist,
                                                        selectedIconColor = ObsidianDark,
                                                        selectedTextColor = ObsidianDark,
                                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    ),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                                )
                                            }
                                        }
                                    }

                                    // Clickable Account Card at bottom of sidebar (opens Account Sheet)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SoftMist,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showAccountSheet = true }
                                            .testTag("account_profile_button"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(ForestGreen),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = parlour.ownerName.ifBlank { userEmail }.take(1).uppercase(),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = Color.White,
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = parlour.ownerName.ifBlank { "Salon Owner" },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = userEmail,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            StatusPill(
                                                text = parlour.subscriptionPlan,
                                                backgroundColor = BlushContainer,
                                                contentColor = BlushPink,
                                            )
                                        }
                                    }
                                }
                            }

                            VerticalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outlineVariant)

                            Scaffold(
                                modifier = Modifier.weight(1f),
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    TopAppBar(
                                        title = {
                                            Text(
                                                text = activeTab.wideLabel,
                                                style = MaterialTheme.typography.headlineSmall,
                                            )
                                        },
                                        actions = {
                                            val waStatus = remember(context) { WhatsAppBridge.detectInstalledApps(context) }
                                            val waPref = remember(context) { WhatsAppBridge.loadPreference(context) }
                                            StatusPill(
                                                text = if (waStatus.anyInstalled) "${waStatus.activeLabel(waPref)} ✓" else "WhatsApp Link",
                                                backgroundColor = ForestGreenContainer,
                                                contentColor = ForestGreen,
                                                modifier = Modifier
                                                    .padding(end = 16.dp)
                                                    .clickable {
                                                        studioSubTab = 2
                                                        activeTab = GlowTab.STUDIO
                                                    },
                                            )
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background,
                                        ),
                                    )
                                },
                            ) { innerPadding ->
                                screenHost(Modifier.padding(innerPadding))
                            }
                        }
                    } else {
                        // Medium Tablet (NavigationRail) & Phone (Minimalist White NavigationBar) Shell
                        Scaffold(
                            containerColor = Color.White,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                if (activeTab != GlowTab.OVERVIEW || isWideScreen) {
                                    TopAppBar(
                                        title = {
                                            Text(
                                                text = if (activeTab == GlowTab.OVERVIEW) parlour.parlourName else activeTab.wideLabel,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = ObsidianDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        actions = {
                                            Surface(
                                                shape = CircleShape,
                                                color = ForestGreenContainer,
                                                modifier = Modifier
                                                    .padding(end = 12.dp)
                                                    .size(38.dp)
                                                    .clickable { showAccountSheet = true }
                                                    .testTag("account_profile_button"),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = parlour.ownerName.ifBlank { userEmail }.take(1).uppercase(),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = ObsidianDark,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = Color.White,
                                        ),
                                    )
                                }
                            },
                            bottomBar = {
                                if (!isWideScreen) {
                                    NavigationBar(
                                        containerColor = Color.White,
                                        tonalElevation = 0.dp,
                                        windowInsets = WindowInsets.navigationBars,
                                    ) {
                                        GlowTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { activeTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label,
                                                        tint = if (selected) ObsidianDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(22.dp),
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        maxLines = 1,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) ObsidianDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                },
                                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                            )
                                        }
                                    }
                                }
                            },
                        ) { innerPadding ->
                            if (isWideScreen) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                ) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        header = {
                                            FloatingActionButton(
                                                onClick = triggerNewBooking,
                                                containerColor = ForestGreen,
                                                contentColor = Color.White,
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "New Booking")
                                            }
                                        },
                                        modifier = Modifier.fillMaxHeight(),
                                    ) {
                                        GlowTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { activeTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label,
                                                    )
                                                },
                                                label = { Text(tab.label) },
                                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                            )
                                        }
                                    }
                                    VerticalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                    screenHost(Modifier.weight(1f))
                                }
                            } else {
                                screenHost(Modifier.padding(innerPadding))
                            }
                        }
                    }

                    // Native Material 3 Account & Workspace Bottom Sheet
                    if (showAccountSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showAccountSheet = false },
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(ForestGreen),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = parlour.ownerName.ifBlank { userEmail }.take(1).uppercase(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(parlour.ownerName.ifBlank { "Salon Owner" }, style = MaterialTheme.typography.titleLarge)
                                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${parlour.parlourName} • ${parlour.city}", style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                                    }
                                    StatusPill(parlour.subscriptionPlan, BlushContainer, BlushPink)
                                }

                                HorizontalDivider()

                                AccountSheetActionRow(
                                    icon = Icons.Default.Storefront,
                                    title = "Studio Services & Staff",
                                    subtitle = "Manage prices, beauticians & working hours",
                                    onClick = {
                                        showAccountSheet = false
                                        studioSubTab = 0
                                        activeTab = GlowTab.STUDIO
                                    },
                                )
                                AccountSheetActionRow(
                                    icon = Icons.Default.Map,
                                    title = "Parlour Profile, WhatsApp & Google Maps",
                                    subtitle = "Edit address, webhook URL, logo & review link",
                                    onClick = {
                                        showAccountSheet = false
                                        studioSubTab = 1
                                        activeTab = GlowTab.STUDIO
                                    },
                                )
                                AccountSheetActionRow(
                                    icon = Icons.Default.AdminPanelSettings,
                                    title = "Subscription & SaaS Admin Console",
                                    subtitle = "View plan status & multi-tenant parlour metrics",
                                    onClick = {
                                        showAccountSheet = false
                                        studioSubTab = 2
                                        activeTab = GlowTab.STUDIO
                                    },
                                )

                                HorizontalDivider()

                                OutlinedButton(
                                    onClick = {
                                        showAccountSheet = false
                                        performSignOut()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, StatusRose),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = StatusRose)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sign Out", color = StatusRose)
                                }

                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountSheetActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WarmSand.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
