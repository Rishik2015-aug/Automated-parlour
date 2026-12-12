package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.viewmodel.GlowDeskViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            GlowDeskTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppContent()
                }
            }
        }
    }
}

private enum class GlowTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    OVERVIEW("Overview", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BOOKINGS("AI & Book", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    AUTOMATE("Automate", Icons.Filled.AutoMode, Icons.Outlined.AutoMode),
    GROWTH("CRM", Icons.Filled.Groups, Icons.Outlined.Groups),
    STUDIO("Studio", Icons.Filled.Storefront, Icons.Outlined.Storefront),
}

@Composable
private fun AppContent() {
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

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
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

                BackHandler(enabled = activeTab != GlowTab.OVERVIEW) {
                    activeTab = GlowTab.OVERVIEW
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideScreen = maxWidth >= 720.dp

                    val mainContent: @Composable (Modifier) -> Unit = { contentMod ->
                        Box(
                            modifier = contentMod.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(modifier = Modifier.widthIn(max = 1120.dp).fillMaxSize()) {
                                when (activeTab) {
                                    GlowTab.OVERVIEW -> DashboardScreen(
                                        parlour = parlour,
                                        appointments = appointments,
                                        customers = customers,
                                        missedCalls = missedCalls,
                                        services = services,
                                        automations = automations,
                                        isWideScreen = isWideScreen,
                                        onOpenAiReceptionist = { activeTab = GlowTab.BOOKINGS },
                                        onOpenMissedCalls = {
                                            automationsSubTab = 1
                                            activeTab = GlowTab.AUTOMATE
                                        },
                                        onOpenCustomers = { activeTab = GlowTab.GROWTH },
                                        onOpenAutomations = {
                                            automationsSubTab = 0
                                            activeTab = GlowTab.AUTOMATE
                                        },
                                        onSimulateMissedCall = { viewModel.simulateMissedCall("+91 98207 55109") },
                                        onSendBirthdayWish = { cust ->
                                            viewModel.sendManualWhatsAppMessage(
                                                cust.name,
                                                cust.phone,
                                                "Happy Birthday ${cust.name}! Enjoy 15% OFF any facial or spa treat this week at ${parlour.parlourName}. Code: BDAYGLOW.",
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
                                    )

                                    GlowTab.AUTOMATE -> AutomationsScreen(
                                        automations = automations,
                                        missedCalls = missedCalls,
                                        messages = messages,
                                        isGeneratingCopy = isGeneratingCopy,
                                        initialSubTab = automationsSubTab,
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
                                    )

                                    GlowTab.GROWTH -> CrmAndGrowthScreen(
                                        parlour = parlour,
                                        customers = customers,
                                        appointments = appointments,
                                        staff = staff,
                                        campaigns = campaigns,
                                        reviews = reviews,
                                        isGeneratingCopy = isGeneratingCopy,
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
                    }

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    Column {
                                        Text(
                                            text = when (activeTab) {
                                                GlowTab.OVERVIEW -> "GlowDesk"
                                                GlowTab.BOOKINGS -> "AI Receptionist & Bookings"
                                                GlowTab.AUTOMATE -> "Automation Control Centre"
                                                GlowTab.GROWTH -> "CRM, Campaigns & Reviews"
                                                GlowTab.STUDIO -> "Studio, Maps & SaaS Admin"
                                            },
                                            style = MaterialTheme.typography.headlineSmall,
                                        )
                                    }
                                },
                                actions = {
                                    StatusPill(
                                        text = parlour.subscriptionPlan,
                                        backgroundColor = if (parlour.accountStatus == "ACTIVE") ForestGreenContainer else BlushContainer,
                                        contentColor = if (parlour.accountStatus == "ACTIVE") ForestGreen else BlushPink,
                                        modifier = Modifier.padding(end = 14.dp),
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background,
                                ),
                            )
                        },
                        bottomBar = {
                            if (!isWideScreen) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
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
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            },
                                            label = { Text(tab.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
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
                                    modifier = Modifier.fillMaxHeight(),
                                ) {
                                    Spacer(Modifier.height(12.dp))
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
                                mainContent(Modifier.weight(1f))
                            }
                        } else {
                            mainContent(Modifier.padding(innerPadding))
                        }
                    }
                }
            }
        }
    }
}
