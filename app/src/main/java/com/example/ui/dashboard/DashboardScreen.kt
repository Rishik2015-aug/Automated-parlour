package com.example.ui.dashboard

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Appointment
import com.example.data.AutomationRule
import com.example.data.Customer
import com.example.data.DemoSeedData
import com.example.data.MissedCallLog
import com.example.data.ParlourProfile
import com.example.data.SalonService
import com.example.ui.components.CustomerSplitDonutCard
import com.example.ui.components.GlowCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LotusPetalBackdrop
import com.example.ui.components.MonthlyRevenueLineChart
import com.example.ui.components.NumberedPillarBadge
import com.example.ui.components.PopularServicesCard
import com.example.ui.components.StatusPill
import com.example.ui.components.WeeklyBookingsBarChart
import com.example.ui.components.statusColors
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneContainer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusIndigo
import com.example.ui.theme.StatusIndigoBg
import com.example.ui.theme.StatusRose
import com.example.ui.theme.StatusRoseBg
import com.example.ui.theme.WarmSand
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    parlour: ParlourProfile,
    appointments: List<Appointment>,
    customers: List<Customer>,
    missedCalls: List<MissedCallLog>,
    services: List<SalonService>,
    automations: List<AutomationRule>,
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    onOpenAutopilotPillar: (Int) -> Unit,
    onOpenAiReceptionist: () -> Unit,
    onOpenMissedCalls: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenAutomations: () -> Unit,
    onSimulateMissedCall: () -> Unit,
    onSendBirthdayWish: (Customer) -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))

    val todayBookings = appointments.filter { it.dateIso == DemoSeedData.TODAY_ISO && it.status != "CANCELLED" }
    val pendingCount = appointments.count { it.status == "PENDING" || it.status == "WAITLIST" }
    val cancelledCount = appointments.count { it.status == "CANCELLED" }
    val newCustomerCount = customers.count { it.loyaltyTier == "NEW" }
    val followUpNeededCount = customers.count { it.lastVisitDaysAgo >= 30 || it.loyaltyTier == "INACTIVE" }
    val upcomingBirthdayCustomers = customers.filter { it.birthdayMmDd.startsWith("12-") }
    val activeAutomations = automations.count { it.enabled }
    val totalAutomationRuns = automations.sumOf { it.totalSent }.coerceAtLeast(parlour.automationRunsCount)
    val appointmentRev = appointments.filter { it.status in listOf("CONFIRMED", "COMPLETED") }.sumOf { it.servicePriceInr }
    val totalRevenue = (customers.sumOf { it.totalSpentInr } + appointmentRev).coerceAtLeast(appointmentRev)

    val metrics = listOf(
        MetricSpec("Today's Bookings", "${todayBookings.size}", "Active", Icons.Default.CalendarMonth, ForestGreenContainer, ForestGreen, onOpenAiReceptionist),
        MetricSpec("Revenue", "₹${inrFormat.format(totalRevenue)}", "+18% MoM", Icons.Default.CurrencyRupee, BlushContainer, BlushPink, onOpenAiReceptionist),
        MetricSpec("Customers", "${customers.size}", "CRM Synced", Icons.Default.Groups, ForestGreenContainer, ForestGreen, onOpenCustomers),
        MetricSpec("New Guests", "$newCustomerCount", "This week", Icons.Default.PersonAdd, BlushContainer, BlushPink, onOpenCustomers),
        MetricSpec("Missed Calls", "${missedCalls.size}", "${missedCalls.count { it.whatsappFollowUpSent }} replied", Icons.Default.PhoneMissed, StatusAmberBg, StatusAmber, onOpenMissedCalls),
        MetricSpec("Pending / Waitlist", "$pendingCount", "Action", Icons.Default.PendingActions, StatusIndigoBg, StatusIndigo, onOpenAiReceptionist),
        MetricSpec("Cancelled", "$cancelledCount", "Waitlist", Icons.Default.Cancel, StatusRoseBg, StatusRose, onOpenAiReceptionist),
        MetricSpec("Follow-Up", "$followUpNeededCount", "Win-back", Icons.Default.NotificationsActive, ChampagneContainer, ChampagneGold, onOpenCustomers),
        MetricSpec("Birthdays", "${upcomingBirthdayCustomers.size}", "Soon", Icons.Default.Cake, BlushContainer, BlushPink, onOpenCustomers),
        MetricSpec("Automations", "$totalAutomationRuns", "$activeAutomations ON", Icons.Default.Bolt, ForestGreenContainer, ForestGreen, onOpenAutomations),
    )

    val todayTotal = todayBookings.size.coerceAtLeast(4)
    val weeklyLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val weeklyValues = listOf(6, 8, 7, 11, 14, 18, todayTotal + 9)
    val months = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val monthlyRev = listOf(42.5f, 48.0f, 54.2f, 67.8f, 76.4f, (totalRevenue / 1000f).coerceAtLeast(82.5f))
    val returningCount = customers.count { it.loyaltyTier in listOf("REGULAR", "VIP") }.coerceAtLeast(1)
    val popular = services
        .sortedByDescending { it.bookingCount }
        .map { it.name to it.bookingCount }
        .ifEmpty { listOf("Gold Radiance Facial" to 42L, "Keratin Silk Hair Spa" to 35L) }

    val openSalonMaps: () -> Unit = {
        val query = Uri.encode("${parlour.parlourName}, ${parlour.address}, ${parlour.city}")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${parlour.latitude},${parlour.longitude}?q=$query")))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LotusPetalBackdrop(modifier = Modifier.fillMaxSize())

        if (isWideScreen) {
            // Native Android Tablet 2-Pane Command Deck
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("dashboard_screen"),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
            // Left Primary Analytics & KPI Pane (66%)
            LazyColumn(
                modifier = Modifier
                    .weight(0.66f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                // Compact Native Salon Command Header Strip
                item {
                    GlowCard(
                        containerColor = ForestGreen,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (parlour.logoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = parlour.logoUri,
                                            contentDescription = "Parlour logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_glowdesk_emblem_clean),
                                            contentDescription = "GlowDesk emblem",
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = parlour.parlourName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        StatusPill(
                                            text = if (parlour.whatsappMode == "LIVE") "LIVE" else "SANDBOX",
                                            backgroundColor = if (parlour.whatsappMode == "LIVE") ForestGreenContainer else ChampagneContainer,
                                            contentColor = if (parlour.whatsappMode == "LIVE") ForestGreen else ChampagneGold,
                                        )
                                    }
                                    Text(
                                        text = "$activeAutomations/${automations.size.coerceAtLeast(9)} automations active • ${parlour.operatingHours}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                FilledTonalButton(
                                    onClick = onOpenAiReceptionist,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = BlushContainer,
                                        contentColor = ForestGreen,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("hero_ai_receptionist_cta"),
                                ) {
                                    Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI Desk", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = onSimulateMissedCall,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("hero_simulate_missed_call"),
                                ) {
                                    Icon(Icons.Default.PhoneMissed, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Test Call", style = MaterialTheme.typography.labelMedium)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clickable(onClick = openSalonMaps),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.LocationOn, contentDescription = "Open salon on Google Maps", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 4-Pillar Automatic Strip ("4 cheezein automatic" from video)
                item {
                    FourPillarQuickStrip(
                        hinglishMode = hinglishMode,
                        isWideScreen = true,
                        missedCallCount = missedCalls.size,
                        waitlistCount = pendingCount,
                        inactiveCount = followUpNeededCount,
                        birthdayCount = upcomingBirthdayCustomers.size,
                        onOpenPillar = onOpenAutopilotPillar,
                    )
                }

                // 5-Column KPI Grid (2 clean rows)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        metrics.chunked(5).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowItems.forEach { m ->
                                    KpiMetricCard(
                                        title = m.title,
                                        value = m.value,
                                        subtitle = m.subtitle,
                                        icon = m.icon,
                                        accentBg = m.accentBg,
                                        accentTint = m.accentTint,
                                        onClick = m.onClick,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Charts 2x2 Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WeeklyBookingsBarChart(weeklyLabels, weeklyValues, Modifier.weight(1f))
                        MonthlyRevenueLineChart(months, monthlyRev, Modifier.weight(1f))
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CustomerSplitDonutCard(returningCount, newCustomerCount.coerceAtLeast(1), followUpNeededCount, Modifier.weight(1f))
                        PopularServicesCard(popular, Modifier.weight(1f))
                    }
                }
            }

            // Right Live Front-Desk Agenda & Birthdays Pane (34%)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(0.34f)
                    .fillMaxHeight(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Today's Schedule", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${todayBookings.size} active bookings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = onOpenAiReceptionist) {
                                Text("Open Desk")
                            }
                        }
                    }

                    if (todayBookings.isEmpty()) {
                        item {
                            Surface(
                                color = WarmSand.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "No appointments booked for today yet. Tap + New Booking or test the AI Receptionist.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        }
                    } else {
                        items(todayBookings, key = { it.id }) { apt ->
                            val (bg, fg) = statusColors(apt.status)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WarmSand.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenAiReceptionist),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ForestGreenContainer)
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                    ) {
                                        Text(apt.timeSlot, style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.Bold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(apt.customerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "${apt.serviceName} • ${apt.staffName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        StatusPill(apt.status, bg, fg)
                                        Text("₹${apt.servicePriceInr}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (upcomingBirthdayCustomers.isNotEmpty()) {
                        item {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.Cake, contentDescription = null, tint = BlushPink, modifier = Modifier.size(18.dp))
                                Text("Upcoming Birthdays", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        items(upcomingBirthdayCustomers, key = { "bday_${it.id}" }) { cust ->
                            Surface(
                                color = BlushContainer.copy(alpha = 0.48f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cust.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${cust.birthdayMmDd} • ${cust.loyaltyTier}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    FilledTonalButton(
                                        onClick = { onSendBirthdayWish(cust) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = ForestGreen,
                                            contentColor = Color.White,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Wish", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Compact Mobile Layout
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.height(176.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_salon_hero_1797076512422),
                            contentDescription = "GlowDesk Salon Overview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(ForestGreen.copy(alpha = 0.94f), ForestGreen.copy(alpha = 0.78f), Color.Transparent),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    text = if (parlour.whatsappMode == "LIVE") "LIVE AUTOMATION" else "SANDBOX MODE",
                                    backgroundColor = if (parlour.whatsappMode == "LIVE") ForestGreenContainer else ChampagneContainer,
                                    contentColor = if (parlour.whatsappMode == "LIVE") ForestGreen else ChampagneGold,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.clickable(onClick = openSalonMaps),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = "Open salon on Maps", tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text(parlour.city.ifBlank { "India" }, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }
                            Column {
                                Text(parlour.parlourName, style = MaterialTheme.typography.headlineSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("$activeAutomations/${automations.size.coerceAtLeast(9)} automations active • ${parlour.operatingHours}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenAiReceptionist,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BlushContainer, contentColor = ForestGreen),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("hero_ai_receptionist_cta"),
                                ) {
                                    Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI Receptionist", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = onSimulateMissedCall,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("hero_simulate_missed_call"),
                                ) {
                                    Icon(Icons.Default.PhoneMissed, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Test Call", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                FourPillarQuickStrip(
                    hinglishMode = hinglishMode,
                    isWideScreen = false,
                    missedCallCount = missedCalls.size,
                    waitlistCount = pendingCount,
                    inactiveCount = followUpNeededCount,
                    birthdayCount = upcomingBirthdayCustomers.size,
                    onOpenPillar = onOpenAutopilotPillar,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    metrics.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { m ->
                                KpiMetricCard(
                                    title = m.title,
                                    value = m.value,
                                    subtitle = m.subtitle,
                                    icon = m.icon,
                                    accentBg = m.accentBg,
                                    accentTint = m.accentTint,
                                    onClick = m.onClick,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            item { WeeklyBookingsBarChart(weeklyLabels, weeklyValues) }
            item { MonthlyRevenueLineChart(months, monthlyRev) }
            item { CustomerSplitDonutCard(returningCount, newCustomerCount.coerceAtLeast(1), followUpNeededCount) }
            item { PopularServicesCard(popular) }

            if (upcomingBirthdayCustomers.isNotEmpty()) {
                item {
                    Text("Upcoming Birthdays", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(upcomingBirthdayCustomers, key = { it.id }) { cust ->
                            GlowCard(containerColor = BlushContainer.copy(alpha = 0.55f), modifier = Modifier.width(210.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Cake, contentDescription = null, tint = BlushPink, modifier = Modifier.size(18.dp))
                                        Text(cust.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("Birthday: ${cust.birthdayMmDd} • ${cust.loyaltyTier}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(
                                        onClick = { onSendBirthdayWish(cust) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Send 15% Wish", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Today's Schedule", style = MaterialTheme.typography.titleMedium)
                    Text("Manage All →", style = MaterialTheme.typography.labelLarge, color = ForestGreen, modifier = Modifier.clickable(onClick = onOpenAiReceptionist))
                }
            }

            items(todayBookings.take(4), key = { it.id }) { apt ->
                val (bg, fg) = statusColors(apt.status)
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ForestGreenContainer)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(apt.timeSlot, style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(apt.customerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${apt.serviceName} • ${apt.staffName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(apt.status, bg, fg)
                            Text("₹${apt.servicePriceInr}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
    }
}

@Composable
private fun FourPillarQuickStrip(
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    missedCallCount: Int,
    waitlistCount: Int,
    inactiveCount: Int,
    birthdayCount: Int,
    onOpenPillar: (Int) -> Unit,
) {
    val pillars = listOf(
        Triple(
            if (hinglishMode) "Missed Call = Booking" else "Missed Call Rescue",
            "1 call = ₹800 • $missedCallCount calls",
            BlushPink,
        ),
        Triple(
            if (hinglishMode) "Reminder + Waitlist" else "Reminder & Waitlist",
            "$waitlistCount waitlist • auto-fill",
            ChampagneGold,
        ),
        Triple(
            if (hinglishMode) "Repeat + Win-Back" else "Repeat & Win-Back",
            "21d ring • $inactiveCount due",
            ForestGreen,
        ),
        Triple(
            if (hinglishMode) "Offers + Review" else "Offers & Reviews",
            "Festivals • $birthdayCount b'days • 5★",
            StatusIndigo,
        ),
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = ForestGreen) {
                    Text(
                        text = if (hinglishMode) "4 cheezein automatic" else "4-Pillar Autopilot",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = if (hinglishMode) "Tap karein live chalane ke liye" else "Tap any pillar to run live",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (isWideScreen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pillars.forEachIndexed { idx, (title, sub, accent) ->
                    GlowCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenPillar(idx) }
                            .testTag("dashboard_pillar_card_${idx + 1}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NumberedPillarBadge(number = idx + 1, backgroundColor = accent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pillars.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEachIndexed { colIdx, (title, sub, accent) ->
                            val idx = rowIdx * 2 + colIdx
                            GlowCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenPillar(idx) }
                                    .testTag("dashboard_pillar_card_${idx + 1}"),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    NumberedPillarBadge(number = idx + 1, backgroundColor = accent)
                                    Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class MetricSpec(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentBg: Color,
    val accentTint: Color,
    val onClick: () -> Unit,
)
