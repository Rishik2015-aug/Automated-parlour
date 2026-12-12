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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.ui.components.MonthlyRevenueLineChart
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
    isWideScreen: Boolean,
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Editorial Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.height(196.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_salon_hero_1797076512422),
                        contentDescription = "GlowDesk Salon Overview Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ForestGreen.copy(alpha = 0.94f),
                                        ForestGreen.copy(alpha = 0.78f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = if (parlour.whatsappMode == "LIVE") "LIVE AUTOMATION" else "SANDBOX DEMO MODE",
                                backgroundColor = if (parlour.whatsappMode == "LIVE") ForestGreenContainer else ChampagneContainer,
                                contentColor = if (parlour.whatsappMode == "LIVE") ForestGreen else ChampagneGold,
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.clickable {
                                    val query = Uri.encode("${parlour.parlourName}, ${parlour.address}, ${parlour.city}")
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${parlour.latitude},${parlour.longitude}?q=$query")))
                                    }
                                },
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
                            Text(
                                text = parlour.parlourName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$activeAutomations/${automations.size.coerceAtLeast(9)} automations active • ${parlour.operatingHours}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenAiReceptionist,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BlushContainer,
                                    contentColor = ForestGreen,
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_ai_receptionist_cta"),
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("AI Receptionist", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onSimulateMissedCall,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_simulate_missed_call"),
                            ) {
                                Icon(Icons.Default.PhoneMissed, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Test Missed Call", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // KPI Overview Header
        item {
            Text(
                text = "Today's Salon Pulse",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // 10 KPI Metrics in responsive 2-column (or 5-column wide) grid
        item {
            val metrics = listOf(
                MetricSpec("Today's Bookings", "${todayBookings.size}", "Active", Icons.Default.CalendarMonth, ForestGreenContainer, ForestGreen, onOpenAiReceptionist),
                MetricSpec("Revenue Generated", "₹${inrFormat.format(totalRevenue)}", "+18% MoM", Icons.Default.CurrencyRupee, BlushContainer, BlushPink, onOpenAiReceptionist),
                MetricSpec("Total Customers", "${customers.size}", "CRM Synced", Icons.Default.Groups, ForestGreenContainer, ForestGreen, onOpenCustomers),
                MetricSpec("New Customers", "$newCustomerCount", "This week", Icons.Default.PersonAdd, BlushContainer, BlushPink, onOpenCustomers),
                MetricSpec("Missed Calls", "${missedCalls.size}", "${missedCalls.count { it.whatsappFollowUpSent }} auto-replied", Icons.Default.PhoneMissed, StatusAmberBg, StatusAmber, onOpenMissedCalls),
                MetricSpec("Pending & Waitlist", "$pendingCount", "Needs action", Icons.Default.PendingActions, StatusIndigoBg, StatusIndigo, onOpenAiReceptionist),
                MetricSpec("Cancelled Slots", "$cancelledCount", "Auto-waitlist", Icons.Default.Cancel, StatusRoseBg, StatusRose, onOpenAiReceptionist),
                MetricSpec("Follow-Up Needed", "$followUpNeededCount", "Win-back", Icons.Default.NotificationsActive, ChampagneContainer, ChampagneGold, onOpenCustomers),
                MetricSpec("Upcoming Birthdays", "${upcomingBirthdayCustomers.size}", "Next 10 days", Icons.Default.Cake, BlushContainer, BlushPink, onOpenCustomers),
                MetricSpec("Automation Activity", "$totalAutomationRuns", "$activeAutomations active", Icons.Default.Bolt, ForestGreenContainer, ForestGreen, onOpenAutomations),
            )

            val cols = if (isWideScreen) 5 else 2
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                metrics.chunked(cols).forEach { rowItems ->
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
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Interactive Charts Section
        item {
            Text(
                text = "Performance & Growth Analytics",
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        item {
            val todayTotal = todayBookings.size.coerceAtLeast(4)
            val weeklyLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val weeklyValues = listOf(6, 8, 7, 11, 14, 18, todayTotal + 9)
            val months = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val monthlyRev = listOf(42.5f, 48.0f, 54.2f, 67.8f, 76.4f, (totalRevenue / 1000f).coerceAtLeast(82.5f))

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WeeklyBookingsBarChart(weeklyLabels, weeklyValues, Modifier.weight(1f))
                    MonthlyRevenueLineChart(months, monthlyRev, Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WeeklyBookingsBarChart(weeklyLabels, weeklyValues)
                    MonthlyRevenueLineChart(months, monthlyRev)
                }
            }
        }

        item {
            val returningCount = customers.count { it.loyaltyTier in listOf("REGULAR", "VIP") }.coerceAtLeast(1)
            val popular = services
                .sortedByDescending { it.bookingCount }
                .map { it.name to it.bookingCount }
                .ifEmpty { listOf("Gold Radiance Facial" to 42L, "Keratin Silk Hair Spa" to 35L) }

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CustomerSplitDonutCard(returningCount, newCustomerCount.coerceAtLeast(1), followUpNeededCount, Modifier.weight(1f))
                    PopularServicesCard(popular, Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CustomerSplitDonutCard(returningCount, newCustomerCount.coerceAtLeast(1), followUpNeededCount)
                    PopularServicesCard(popular)
                }
            }
        }

        // Upcoming Birthdays Strip
        if (upcomingBirthdayCustomers.isNotEmpty()) {
            item {
                Text("Upcoming Customer Birthdays", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(upcomingBirthdayCustomers, key = { it.id }) { cust ->
                        GlowCard(
                            containerColor = BlushContainer.copy(alpha = 0.55f),
                            modifier = Modifier.width(220.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.Cake, contentDescription = null, tint = BlushPink, modifier = Modifier.size(18.dp))
                                    Text(cust.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    text = "Birthday: ${cust.birthdayMmDd} • ${cust.loyaltyTier}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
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

        // Today's Upcoming Appointments Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Today's Schedule", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Manage All →",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                    modifier = Modifier.clickable(onClick = onOpenAiReceptionist),
                )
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ForestGreenContainer)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = apt.timeSlot,
                                style = MaterialTheme.typography.labelLarge,
                                color = ForestGreen,
                            )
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

private data class MetricSpec(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accentBg: Color,
    val accentTint: Color,
    val onClick: () -> Unit,
)
