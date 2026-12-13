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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Appointment
import com.example.data.Customer
import com.example.data.DemoSeedData
import com.example.data.MissedCallLog
import com.example.data.ParlourProfile
import com.example.ui.components.GlowCard
import com.example.ui.components.LotusPetalBackdrop
import com.example.ui.components.NumberedPillarBadge
import com.example.ui.components.QuickReplyChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneContainer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.StatusRose
import com.example.ui.theme.StatusRoseBg
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmSand

@Composable
fun ParlourAutopilotHub(
    parlour: ParlourProfile,
    appointments: List<Appointment>,
    customers: List<Customer>,
    missedCalls: List<MissedCallLog>,
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    initialPillar: Int,
    onToggleHinglish: () -> Unit,
    onSimulateMissedCall: (String) -> Unit,
    onBookMissedCallCombo: (MissedCallLog?, String, String, String, Boolean, String, String) -> Unit,
    onUpdateAppointmentStatus: (Appointment, String) -> Unit,
    onRescheduleAppointment: (Appointment, String, String) -> Unit,
    onPromoteWaitlist: (String, String, String?, String, Long, String, String) -> Unit,
    onBookRepeatOrWinBack: (Customer, String, String, Boolean, Long) -> Unit,
    onLaunchFestivalOffer: (String, String, String, String) -> Unit,
    onSendBirthdayWish: (Customer, String) -> Unit,
    onSendStarReview: (String, String, String, Int) -> Unit,
) {
    var selectedPillar by remember { mutableIntStateOf(initialPillar.coerceIn(0, 3)) }
    LaunchedEffect(initialPillar) {
        selectedPillar = initialPillar.coerceIn(0, 3)
    }

    val pillarTitles = listOf(
        if (hinglishMode) "Missed Call = Booking" else "Missed Call → Booking",
        if (hinglishMode) "Reminder + Waitlist" else "Reminders & Waitlist",
        if (hinglishMode) "Repeat + Win-Back" else "Repeat & Win-Back",
        if (hinglishMode) "Offers + Birthday + Review" else "Offers, Birthdays & Reviews",
    )

    Box(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        LotusPetalBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isWideScreen) 20.dp else 14.dp, vertical = 12.dp)
                .testTag("parlour_autopilot_hub"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Autopilot Header + Hinglish/English Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ForestGreen,
                    ) {
                        Text(
                            text = if (hinglishMode) "4 cheezein automatic" else "4-Pillar Autopilot",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    if (isWideScreen) {
                        Text(
                            text = parlour.parlourName.ifBlank { "Glow Beauty Parlour" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .clickable(onClick = onToggleHinglish)
                        .testTag("hinglish_mode_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (hinglishMode) "Hinglish" else "English",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                        )
                    }
                }
            }

            // 4 Numbered Pillar Selector Pills (matching video progress dots & numbered pills)
            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pillarTitles.forEachIndexed { idx, title ->
                        val active = selectedPillar == idx
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) ForestGreen else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) ForestGreen else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedPillar = idx }
                                .testTag("autopilot_pillar_tab_${idx + 1}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                NumberedPillarBadge(
                                    number = idx + 1,
                                    backgroundColor = if (active) Color.White else BlushPink,
                                    contentColor = if (active) ForestGreen else Color.White,
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pillarTitles.indices.toList()) { idx ->
                        val active = selectedPillar == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) ForestGreen else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) ForestGreen else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clickable { selectedPillar = idx }
                                .testTag("autopilot_pillar_tab_${idx + 1}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                NumberedPillarBadge(
                                    number = idx + 1,
                                    backgroundColor = if (active) Color.White else BlushPink,
                                    contentColor = if (active) ForestGreen else Color.White,
                                )
                                Text(
                                    text = pillarTitles[idx],
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // Active Pillar Content
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedPillar) {
                    0 -> MissedCallBookingPillar(
                        parlourName = parlour.parlourName.ifBlank { "Glow Beauty Parlour" },
                        missedCalls = missedCalls,
                        hinglishMode = hinglishMode,
                        isWideScreen = isWideScreen,
                        onSimulateMissedCall = onSimulateMissedCall,
                        onConfirmBooking = onBookMissedCallCombo,
                    )

                    1 -> ReminderWaitlistPillar(
                        parlourName = parlour.parlourName.ifBlank { "Glow Beauty Parlour" },
                        appointments = appointments,
                        hinglishMode = hinglishMode,
                        isWideScreen = isWideScreen,
                        onUpdateStatus = onUpdateAppointmentStatus,
                        onReschedule = onRescheduleAppointment,
                        onPromoteWaitlist = onPromoteWaitlist,
                    )

                    2 -> RepeatWinBackPillar(
                        customers = customers,
                        hinglishMode = hinglishMode,
                        isWideScreen = isWideScreen,
                        onBookRepeatOrWinBack = onBookRepeatOrWinBack,
                    )

                    else -> OffersBirthdayReviewPillar(
                        parlour = parlour,
                        customers = customers,
                        hinglishMode = hinglishMode,
                        isWideScreen = isWideScreen,
                        onLaunchFestivalOffer = onLaunchFestivalOffer,
                        onSendBirthdayWish = onSendBirthdayWish,
                        onSendStarReview = onSendStarReview,
                    )
                }
            }
        }
    }
}

@Composable
private fun MissedCallBookingPillar(
    parlourName: String,
    missedCalls: List<MissedCallLog>,
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    onSimulateMissedCall: (String) -> Unit,
    onConfirmBooking: (MissedCallLog?, String, String, String, Boolean, String, String) -> Unit,
) {
    var selectedCallId by remember { mutableStateOf(missedCalls.firstOrNull()?.id.orEmpty()) }
    val activeCall = missedCalls.firstOrNull { it.id == selectedCallId } ?: missedCalls.firstOrNull()
    val guestName = activeCall?.callerName?.substringBefore(" ")?.ifBlank { "Neha" } ?: "Neha"
    val guestPhone = activeCall?.callerPhone ?: "+91 98207 55109"
    val callTime = activeCall?.callTimeLabel?.substringAfter(",")?.trim()?.ifBlank { "11:02 AM" } ?: "11:02 AM"

    var selectedService by remember(selectedCallId) { mutableStateOf<String?>(null) }
    var selectedSlot by remember(selectedCallId) { mutableStateOf<String?>(null) }
    var comboChoice by remember(selectedCallId) { mutableStateOf<Boolean?>(null) }

    val openMissedCount = missedCalls.count { it.conversionStatus != "BOOKED" }.coerceAtLeast(1)
    val recoveredCount = missedCalls.count { it.conversionStatus == "BOOKED" }
    val atRiskInr = openMissedCount * 800

    val missedFeedPane: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
        ) {
            item {
                // "Didi threading mein busy" status pill + 1 call = ₹800 Rescue Card
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(shape = CircleShape, color = BlushContainer) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.ContentCut, contentDescription = null, tint = BlushPink, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = if (hinglishMode) "Didi threading mein busy" else "Staff busy at chair",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BlushPink,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = { onSimulateMissedCall("+91 9820${(10000..99999).random()}") },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = ForestGreenContainer,
                                    contentColor = ForestGreen,
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("pillar1_simulate_missed_call"),
                            ) {
                                Icon(Icons.Default.PhoneMissed, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Log Call", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        // Vibrant Berry Pink Value Banner ("1 call = ₹800")
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = BlushPink,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "1 call = ₹800",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = if (hinglishMode) {
                                            "$openMissedCount calls pending (₹$atRiskInr risk) • $recoveredCount booked"
                                        } else {
                                            "$openMissedCount calls at risk (₹$atRiskInr) • $recoveredCount recovered"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.92f),
                                    )
                                }
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f)) {
                                    Text(
                                        text = "${missedCalls.size} calls",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (missedCalls.isEmpty()) {
                item {
                    GlowCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No missed calls logged yet. Tap 'Log Call' above to test the instant WhatsApp recovery flow!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(missedCalls, key = { it.id }) { call ->
                    val isSelected = call.id == activeCall?.id
                    val isBooked = call.conversionStatus == "BOOKED"
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) ForestGreenContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 0.8.dp,
                            color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCallId = call.id },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isBooked) StatusEmeraldBg else BlushContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = call.callerName.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isBooked) StatusEmerald else BlushPink,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(call.callerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "Missed call • ${call.callTimeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isBooked) StatusEmerald else StatusRose,
                                )
                            }
                            if (isBooked) {
                                StatusPill("Booked ✓", StatusEmeraldBg, StatusEmerald)
                            } else {
                                StatusPill("-₹800", StatusRoseBg, StatusRose)
                            }
                        }
                    }
                }
            }
        }
    }

    val whatsappFlowPane: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.25f)),
            modifier = mod,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // WhatsApp Salon Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ForestGreenContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(parlourName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("● online • auto-reply active", style = MaterialTheme.typography.labelSmall, color = StatusEmerald)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            selectedService = null
                            selectedSlot = null
                            comboChoice = null
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", style = MaterialTheme.typography.labelSmall)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Warm WhatsApp Chat Canvas
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(WarmSand.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Missed Call Pill
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(shape = CircleShape, color = BlushContainer) {
                                Text(
                                    text = "Missed call • $callTime",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusRose,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    // Step 1: Auto WhatsApp Greeting + Service Picker
                    item {
                        Surface(
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                            color = Color.White,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(0.92f),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (hinglishMode) {
                                        "Namaste $guestName ji 🌸 Aapka call miss ho gaya. Kya book karna hai?"
                                    } else {
                                        "Namaste $guestName 🌸 Sorry we missed your call. Which service would you like to book?"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Facial", "Threading", "Hair").forEach { srv ->
                                        QuickReplyChip(
                                            label = srv,
                                            selected = selectedService == srv,
                                            onClick = {
                                                selectedService = srv
                                                selectedSlot = null
                                                comboChoice = null
                                            },
                                            modifier = Modifier.testTag("pillar1_service_$srv"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Customer choice bubble + Step 2: Tomorrow's Slots
                    if (selectedService != null) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                Surface(
                                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                                    color = ForestGreenContainer,
                                ) {
                                    Text(
                                        text = selectedService!!,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                                color = Color.White,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(0.90f),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = if (hinglishMode) "Kal ke slots" else "Available slots tomorrow",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("4:00 PM", "5:30 PM", "6:30 PM").forEach { slot ->
                                            QuickReplyChip(
                                                label = slot,
                                                selected = selectedSlot == slot,
                                                onClick = {
                                                    selectedSlot = slot
                                                    comboChoice = null
                                                },
                                                modifier = Modifier.testTag("pillar1_slot_$slot"),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Step 3: Confirmed + Combo Upsell ("Ek booking, do service!")
                    if (selectedService != null && selectedSlot != null) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                Surface(
                                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                                    color = ForestGreenContainer,
                                ) {
                                    Text(
                                        text = selectedSlot!!,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, ForestGreen),
                                modifier = Modifier.fillMaxWidth(0.88f),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Booking confirmed", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = "${selectedService!!} - ${if (hinglishMode) "kal" else "tomorrow"} ${selectedSlot!!}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        // Combo Upsell Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, BlushPink.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth(0.94f),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (hinglishMode) {
                                                "${selectedService!!} ke saath eyebrow bhi?"
                                            } else {
                                                "Add Eyebrow Threading with ${selectedService!!}?"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        StatusPill("₹50 OFF", BlushContainer, BlushPink)
                                    }
                                    Text(
                                        text = if (hinglishMode) {
                                            "Combo mein ₹50 kam — ek booking, do service!"
                                        } else {
                                            "Save ₹50 with combo — 2 services in 1 visit!"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        QuickReplyChip(
                                            label = if (hinglishMode) "Haan ✓" else "Yes, Add ✓",
                                            selected = comboChoice == true,
                                            onClick = {
                                                comboChoice = true
                                                onConfirmBooking(
                                                    activeCall,
                                                    guestName,
                                                    guestPhone,
                                                    selectedService!!,
                                                    true,
                                                    DemoSeedData.TOMORROW_ISO,
                                                    selectedSlot!!,
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("pillar1_combo_yes"),
                                        )
                                        QuickReplyChip(
                                            label = if (hinglishMode) "Nahi" else "No thanks",
                                            selected = comboChoice == false,
                                            selectedBg = WarmSand,
                                            selectedFg = MaterialTheme.colorScheme.onSurface,
                                            onClick = {
                                                comboChoice = false
                                                onConfirmBooking(
                                                    activeCall,
                                                    guestName,
                                                    guestPhone,
                                                    selectedService!!,
                                                    false,
                                                    DemoSeedData.TOMORROW_ISO,
                                                    selectedSlot!!,
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("pillar1_combo_no"),
                                        )
                                    }
                                    if (comboChoice != null) {
                                        StatusPill(
                                            text = if (comboChoice == true) {
                                                if (hinglishMode) "Saved to Firestore • Ek booking, do service ✓" else "Saved to Firestore • Combo Upsell Confirmed ✓"
                                            } else {
                                                "Saved to Firestore • Booking Confirmed ✓"
                                            },
                                            backgroundColor = StatusEmeraldBg,
                                            contentColor = StatusEmerald,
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

    if (isWideScreen) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            missedFeedPane(Modifier.weight(0.42f).fillMaxHeight())
            whatsappFlowPane(Modifier.weight(0.58f).fillMaxHeight())
        }
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(0.45f)) { missedFeedPane(Modifier.fillMaxSize()) }
            Box(modifier = Modifier.weight(0.55f)) { whatsappFlowPane(Modifier.fillMaxSize()) }
        }
    }
}

@Composable
private fun ReminderWaitlistPillar(
    parlourName: String,
    appointments: List<Appointment>,
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    onUpdateStatus: (Appointment, String) -> Unit,
    onReschedule: (Appointment, String, String) -> Unit,
    onPromoteWaitlist: (String, String, String?, String, Long, String, String) -> Unit,
) {
    val activeSlots = appointments.filter { it.status != "WAITLIST" }.take(6)
    val waitlistEntries = appointments.filter { it.status == "WAITLIST" }
    var selectedAptId by remember(appointments.size) { mutableStateOf(activeSlots.firstOrNull()?.id.orEmpty()) }
    val selectedApt = activeSlots.firstOrNull { it.id == selectedAptId } ?: activeSlots.firstOrNull()

    var cancelledSlotTrigger by remember { mutableStateOf<Appointment?>(null) }
    var slotFilledSuccess by remember { mutableStateOf<String?>(null) }

    val topWaitlist = waitlistEntries.firstOrNull()
    val waitlistGuestName = topWaitlist?.customerName ?: "Pooja"
    val waitlistGuestPhone = topWaitlist?.customerPhone ?: "+91 98192 55410"

    val reminderPane: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
        ) {
            // Top Reminder Message Card
            item {
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(parlourName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill(
                                text = if (hinglishMode) "1 din pehle reminder" else "24h Auto Reminder",
                                backgroundColor = ChampagneContainer,
                                contentColor = ChampagneGold,
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WarmSand.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                val slotText = selectedApt?.timeSlot ?: "4:00 PM"
                                val serviceText = selectedApt?.serviceName ?: "Facial"
                                val customerText = selectedApt?.customerName ?: "Neha"
                                Text(
                                    text = if (hinglishMode) {
                                        "Kal $slotText aapki $serviceText hai ($customerText) ✨ Aa rahi hain?"
                                    } else {
                                        "Hi $customerText ✨ Reminder for your $serviceText tomorrow at $slotText. Are you coming?"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    QuickReplyChip(
                                        label = "Confirm ✓",
                                        selected = selectedApt?.status == "CONFIRMED" && cancelledSlotTrigger?.id != selectedApt.id,
                                        onClick = {
                                            selectedApt?.let { onUpdateStatus(it, "CONFIRMED") }
                                            cancelledSlotTrigger = null
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    QuickReplyChip(
                                        label = "Reschedule",
                                        selected = false,
                                        onClick = {
                                            selectedApt?.let { onReschedule(it, DemoSeedData.TOMORROW_ISO, "5:30 PM") }
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    QuickReplyChip(
                                        label = "Cancel ✗",
                                        selected = cancelledSlotTrigger?.id == selectedApt?.id || selectedApt?.status == "CANCELLED",
                                        selectedBg = StatusRose,
                                        selectedFg = Color.White,
                                        onClick = {
                                            if (selectedApt != null) {
                                                onUpdateStatus(selectedApt, "CANCELLED")
                                                cancelledSlotTrigger = selectedApt
                                                slotFilledSuccess = null
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pillar2_cancel_trigger"),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Auto-Triggered Waitlist Fill Card (shows immediately when a slot cancels or always as preview)
            item {
                val cancelledSlotTime = cancelledSlotTrigger?.timeSlot ?: selectedApt?.timeSlot ?: "4:00 PM"
                val cancelledDate = cancelledSlotTrigger?.dateIso ?: DemoSeedData.TODAY_ISO
                val isTriggered = cancelledSlotTrigger != null || activeSlots.any { it.status == "CANCELLED" }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isTriggered) 1.8.dp else 1.dp,
                        color = if (isTriggered) BlushPink else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (hinglishMode) "Waitlist • $waitlistGuestName ko message" else "Waitlist Offer → $waitlistGuestName",
                                style = MaterialTheme.typography.titleSmall,
                                color = BlushPink,
                                fontWeight = FontWeight.Bold,
                            )
                            if (slotFilledSuccess != null) {
                                StatusPill(
                                    text = if (hinglishMode) "Slot bhar gaya ⚡" else "Slot Filled ⚡",
                                    backgroundColor = StatusEmeraldBg,
                                    contentColor = StatusEmerald,
                                )
                            } else {
                                StatusPill(
                                    text = if (isTriggered) "Auto-Triggered" else "Standby",
                                    backgroundColor = if (isTriggered) BlushContainer else WarmSand,
                                    contentColor = if (isTriggered) BlushPink else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Text(
                            text = if (hinglishMode) {
                                "Slot khali hua! Aaj $cancelledSlotTime chahiye? 💗"
                            } else {
                                "A slot just opened! Would you like $cancelledSlotTime today? 💗"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onPromoteWaitlist(
                                        waitlistGuestName,
                                        waitlistGuestPhone,
                                        topWaitlist?.id,
                                        cancelledSlotTrigger?.serviceName ?: topWaitlist?.serviceName ?: "Gold Radiance Facial",
                                        cancelledSlotTrigger?.servicePriceInr ?: topWaitlist?.servicePriceInr ?: 1499L,
                                        cancelledDate,
                                        cancelledSlotTime,
                                    )
                                    slotFilledSuccess = "$waitlistGuestName confirmed for $cancelledSlotTime"
                                    cancelledSlotTrigger = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pillar2_waitlist_accept"),
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (hinglishMode) "Haan ✓" else "Accept Slot ✓")
                            }
                            OutlinedButton(
                                onClick = { cancelledSlotTrigger = null },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(if (hinglishMode) "Nahi" else "Skip")
                            }
                        }
                    }
                }
            }
        }
    }

    val scheduleBoardPane: @Composable (Modifier) -> Unit = { mod ->
        GlowCard(modifier = mod) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (hinglishMode) "Kal ke slots" else "Live Slot Board",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (slotFilledSuccess != null) {
                        StatusPill(
                            text = if (hinglishMode) "Slot bhar gaya ⚡" else "Slot Filled ⚡",
                            backgroundColor = StatusEmeraldBg,
                            contentColor = StatusEmerald,
                        )
                    } else {
                        Text(
                            text = parlourName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(activeSlots, key = { it.id }) { apt ->
                        val isCancelled = apt.status == "CANCELLED"
                        val isConfirmed = apt.status == "CONFIRMED" || apt.status == "COMPLETED"
                        val isSelected = apt.id == selectedApt?.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isCancelled -> StatusRoseBg.copy(alpha = 0.7f)
                                isSelected -> ForestGreenContainer.copy(alpha = 0.45f)
                                else -> WarmSand.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                width = if (isSelected || isCancelled) 1.4.dp else 0.6.dp,
                                color = when {
                                    isCancelled -> StatusRose
                                    isSelected -> ForestGreen
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAptId = apt.id },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = apt.timeSlot,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.width(74.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isCancelled) "Cancelled ✗" else apt.customerName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCancelled) StatusRose else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${apt.serviceName} • ₹${apt.servicePriceInr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (isConfirmed) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Confirmed", tint = ForestGreen, modifier = Modifier.size(22.dp))
                                } else if (isCancelled) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancelled", tint = StatusRose, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isWideScreen) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            reminderPane(Modifier.weight(0.48f).fillMaxHeight())
            scheduleBoardPane(Modifier.weight(0.52f).fillMaxHeight())
        }
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(0.52f)) { reminderPane(Modifier.fillMaxSize()) }
            Box(modifier = Modifier.weight(0.48f)) { scheduleBoardPane(Modifier.fillMaxSize()) }
        }
    }
}
