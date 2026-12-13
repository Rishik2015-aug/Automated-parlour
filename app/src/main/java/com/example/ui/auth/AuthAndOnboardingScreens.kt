package com.example.ui.auth

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmSand

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<AuthDiagnosticError?>(null) }
    var pickerDismissedHint by remember { mutableStateOf(false) }
    var showAccountHelpDialog by remember { mutableStateOf(false) }
    var showSha1Dialog by remember { mutableStateOf(false) }
    var copiedSha1 by remember { mutableStateOf(false) }

    val installedSha1 = remember(context) { getInstalledApkSha1(context) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    val triggerSignIn: () -> Unit = {
        authError = null
        pickerDismissedHint = false
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { err ->
                isLoading = false
                authError = err
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
                pickerDismissedHint = true
            },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream),
    ) {
        val isTabletLayout = maxWidth >= 720.dp

        if (isTabletLayout) {
            // Native Android Tablet Split-Screen Auth (No stretched mobile web landing page)
            Row(modifier = Modifier.fillMaxSize()) {
                // Left Brand Showcase Pane (46%)
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .background(ForestGreenDark),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_salon_welcome_1797076513114),
                        contentDescription = "GlowDesk studio workspace artwork",
                        contentScale = ContentScale.Crop,
                        alpha = 0.28f,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ForestGreen.copy(alpha = 0.88f),
                                        ForestGreenDark.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 36.dp, vertical = 32.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Brand lockup
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_glowdesk_emblem_clean),
                                contentDescription = "GlowDesk emblem",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Column {
                                Text(
                                    text = "GlowDesk",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "SALON AUTOMATION DESK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BlushContainer,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BlushPink,
                            ) {
                                Text(
                                    text = "4 cheezein automatic • 1 call = ₹800",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                            Text(
                                text = "Your Parlour Desk,\nAutomated with AI.",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "When your beauticians are busy at the chair, GlowDesk rescues missed calls, fills cancelled slots from the waitlist, brings back repeat clients, and sends festival & birthday offers automatically.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )

                            Spacer(Modifier.height(2.dp))

                            TabletBrandPillar(
                                icon = Icons.Default.PhoneMissed,
                                title = "1. Missed Call = Booking + Combo Upsell",
                                subtitle = "Instant WhatsApp slot picker & ₹50 combo offer",
                            )
                            TabletBrandPillar(
                                icon = Icons.Default.CalendarMonth,
                                title = "2. Reminder + Instant Waitlist Auto-Fill",
                                subtitle = "Cancelled slots automatically go to waitlisted guests",
                            )
                            TabletBrandPillar(
                                icon = Icons.Default.SupportAgent,
                                title = "3. Repeat Ring & 4. Festival + 5★ Reviews",
                                subtitle = "21-day threading, 60-day win-back, Karwa Chauth & Google reviews",
                            )
                        }

                        Text(
                            text = "GlowDesk Android • Hinglish & English Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                }

                // Right Sign-In Action Pane (54%)
                Box(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(32.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ForestGreenContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                    Text("Parlour Owner Sign-In", style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Welcome back",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Sign in with Google to open your parlour dashboard or register a new beauty parlour workspace.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AuthErrorAndDiagnosticsBlock(
                                authError = authError,
                                pickerDismissedHint = pickerDismissedHint,
                                onOpenSha1Helper = { showSha1Dialog = true },
                            )

                            GoogleSignInPrimaryButton(
                                isLoading = isLoading,
                                onClick = triggerSignIn,
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = { showAccountHelpDialog = true },
                                    modifier = Modifier.testTag("forgot_account_help_button"),
                                ) {
                                    Text("Account Recovery", style = MaterialTheme.typography.labelMedium)
                                }
                                TextButton(
                                    onClick = { showSha1Dialog = true },
                                    modifier = Modifier.testTag("sign_in_diagnostics_button"),
                                ) {
                                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sign-In Diagnostics", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Compact Phone Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = ForestGreen,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_glowdesk_emblem_clean),
                            contentDescription = "GlowDesk logo",
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape),
                        )
                        Text(
                            text = "GLOWDESK STUDIO AI",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.height(176.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_salon_welcome_1797076513114),
                            contentDescription = "Indian beauty parlour studio illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = ForestGreen.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushContainer, modifier = Modifier.size(14.dp))
                                Text("24/7 AI Salon Receptionist", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }

                Text(
                    text = "Run Your Beauty Parlour on Autopilot",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "AI WhatsApp bookings, missed-call recovery, smart reminders, CRM & festival campaigns.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                AuthErrorAndDiagnosticsBlock(
                    authError = authError,
                    pickerDismissedHint = pickerDismissedHint,
                    onOpenSha1Helper = { showSha1Dialog = true },
                )

                GoogleSignInPrimaryButton(
                    isLoading = isLoading,
                    onClick = triggerSignIn,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    TextButton(
                        onClick = { showAccountHelpDialog = true },
                        modifier = Modifier.testTag("forgot_account_help_button"),
                    ) {
                        Text("Account Help", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = { showSha1Dialog = true },
                        modifier = Modifier.testTag("sign_in_diagnostics_button"),
                    ) {
                        Text("Sign-In Diagnostics", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showAccountHelpDialog) {
        AlertDialog(
            onDismissRequest = { showAccountHelpDialog = false },
            title = { Text("Account & Password Recovery") },
            text = {
                Text(
                    "GlowDesk uses passwordless Google Sign-In so you never lose access to your parlour's CRM or bookings. Tap 'Recover Google Account' to reset your Google password securely.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAccountHelpDialog = false
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://accounts.google.com/signin/recovery")))
                        }
                    },
                ) { Text("Recover Google Account") }
            },
            dismissButton = {
                TextButton(onClick = { showAccountHelpDialog = false }) { Text("Close") }
            },
        )
    }

    if (showSha1Dialog) {
        AlertDialog(
            onDismissRequest = {
                showSha1Dialog = false
                copiedSha1 = false
            },
            title = { Text("Installed APK Sign-In Diagnostics") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "If tapping your Google account closes the popup and brings you back here, this APK's signing SHA-1 needs to match Firebase:",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Surface(
                        color = WarmSand,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Installed APK SHA-1:", style = MaterialTheme.typography.labelSmall, color = ForestGreen, fontWeight = FontWeight.Bold)
                            Text(
                                text = installedSha1 ?: "Unavailable",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            )
                        }
                    }
                    Text(
                        text = "Fix (pick either):\n• Add DEBUG_KEYSTORE_BASE64 in GitHub Secrets & rebuild so it uses the pre-registered SHA-1.\n• Or paste the SHA-1 above into Firebase Console → Project Settings → Android App → Add fingerprint.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (copiedSha1) {
                        Text("Copied SHA-1 to clipboard!", style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sha = installedSha1 ?: return@Button
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("GlowDesk APK SHA-1", sha))
                        copiedSha1 = true
                    },
                    enabled = !installedSha1.isNullOrBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy SHA-1")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSha1Dialog = false
                    copiedSha1 = false
                }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun TabletBrandPillar(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = BlushContainer, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.74f))
        }
    }
}

@Composable
private fun AuthErrorAndDiagnosticsBlock(
    authError: AuthDiagnosticError?,
    pickerDismissedHint: Boolean,
    onOpenSha1Helper: () -> Unit,
) {
    if (authError != null) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                    Text(
                        text = authError.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
                Text(
                    text = authError.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                if (authError.isSigningConfigLikely) {
                    TextButton(
                        onClick = onOpenSha1Helper,
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Text("View Installed APK SHA-1", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else if (pickerDismissedHint) {
        Surface(
            color = StatusAmberBg,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Google account popup closed before signing in.",
                    style = MaterialTheme.typography.titleSmall,
                    color = StatusAmber,
                )
                Text(
                    text = "If you tapped your Google account and it returned here, the sideloaded APK's signing SHA-1 doesn't match Firebase yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = onOpenSha1Helper,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("Check APK SHA-1", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GoogleSignInPrimaryButton(
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ForestGreen,
            contentColor = Color.White,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("google_sign_in_button"),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("Signing in securely...", style = MaterialTheme.typography.labelLarge)
        } else {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Continue with Google",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun ParlourOnboardingScreen(
    defaultOwnerName: String,
    defaultEmail: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onCompleteOnboarding: (
        parlourName: String,
        ownerName: String,
        phone: String,
        address: String,
        city: String,
        operatingHours: String,
        logoUri: String,
        whatsappNumber: String,
        webhookUrl: String,
        telephonyProvider: String,
        reminder24h: Boolean,
        reminder2h: Boolean,
        seedDemoData: Boolean,
    ) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(1) }

    var parlourName by remember { mutableStateOf("Glow Beauty Parlour") }
    var ownerName by remember { mutableStateOf(defaultOwnerName.ifBlank { "Meera Sharma" }) }
    var phone by remember { mutableStateOf("+91 98201 44512") }
    var address by remember { mutableStateOf("14, Linking Road, Bandra West") }
    var city by remember { mutableStateOf("Mumbai") }
    var operatingHours by remember { mutableStateOf("10:00 AM - 8:30 PM (Tue–Sun)") }
    var logoUri by remember { mutableStateOf("") }

    var whatsappNumber by remember { mutableStateOf("+91 98201 44512") }
    var webhookUrl by remember { mutableStateOf("https://api.glowdesk.in/webhooks/whatsapp") }
    var telephonyProvider by remember { mutableStateOf("Exotel India (Sandbox)") }
    var reminder24h by remember { mutableStateOf(true) }
    var reminder2h by remember { mutableStateOf(true) }
    var seedDemoData by remember { mutableStateOf(true) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            logoUri = uri.toString()
        }
    }

    val stepLabels = listOf(
        "1. Parlour Profile" to "Name, owner, phone & Google Maps address",
        "2. Brand & Demo Data" to "Logo, operating hours & starter catalog",
        "3. Automations & WhatsApp" to "Reminders, missed-call & webhook defaults",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val isWide = maxWidth >= 780.dp

        val formCard: @Composable (Modifier) -> Unit = { mod ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = mod,
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (step) {
                        1 -> {
                            Text("Tell us about your beauty parlour", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "This creates your private salon database and trains your Gemini AI Receptionist.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (isWide) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = parlourName,
                                        onValueChange = { parlourName = it },
                                        label = { Text("Parlour Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("onboarding_parlour_name"),
                                    )
                                    OutlinedTextField(
                                        value = ownerName,
                                        onValueChange = { ownerName = it },
                                        label = { Text("Owner Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = { Text("Parlour Phone Number") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it },
                                        label = { Text("City") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = parlourName,
                                    onValueChange = { parlourName = it },
                                    label = { Text("Parlour Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_parlour_name"),
                                )
                                OutlinedTextField(
                                    value = ownerName,
                                    onValueChange = { ownerName = it },
                                    label = { Text("Owner Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Parlour Phone Number") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = { Text("City") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Street Address") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedButton(
                                onClick = {
                                    val query = Uri.encode("$parlourName, $address, $city")
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query"))) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Preview Location on Google Maps")
                            }
                        }

                        2 -> {
                            Text("Operating Hours & Brand Logo", style = MaterialTheme.typography.headlineSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(ForestGreenContainer)
                                        .border(1.5.dp, ForestGreen.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (logoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = logoUri,
                                            contentDescription = "Selected parlour logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_glowdesk_emblem_clean),
                                            contentDescription = "Default parlour emblem",
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Parlour Brand Logo", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Pick an image using Android Photo Picker (no storage permission required).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Choose Logo")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = operatingHours,
                                onValueChange = { operatingHours = it },
                                label = { Text("Business Operating Hours") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Surface(
                                color = BlushContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pre-load Indian Salon Demo Data", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "Adds 6 services (Gold Facial, Bridal HD, Keratin Spa), 3 beauticians, sample guests & festival offers so you can test right away.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Switch(
                                        checked = seedDemoData,
                                        onCheckedChange = { seedDemoData = it },
                                        modifier = Modifier.testTag("onboarding_seed_toggle"),
                                    )
                                }
                            }
                        }

                        3 -> {
                            Text("WhatsApp, Missed Calls & Reminders", style = MaterialTheme.typography.headlineSmall)
                            Surface(
                                color = ForestGreenContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Sandbox Mode active by default: WhatsApp & Telephony calls log safely in Firestore until you connect live Meta/Exotel credentials.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                            OutlinedTextField(
                                value = whatsappNumber,
                                onValueChange = { whatsappNumber = it },
                                label = { Text("WhatsApp Business Number") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = webhookUrl,
                                onValueChange = { webhookUrl = it },
                                label = { Text("WhatsApp Webhook Endpoint URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = telephonyProvider,
                                onValueChange = { telephonyProvider = it },
                                label = { Text("Missed-Call Telephony Provider") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("24-Hour Appointment Reminders", style = MaterialTheme.typography.titleSmall)
                                    Text("Automatically confirm next-day bookings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = reminder24h, onCheckedChange = { reminder24h = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("2-Hour Same-Day Reminders", style = MaterialTheme.typography.titleSmall)
                                    Text("Reduce no-shows with a gentle slot nudge", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = reminder2h, onCheckedChange = { reminder2h = it })
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (step > 1) {
                            OutlinedButton(
                                onClick = { step -= 1 },
                                enabled = !isSubmitting,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Back")
                            }
                        }
                        Button(
                            onClick = {
                                if (step < 3) {
                                    step += 1
                                } else {
                                    onCompleteOnboarding(
                                        parlourName,
                                        ownerName,
                                        phone,
                                        address,
                                        city,
                                        operatingHours,
                                        logoUri,
                                        whatsappNumber,
                                        webhookUrl,
                                        telephonyProvider,
                                        reminder24h,
                                        reminder2h,
                                        seedDemoData,
                                    )
                                }
                            },
                            enabled = !isSubmitting && parlourName.isNotBlank(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(52.dp)
                                .testTag("onboarding_primary_cta"),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else if (step < 3) {
                                Text("Continue")
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Launch GlowDesk")
                            }
                        }
                    }
                }
            }
        }

        if (isWide) {
            // Native Tablet 2-Pane Setup Wizard
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = ForestGreen,
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Storefront, contentDescription = null, tint = Color.White)
                                }
                                Column {
                                    Text("Parlour Setup", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                                    Text(defaultEmail, style = MaterialTheme.typography.bodySmall, color = BlushContainer)
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.18f))

                            stepLabels.forEachIndexed { idx, (title, desc) ->
                                val active = step == idx + 1
                                val done = step > idx + 1
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (active) Color.White.copy(alpha = 0.16f) else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = if (done || active) BlushContainer else Color.White.copy(alpha = 0.35f),
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column {
                                            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                            Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Switch Google Account")
                        }
                    }
                }

                formCard(
                    Modifier
                        .weight(0.64f)
                        .fillMaxHeight(),
                )
            }
        } else {
            // Compact Phone Onboarding
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Parlour Setup", style = MaterialTheme.typography.headlineSmall)
                        Text("Step $step of 3 • $defaultEmail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onSignOut) { Text("Switch") }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Profile", "Hours", "WhatsApp").forEachIndexed { idx, label ->
                        val active = step >= idx + 1
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(if (active) ForestGreen else WarmSand),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                formCard(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}
