package com.example.ui.crm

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.data.Customer
import com.example.data.CustomerReview
import com.example.data.DemoSeedData
import com.example.data.MarketingCampaign
import com.example.data.ParlourProfile
import com.example.data.StaffMember
import com.example.ui.components.GlowCard
import com.example.ui.components.StatusPill
import com.example.ui.components.statusColors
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
import com.example.ui.theme.WarmSand

@Composable
fun CrmAndGrowthScreen(
    parlour: ParlourProfile,
    customers: List<Customer>,
    appointments: List<Appointment>,
    staff: List<StaffMember>,
    campaigns: List<MarketingCampaign>,
    reviews: List<CustomerReview>,
    isGeneratingCopy: Boolean,
    isWideScreen: Boolean,
    onAddCustomer: (String, String, String, String, String, String) -> Unit,
    onUpdateCustomer: (String, String, String) -> Unit,
    onCreateCampaign: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onGenerateAiCopy: (String, (String) -> Unit) -> Unit,
    onAddReview: (String, String, String, Long, String) -> Unit,
    onDraftReviewReply: (CustomerReview) -> Unit,
    onResolveReview: (CustomerReview) -> Unit,
    onSendWinBackMessage: (Customer, String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var inspectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var selectedTabletCustomerId by remember { mutableStateOf<String?>(null) }
    var showNewCampaignDialog by remember { mutableStateOf(false) }
    var prefillCampaign by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var showAddReviewDialog by remember { mutableStateOf(false) }

    val activeTabletCustomer = customers.firstOrNull { it.id == selectedTabletCustomerId } ?: customers.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isWideScreen) 20.dp else 16.dp, vertical = 12.dp),
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth(if (isWideScreen) 0.52f else 1f)
                .testTag("crm_segment_row"),
        ) {
            listOf("Customer CRM", "Campaigns", "Reviews").forEachIndexed { idx, label ->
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
            0 -> {
                if (isWideScreen) {
                    // True Native Android Material 3 List-Detail Split Pane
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
                                .weight(0.45f)
                                .fillMaxSize(),
                        ) {
                            Box(modifier = Modifier.padding(14.dp)) {
                                CustomerCrmPane(
                                    customers = customers,
                                    selectedCustomerId = activeTabletCustomer?.id,
                                    onAddClick = { showAddCustomer = true },
                                    onSelectCustomer = { selectedTabletCustomerId = it.id },
                                    onQuickWinBack = { cust ->
                                        val msg = "Hi ${cust.name}! It's been ${cust.lastVisitDaysAgo} days since your last visit to ${parlour.parlourName}. Enjoy a special ₹100 discount on your next facial booking!"
                                        onSendWinBackMessage(cust, msg)
                                    },
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(0.55f)
                                .fillMaxSize(),
                        ) {
                            if (activeTabletCustomer != null) {
                                CustomerDetailInlinePane(
                                    customer = activeTabletCustomer,
                                    appointments = appointments.filter {
                                        it.customerName.equals(activeTabletCustomer.name, true) || it.customerId == activeTabletCustomer.id
                                    },
                                    isGeneratingCopy = isGeneratingCopy,
                                    onGenerateAiWinBack = { callback ->
                                        onGenerateAiCopy(
                                            "Write a warm personalized WhatsApp retention or win-back message for ${activeTabletCustomer.name} (${activeTabletCustomer.loyaltyTier} guest, last visit ${activeTabletCustomer.lastVisitLabel}, preferred stylist ${activeTabletCustomer.preferredStaffName}) with a ₹100 facial offer.",
                                            callback,
                                        )
                                    },
                                    onSendMessage = { msg -> onSendWinBackMessage(activeTabletCustomer, msg) },
                                    onSaveNotesAndTier = { notes, tier ->
                                        onUpdateCustomer(activeTabletCustomer.id, notes, tier)
                                    },
                                )
                            } else {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Select a customer to view full profile & AI win-back tools", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else {
                    CustomerCrmPane(
                        customers = customers,
                        selectedCustomerId = null,
                        onAddClick = { showAddCustomer = true },
                        onSelectCustomer = { inspectedCustomer = it },
                        onQuickWinBack = { cust ->
                            val msg = "Hi ${cust.name}! It's been ${cust.lastVisitDaysAgo} days since your last visit to ${parlour.parlourName}. Enjoy a special ₹100 discount on your next facial booking!"
                            onSendWinBackMessage(cust, msg)
                        },
                    )
                }
            }

            1 -> CampaignsPane(
                parlourName = parlour.parlourName,
                campaigns = campaigns,
                isWideScreen = isWideScreen,
                onNewCampaignClick = {
                    prefillCampaign = null
                    showNewCampaignDialog = true
                },
                onUseFestivalTemplate = { title, tag, body ->
                    prefillCampaign = Triple(
                        title,
                        tag,
                        body.replace("{{parlour}}", parlour.parlourName).replace("{{name}}", "Lovely Guest"),
                    )
                    showNewCampaignDialog = true
                },
            )

            2 -> ReviewsPane(
                reviews = reviews,
                isGeneratingCopy = isGeneratingCopy,
                isWideScreen = isWideScreen,
                onAddReviewClick = { showAddReviewDialog = true },
                onDraftAiReply = onDraftReviewReply,
                onResolve = onResolveReview,
            )
        }
    }

    if (showAddCustomer) {
        AddCustomerDialog(
            staff = staff,
            onDismiss = { showAddCustomer = false },
            onSave = { name, phone, bday, prefStaff, notes, tier ->
                onAddCustomer(name, phone, bday, prefStaff, notes, tier)
                showAddCustomer = false
            },
        )
    }

    if (!isWideScreen) {
        inspectedCustomer?.let { cust ->
            CustomerDetailDialog(
                customer = cust,
                appointments = appointments.filter { it.customerName.equals(cust.name, true) || it.customerId == cust.id },
                isGeneratingCopy = isGeneratingCopy,
                onGenerateAiWinBack = { callback ->
                    onGenerateAiCopy(
                        "Write a warm personalized WhatsApp retention or win-back message for ${cust.name} (${cust.loyaltyTier} guest, last visit ${cust.lastVisitLabel}, preferred stylist ${cust.preferredStaffName}) with a ₹100 facial offer.",
                        callback,
                    )
                },
                onSendMessage = { msg -> onSendWinBackMessage(cust, msg) },
                onSaveNotesAndTier = { notes, tier ->
                    onUpdateCustomer(cust.id, notes, tier)
                    inspectedCustomer = null
                },
                onDismiss = { inspectedCustomer = null },
            )
        }
    }

    if (showNewCampaignDialog) {
        CreateCampaignDialog(
            prefill = prefillCampaign,
            isGeneratingCopy = isGeneratingCopy,
            onGenerateAiCopy = onGenerateAiCopy,
            onDismiss = { showNewCampaignDialog = false },
            onCreate = { title, type, tag, segment, offer, body, sched, sendNow ->
                onCreateCampaign(title, type, tag, segment, offer, body, sched, sendNow)
                showNewCampaignDialog = false
            },
        )
    }

    if (showAddReviewDialog) {
        AddReviewDialog(
            onDismiss = { showAddReviewDialog = false },
            onSave = { name, phone, srv, rating, comment ->
                onAddReview(name, phone, srv, rating, comment)
                showAddReviewDialog = false
            },
        )
    }
}

@Composable
private fun CustomerCrmPane(
    customers: List<Customer>,
    selectedCustomerId: String?,
    onAddClick: () -> Unit,
    onSelectCustomer: (Customer) -> Unit,
    onQuickWinBack: (Customer) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }

    val filtered = customers.filter { cust ->
        val matchesText = query.isBlank() ||
            cust.name.contains(query, true) ||
            cust.phone.contains(query, true) ||
            cust.preferredStaffName.contains(query, true)
        val matchesFilter = when (filter) {
            "ALL" -> true
            "INACTIVE" -> cust.loyaltyTier == "INACTIVE" || cust.lastVisitDaysAgo >= 30
            "BIRTHDAY" -> cust.birthdayMmDd.startsWith("12-")
            else -> cust.loyaltyTier == filter
        }
        matchesText && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search customers, phone...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("crm_search_input"),
            )
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.testTag("add_customer_button"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add customer")
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "ALL" to "All (${customers.size})",
                "VIP" to "VIP",
                "REGULAR" to "Regular",
                "NEW" to "New",
                "INACTIVE" to "Inactive 30d+",
                "BIRTHDAY" to "Birthdays",
            ).forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text(label) },
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 84.dp),
        ) {
            items(filtered, key = { it.id }) { cust ->
                val (tierBg, tierFg) = when (cust.loyaltyTier) {
                    "VIP" -> ChampagneContainer to ChampagneGold
                    "INACTIVE" -> StatusRoseBg to StatusRose
                    "REGULAR" -> ForestGreenContainer to ForestGreen
                    else -> BlushContainer to BlushPink
                }
                val isSelected = selectedCustomerId == cust.id

                GlowCard(
                    containerColor = if (isSelected) ForestGreenContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCustomer(cust) },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(tierBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = cust.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = tierFg,
                                    )
                                }
                                Column {
                                    Text(cust.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${cust.phone} • Last: ${cust.lastVisitLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            StatusPill(cust.loyaltyTier, tierBg, tierFg)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Visits: ${cust.totalVisits}", style = MaterialTheme.typography.labelMedium)
                            Text("Spent: ₹${cust.totalSpentInr}", style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.Bold)
                            Text("Pref: ${cust.preferredStaffName.ifBlank { "Any" }}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        if (cust.loyaltyTier == "INACTIVE" || cust.lastVisitDaysAgo >= 30) {
                            OutlinedButton(
                                onClick = { onQuickWinBack(cust) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BlushPink),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Send ₹100 Win-Back Offer (Sandbox)", color = BlushPink)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerDetailInlinePane(
    customer: Customer,
    appointments: List<Appointment>,
    isGeneratingCopy: Boolean,
    onGenerateAiWinBack: ((String) -> Unit) -> Unit,
    onSendMessage: (String) -> Unit,
    onSaveNotesAndTier: (String, String) -> Unit,
) {
    var notes by remember(customer.id, customer.notes) { mutableStateOf(customer.notes) }
    var tier by remember(customer.id, customer.loyaltyTier) { mutableStateOf(customer.loyaltyTier) }
    var aiMsg by remember(customer.id) { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(ForestGreenContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(customer.name.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = ForestGreen)
                    }
                    Column {
                        Text(customer.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${customer.phone} • Birthday: ${customer.birthdayMmDd.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                StatusPill(tier, BlushContainer, BlushPink)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(color = WarmSand.copy(alpha = 0.6f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Visits", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${customer.totalVisits}", style = MaterialTheme.typography.titleLarge, color = ForestGreen)
                    }
                }
                Surface(color = WarmSand.copy(alpha = 0.6f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Lifetime Spend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹${customer.totalSpentInr}", style = MaterialTheme.typography.titleLarge, color = ForestGreen)
                    }
                }
                Surface(color = WarmSand.copy(alpha = 0.6f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Preferred Staff", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(customer.preferredStaffName.ifBlank { "Any" }, style = MaterialTheme.typography.titleMedium, color = BlushPink)
                    }
                }
            }
        }

        item {
            Text("Loyalty Tier", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("NEW", "REGULAR", "VIP", "INACTIVE").forEach { t ->
                    FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t) })
                }
            }
        }

        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Skin, Hair & Service Notes") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onSaveNotesAndTier(notes, tier) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text("Save Profile Changes")
            }
        }

        item {
            Surface(
                color = BlushContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gemini AI Personal Retention & Win-Back", style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                    OutlinedButton(
                        onClick = { onGenerateAiWinBack { aiMsg = it } },
                        enabled = !isGeneratingCopy,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        if (isGeneratingCopy) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("Draft Personal WhatsApp Message")
                    }
                    if (aiMsg.isNotBlank()) {
                        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(aiMsg, style = MaterialTheme.typography.bodySmall)
                                Button(
                                    onClick = { onSendMessage(aiMsg) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                    shape = RoundedCornerShape(10.dp),
                                ) { Text("Queue WhatsApp (Sandbox)") }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Booking History (${appointments.size})", style = MaterialTheme.typography.titleMedium)
        }

        if (appointments.isEmpty()) {
            item {
                Text("No recorded appointments yet for ${customer.name}.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(appointments, key = { "hist_${it.id}" }) { apt ->
                val (bg, fg) = statusColors(apt.status)
                Surface(color = WarmSand.copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(apt.serviceName, style = MaterialTheme.typography.titleSmall)
                            Text("${apt.dateIso} • ${apt.timeSlot} • ${apt.staffName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("₹${apt.servicePriceInr}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            StatusPill(apt.status, bg, fg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampaignsPane(
    parlourName: String,
    campaigns: List<MarketingCampaign>,
    isWideScreen: Boolean,
    onNewCampaignClick: () -> Unit,
    onUseFestivalTemplate: (String, String, String) -> Unit,
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text("Festival & Birthday Templates", style = MaterialTheme.typography.titleMedium)
                    Text("Tap a festival to customize with Gemini AI", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = onNewCampaignClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("new_campaign_button"),
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create Campaign")
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DemoSeedData.festivalTemplates.forEach { (title, tag, body) ->
                    AssistChip(
                        onClick = { onUseFestivalTemplate(title, tag, body) },
                        label = { Text(tag) },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp)) },
                    )
                }
                AssistChip(
                    onClick = {
                        onUseFestivalTemplate(
                            "Birthday Glow Gift",
                            "Birthday",
                            "Happy Birthday {{name}}! Enjoy 15% OFF any facial or spa session this week at $parlourName. Code: BDAYGLOW.",
                        )
                    },
                    label = { Text("Birthday Gift") },
                    leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp)) },
                )
            }
        }

        item {
            Text("Active & Scheduled Campaigns", style = MaterialTheme.typography.titleMedium)
        }

        if (isWideScreen) {
            items(campaigns.chunked(2), key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { camp ->
                        CampaignCard(camp, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            items(campaigns, key = { it.id }) { camp ->
                CampaignCard(camp, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CampaignCard(camp: MarketingCampaign, modifier: Modifier = Modifier) {
    val (bg, fg) = statusColors(camp.status)
    GlowCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(camp.title, style = MaterialTheme.typography.titleMedium)
                    Text("${camp.targetSegment} • ${camp.scheduledDateLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPill(camp.status, bg, fg)
            }
            if (camp.discountOffer.isNotBlank()) {
                StatusPill(camp.discountOffer, BlushContainer, BlushPink)
            }
            Surface(
                color = WarmSand.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(camp.messageBody, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Sent: ${camp.recipientsCount}", style = MaterialTheme.typography.labelMedium)
                Text("Replies: ${camp.responsesCount}", style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                Text("Bookings: ${camp.conversionsCount}", style = MaterialTheme.typography.labelMedium, color = BlushPink, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ReviewsPane(
    reviews: List<CustomerReview>,
    isGeneratingCopy: Boolean,
    isWideScreen: Boolean,
    onAddReviewClick: () -> Unit,
    onDraftAiReply: (CustomerReview) -> Unit,
    onResolve: (CustomerReview) -> Unit,
) {
    val avgRating = if (reviews.isEmpty()) 4.8 else reviews.map { it.rating }.average()
    val unhappyCount = reviews.count { it.rating <= 3 && it.followUpStatus != "RESOLVED" }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp),
    ) {
        item {
            GlowCard(
                containerColor = ForestGreenContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Google & Salon Rating", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(22.dp))
                            Text("${"%.1f".format(avgRating)} / 5.0", style = MaterialTheme.typography.headlineSmall, color = ForestGreen)
                            Text("(${reviews.size} reviews)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Button(
                        onClick = onAddReviewClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Log Review")
                    }
                }
            }
        }

        if (unhappyCount > 0) {
            item {
                Surface(
                    color = StatusRoseBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StatusRose.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = StatusRose)
                        Text(
                            text = "$unhappyCount guest(s) left <= 3★ feedback and need personal owner follow-up.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusRose,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        if (isWideScreen) {
            items(reviews.chunked(2), key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { rev ->
                        ReviewCard(rev, isGeneratingCopy, onDraftAiReply, onResolve, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            items(reviews, key = { it.id }) { rev ->
                ReviewCard(rev, isGeneratingCopy, onDraftAiReply, onResolve, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ReviewCard(
    rev: CustomerReview,
    isGeneratingCopy: Boolean,
    onDraftAiReply: (CustomerReview) -> Unit,
    onResolve: (CustomerReview) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = statusColors(rev.followUpStatus)
    GlowCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(rev.customerName, style = MaterialTheme.typography.titleMedium)
                    Text(rev.serviceName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(rev.rating.toInt().coerceIn(1, 5)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Text("\"${rev.comment}\"", style = MaterialTheme.typography.bodyMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(rev.followUpStatus.replace("_", " "), bg, fg)
                if (rev.googleReviewSent) {
                    StatusPill("Google Review Link Sent", StatusEmeraldBg, StatusEmerald)
                }
            }

            if (rev.aiReplyDraft.isNotBlank()) {
                Surface(
                    color = BlushContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Gemini AI Suggested Reply:", style = MaterialTheme.typography.labelSmall, color = BlushPink, fontWeight = FontWeight.Bold)
                        Text(rev.aiReplyDraft, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onDraftAiReply(rev) },
                    enabled = !isGeneratingCopy,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    if (isGeneratingCopy) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushPink, modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.width(5.dp))
                    Text("Draft AI Reply")
                }
                if (rev.followUpStatus == "NEEDS_FOLLOWUP") {
                    Button(
                        onClick = { onResolve(rev) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Resolve")
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCustomerDialog(
    staff: List<StaffMember>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91 ") }
    var birthday by remember { mutableStateOf("12-24") }
    var preferredStaff by remember { mutableStateOf(staff.firstOrNull()?.name ?: "") }
    var notes by remember { mutableStateOf("") }
    var tier by remember { mutableStateOf("NEW") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Customer Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("Birthday (MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = preferredStaff, onValueChange = { preferredStaff = it }, label = { Text("Preferred Beautician") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Skin / Style Notes") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NEW", "REGULAR", "VIP").forEach { t ->
                        FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, birthday, preferredStaff, notes, tier) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Save Guest") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun CustomerDetailDialog(
    customer: Customer,
    appointments: List<Appointment>,
    isGeneratingCopy: Boolean,
    onGenerateAiWinBack: ((String) -> Unit) -> Unit,
    onSendMessage: (String) -> Unit,
    onSaveNotesAndTier: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var notes by remember { mutableStateOf(customer.notes) }
    var tier by remember { mutableStateOf(customer.loyaltyTier) }
    var aiMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(customer.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${customer.phone} • Birthday: ${customer.birthdayMmDd.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodySmall)
                Text("Total Visits: ${customer.totalVisits} • Total Spent: ₹${customer.totalSpentInr}", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                if (appointments.isNotEmpty()) {
                    Text("Recent Bookings: ${appointments.take(3).joinToString { "${it.serviceName} (${it.status})" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("NEW", "REGULAR", "VIP", "INACTIVE").forEach { t ->
                        FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Customer Notes") }, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { onGenerateAiWinBack { aiMsg = it } },
                    enabled = !isGeneratingCopy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isGeneratingCopy) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Generate Personal Follow-Up (AI)")
                }
                if (aiMsg.isNotBlank()) {
                    Surface(color = BlushContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(aiMsg, style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { onSendMessage(aiMsg) },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) { Text("Queue WhatsApp (Sandbox)") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveNotesAndTier(notes, tier) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Update Profile") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun CreateCampaignDialog(
    prefill: Triple<String, String, String>?,
    isGeneratingCopy: Boolean,
    onGenerateAiCopy: (String, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String, String, Boolean) -> Unit,
) {
    var title by remember { mutableStateOf(prefill?.first ?: "Festive Glow Offer") }
    var tag by remember { mutableStateOf(prefill?.second ?: "Diwali") }
    var type by remember { mutableStateOf(if (tag == "Birthday") "BIRTHDAY" else "FESTIVAL") }
    var segment by remember { mutableStateOf("All Active Customers") }
    var offer by remember { mutableStateOf("Flat 20% OFF + Free Threading") }
    var body by remember { mutableStateOf(prefill?.third ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create WhatsApp Campaign") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Campaign Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("FESTIVAL", "BIRTHDAY", "WINBACK", "CUSTOM").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All Active Customers", "VIP Guests", "Inactive 30+ Days", "Upcoming Birthdays").forEach { seg ->
                        FilterChip(selected = segment == seg, onClick = { segment = seg }, label = { Text(seg) })
                    }
                }
                OutlinedTextField(value = offer, onValueChange = { offer = it }, label = { Text("Discount / Coupon Offer") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("WhatsApp Message Body") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = {
                        onGenerateAiCopy("Create a warm Indian beauty parlour WhatsApp campaign for '$title' ($tag) targeting '$segment' with offer '$offer'.") { generated ->
                            body = generated
                        }
                    },
                    enabled = !isGeneratingCopy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isGeneratingCopy) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlushPink, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Write Copy with Gemini AI")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, type, tag, segment, offer, body.ifBlank { "Special offer: $offer!" }, "Today", true) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Send (Sandbox)") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun AddReviewDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var service by remember { mutableStateOf("Gold Radiance Facial") }
    var rating by remember { mutableLongStateOf(5L) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Customer Feedback") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = service, onValueChange = { service = it }, label = { Text("Service Taken") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1L..5L).forEach { stars ->
                        FilterChip(selected = rating == stars, onClick = { rating = stars }, label = { Text("$stars★") })
                    }
                }
                OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("Review Comment") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.ifBlank { "Salon Guest" }, "", service, rating, comment) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Save Review") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
