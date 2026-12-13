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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.Customer
import com.example.data.ParlourProfile
import com.example.ui.components.CircularDaysRing
import com.example.ui.components.GlowCard
import com.example.ui.components.QuickReplyChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneContainer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.WarmSand

@Composable
fun RepeatWinBackPillar(
    customers: List<Customer>,
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    onBookRepeatOrWinBack: (Customer, String, String, Boolean, Long) -> Unit,
) {
    // Repeat cycle customers (15..44 days) & 60+ day inactive win-back customers (or >= 45 days)
    val repeatCandidates = remember(customers) {
        customers.filter { it.lastVisitDaysAgo in 14L..44L }
            .ifEmpty { customers.take(2) }
    }
    val winBackCandidates = remember(customers) {
        customers.filter { it.lastVisitDaysAgo >= 45L || it.loyaltyTier == "INACTIVE" }
            .ifEmpty { customers.takeLast(2) }
    }

    val bookedRepeatMap = remember { mutableStateMapOf<String, String>() }
    val bookedWinBackMap = remember { mutableStateMapOf<String, Boolean>() }

    val repeatPane: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (hinglishMode) "Repeat Cycle Auto-Reminder" else "Repeat Visit Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (hinglishMode) "21 din Threading • 30 din Facial" else "21-day Threading • 30-day Facial cycle",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill("${repeatCandidates.size} due", ForestGreenContainer, ForestGreen)
                }
            }

            items(repeatCandidates, key = { "rep_${it.id}" }) { cust ->
                val daysAgo = cust.lastVisitDaysAgo.coerceAtLeast(21L).toInt()
                val dueService = if (daysAgo <= 26) "Threading" else "Facial"
                val bookedDay = bookedRepeatMap[cust.id]

                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularDaysRing(days = daysAgo, targetDays = 21, ringColor = ForestGreen)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dueService, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (hinglishMode) "$daysAgo din ho gaye • ${cust.name}" else "$daysAgo days ago • ${cust.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreen,
                                )
                            }
                            if (bookedDay != null) {
                                StatusPill("Booked ✓", StatusEmeraldBg, StatusEmerald)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmSand.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (hinglishMode) {
                                    "Hi ${cust.name.substringBefore(" ")} 🌸 Aapki ${dueService.lowercase()} due hai! Is hafte book karein?"
                                } else {
                                    "Hi ${cust.name.substringBefore(" ")} 🌸 Your $dueService is due! Would you like to book this week?"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val choices = if (hinglishMode) listOf("Aaj", "Kal", "Weekend") else listOf("Today", "Tomorrow", "Weekend")
                            choices.forEach { dayChoice ->
                                QuickReplyChip(
                                    label = dayChoice,
                                    selected = bookedDay == dayChoice,
                                    onClick = {
                                        bookedRepeatMap[cust.id] = dayChoice
                                        onBookRepeatOrWinBack(cust, dueService, dayChoice, false, 0L)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pillar3_repeat_${cust.id}_$dayChoice"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val winBackPane: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (hinglishMode) "60+ Din Inactive Win-Back" else "Inactive Guest Win-Back",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (hinglishMode) "Personal 'Miss you + ₹100 off' offer" else "Auto ₹100 comeback voucher",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill("${winBackCandidates.size} guests", BlushContainer, BlushPink)
                }
            }

            items(winBackCandidates, key = { "wb_${it.id}" }) { cust ->
                val daysInactive = cust.lastVisitDaysAgo.coerceAtLeast(60L).toInt()
                val returned = bookedWinBackMap[cust.id] == true
                val firstName = cust.name.substringBefore(" ")

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (returned) 1.5.dp else 0.8.dp,
                        color = if (returned) BlushPink else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularDaysRing(days = daysInactive, targetDays = 90, ringColor = BlushPink)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cust.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (hinglishMode) "$daysInactive din se nahi aayi" else "Last visit $daysInactive days ago",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BlushPink,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (returned) {
                                StatusPill(
                                    text = if (hinglishMode) "Wapas aa gayi 💗" else "Returned 💗",
                                    backgroundColor = BlushContainer,
                                    contentColor = BlushPink,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BlushContainer.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (hinglishMode) {
                                    "$firstName, aapko miss kiya! 💗 Is hafte aao, ₹100 off"
                                } else {
                                    "We miss you, $firstName! 💗 Visit this week & enjoy ₹100 OFF."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    bookedWinBackMap[cust.id] = true
                                    onBookRepeatOrWinBack(cust, "Gold Radiance Facial", if (hinglishMode) "Kal" else "Tomorrow", true, 100L)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pillar3_winback_book_${cust.id}"),
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (hinglishMode) "Book karo" else "Book Comeback")
                            }
                            OutlinedButton(
                                onClick = { bookedWinBackMap[cust.id] = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(if (hinglishMode) "Baad mein" else "Remind Later")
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
            repeatPane(Modifier.weight(0.50f).fillMaxHeight())
            winBackPane(Modifier.weight(0.50f).fillMaxHeight())
        }
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(0.5f)) { repeatPane(Modifier.fillMaxSize()) }
            Box(modifier = Modifier.weight(0.5f)) { winBackPane(Modifier.fillMaxSize()) }
        }
    }
}

@Composable
fun OffersBirthdayReviewPillar(
    parlour: ParlourProfile,
    customers: List<Customer>,
    hinglishMode: Boolean,
    isWideScreen: Boolean,
    onLaunchFestivalOffer: (String, String, String, String) -> Unit,
    onSendBirthdayWish: (Customer, String) -> Unit,
    onSendStarReview: (String, String, String, Int) -> Unit,
) {
    val festivals = listOf(
        Triple("Karwa Chauth special 🌙", "Karwa Chauth", "Mehendi + facial combo, is hafte special slot open!"),
        Triple("Diwali Glow Offer 🪔", "Diwali", "Gold Radiance Facial + free Eyebrow Threading — 20% OFF!"),
        Triple("Shaadi Season Bridal 💍", "Wedding Season", "HD Party & Bridal Makeup combo — free Hair Spa trial!"),
    )
    var selectedFestivalIdx by remember { mutableIntStateOf(0) }
    var festivalSent by remember { mutableStateOf(false) }

    val birthdayGuest = remember(customers) {
        customers.firstOrNull { it.birthdayMmDd.startsWith("12-") } ?: customers.firstOrNull()
    }
    var birthdaySent by remember { mutableStateOf(false) }

    var selectedStars by remember { mutableIntStateOf(5) }
    var reviewLinkSent by remember { mutableStateOf(false) }

    val festivalAndBirthdayPane: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
        ) {
            // Card 1: Festival Offer Card (exact video styling)
            item {
                val (festTitle, festTag, festSubtitle) = festivals[selectedFestivalIdx]
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ChampagneContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Celebration, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("FESTIVAL OFFER", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                Text(festTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(festSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Karwa Chauth", "Diwali", "Shaadi").forEachIndexed { i, label ->
                                QuickReplyChip(
                                    label = label,
                                    selected = selectedFestivalIdx == i,
                                    selectedBg = ChampagneGold,
                                    selectedFg = Color.White,
                                    onClick = {
                                        selectedFestivalIdx = i
                                        festivalSent = false
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Button(
                            onClick = {
                                festivalSent = true
                                onLaunchFestivalOffer(
                                    festTitle,
                                    festTag,
                                    "Combo Offer",
                                    "Namaste! $festTitle at ${parlour.parlourName}: $festSubtitle Reply BOOK to reserve your slot!",
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pillar4_send_festival_offer"),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (festivalSent) "Festival Offer Queued ✓" else "Send Festival Offer to All Guests")
                        }
                    }
                }
            }

            // Card 2: Birthday Wish Card
            item {
                val guestName = birthdayGuest?.name?.substringBefore(" ") ?: "Neha"
                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BlushContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Cake, contentDescription = null, tint = BlushPink, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BIRTHDAY WISH", style = MaterialTheme.typography.labelSmall, color = BlushPink, fontWeight = FontWeight.Bold)
                                Text("Happy Birthday $guestName! 🎉", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (hinglishMode) "Aaj ke liye special: ₹150 off" else "Special birthday gift today: ₹150 OFF",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (birthdaySent) {
                                StatusPill("Sent ✓", StatusEmeraldBg, StatusEmerald)
                            }
                        }

                        Button(
                            onClick = {
                                birthdaySent = true
                                birthdayGuest?.let { cust ->
                                    val msg = if (hinglishMode) {
                                        "Happy Birthday $guestName! 🎉 Aaj ke liye special: ₹150 off at ${parlour.parlourName}. Code: BDAY150"
                                    } else {
                                        "Happy Birthday $guestName! 🎉 Enjoy ₹150 OFF any service today at ${parlour.parlourName}. Code: BDAY150"
                                    }
                                    onSendBirthdayWish(cust, msg)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BlushPink),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pillar4_send_birthday_wish"),
                        ) {
                            Icon(Icons.Default.Cake, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (birthdaySent) "Birthday Wish Sent ✓" else "Send ₹150 Off Birthday Wish")
                        }
                    }
                }
            }
        }
    }

    val reviewRequestPane: @Composable (Modifier) -> Unit = { mod ->
        LazyColumn(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
        ) {
            item {
                val reviewGuest = customers.firstOrNull()
                val guestName = reviewGuest?.name ?: "Neha Sharma"
                val guestPhone = reviewGuest?.phone ?: "+91 98200 11223"

                GlowCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("REVIEW REQUEST", style = MaterialTheme.typography.labelSmall, color = StatusEmerald, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (hinglishMode) "Aaj ka experience kaisa raha?" else "How was your visit today?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (selectedStars >= 4) {
                                StatusPill("Google review link ✓", StatusEmeraldBg, StatusEmerald)
                            } else {
                                StatusPill("Private Manager Alert", StatusAmberBg, StatusAmber)
                            }
                        }

                        // Interactive 5-Star Selector (matching big golden stars in video)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            (1..5).forEach { star ->
                                val filled = star <= selectedStars
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (filled) ChampagneContainer else WarmSand,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clickable {
                                            selectedStars = star
                                            reviewLinkSent = false
                                        }
                                        .testTag("pillar4_star_$star"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "$star star",
                                            tint = if (filled) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmSand.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (selectedStars >= 4) {
                                    "4–5★ rating automatically replies with your Google Maps review link (${parlour.googleReviewLink.ifBlank { "g.page/r/glow-parlour/review" }}) to grow local rankings!"
                                } else {
                                    "1–3★ rating holds back the public Google link and alerts the salon owner privately to recover the guest."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }

                        Button(
                            onClick = {
                                reviewLinkSent = true
                                onSendStarReview(guestName, guestPhone, "Gold Radiance Facial", selectedStars)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pillar4_send_review_trigger"),
                        ) {
                            Text(
                                text = if (reviewLinkSent) {
                                    if (selectedStars >= 4) "Google Review Link Sent ✓" else "Private Follow-Up Logged ✓"
                                } else {
                                    if (selectedStars >= 4) "Send Google Review Link to $guestName" else "Log Private Manager Follow-Up"
                                },
                            )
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
            festivalAndBirthdayPane(Modifier.weight(0.52f).fillMaxHeight())
            reviewRequestPane(Modifier.weight(0.48f).fillMaxHeight())
        }
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(0.58f)) { festivalAndBirthdayPane(Modifier.fillMaxSize()) }
            Box(modifier = Modifier.weight(0.42f)) { reviewRequestPane(Modifier.fillMaxSize()) }
        }
    }
}
