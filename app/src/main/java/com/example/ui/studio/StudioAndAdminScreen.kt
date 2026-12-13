package com.example.ui.studio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ParlourProfile
import com.example.data.SalonService
import com.example.data.StaffMember
import com.example.ui.components.GlowCard
import com.example.ui.components.ParlourGoogleMapsCard
import com.example.ui.components.StatusPill
import com.example.ui.components.statusColors
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.MintGlow
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SoftMist
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.StatusRose
import com.example.ui.theme.StatusRoseBg

@Composable
fun StudioAndAdminScreen(
    parlour: ParlourProfile,
    services: List<SalonService>,
    staff: List<StaffMember>,
    isPlatformAdmin: Boolean,
    adminParlours: List<ParlourProfile>,
    isWideScreen: Boolean,
    initialSubTab: Int = 0,
    onAddService: (String, String, Long, Long, String) -> Unit,
    onToggleService: (SalonService, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
    onAddStaff: (String, String, String, String, String, String) -> Unit,
    onToggleStaff: (StaffMember, Boolean) -> Unit,
    onUpdateParlourSettings: (Map<String, Any>, String) -> Unit,
    onAdminUpdateParlour: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
) {
    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    var showAddService by remember { mutableStateOf(false) }
    var showAddStaff by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isWideScreen) 20.dp else 16.dp, vertical = 12.dp),
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth(if (isWideScreen) 0.52f else 1f)
                .testTag("studio_segment_row"),
        ) {
            listOf("Services & Staff", "Integrations & Maps", "Admin SaaS").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                ) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        when (selectedTab) {
            0 -> ServicesAndStaffPane(
                services = services,
                staff = staff,
                isWideScreen = isWideScreen,
                onAddServiceClick = { showAddService = true },
                onToggleService = onToggleService,
                onDeleteService = onDeleteService,
                onAddStaffClick = { showAddStaff = true },
                onToggleStaff = onToggleStaff,
            )

            1 -> IntegrationsAndProfilePane(
                parlour = parlour,
                isWideScreen = isWideScreen,
                onUpdateSettings = onUpdateParlourSettings,
                onSignOut = onSignOut,
            )

            2 -> PlatformAdminPane(
                currentParlour = parlour,
                isPlatformAdmin = isPlatformAdmin,
                adminParlours = adminParlours,
                onUpdateTenant = onAdminUpdateParlour,
            )
        }
    }

    if (showAddService) {
        AddServiceDialog(
            onDismiss = { showAddService = false },
            onSave = { name, cat, price, mins, desc ->
                onAddService(name, cat, price, mins, desc)
                showAddService = false
            },
        )
    }

    if (showAddStaff) {
        AddStaffDialog(
            onDismiss = { showAddStaff = false },
            onSave = { name, role, spec, phone, hours ->
                onAddStaff(name, role, spec, phone, hours, "#C96A80")
                showAddStaff = false
            },
        )
    }
}

@Composable
private fun ServicesAndStaffPane(
    services: List<SalonService>,
    staff: List<StaffMember>,
    isWideScreen: Boolean,
    onAddServiceClick: () -> Unit,
    onToggleService: (SalonService, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
    onAddStaffClick: () -> Unit,
    onToggleStaff: (StaffMember, Boolean) -> Unit,
) {
    if (isWideScreen) {
        // Native Tablet 2-Pane: Services Catalog (Left) + Beauticians & Staff (Right)
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxSize(),
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Services & INR Pricing (${services.size})", style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = onAddServiceClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("add_service_button"),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Service")
                            }
                        }
                    }
                    items(services, key = { it.id }) { srv ->
                        ServiceRowCard(srv, onToggleService, onDeleteService)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxSize(),
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Beauticians & Staff (${staff.size})", style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = onAddStaffClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlushPink),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("add_staff_button"),
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Staff")
                            }
                        }
                    }
                    items(staff, key = { it.id }) { member ->
                        StaffRowCard(member, onToggleStaff)
                    }
                }
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 84.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Services & INR Pricing (${services.size})", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = onAddServiceClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_service_button"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Service")
                    }
                }
            }
            items(services, key = { it.id }) { srv ->
                ServiceRowCard(srv, onToggleService, onDeleteService)
            }
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Beauticians & Staff (${staff.size})", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = onAddStaffClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BlushPink),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_staff_button"),
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Staff")
                    }
                }
            }
            items(staff, key = { it.id }) { member ->
                StaffRowCard(member, onToggleStaff)
            }
        }
    }
}

@Composable
private fun ServiceRowCard(
    srv: SalonService,
    onToggleService: (SalonService, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
) {
    GlowCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Spa, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp))
                    Text(srv.name, style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    text = "${srv.category} • ₹${srv.priceInr} • ${srv.durationMins} mins • ${srv.bookingCount} bookings",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold,
                )
                if (srv.description.isNotBlank()) {
                    Text(srv.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = srv.available, onCheckedChange = { onToggleService(srv, it) })
                IconButton(onClick = { onDeleteService(srv.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete service", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun StaffRowCard(
    member: StaffMember,
    onToggleStaff: (StaffMember, Boolean) -> Unit,
) {
    GlowCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ForestGreenContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(member.name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                }
                Column {
                    Text(member.name, style = MaterialTheme.typography.titleSmall)
                    Text("${member.role} • ${member.workingHours}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(member.specialization, style = MaterialTheme.typography.bodySmall, color = BlushPink)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                        Text("${member.rating} • ${member.appointmentsCompleted} completed", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Switch(checked = member.active, onCheckedChange = { onToggleStaff(member, it) })
        }
    }
}

@Composable
private fun IntegrationsAndProfilePane(
    parlour: ParlourProfile,
    isWideScreen: Boolean,
    onUpdateSettings: (Map<String, Any>, String) -> Unit,
    onSignOut: () -> Unit,
) {
    var parlourName by remember(parlour.parlourName) { mutableStateOf(parlour.parlourName) }
    var hours by remember(parlour.operatingHours) { mutableStateOf(parlour.operatingHours) }
    var address by remember(parlour.address) { mutableStateOf(parlour.address) }
    var waNumber by remember(parlour.whatsappBusinessNumber) { mutableStateOf(parlour.whatsappBusinessNumber) }
    var webhookUrl by remember(parlour.whatsappWebhookUrl) { mutableStateOf(parlour.whatsappWebhookUrl) }
    var reviewLink by remember(parlour.googleReviewLink) { mutableStateOf(parlour.googleReviewLink) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onUpdateSettings(mapOf("logoUri" to uri.toString()), "Parlour logo updated!")
        }
    }

    val statusCard: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Signature Obsidian Dark Profile Header with Overlapping Mint-Framed Avatar (Top-Right Mockup)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ObsidianDark,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(22.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 34.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 44.dp, bottom = 18.dp, start = 16.dp, end = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = parlour.ownerName.ifBlank { parlour.parlourName },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ObsidianDark,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = parlour.ownerEmail.ifBlank { parlour.parlourName },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Floating Rounded-Square Mint-Framed Avatar
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MintGlow,
                            border = BorderStroke(3.dp, Color.White),
                            modifier = Modifier.size(68.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (parlour.ownerName.ifBlank { parlour.parlourName }).take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ObsidianDark,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            val settingsContext = LocalContext.current
            val waDeviceStatus = remember(settingsContext) {
                com.example.util.WhatsAppBridge.detectInstalledApps(settingsContext)
            }
            var selectedWaPref by remember(settingsContext) {
                mutableStateOf(com.example.util.WhatsAppBridge.loadPreference(settingsContext))
            }
            var autoOpenWa by remember(settingsContext) {
                mutableStateOf(com.example.util.WhatsAppBridge.loadAutoOpen(settingsContext))
            }

            GlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Connected Services", style = MaterialTheme.typography.titleMedium, color = ObsidianDark)
                    IntegrationStatusRow("Firebase Cloud & Google Auth", "Live", StatusEmeraldBg, StatusEmerald)
                    IntegrationStatusRow("Gemini AI Receptionist", "Live", StatusEmeraldBg, StatusEmerald)
                    IntegrationStatusRow("Google Maps Directions", "Live", StatusEmeraldBg, StatusEmerald)
                    IntegrationStatusRow(
                        "Real WhatsApp App",
                        if (waDeviceStatus.anyInstalled) "${waDeviceStatus.activeLabel(selectedWaPref)} ✓" else "Web Link (wa.me)",
                        StatusEmeraldBg,
                        StatusEmerald,
                    )
                    IntegrationStatusRow("Telephony (${parlour.telephonyProvider})", if (parlour.telephonyMode == "LIVE") "Live" else "Sandbox", StatusAmberBg, StatusAmber)
                }
            }

            // Real WhatsApp / WhatsApp Business App Link Card
            GlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Link Real WhatsApp App", style = MaterialTheme.typography.titleMedium, color = ObsidianDark)
                            Text(
                                text = "Choose which WhatsApp app on this device opens for bookings, reminders & offers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            text = if (waDeviceStatus.whatsappBusinessInstalled) "WA Business Installed ✓" else "WA Business Not Found",
                            backgroundColor = if (waDeviceStatus.whatsappBusinessInstalled) StatusEmeraldBg else SoftMist,
                            contentColor = if (waDeviceStatus.whatsappBusinessInstalled) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StatusPill(
                            text = if (waDeviceStatus.whatsappPersonalInstalled) "WhatsApp Installed ✓" else "WhatsApp Not Found",
                            backgroundColor = if (waDeviceStatus.whatsappPersonalInstalled) StatusEmeraldBg else SoftMist,
                            contentColor = if (waDeviceStatus.whatsappPersonalInstalled) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        com.example.util.WhatsAppAppPreference.entries.forEach { pref ->
                            FilterChip(
                                selected = selectedWaPref == pref,
                                onClick = {
                                    selectedWaPref = pref
                                    com.example.util.WhatsAppBridge.savePreference(settingsContext, pref)
                                    onUpdateSettings(
                                        mapOf("whatsappMode" to "LIVE"),
                                        "Linked to ${pref.label}!",
                                    )
                                },
                                label = { Text(pref.label) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Open WhatsApp on Send", style = MaterialTheme.typography.titleSmall, color = ObsidianDark)
                            Text(
                                "Immediately open customer chat with pre-filled text when booking, reminding, or replying.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = autoOpenWa,
                            onCheckedChange = { checked ->
                                autoOpenWa = checked
                                com.example.util.WhatsAppBridge.saveAutoOpen(settingsContext, checked)
                            },
                            modifier = Modifier.testTag("whatsapp_auto_open_switch"),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "2-Way Tip: Long-press any customer message inside real WhatsApp → Share → \"Reply with GlowDesk AI\" to draft an instant reply!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianDark,
                            modifier = Modifier.padding(12.dp),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                com.example.util.WhatsAppBridge.openWhatsAppChat(
                                    context = settingsContext,
                                    phone = waNumber,
                                    message = "Namaste! GlowDesk AI is now linked to ${parlour.parlourName}'s real WhatsApp ✓",
                                    preference = selectedWaPref,
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianDark, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_real_whatsapp_button"),
                        ) {
                            Text("Test Real WhatsApp")
                        }
                        OutlinedButton(
                            onClick = {
                                com.example.util.WhatsAppBridge.openWhatsAppApp(settingsContext, selectedWaPref)
                            },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Open App", color = ObsidianDark)
                        }
                    }
                }
            }
        }
    }

    val mapsCard: @Composable () -> Unit = {
        ParlourGoogleMapsCard(
            parlourName = parlour.parlourName,
            address = parlour.address,
            city = parlour.city,
            latitude = parlour.latitude,
            longitude = parlour.longitude,
        )
    }

    val settingsCard: @Composable () -> Unit = {
        GlowCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Parlour Profile & Webhook Settings", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = parlourName, onValueChange = { parlourName = it }, label = { Text("Parlour Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Operating Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Parlour Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = waNumber, onValueChange = { waNumber = it }, label = { Text("WhatsApp Business Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = webhookUrl, onValueChange = { webhookUrl = it }, label = { Text("WhatsApp Webhook Callback URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reviewLink, onValueChange = { reviewLink = it }, label = { Text("Google Review Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Update Logo")
                    }
                    Button(
                        onClick = {
                            onUpdateSettings(
                                mapOf(
                                    "parlourName" to parlourName.trim().take(100),
                                    "operatingHours" to hours.trim().take(120),
                                    "address" to address.trim().take(240),
                                    "whatsappBusinessNumber" to waNumber.trim().take(30),
                                    "whatsappWebhookUrl" to webhookUrl.trim().take(300),
                                    "googleReviewLink" to reviewLink.trim().take(300),
                                ),
                                "Saved parlour & integration settings!",
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Settings")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // Signature Full-Width Dark Obsidian "Log out" Pill Bar (Top-Right Mockup)
                Button(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianDark,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Log out", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (isWideScreen) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            LazyColumn(
                modifier = Modifier.weight(0.46f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item { statusCard() }
                item { mapsCard() }
            }
            LazyColumn(
                modifier = Modifier.weight(0.54f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item { settingsCard() }
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 84.dp),
        ) {
            item { statusCard() }
            item { mapsCard() }
            item { settingsCard() }
        }
    }
}

@Composable
private fun IntegrationStatusRow(
    name: String,
    statusLabel: String,
    bg: Color,
    fg: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        StatusPill(statusLabel, bg, fg)
    }
}

@Composable
private fun PlatformAdminPane(
    currentParlour: ParlourProfile,
    isPlatformAdmin: Boolean,
    adminParlours: List<ParlourProfile>,
    onUpdateTenant: (String, String, String, String) -> Unit,
) {
    val displayedTenants = if (isPlatformAdmin && adminParlours.isNotEmpty()) adminParlours else listOf(currentParlour)
    val totalRuns = displayedTenants.sumOf { it.automationRunsCount }
    val activeSubs = displayedTenants.count { it.accountStatus == "ACTIVE" }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp),
    ) {
        item {
            GlowCard(
                containerColor = ForestGreenContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = ForestGreen)
                        Text("Platform Owner SaaS Console", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                    }
                    Text(
                        text = if (isPlatformAdmin) {
                            "Verified Platform Admin — viewing live registered multi-tenant parlours from Firestore."
                        } else {
                            "Tenant View — displaying your parlour's subscription & usage. Multi-tenant directory requires Platform Admin privileges."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("${displayedTenants.size}", style = MaterialTheme.typography.headlineSmall, color = ForestGreen)
                            Text("Registered Parlours", style = MaterialTheme.typography.labelSmall)
                        }
                        Column {
                            Text("$activeSubs", style = MaterialTheme.typography.headlineSmall, color = ForestGreen)
                            Text("Active Accounts", style = MaterialTheme.typography.labelSmall)
                        }
                        Column {
                            Text("$totalRuns", style = MaterialTheme.typography.headlineSmall, color = BlushPink)
                            Text("Automation Runs", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        items(displayedTenants, key = { it.id.ifBlank { it.ownerUid } }) { tenant ->
            val (acctBg, acctFg) = statusColors(tenant.accountStatus)
            val (payBg, payFg) = statusColors(tenant.paymentStatus)
            GlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tenant.parlourName, style = MaterialTheme.typography.titleMedium)
                            Text("${tenant.ownerName} • ${tenant.ownerEmail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${tenant.city} • ${tenant.automationRunsCount} automation runs", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusPill(tenant.accountStatus, acctBg, acctFg)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("Plan: ${tenant.subscriptionPlan}", BlushContainer, BlushPink)
                        StatusPill("Billing: ${tenant.paymentStatus}", payBg, payFg)
                    }

                    if (isPlatformAdmin) {
                        Text("Manage Plan & Account Status", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf("FREE", "GROWTH", "PRO").forEach { plan ->
                                FilterChip(
                                    selected = tenant.subscriptionPlan == plan,
                                    onClick = { onUpdateTenant(tenant.id.ifBlank { tenant.ownerUid }, plan, "ACTIVE", tenant.accountStatus) },
                                    label = { Text(plan) },
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val nextStatus = if (tenant.accountStatus == "ACTIVE") "SUSPENDED" else "ACTIVE"
                                    onUpdateTenant(tenant.id.ifBlank { tenant.ownerUid }, tenant.subscriptionPlan, tenant.paymentStatus, nextStatus)
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    if (tenant.accountStatus == "ACTIVE") "Suspend" else "Reactivate",
                                    color = if (tenant.accountStatus == "ACTIVE") StatusRose else ForestGreen,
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
private fun AddServiceDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long, Long, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Facial & Skincare") }
    var priceStr by remember { mutableStateOf("1200") }
    var durationStr by remember { mutableStateOf("45") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Salon Service") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it.filter { c -> c.isDigit() } }, label = { Text("Price (₹)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = durationStr, onValueChange = { durationStr = it.filter { c -> c.isDigit() } }, label = { Text("Mins") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        category,
                        priceStr.toLongOrNull() ?: 500L,
                        (durationStr.toLongOrNull() ?: 45L).coerceIn(5L, 480L),
                        desc,
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Add Service") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AddStaffDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Senior Beautician") }
    var spec by remember { mutableStateOf("Facials & Threading") }
    var phone by remember { mutableStateOf("+91 ") }
    var hours by remember { mutableStateOf("10:00 AM - 7:30 PM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Beautician / Staff") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialisation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Working Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, role, spec, phone, hours) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Add Staff") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
