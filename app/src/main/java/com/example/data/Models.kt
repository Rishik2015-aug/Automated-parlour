package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class LoyaltyTier(val label: String) {
    NEW("New"),
    REGULAR("Regular"),
    VIP("VIP"),
    INACTIVE("Inactive"),
    ;

    companion object {
        fun fromRaw(raw: String): LoyaltyTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NEW
    }
}

enum class AppointmentStatus(val label: String) {
    CONFIRMED("Confirmed"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    WAITLIST("Waitlist"),
    ;

    companion object {
        fun fromRaw(raw: String): AppointmentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class BookingSource(val label: String) {
    AI_CHAT("AI Receptionist"),
    MISSED_CALL("Missed Call"),
    MANUAL("Manual"),
    WHATSAPP("WhatsApp"),
    ;

    companion object {
        fun fromRaw(raw: String): BookingSource =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MANUAL
    }
}

enum class MissedCallStatus(val label: String) {
    NEW("New"),
    FOLLOWUP_SENT("Follow-Up Sent"),
    REPLIED("Replied"),
    BOOKED("Booked"),
    CLOSED("Closed"),
    ;

    companion object {
        fun fromRaw(raw: String): MissedCallStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NEW
    }
}

enum class CampaignType(val label: String) {
    BIRTHDAY("Birthday"),
    FESTIVAL("Festival"),
    WINBACK("Win-Back"),
    CUSTOM("Custom"),
    ;

    companion object {
        fun fromRaw(raw: String): CampaignType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CUSTOM
    }
}

enum class CampaignStatus(val label: String) {
    DRAFT("Draft"),
    SCHEDULED("Scheduled"),
    SENT("Sent"),
    ;

    companion object {
        fun fromRaw(raw: String): CampaignStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DRAFT
    }
}

enum class FollowUpStatus(val label: String) {
    NONE("No Action"),
    NEEDS_FOLLOWUP("Needs Follow-Up"),
    RESOLVED("Resolved"),
    ;

    companion object {
        fun fromRaw(raw: String): FollowUpStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class IntegrationMode(val label: String) {
    SANDBOX("Sandbox / Demo"),
    LIVE("Live Connected"),
    ;

    companion object {
        fun fromRaw(raw: String): IntegrationMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SANDBOX
    }
}

@Keep
@IgnoreExtraProperties
data class ParlourProfile(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val parlourName: String = "",
    val ownerName: String = "",
    val ownerEmail: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "Mumbai",
    val latitude: Double = 19.0607,
    val longitude: Double = 72.8362,
    val operatingHours: String = "10:00 AM - 8:30 PM",
    val logoUri: String = "",
    val googleReviewLink: String = "",
    val whatsappBusinessNumber: String = "",
    val whatsappWebhookUrl: String = "https://api.glowdesk.in/webhooks/whatsapp",
    val whatsappMode: String = "SANDBOX",
    val telephonyProvider: String = "Exotel India",
    val telephonyMode: String = "SANDBOX",
    val reminder24hEnabled: Boolean = true,
    val reminder2hEnabled: Boolean = true,
    val subscriptionPlan: String = "PRO",
    val paymentStatus: String = "TRIAL",
    val accountStatus: String = "ACTIVE",
    val onboardingComplete: Boolean = false,
    val automationRunsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SalonService(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "Facial & Skincare",
    val priceInr: Long = 0L,
    val durationMins: Long = 45L,
    val description: String = "",
    val available: Boolean = true,
    val bookingCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StaffMember(
    @DocumentId val id: String = "",
    val name: String = "",
    val role: String = "Beautician",
    val specialization: String = "",
    val phone: String = "",
    val workingHours: String = "10:00 AM - 7:30 PM",
    val avatarColorHex: String = "#C96A80",
    val active: Boolean = true,
    val appointmentsCompleted: Long = 0L,
    val rating: Double = 4.8,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Customer(
    @DocumentId val id: String = "",
    val name: String = "",
    val phone: String = "",
    val birthdayMmDd: String = "",
    val notes: String = "",
    val preferredStaffName: String = "",
    val loyaltyTier: String = "NEW",
    val totalVisits: Long = 0L,
    val totalSpentInr: Long = 0L,
    val lastVisitDaysAgo: Long = 0L,
    val lastVisitLabel: String = "Today",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val servicePriceInr: Long = 0L,
    val staffId: String = "",
    val staffName: String = "",
    val dateIso: String = "",
    val timeSlot: String = "",
    val status: String = "CONFIRMED",
    val source: String = "MANUAL",
    val reminder24hSent: Boolean = false,
    val reminder2hSent: Boolean = false,
    val reviewRequested: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MissedCallLog(
    @DocumentId val id: String = "",
    val callerPhone: String = "",
    val callerName: String = "",
    val knownCustomer: Boolean = false,
    val callTimeLabel: String = "",
    val whatsappFollowUpSent: Boolean = false,
    val followUpMessage: String = "",
    val customerReplied: Boolean = false,
    val conversionStatus: String = "NEW",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AutomationRule(
    @DocumentId val id: String = "",
    val ruleKey: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    val enabled: Boolean = true,
    val triggerCondition: String = "",
    val messageTemplate: String = "",
    val totalSent: Long = 0L,
    val successCount: Long = 0L,
    val failureCount: Long = 0L,
    val lastRunLabel: String = "",
    val mode: String = "SANDBOX",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MarketingCampaign(
    @DocumentId val id: String = "",
    val title: String = "",
    val campaignType: String = "FESTIVAL",
    val festivalTag: String = "",
    val targetSegment: String = "All Customers",
    val discountOffer: String = "",
    val messageBody: String = "",
    val scheduledDateLabel: String = "",
    val status: String = "DRAFT",
    val recipientsCount: Long = 0L,
    val responsesCount: Long = 0L,
    val conversionsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomerReview(
    @DocumentId val id: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val serviceName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val followUpStatus: String = "NONE",
    val aiReplyDraft: String = "",
    val googleReviewSent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WhatsAppMessage(
    @DocumentId val id: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val direction: String = "OUTBOUND_AI",
    val body: String = "",
    val deliveryStatus: String = "SANDBOX_QUEUED",
    val humanHandover: Boolean = false,
    val timestampLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class AiChatBubble(
    val id: String,
    val isFromCustomer: Boolean,
    val text: String,
    val timestamp: String,
    val isHumanAgent: Boolean = false,
    val isStreaming: Boolean = false,
)

data class ExtractedBookingDraft(
    val customerName: String,
    val serviceName: String,
    val staffName: String,
    val dateIso: String,
    val timeSlot: String,
    val notes: String,
)
