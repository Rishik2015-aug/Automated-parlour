package com.example.ui.bookings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.AiChatBubble
import com.example.data.Appointment
import com.example.data.DemoSeedData
import com.example.data.ExtractedBookingDraft
import com.example.data.SalonService
import com.example.data.StaffMember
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
import com.example.ui.theme.WarmSand

@Composable
fun BookingsAndAiScreen(
    chatMessages: List<AiChatBubble>,
    isAiStreaming: Boolean,
    aiError: String?,
    humanHandoverActive: Boolean,
    extractedDraft: ExtractedBookingDraft?,
    isExtractingBooking: Boolean,
    appointments: List<Appointment>,
    services: List<SalonService>,
    staff: List<StaffMember>,
    isWideScreen: Boolean,
    openNewBookingSignal: Int = 0,
    hasConflict: (dateIso: String, slot: String, staffName: String, ignoreId: String) -> Boolean,
    onSendChat: (String) -> Unit,
    onResetChat: () -> Unit,
    onToggleHandover: () -> Unit,
    onExtractBooking: () -> Unit,
    onDismissDraft: () -> Unit,
    onConfirmBook: (String, String, SalonService, StaffMember, String, String, String, String) -> Unit,
    onUpdateStatus: (Appointment, String) -> Unit,
    onReschedule: (Appointment, String, String) -> Unit,
    onSendReminder: (Appointment, Boolean) -> Unit,
    onSendAiReplyToWhatsApp: (String) -> Unit = {},
    onOpenWhatsAppChat: (Appointment) -> Unit = {},
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showManualBookingDialog by remember { mutableStateOf(false) }
    var rescheduleTarget by remember { mutableStateOf<Appointment?>(null) }

    LaunchedEffect(openNewBookingSignal) {
        if (openNewBookingSignal > 0) {
            showManualBookingDialog = true
        }
    }

    if (isWideScreen) {
        // Native Tablet Split-Screen: AI Receptionist (Left) + Live Schedule & Waitlist (Right)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(0.47f)
                    .fillMaxSize(),
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    AiReceptionistPane(
                        messages = chatMessages,
                        isStreaming = isAiStreaming,
                        aiError = aiError,
                        humanHandover = humanHandoverActive,
                        isExtractingBooking = isExtractingBooking,
                        onSend = onSendChat,
                        onReset = onResetChat,
                        onToggleHandover = onToggleHandover,
                        onExtractBooking = onExtractBooking,
                        onSendAiReplyToWhatsApp = onSendAiReplyToWhatsApp,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(0.53f)
                    .fillMaxSize(),
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    ScheduleAndWaitlistPane(
                        appointments = appointments,
                        onNewBookingClick = { showManualBookingDialog = true },
                        onUpdateStatus = onUpdateStatus,
                        onRescheduleClick = { rescheduleTarget = it },
                        onSendReminder = onSendReminder,
                        onOpenWhatsAppChat = onOpenWhatsAppChat,
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bookings_segment_row"),
            ) {
                listOf("AI Receptionist", "Schedule & Waitlist").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (selectedTab == 0) {
                AiReceptionistPane(
                    messages = chatMessages,
                    isStreaming = isAiStreaming,
                    aiError = aiError,
                    humanHandover = humanHandoverActive,
                    isExtractingBooking = isExtractingBooking,
                    onSend = onSendChat,
                    onReset = onResetChat,
                    onToggleHandover = onToggleHandover,
                    onExtractBooking = onExtractBooking,
                    onSendAiReplyToWhatsApp = onSendAiReplyToWhatsApp,
                )
            } else {
                ScheduleAndWaitlistPane(
                    appointments = appointments,
                    onNewBookingClick = { showManualBookingDialog = true },
                    onUpdateStatus = onUpdateStatus,
                    onRescheduleClick = { rescheduleTarget = it },
                    onSendReminder = onSendReminder,
                    onOpenWhatsAppChat = onOpenWhatsAppChat,
                )
            }
        }
    }

    // Confirm Extracted AI Booking Modal
    if (extractedDraft != null) {
        ConfirmBookingDialog(
            title = "Confirm AI Receptionist Booking",
            initialName = extractedDraft.customerName,
            initialPhone = "+91 98200 11223",
            initialService = services.firstOrNull { it.name.contains(extractedDraft.serviceName, true) } ?: services.firstOrNull(),
            initialStaff = staff.firstOrNull { it.name.contains(extractedDraft.staffName, true) } ?: staff.firstOrNull(),
            initialDate = extractedDraft.dateIso,
            initialSlot = extractedDraft.timeSlot,
            initialNotes = extractedDraft.notes,
            services = services,
            staff = staff,
            hasConflict = { d, s, st -> hasConflict(d, s, st, "") },
            onDismiss = onDismissDraft,
            onConfirm = { name, phone, srv, stf, date, slot, notes ->
                onConfirmBook(name, phone, srv, stf, date, slot, "AI_CHAT", notes)
            },
        )
    }

    if (showManualBookingDialog) {
        ConfirmBookingDialog(
            title = "New Salon Appointment",
            initialName = "",
            initialPhone = "+91 ",
            initialService = services.firstOrNull(),
            initialStaff = staff.firstOrNull(),
            initialDate = DemoSeedData.TODAY_ISO,
            initialSlot = "4:00 PM",
            initialNotes = "",
            services = services,
            staff = staff,
            hasConflict = { d, s, st -> hasConflict(d, s, st, "") },
            onDismiss = { showManualBookingDialog = false },
            onConfirm = { name, phone, srv, stf, date, slot, notes ->
                showManualBookingDialog = false
                onConfirmBook(name, phone, srv, stf, date, slot, "MANUAL", notes)
            },
        )
    }

    rescheduleTarget?.let { target ->
        RescheduleDialog(
            appointment = target,
            hasConflict = { d, s -> hasConflict(d, s, target.staffName, target.id) },
            onDismiss = { rescheduleTarget = null },
            onConfirm = { newDate, newSlot ->
                onReschedule(target, newDate, newSlot)
                rescheduleTarget = null
            },
        )
    }
}

@Composable
private fun AiReceptionistPane(
    messages: List<AiChatBubble>,
    isStreaming: Boolean,
    aiError: String?,
    humanHandover: Boolean,
    isExtractingBooking: Boolean,
    onSend: (String) -> Unit,
    onReset: () -> Unit,
    onToggleHandover: () -> Unit,
    onExtractBooking: () -> Unit,
    onSendAiReplyToWhatsApp: (String) -> Unit,
) {
    var draftMessage by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Receptionist Status Bar
        GlowCard(
            containerColor = if (humanHandover) StatusAmberBg else ForestGreenContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (humanHandover) Icons.Default.SupportAgent else Icons.Default.SmartToy,
                        contentDescription = null,
                        tint = if (humanHandover) StatusAmber else ForestGreen,
                    )
                    Column {
                        Text(
                            text = if (humanHandover) "Human Handover Active" else "Gemini AI Receptionist Live",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (humanHandover) StatusAmber else ForestGreen,
                        )
                        Text(
                            text = "Connected to live prices, staff & double-booking guard",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = humanHandover,
                        onCheckedChange = { onToggleHandover() },
                        modifier = Modifier.testTag("human_handover_switch"),
                    )
                    IconButton(onClick = onReset) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset chat")
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Quick Customer Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "Hi, I want a facial",
                "Gold facial at 4 PM today",
                "What is the price of Bridal HD Makeup?",
                "Do you have evening slots for Hair Spa?",
            ).forEach { prompt ->
                AssistChip(
                    onClick = { onSend(prompt) },
                    enabled = !isStreaming,
                    label = { Text(prompt, style = MaterialTheme.typography.labelMedium) },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = BlushPink) },
                )
            }
        }

        if (aiError != null) {
            Spacer(Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = aiError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Scrollable Chat Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ai_chat_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            items(messages, key = { it.id }) { bubble ->
                val alignment = if (bubble.isFromCustomer) Alignment.End else Alignment.Start
                val bgColor = when {
                    bubble.isFromCustomer -> ForestGreen
                    bubble.isHumanAgent -> StatusAmberBg
                    else -> MaterialTheme.colorScheme.surface
                }
                val textColor = when {
                    bubble.isFromCustomer -> Color.White
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = alignment,
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (bubble.isFromCustomer) 18.dp else 4.dp,
                            bottomEnd = if (bubble.isFromCustomer) 4.dp else 18.dp,
                        ),
                        color = bgColor,
                        border = if (bubble.isFromCustomer) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 310.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!bubble.isFromCustomer) {
                                Text(
                                    text = if (bubble.isHumanAgent) "Salon Owner (Handover)" else "GlowDesk AI Receptionist",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (bubble.isHumanAgent) StatusAmber else BlushPink,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(3.dp))
                            }
                            if (bubble.isStreaming && bubble.text.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = ForestGreen)
                                    Text("Checking live slots...", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                Text(
                                    text = bubble.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = bubble.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (bubble.isFromCustomer) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (!bubble.isFromCustomer && !bubble.isStreaming && bubble.text.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = StatusEmeraldBg,
                                        modifier = Modifier
                                            .clickable { onSendAiReplyToWhatsApp(bubble.text) }
                                            .testTag("send_ai_reply_whatsapp_${bubble.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Send,
                                                contentDescription = "Send reply on WhatsApp",
                                                tint = StatusEmerald,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Text(
                                                text = "Send on WhatsApp",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StatusEmerald,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // One-tap AI Booking Confirmation Extractor
        if (messages.size >= 2) {
            OutlinedButton(
                onClick = onExtractBooking,
                enabled = !isStreaming && !isExtractingBooking,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ForestGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("extract_booking_button"),
            ) {
                if (isExtractingBooking) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Extracting booking details...")
                } else {
                    Icon(Icons.Default.EventAvailable, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Extract & Confirm Appointment from Chat", color = ForestGreen)
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Composer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draftMessage,
                onValueChange = { draftMessage = it },
                placeholder = {
                    Text(
                        if (humanHandover) "Reply manually as salon owner..." else "Message as customer (e.g., Gold facial at 4 PM)...",
                    )
                },
                shape = RoundedCornerShape(22.dp),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
            )
            Surface(
                shape = CircleShape,
                color = if (draftMessage.isNotBlank() && !isStreaming) ForestGreen else WarmSand,
                modifier = Modifier
                    .size(50.dp)
                    .clickable(enabled = draftMessage.isNotBlank() && !isStreaming) {
                        val toSend = draftMessage
                        draftMessage = ""
                        onSend(toSend)
                    }
                    .testTag("ai_chat_send_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = if (draftMessage.isNotBlank() && !isStreaming) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleAndWaitlistPane(
    appointments: List<Appointment>,
    onNewBookingClick: () -> Unit,
    onUpdateStatus: (Appointment, String) -> Unit,
    onRescheduleClick: (Appointment) -> Unit,
    onSendReminder: (Appointment, Boolean) -> Unit,
    onOpenWhatsAppChat: (Appointment) -> Unit,
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    val filtered = appointments.filter {
        when (statusFilter) {
            "ALL" -> true
            "TODAY" -> it.dateIso == DemoSeedData.TODAY_ISO
            else -> it.status == statusFilter
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("ALL" to "All", "TODAY" to "Today", "CONFIRMED" to "Confirmed", "PENDING" to "Pending", "WAITLIST" to "Waitlist", "COMPLETED" to "Done", "CANCELLED" to "Cancelled").forEach { (key, label) ->
                    FilterChip(
                        selected = statusFilter == key,
                        onClick = { statusFilter = key },
                        label = { Text(label) },
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onNewBookingClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("manual_book_button"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Book")
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            GlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BlushPink, modifier = Modifier.size(36.dp))
                    Text("No appointments in this filter", style = MaterialTheme.typography.titleMedium)
                    Text("Book manually or use the AI Receptionist tab.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
            ) {
                items(filtered, key = { it.id }) { apt ->
                    val (bg, fg) = statusColors(apt.status)
                    GlowCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(apt.customerName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${apt.serviceName} • ₹${apt.servicePriceInr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ForestGreen,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${apt.dateIso} at ${apt.timeSlot} • Beautician: ${apt.staffName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                StatusPill(apt.status, bg, fg)
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                            ) {
                                StatusPill("Via ${apt.source}", BlushContainer, BlushPink)
                                StatusPill(
                                    if (apt.reminder24hSent) "24h Reminder ✓" else "24h Pending",
                                    if (apt.reminder24hSent) StatusEmeraldBg else WarmSand,
                                    if (apt.reminder24hSent) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                StatusPill(
                                    if (apt.reminder2hSent) "2h Reminder ✓" else "2h Pending",
                                    if (apt.reminder2hSent) StatusEmeraldBg else WarmSand,
                                    if (apt.reminder2hSent) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (apt.notes.isNotBlank()) {
                                Text(
                                    text = apt.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenWhatsAppChat(apt) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, StatusEmerald),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("whatsapp_chat_apt_${apt.id}"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = StatusEmerald, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("WhatsApp", color = StatusEmerald)
                                }
                                if (apt.status in listOf("PENDING", "WAITLIST")) {
                                    Button(
                                        onClick = { onUpdateStatus(apt, "CONFIRMED") },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (apt.status == "WAITLIST") "Confirm Slot" else "Confirm")
                                    }
                                }
                                if (apt.status == "CONFIRMED") {
                                    Button(
                                        onClick = { onUpdateStatus(apt, "COMPLETED") },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Complete")
                                    }
                                    OutlinedButton(
                                        onClick = { onSendReminder(apt, apt.reminder24hSent) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (apt.reminder24hSent) "Send 2h" else "Send 24h")
                                    }
                                }
                                if (apt.status !in listOf("COMPLETED", "CANCELLED")) {
                                    OutlinedButton(
                                        onClick = { onRescheduleClick(apt) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reschedule")
                                    }
                                    TextButton(
                                        onClick = { onUpdateStatus(apt, "CANCELLED") },
                                    ) {
                                        Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                                    }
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
private fun ConfirmBookingDialog(
    title: String,
    initialName: String,
    initialPhone: String,
    initialService: SalonService?,
    initialStaff: StaffMember?,
    initialDate: String,
    initialSlot: String,
    initialNotes: String,
    services: List<SalonService>,
    staff: List<StaffMember>,
    hasConflict: (String, String, String) -> Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, SalonService, StaffMember, String, String, String) -> Unit,
) {
    var customerName by remember { mutableStateOf(initialName) }
    var customerPhone by remember { mutableStateOf(initialPhone) }
    var selectedService by remember { mutableStateOf(initialService ?: services.firstOrNull()) }
    var selectedStaff by remember { mutableStateOf(initialStaff ?: staff.firstOrNull()) }
    var dateIso by remember { mutableStateOf(initialDate) }
    var selectedSlot by remember { mutableStateOf(initialSlot) }
    var notes by remember { mutableStateOf(initialNotes) }

    val isBusy = selectedStaff?.let { hasConflict(dateIso, selectedSlot, it.name) } ?: false

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Customer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("Phone / WhatsApp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Service", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    services.filter { it.available }.forEach { srv ->
                        FilterChip(
                            selected = selectedService?.id == srv.id,
                            onClick = { selectedService = srv },
                            label = { Text("${srv.name} (₹${srv.priceInr})") },
                        )
                    }
                }

                Text("Beautician", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    staff.filter { it.active }.forEach { stf ->
                        FilterChip(
                            selected = selectedStaff?.id == stf.id,
                            onClick = { selectedStaff = stf },
                            label = { Text(stf.name) },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = dateIso == DemoSeedData.TODAY_ISO,
                        onClick = { dateIso = DemoSeedData.TODAY_ISO },
                        label = { Text("Today (${DemoSeedData.TODAY_ISO})") },
                    )
                    FilterChip(
                        selected = dateIso == DemoSeedData.TOMORROW_ISO,
                        onClick = { dateIso = DemoSeedData.TOMORROW_ISO },
                        label = { Text("Tomorrow") },
                    )
                }

                Text("Time Slot (Double-Booking Protected)", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DemoSeedData.defaultTimeSlots.forEach { slot ->
                        val slotBusy = selectedStaff?.let { hasConflict(dateIso, slot, it.name) } ?: false
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(if (slotBusy) "$slot (Busy)" else slot) },
                        )
                    }
                }

                if (isBusy) {
                    Surface(
                        color = StatusAmberBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Double-booking guard: $selectedSlot is busy with ${selectedStaff?.name}. Confirming will safely add the customer to the Waitlist.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusAmber,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val srv = selectedService ?: return@Button
                    val stf = selectedStaff ?: return@Button
                    onConfirm(customerName.ifBlank { "Walk-In Guest" }, customerPhone, srv, stf, dateIso, selectedSlot, notes)
                },
                enabled = selectedService != null && selectedStaff != null,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text(if (isBusy) "Add to Waitlist" else "Confirm Booking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun RescheduleDialog(
    appointment: Appointment,
    hasConflict: (String, String) -> Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var newDate by remember { mutableStateOf(appointment.dateIso) }
    var newSlot by remember { mutableStateOf(appointment.timeSlot) }
    val busy = hasConflict(newDate, newSlot)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reschedule ${appointment.customerName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${appointment.serviceName} with ${appointment.staffName}", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = newDate == DemoSeedData.TODAY_ISO, onClick = { newDate = DemoSeedData.TODAY_ISO }, label = { Text("Today") })
                    FilterChip(selected = newDate == DemoSeedData.TOMORROW_ISO, onClick = { newDate = DemoSeedData.TOMORROW_ISO }, label = { Text("Tomorrow") })
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DemoSeedData.defaultTimeSlots.forEach { slot ->
                        val taken = hasConflict(newDate, slot)
                        FilterChip(
                            selected = newSlot == slot,
                            onClick = { newSlot = slot },
                            label = { Text(if (taken) "$slot (Taken)" else slot) },
                        )
                    }
                }
                if (busy) {
                    Text(
                        text = "This slot is already occupied for ${appointment.staffName}. Choose an open slot.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(newDate, newSlot) },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text("Save Slot")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
