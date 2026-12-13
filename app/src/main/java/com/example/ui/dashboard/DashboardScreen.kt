package com.example.ui.dashboard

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Appointment
import com.example.data.AutomationRule
import com.example.data.Customer
import com.example.data.DemoSeedData
import com.example.data.MissedCallLog
import com.example.data.ParlourProfile
import com.example.data.SalonService
import com.example.ui.components.MintHeroPassCard
import com.example.ui.components.MintWaveSplineChart
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CyanCard
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.MintGlow
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SoftMist
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.StatusRose
import com.example.ui.theme.StatusRoseBg
import com.example.ui.theme.TealGlow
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
    val inrFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    val todayBookings = appointments.filter { it.dateIso == DemoSeedData.TODAY_ISO && it.status != "CANCELLED" }
    val appointmentRev = appointments.filter { it.status in listOf("CONFIRMED", "COMPLETED") }.sumOf { it.servicePriceInr }
    val totalRevenue = (customers.sumOf { it.totalSpentInr } + appointmentRev).coerceAtLeast(appointmentRev)
    val rescuedCalls = missedCalls.count { it.whatsappFollowUpSent || it.conversionStatus == "BOOKED" }
    val activeAutomations = automations.count { it.enabled }

    val activityItems: List<ActivityFeedRow> = buildList {
        appointments.take(5).forEach { apt ->
            add(
                ActivityFeedRow(
                    id = "apt_${apt.id}",
                    title = apt.customerName,
                    subtitle = "${apt.serviceName} • ${apt.timeSlot}",
                    amountLabel = if (apt.status == "CANCELLED") "Cancelled" else "+₹${inrFormat.format(apt.servicePriceInr)}",
                    isPositive = apt.status != "CANCELLED",
                    icon = Icons.Default.Spa,
                    iconBg = if (apt.status == "CANCELLED") StatusRoseBg else StatusEmeraldBg,
                    iconTint = if (apt.status == "CANCELLED") StatusRose else StatusEmerald,
                    onClick = onOpenAiReceptionist,
                ),
            )
        }
        missedCalls.take(3).forEach { call ->
            val booked = call.conversionStatus == "BOOKED"
            add(
                ActivityFeedRow(
                    id = "call_${call.id}",
                    title = call.callerName,
                    subtitle = "Missed call • ${call.callTimeLabel}",
                    amountLabel = if (booked) "+₹800" else "-₹800",
                    isPositive = booked,
                    icon = Icons.Default.PhoneMissed,
                    iconBg = if (booked) StatusEmeraldBg else BlushContainer,
                    iconTint = if (booked) StatusEmerald else BlushPink,
                    onClick = { onOpenAutopilotPillar(0) },
                ),
            )
        }
    }

    val months = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val monthlyRev = listOf(42.5f, 48.0f, 54.2f, 67.8f, 76.4f, (totalRevenue / 1000f).coerceAtLeast(82.5f))

    val homePrimaryColumn: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod
                .background(Color.White)
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Minimalist "Welcome Back" Header (Top-Middle Mockup)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Welcome Back",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = parlour.ownerName.ifBlank { parlour.parlourName },
                            style = MaterialTheme.typography.headlineMedium,
                            color = ObsidianDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = ForestGreenContainer,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(onClick = onOpenCustomers),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (parlour.ownerName.ifBlank { parlour.parlourName }).take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianDark,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Signature Hero Row: Mint-to-Teal Gradient Pass Card + Vertical Obsidian "+" Pill (Exact Mockup Match!)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(158.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MintHeroPassCard(
                        topLabel = if (parlour.whatsappMode == "LIVE") "LIVE SALON PASS" else "GLOWDESK SALON",
                        mainValue = "₹${inrFormat.format(totalRevenue)}",
                        bottomTitle = parlour.parlourName.ifBlank { "Glow Beauty Parlour" },
                        bottomSubtitle = "${todayBookings.size} bookings today • $activeAutomations automations ON",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(onClick = onOpenAiReceptionist)
                            .testTag("hero_ai_receptionist_cta"),
                    )

                    // Vertical Dark Obsidian "+" Pill Button
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ObsidianDark,
                        modifier = Modifier
                            .width(56.dp)
                            .fillMaxHeight()
                            .clickable(onClick = onOpenAiReceptionist)
                            .testTag("hero_quick_add_pill"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Booking",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }

            // 4 Minimalist Quick-Action Icon Squares (Matches Send / Schedule / Pay / More)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    QuickActionTile(
                        icon = Icons.AutoMirrored.Filled.Send,
                        label = "AI Desk",
                        onClick = onOpenAiReceptionist,
                        modifier = Modifier.testTag("quick_action_ai_desk"),
                    )
                    QuickActionTile(
                        icon = Icons.Default.PhoneMissed,
                        label = "Missed",
                        onClick = { onOpenAutopilotPillar(0) },
                        modifier = Modifier.testTag("hero_simulate_missed_call"),
                    )
                    QuickActionTile(
                        icon = Icons.Default.Schedule,
                        label = "Waitlist",
                        onClick = { onOpenAutopilotPillar(1) },
                        modifier = Modifier.testTag("quick_action_waitlist"),
                    )
                    QuickActionTile(
                        icon = Icons.Default.CardGiftcard,
                        label = "Offers",
                        onClick = { onOpenAutopilotPillar(3) },
                        modifier = Modifier.testTag("quick_action_offers"),
                    )
                }
            }

            // Clean "Recent Activity" Feed (Matches "Recent transactions" list in Top-Middle mockup!)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (hinglishMode) "Recent Bookings & Calls" else "Recent Activity",
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianDark,
                    )
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelMedium,
                        color = StatusEmerald,
                        modifier = Modifier.clickable(onClick = onOpenAiReceptionist),
                    )
                }
            }

            if (activityItems.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SoftMist,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "No bookings yet today. Tap + or Missed to test instant WhatsApp booking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(activityItems, key = { it.id }) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = row.onClick)
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(row.iconBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = row.iconTint,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = row.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = row.amountLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (row.isPositive) StatusEmerald else StatusRose,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // On phones, place the sleek Analytics card cleanly below Recent Activity
            if (!isWideScreen) {
                item {
                    Spacer(Modifier.height(4.dp))
                    AnalyticsInsightSheetCard(
                        totalRevenueLabel = "₹${inrFormat.format(totalRevenue)}",
                        months = months,
                        monthlyRev = monthlyRev,
                        bookingsCount = todayBookings.size,
                        rescuedCalls = rescuedCalls,
                        onOpenAutopilot = { onOpenAutopilotPillar(0) },
                        onOpenBookings = onOpenAiReceptionist,
                    )
                }
                item { Spacer(Modifier.height(64.dp)) }
            }
        }
    }

    if (isWideScreen) {
        // Airy 2-Column Native Tablet Layout (Matches Top-Middle + Bottom-Left screens side by side!)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            homePrimaryColumn(
                Modifier
                    .weight(0.54f)
                    .fillMaxHeight(),
            )

            LazyColumn(
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    AnalyticsInsightSheetCard(
                        totalRevenueLabel = "₹${inrFormat.format(totalRevenue)}",
                        months = months,
                        monthlyRev = monthlyRev,
                        bookingsCount = todayBookings.size,
                        rescuedCalls = rescuedCalls,
                        onOpenAutopilot = { onOpenAutopilotPillar(0) },
                        onOpenBookings = onOpenAiReceptionist,
                    )
                }

                // Clean Birthday Highlight Pill (only when birthdays exist)
                val bdayCust = customers.firstOrNull { it.birthdayMmDd.startsWith("12-") }
                if (bdayCust != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SoftMist,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSendBirthdayWish(bdayCust) },
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(BlushContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Cake, contentDescription = null, tint = BlushPink, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Birthday Wish Ready", style = MaterialTheme.typography.titleSmall, color = ObsidianDark)
                                    Text("${bdayCust.name} • Tap to send ₹150 off wish", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = StatusEmerald, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    } else {
        homePrimaryColumn(Modifier.fillMaxSize())
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SoftMist,
            modifier = Modifier.size(58.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = ObsidianDark,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun AnalyticsInsightSheetCard(
    totalRevenueLabel: String,
    months: List<String>,
    monthlyRev: List<Float>,
    bookingsCount: Int,
    rescuedCalls: Int,
    onOpenAutopilot: () -> Unit,
    onOpenBookings: () -> Unit,
) {
    // Matches Bottom-Left Mockup: Dark Obsidian Top Header + Curved White Sheet + Single Wave Chart + 2 Bright Gradient Squares
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = ObsidianDark,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Total Salon Revenue",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.65f),
                )
                Text(
                    text = totalRevenueLabel,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "+18% from last month",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintGlow,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    MintWaveSplineChart(
                        labels = months,
                        values = monthlyRev,
                        highlightValueText = "₹${"%.1f".format(monthlyRev.lastOrNull() ?: 82.5f)}k",
                    )

                    Text(
                        text = "Overview",
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianDark,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Bright Teal Cyan Tile
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(listOf(CyanCard, TealGlow)),
                                )
                                .clickable(onClick = onOpenBookings)
                                .padding(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                Column {
                                    Text("Today's Slots", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                    Text("$bookingsCount Active", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Bright Mint Green Tile
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(listOf(MintGlow, Color(0xFF39D997))),
                                )
                                .clickable(onClick = onOpenAutopilot)
                                .padding(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Icon(Icons.Default.PhoneMissed, contentDescription = null, tint = ObsidianDark, modifier = Modifier.size(22.dp))
                                Column {
                                    Text("Calls Rescued", style = MaterialTheme.typography.labelSmall, color = ObsidianDark.copy(alpha = 0.72f))
                                    Text("$rescuedCalls Saved", style = MaterialTheme.typography.titleLarge, color = ObsidianDark, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ActivityFeedRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountLabel: String,
    val isPositive: Boolean,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val onClick: () -> Unit,
)
