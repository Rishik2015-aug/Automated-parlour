package com.example.ui.automations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Appointment
import com.example.data.AutomationRule
import com.example.data.Customer
import com.example.data.MissedCallLog
import com.example.data.ParlourProfile
import com.example.data.WhatsAppMessage
import com.example.ui.components.GlowCard
import com.example.ui.components.StatusPill
import com.example.ui.components.statusColors
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.StatusRose
import com.example.ui.theme.WarmSand

@Composable
fun AutomationsScreen(
    parlour: ParlourProfile,
    appointments: List<Appointment>,
    customers: List<Customer>,
    automations: List<AutomationRule>,
    missedCalls: List<MissedCallLog>,
    messages: List<WhatsAppMessage>,
    hinglishMode: Boolean,
    isGeneratingCopy: Boolean,
    isWideScreen: Boolean,
    initialSubTab: Int = 0,
    initialPillar: Int = 0,
    onToggleHinglish: () -> Unit,
    onToggleAutomation: (AutomationRule, Boolean) -> Unit,
    onSaveAutomationTemplate: (AutomationRule, String, String) -> Unit,
    onImproveTemplateWithAi: (AutomationRule, (String) -> Unit) -> Unit,
    onSimulateMissedCall: (String) -> Unit,
    onTriggerMissedCallFollowUp: (MissedCallLog) -> Unit,
    onMarkMissedCallStatus: (MissedCallLog, String) -> Unit,
    onSendManualWhatsApp: (String, String, String) -> Unit,
    onOpenMessageInWhatsApp: (WhatsAppMessage) -> Unit = {},
    onBookMissedCallCombo: (MissedCallLog?, String, String, String, Boolean, String, String) -> Unit,
    onUpdateAppointmentStatus: (Appointment, String) -> Unit,
    onRescheduleAppointment: (Appointment, String, String) -> Unit,
    onPromoteWaitlist: (String, String, String?, String, Long, String, String) -> Unit,
    onBookRepeatOrWinBack: (Customer, String, String, Boolean, Long) -> Unit,
    onLaunchFestivalOffer: (String, String, String, String) -> Unit,
    onSendBirthdayWish: (Customer, String) -> Unit,
    onSendStarReview: (String, String, String, Int) -> Unit,
) {
    var selectedSubTab by remember(initialSubTab, isWideScreen) {
        mutableIntStateOf(initialSubTab.coerceIn(0, if (isWideScreen) 2 else 3))
    }
    var editingRule by remember { mutableStateOf<AutomationRule?>(null) }
    var showSimulateCallDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWideScreen) 20.dp else 14.dp, vertical = 10.dp),
        ) {
            if (isWideScreen) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .testTag("automations_segment_row"),
                ) {
                    listOf(
                        if (hinglishMode) "4-Step Autopilot" else "4-Pillar Autopilot",
                        "9 Rules (${automations.count { it.enabled }} ON)",
                        "Missed Calls & WhatsApp",
                    ).forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedSubTab == idx,
                            onClick = { selectedSubTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("automations_segment_row"),
                ) {
                    listOf("Autopilot", "Rules", "Calls", "Inbox").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedSubTab == idx,
                            onClick = { selectedSubTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 4),
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        if (selectedSubTab == 0) {
            ParlourAutopilotHub(
                parlour = parlour,
                appointments = appointments,
                customers = customers,
                missedCalls = missedCalls,
                hinglishMode = hinglishMode,
                isWideScreen = isWideScreen,
                initialPillar = initialPillar,
                onToggleHinglish = onToggleHinglish,
                onSimulateMissedCall = onSimulateMissedCall,
                onBookMissedCallCombo = onBookMissedCallCombo,
                onUpdateAppointmentStatus = onUpdateAppointmentStatus,
                onRescheduleAppointment = onRescheduleAppointment,
                onPromoteWaitlist = onPromoteWaitlist,
                onBookRepeatOrWinBack = onBookRepeatOrWinBack,
                onLaunchFestivalOffer = onLaunchFestivalOffer,
                onSendBirthdayWish = onSendBirthdayWish,
                onSendStarReview = onSendStarReview,
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = if (isWideScreen) 20.dp else 16.dp),
            ) {
                if (isWideScreen) {
                    if (selectedSubTab == 1) {
                        AutomationControlCentreList(
                            automations = automations,
                            isWideScreen = true,
                            onToggle = onToggleAutomation,
                            onConfigure = { editingRule = it },
                        )
                    } else {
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
                                    .weight(0.5f)
                                    .fillMaxSize(),
                            ) {
                                Box(modifier = Modifier.padding(14.dp)) {
                                    MissedCallManagementPane(
                                        missedCalls = missedCalls,
                                        onOpenSimulate = { showSimulateCallDialog = true },
                                        onTriggerFollowUp = onTriggerMissedCallFollowUp,
                                        onMarkStatus = onMarkMissedCallStatus,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(0.5f)
                                    .fillMaxSize(),
                            ) {
                                Box(modifier = Modifier.padding(14.dp)) {
                                    WhatsAppHistoryPane(
                                        messages = messages,
                                        onSendManual = onSendManualWhatsApp,
                                        onOpenInWhatsApp = onOpenMessageInWhatsApp,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    when (selectedSubTab) {
                        1 -> AutomationControlCentreList(
                            automations = automations,
                            isWideScreen = false,
                            onToggle = onToggleAutomation,
                            onConfigure = { editingRule = it },
                        )

                        2 -> MissedCallManagementPane(
                            missedCalls = missedCalls,
                            onOpenSimulate = { showSimulateCallDialog = true },
                            onTriggerFollowUp = onTriggerMissedCallFollowUp,
                            onMarkStatus = onMarkMissedCallStatus,
                        )

                        else -> WhatsAppHistoryPane(
                            messages = messages,
                            onSendManual = onSendManualWhatsApp,
                            onOpenInWhatsApp = onOpenMessageInWhatsApp,
                        )
                    }
                }
            }
        }
    }

    editingRule?.let { rule ->
        EditAutomationDialog(
            rule = rule,
            isGeneratingCopy = isGeneratingCopy,
            onImproveWithAi = { callback -> onImproveTemplateWithAi(rule, callback) },
            onDismiss = { editingRule = null },
            onSave = { trigger, template ->
                onSaveAutomationTemplate(rule, trigger, template)
                editingRule = null
            },
        )
    }

    if (showSimulateCallDialog) {
        var phoneInput by remember { mutableStateOf("+91 98192 55410") }
        AlertDialog(
            onDismissRequest = { showSimulateCallDialog = false },
            title = { Text("Simulate Incoming Missed Call") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sandbox Telephony Mode: Test how GlowDesk detects a missed call, matches existing CRM guests, and auto-triggers a WhatsApp booking link.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Caller Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSimulateMissedCall(phoneInput)
                        showSimulateCallDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text("Trigger Missed Call")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSimulateCallDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun AutomationControlCentreList(
    automations: List<AutomationRule>,
    isWideScreen: Boolean,
    onToggle: (AutomationRule, Boolean) -> Unit,
    onConfigure: (AutomationRule) -> Unit,
) {
    val sorted = automations.sortedBy { it.id }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp),
        modifier = Modifier.testTag("automation_control_list"),
    ) {
        item {
            Surface(
                color = ForestGreenContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = ForestGreen)
                    Column {
                        Text(
                            text = "9 Salon Automation Engines Ready",
                            style = MaterialTheme.typography.titleSmall,
                            color = ForestGreen,
                        )
                        Text(
                            text = "Toggle any workflow ON/OFF or customize its WhatsApp message template with Gemini AI.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (isWideScreen) {
            items(sorted.chunked(2), key = { chunk -> chunk.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { rule ->
                        AutomationRuleCard(
                            rule = rule,
                            onToggle = onToggle,
                            onConfigure = onConfigure,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(sorted, key = { it.id }) { rule ->
                AutomationRuleCard(
                    rule = rule,
                    onToggle = onToggle,
                    onConfigure = onConfigure,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AutomationRuleCard(
    rule: AutomationRule,
    onToggle: (AutomationRule, Boolean) -> Unit,
    onConfigure: (AutomationRule) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (modeBg, modeFg) = statusColors(rule.mode)
    GlowCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(rule.title, style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = rule.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { onToggle(rule, it) },
                            modifier = Modifier.testTag("automation_switch_${rule.ruleKey}"),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(rule.category, BlushContainer, BlushPink)
                        StatusPill(if (rule.mode == "LIVE") "LIVE" else "SANDBOX", modeBg, modeFg)
                        StatusPill("Last: ${rule.lastRunLabel.ifBlank { "Ready" }}", WarmSand, MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        color = WarmSand.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Trigger: ${rule.triggerCondition}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "\"${rule.messageTemplate}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Sent: ${rule.totalSent}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text("OK: ${rule.successCount}", style = MaterialTheme.typography.labelMedium, color = StatusEmerald)
                            Text("Fail: ${rule.failureCount}", style = MaterialTheme.typography.labelMedium, color = if (rule.failureCount > 0) StatusRose else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = { onConfigure(rule) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Configure", style = MaterialTheme.typography.labelMedium)
                        }
                    }
        }
    }
}

@Composable
private fun MissedCallManagementPane(
    missedCalls: List<MissedCallLog>,
    onOpenSimulate: () -> Unit,
    onTriggerFollowUp: (MissedCallLog) -> Unit,
    onMarkStatus: (MissedCallLog, String) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp),
        modifier = Modifier.testTag("missed_calls_list"),
    ) {
        item {
            GlowCard(
                containerColor = StatusAmberBg.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Missed Call Recovery", style = MaterialTheme.typography.titleMedium, color = StatusAmber)
                        Text(
                            text = "Telephony Sandbox active • Converts missed calls into WhatsApp bookings.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onOpenSimulate,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("simulate_missed_call_cta"),
                    ) {
                        Icon(Icons.Default.PhoneMissed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Simulate Call")
                    }
                }
            }
        }

        items(missedCalls, key = { it.id }) { call ->
            val (bg, fg) = statusColors(call.conversionStatus)
            GlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(call.callerName, style = MaterialTheme.typography.titleMedium)
                            Text("${call.callerPhone} • ${call.callTimeLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(call.conversionStatus.replace("_", " "), bg, fg)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            if (call.knownCustomer) "Existing CRM Guest" else "New Lead",
                            if (call.knownCustomer) ForestGreenContainer else BlushContainer,
                            if (call.knownCustomer) ForestGreen else BlushPink,
                        )
                        StatusPill(
                            if (call.customerReplied) "Customer Replied" else "Awaiting Reply",
                            if (call.customerReplied) StatusEmeraldBg else WarmSand,
                            if (call.customerReplied) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (call.followUpMessage.isNotBlank()) {
                        Surface(
                            color = WarmSand.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Auto-WhatsApp: \"${call.followUpMessage}\"",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!call.whatsappFollowUpSent) {
                            Button(
                                onClick = { onTriggerFollowUp(call) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text("Send WhatsApp Link")
                            }
                        }
                        if (call.conversionStatus != "BOOKED") {
                            if (!call.customerReplied) {
                                OutlinedButton(
                                    onClick = { onMarkStatus(call, "REPLIED") },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text("Mark Replied")
                                }
                            }
                            Button(
                                onClick = { onMarkStatus(call, "BOOKED") },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlushPink),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Convert to Booking")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsAppHistoryPane(
    messages: List<WhatsAppMessage>,
    onSendManual: (String, String, String) -> Unit,
    onOpenInWhatsApp: (WhatsAppMessage) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val waStatus = remember(context) { com.example.util.WhatsAppBridge.detectInstalledApps(context) }
    val waPref = remember(context) { com.example.util.WhatsAppBridge.loadPreference(context) }
    var recipient by remember { mutableStateOf("Pooja Malhotra") }
    var recipientPhone by remember { mutableStateOf("+91 98192 55410") }
    var bodyText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = StatusEmeraldBg,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (waStatus.anyInstalled) {
                            "Linked to ${waStatus.activeLabel(waPref)} ✓"
                        } else {
                            "Linked via WhatsApp Web (wa.me)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = StatusEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Messages open directly in real WhatsApp with text pre-filled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { com.example.util.WhatsAppBridge.openWhatsAppApp(context) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusEmerald),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text("Open App", color = StatusEmerald, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                val (sBg, sFg) = statusColors(msg.deliveryStatus)
                val dirLabel = when (msg.direction) {
                    "INBOUND" -> "Customer Inbound"
                    "OUTBOUND_HUMAN" -> "Owner Reply"
                    else -> "AI Receptionist"
                }
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Forum, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                Text(msg.customerName, style = MaterialTheme.typography.titleSmall)
                            }
                            StatusPill(msg.deliveryStatus.replace("_", " "), sBg, sFg)
                        }
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "$dirLabel • ${msg.timestampLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StatusEmeraldBg,
                                modifier = Modifier
                                    .clickable { onOpenInWhatsApp(msg) }
                                    .testTag("open_whatsapp_msg_${msg.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send in WhatsApp", tint = StatusEmerald, modifier = Modifier.size(12.dp))
                                    Text("Send in WhatsApp", style = MaterialTheme.typography.labelSmall, color = StatusEmerald, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Direct Real WhatsApp Message Sender
        GlowCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Send Direct WhatsApp Message", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = recipient,
                        onValueChange = { recipient = it },
                        label = { Text("Guest Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = recipientPhone,
                        onValueChange = { recipientPhone = it },
                        label = { Text("WhatsApp No.") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        placeholder = { Text("Type message to open in real WhatsApp...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            onSendManual(recipient.ifBlank { "Guest" }, recipientPhone, bodyText)
                            bodyText = ""
                        },
                        enabled = bodyText.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.testTag("direct_whatsapp_send_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send on real WhatsApp", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EditAutomationDialog(
    rule: AutomationRule,
    isGeneratingCopy: Boolean,
    onImproveWithAi: ((String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var trigger by remember { mutableStateOf(rule.triggerCondition) }
    var template by remember { mutableStateOf(rule.messageTemplate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure ${rule.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    label = { Text("Trigger Condition") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = template,
                    onValueChange = { template = it },
                    label = { Text("WhatsApp Message Template") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = { onImproveWithAi { improved -> template = improved } },
                    enabled = !isGeneratingCopy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isGeneratingCopy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Polishing with Gemini...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Polish Template with Gemini AI")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(trigger, template) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
