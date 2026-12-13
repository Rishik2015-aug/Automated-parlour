package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatBubble
import com.example.data.Appointment
import com.example.data.AutomationRule
import com.example.data.Customer
import com.example.data.CustomerReview
import com.example.data.DemoSeedData
import com.example.data.ExtractedBookingDraft
import com.example.data.GeminiReceptionistService
import com.example.data.GlowDeskRepository
import com.example.data.MarketingCampaign
import com.example.data.MissedCallLog
import com.example.data.ParlourProfile
import com.example.data.SalonService
import com.example.data.StaffMember
import com.example.data.UiState
import com.example.data.WhatsAppMessage
import com.example.util.WhatsAppLaunchRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "GlowDeskVM"
private const val STOP_TIMEOUT_MS = 5_000L
private const val ADMIN_EMAIL = "animpritam@gmail.com"

class GlowDeskViewModel(
    private val repository: GlowDeskRepository,
    private val aiService: GeminiReceptionistService,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserEmailVerified: Boolean,
) : ViewModel() {

    val isPlatformAdmin: Boolean =
        currentUserEmail.equals(ADMIN_EMAIL, ignoreCase = true) && currentUserEmailVerified

    private fun <T> Flow<T>.toUiStateFlow(errorFallback: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, errorFallback, root)
                emit(UiState.Error(root.message ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    private fun <T> Flow<List<T>>.toListFlow(label: String): StateFlow<List<T>> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing $label", firestoreError ?: error)
            emit(emptyList())
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList(),
        )

    val parlourState: StateFlow<UiState<ParlourProfile?>> =
        repository.observeParlourProfile(currentUserId).toUiStateFlow("Failed to load parlour profile")

    val services: StateFlow<List<SalonService>> =
        repository.observeServices(currentUserId).toListFlow("services")

    val staff: StateFlow<List<StaffMember>> =
        repository.observeStaff(currentUserId).toListFlow("staff")

    val customers: StateFlow<List<Customer>> =
        repository.observeCustomers(currentUserId).toListFlow("customers")

    val appointments: StateFlow<List<Appointment>> =
        repository.observeAppointments(currentUserId).toListFlow("appointments")

    val missedCalls: StateFlow<List<MissedCallLog>> =
        repository.observeMissedCalls(currentUserId).toListFlow("missedCalls")

    val automations: StateFlow<List<AutomationRule>> =
        repository.observeAutomations(currentUserId).toListFlow("automations")

    val campaigns: StateFlow<List<MarketingCampaign>> =
        repository.observeCampaigns(currentUserId).toListFlow("campaigns")

    val reviews: StateFlow<List<CustomerReview>> =
        repository.observeReviews(currentUserId).toListFlow("reviews")

    val messages: StateFlow<List<WhatsAppMessage>> =
        repository.observeMessages(currentUserId).toListFlow("messages")

    val adminParlours: StateFlow<List<ParlourProfile>> =
        if (isPlatformAdmin) {
            repository.observeAllParloursForAdmin().toListFlow("adminParlours")
        } else {
            flowOf(emptyList<ParlourProfile>()).stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList(),
            )
        }

    // Transient UI feedback
    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // Real Android WhatsApp / WhatsApp Business launch events
    private val _whatsappLaunchEvents = MutableSharedFlow<WhatsAppLaunchRequest>(extraBufferCapacity = 4)
    val whatsappLaunchEvents: SharedFlow<WhatsAppLaunchRequest> = _whatsappLaunchEvents.asSharedFlow()

    fun launchWhatsAppDirect(customerName: String, phone: String, message: String, forceLaunch: Boolean = true) {
        if (message.isBlank()) return
        _whatsappLaunchEvents.tryEmit(
            WhatsAppLaunchRequest(
                customerName = customerName,
                phone = phone,
                message = message,
                forceLaunch = forceLaunch,
            ),
        )
    }

    fun showStatusMessage(message: String) {
        _statusBanner.value = message
    }

    private val _isSubmittingOnboarding = MutableStateFlow(false)
    val isSubmittingOnboarding: StateFlow<Boolean> = _isSubmittingOnboarding.asStateFlow()

    private val _onboardingError = MutableStateFlow<String?>(null)
    val onboardingError: StateFlow<String?> = _onboardingError.asStateFlow()

    // AI Receptionist Multi-Turn Chat State
    private val _chatMessages = MutableStateFlow(
        listOf(
            AiChatBubble(
                id = "welcome_1",
                isFromCustomer = false,
                text = "Namaste! Welcome to our 24/7 AI Salon Receptionist. Try messaging like a customer — for example: \"Hi, I want a Gold facial today\" — and I'll check live prices, beauticians, and open slots!",
                timestamp = currentTimeLabel(),
            ),
        ),
    )
    val chatMessages: StateFlow<List<AiChatBubble>> = _chatMessages.asStateFlow()

    private val _isAiStreaming = MutableStateFlow(false)
    val isAiStreaming: StateFlow<Boolean> = _isAiStreaming.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _humanHandoverActive = MutableStateFlow(false)
    val humanHandoverActive: StateFlow<Boolean> = _humanHandoverActive.asStateFlow()

    private val _extractedDraft = MutableStateFlow<ExtractedBookingDraft?>(null)
    val extractedDraft: StateFlow<ExtractedBookingDraft?> = _extractedDraft.asStateFlow()

    private val _isExtractingBooking = MutableStateFlow(false)
    val isExtractingBooking: StateFlow<Boolean> = _isExtractingBooking.asStateFlow()

    private val _isGeneratingCopy = MutableStateFlow(false)
    val isGeneratingCopy: StateFlow<Boolean> = _isGeneratingCopy.asStateFlow()

    private val _generatedCopyText = MutableStateFlow<String?>(null)
    val generatedCopyText: StateFlow<String?> = _generatedCopyText.asStateFlow()

    private val _hinglishMode = MutableStateFlow(true)
    val hinglishMode: StateFlow<Boolean> = _hinglishMode.asStateFlow()

    fun toggleHinglishMode() {
        _hinglishMode.value = !_hinglishMode.value
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun dismissAiError() {
        _aiError.value = null
    }

    fun clearExtractedDraft() {
        _extractedDraft.value = null
    }

    fun clearGeneratedCopy() {
        _generatedCopyText.value = null
    }

    fun toggleHumanHandover() {
        _humanHandoverActive.value = !_humanHandoverActive.value
        val msg = if (_humanHandoverActive.value) {
            "Human Handover ON — replies now send as Salon Owner"
        } else {
            "AI Receptionist resumed automatic responses"
        }
        _statusBanner.value = msg
    }

    fun resetAiChat() {
        val parlourName = currentParlourName()
        _chatMessages.value = listOf(
            AiChatBubble(
                id = "welcome_${UUID.randomUUID()}",
                isFromCustomer = false,
                text = "Namaste! Welcome to $parlourName. How can I help you glow today? Ask about facials, bridal makeup, hair spa prices, or today's open slots.",
                timestamp = currentTimeLabel(),
            ),
        )
        _aiError.value = null
        _extractedDraft.value = null
    }

    private fun currentParlour(): ParlourProfile? =
        (parlourState.value as? UiState.Success)?.data

    private fun currentParlourName(): String =
        currentParlour()?.parlourName?.ifBlank { "Glow Beauty Parlour" } ?: "Glow Beauty Parlour"

    private fun currentTimeLabel(): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    // --- Onboarding ---

    fun completeOnboarding(
        parlourName: String,
        ownerName: String,
        phone: String,
        address: String,
        city: String,
        operatingHours: String,
        logoUri: String,
        whatsappNumber: String,
        webhookUrl: String,
        telephonyProvider: String,
        reminder24h: Boolean,
        reminder2h: Boolean,
        seedDemoData: Boolean,
    ) {
        viewModelScope.launch {
            _isSubmittingOnboarding.value = true
            _onboardingError.value = null
            val coords = cityCoordinates(city)
            val result = repository.completeOnboardingAndSeed(
                parlourName = parlourName,
                ownerName = ownerName,
                ownerEmail = currentUserEmail,
                phone = phone,
                address = address,
                city = city,
                latitude = coords.first,
                longitude = coords.second,
                operatingHours = operatingHours,
                logoUri = logoUri,
                whatsappBusinessNumber = whatsappNumber,
                whatsappWebhookUrl = webhookUrl,
                telephonyProvider = telephonyProvider,
                reminder24hEnabled = reminder24h,
                reminder2hEnabled = reminder2h,
                seedDemoData = seedDemoData,
            )
            _isSubmittingOnboarding.value = false
            result.onFailure { err ->
                _onboardingError.value = err.localizedMessage ?: "Could not save parlour setup."
            }
        }
    }

    private fun cityCoordinates(city: String): Pair<Double, Double> = when {
        city.contains("delhi", true) -> 28.6139 to 77.2090
        city.contains("bengaluru", true) || city.contains("bangalore", true) -> 12.9716 to 77.5946
        city.contains("hyderabad", true) -> 17.3850 to 78.4867
        city.contains("pune", true) -> 18.5204 to 73.8567
        city.contains("kolkata", true) -> 22.5726 to 88.3639
        city.contains("chennai", true) -> 13.0827 to 80.2707
        city.contains("jaipur", true) -> 26.9124 to 75.7873
        city.contains("ahmedabad", true) -> 23.0225 to 72.5714
        else -> 19.0607 to 72.8362 // Bandra West, Mumbai default
    }

    // --- AI Receptionist Streaming Chat ---

    fun sendChatMessage(inputText: String) {
        val trimmed = inputText.trim()
        if (trimmed.isBlank() || _isAiStreaming.value) return
        _aiError.value = null

        val now = currentTimeLabel()
        if (_humanHandoverActive.value) {
            val ownerBubble = AiChatBubble(
                id = UUID.randomUUID().toString(),
                isFromCustomer = false,
                text = trimmed,
                timestamp = now,
                isHumanAgent = true,
            )
            _chatMessages.value = _chatMessages.value + ownerBubble
            viewModelScope.launch {
                repository.logWhatsAppMessage(
                    customerName = "Active Chat Guest",
                    customerPhone = "+91 98200 11223",
                    direction = "OUTBOUND_HUMAN",
                    body = trimmed,
                    deliveryStatus = "SANDBOX_QUEUED",
                    humanHandover = true,
                    timestampLabel = "Today, $now",
                )
            }
            return
        }

        val historySnapshot = _chatMessages.value
        val userBubble = AiChatBubble(
            id = UUID.randomUUID().toString(),
            isFromCustomer = true,
            text = trimmed,
            timestamp = now,
        )
        val streamingId = UUID.randomUUID().toString()
        val placeholderAi = AiChatBubble(
            id = streamingId,
            isFromCustomer = false,
            text = "",
            timestamp = now,
            isStreaming = true,
        )
        _chatMessages.value = historySnapshot + userBubble + placeholderAi
        _isAiStreaming.value = true

        viewModelScope.launch {
            repository.logWhatsAppMessage(
                customerName = "WhatsApp Guest",
                customerPhone = "+91 98200 11223",
                direction = "INBOUND",
                body = trimmed,
                deliveryStatus = "READ",
                humanHandover = false,
                timestampLabel = "Today, $now",
            )
            try {
                val systemPrompt = aiService.buildReceptionistSystemInstruction(
                    parlour = currentParlour(),
                    services = services.value,
                    staff = staff.value,
                    appointments = appointments.value,
                )
                val finalReply = aiService.streamReceptionistReply(
                    history = historySnapshot,
                    userMessage = trimmed,
                    systemInstruction = systemPrompt,
                    onDelta = { partial ->
                        _chatMessages.value = _chatMessages.value.map { b ->
                            if (b.id == streamingId) b.copy(text = partial, isStreaming = true) else b
                        }
                    },
                )
                if (finalReply.isBlank()) {
                    _chatMessages.value = _chatMessages.value.filterNot { it.id == streamingId }
                    _aiError.value = "AI Receptionist returned an empty response. Please retry."
                } else {
                    _chatMessages.value = _chatMessages.value.map { b ->
                        if (b.id == streamingId) b.copy(text = finalReply, isStreaming = false) else b
                    }
                    repository.logWhatsAppMessage(
                        customerName = "WhatsApp Guest",
                        customerPhone = "+91 98200 11223",
                        direction = "OUTBOUND_AI",
                        body = finalReply,
                        deliveryStatus = "SANDBOX_QUEUED",
                        humanHandover = false,
                        timestampLabel = "Today, ${currentTimeLabel()}",
                    )
                    bumpAutomationStat("auto_2_ai_whatsapp")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Receptionist timed out", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == streamingId }
                _aiError.value = "AI Receptionist timed out. Please tap send again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Receptionist error", e)
                _chatMessages.value = _chatMessages.value.filterNot { it.id == streamingId }
                _aiError.value = e.localizedMessage ?: "AI Receptionist failed to respond."
            } finally {
                _isAiStreaming.value = false
            }
        }
    }

    fun extractBookingFromChat() {
        val currentMsgs = _chatMessages.value
        if (currentMsgs.size < 2 || _isExtractingBooking.value) return
        viewModelScope.launch {
            _isExtractingBooking.value = true
            _aiError.value = null
            try {
                val draft = aiService.extractBookingFromConversation(
                    bubbles = currentMsgs,
                    services = services.value,
                    staff = staff.value,
                )
                _extractedDraft.value = draft
            } catch (e: TimeoutCancellationException) {
                _aiError.value = "Booking extraction timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Extraction failed", e)
                _aiError.value = e.localizedMessage ?: "Could not extract booking details."
            } finally {
                _isExtractingBooking.value = false
            }
        }
    }

    // --- Bookings & Double-Booking Guard ---

    fun hasSlotConflict(dateIso: String, timeSlot: String, staffName: String, ignoreId: String = ""): Boolean =
        appointments.value.any { apt ->
            apt.id != ignoreId &&
                apt.dateIso.equals(dateIso, ignoreCase = true) &&
                apt.timeSlot.equals(timeSlot, ignoreCase = true) &&
                apt.staffName.equals(staffName, ignoreCase = true) &&
                apt.status in listOf("CONFIRMED", "PENDING")
        }

    fun bookAppointment(
        customerName: String,
        customerPhone: String,
        service: SalonService,
        staffMember: StaffMember,
        dateIso: String,
        timeSlot: String,
        source: String,
        notes: String,
        allowWaitlistOnConflict: Boolean = true,
    ) {
        viewModelScope.launch {
            val conflict = hasSlotConflict(dateIso, timeSlot, staffMember.name)
            if (conflict && !allowWaitlistOnConflict) {
                _statusBanner.value = "Slot $timeSlot with ${staffMember.name} is already booked! Pick another slot."
                return@launch
            }
            val finalStatus = if (conflict) "WAITLIST" else "CONFIRMED"
            val existingCust = customers.value.firstOrNull {
                it.name.equals(customerName.trim(), ignoreCase = true) ||
                    (customerPhone.isNotBlank() && it.phone == customerPhone.trim())
            }
            val custId = existingCust?.id ?: ""
            val res = repository.createAppointment(
                customerId = custId,
                customerName = customerName,
                customerPhone = customerPhone.ifBlank { existingCust?.phone ?: "+91 98200 00000" },
                serviceId = service.id,
                serviceName = service.name,
                servicePriceInr = service.priceInr,
                staffId = staffMember.id,
                staffName = staffMember.name,
                dateIso = dateIso,
                timeSlot = timeSlot,
                status = finalStatus,
                source = source,
                notes = notes,
            )
            res.onSuccess {
                _extractedDraft.value = null
                val confirmMsg = if (finalStatus == "WAITLIST") {
                    "Slot busy — $customerName added to Waitlist for $timeSlot with ${staffMember.name}."
                } else {
                    "Confirmed ${service.name} for $customerName at $timeSlot with ${staffMember.name}!"
                }
                _statusBanner.value = confirmMsg
                repository.logWhatsAppMessage(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    direction = "OUTBOUND_AI",
                    body = confirmMsg,
                    deliveryStatus = "SANDBOX_QUEUED",
                    timestampLabel = "Today, ${currentTimeLabel()}",
                )
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save booking."
            }
        }
    }

    fun updateAppointmentStatus(appointment: Appointment, newStatus: String) {
        viewModelScope.launch {
            val updates = mutableMapOf<String, Any>("status" to newStatus)
            if (newStatus == "COMPLETED") {
                updates["reviewRequested"] = true
            }
            val res = repository.updateAppointment(appointment.id, updates)
            res.onSuccess {
                when (newStatus) {
                    "CANCELLED" -> {
                        val waitlistCandidate = appointments.value.firstOrNull {
                            it.id != appointment.id &&
                                it.status == "WAITLIST" &&
                                it.dateIso == appointment.dateIso
                        }
                        if (waitlistCandidate != null) {
                            val alertText = "Good news ${waitlistCandidate.customerName}! ${appointment.timeSlot} just opened at ${currentParlourName()} for ${waitlistCandidate.serviceName}. Reply YES to confirm!"
                            repository.logWhatsAppMessage(
                                customerName = waitlistCandidate.customerName,
                                customerPhone = waitlistCandidate.customerPhone,
                                direction = "OUTBOUND_AI",
                                body = alertText,
                                deliveryStatus = "OPENED_WHATSAPP",
                                timestampLabel = "Today, ${currentTimeLabel()}",
                            )
                            bumpAutomationStat("auto_4_waitlist")
                            launchWhatsAppDirect(waitlistCandidate.customerName, waitlistCandidate.customerPhone, alertText, forceLaunch = false)
                            _statusBanner.value = "Slot cancelled — Opening WhatsApp for waitlisted guest ${waitlistCandidate.customerName}!"
                        } else {
                            _statusBanner.value = "Appointment cancelled and slot reopened."
                        }
                    }

                    "COMPLETED" -> {
                        val reviewLink = currentParlour()?.googleReviewLink?.ifBlank { "https://g.page/r/glow-parlour/review" } ?: ""
                        val reviewBody = "Thank you for visiting ${currentParlourName()}, ${appointment.customerName}! Share your feedback: $reviewLink"
                        repository.logWhatsAppMessage(
                            customerName = appointment.customerName,
                            customerPhone = appointment.customerPhone,
                            direction = "OUTBOUND_AI",
                            body = reviewBody,
                            deliveryStatus = "OPENED_WHATSAPP",
                            timestampLabel = "Today, ${currentTimeLabel()}",
                        )
                        bumpAutomationStat("auto_9_reviews")
                        launchWhatsAppDirect(appointment.customerName, appointment.customerPhone, reviewBody, forceLaunch = false)
                        _statusBanner.value = "Marked Completed — Opening WhatsApp review invite for ${appointment.customerName}."
                    }

                    "CONFIRMED" -> {
                        _statusBanner.value = "${appointment.customerName}'s ${appointment.timeSlot} slot is now Confirmed!"
                    }
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to update appointment."
            }
        }
    }

    fun rescheduleAppointment(appointment: Appointment, newDateIso: String, newSlot: String) {
        viewModelScope.launch {
            if (hasSlotConflict(newDateIso, newSlot, appointment.staffName, ignoreId = appointment.id)) {
                _statusBanner.value = "Cannot reschedule: $newSlot with ${appointment.staffName} is already taken."
                return@launch
            }
            val res = repository.updateAppointment(
                appointment.id,
                mapOf(
                    "dateIso" to newDateIso,
                    "timeSlot" to newSlot,
                    "status" to "CONFIRMED",
                ),
            )
            res.onSuccess {
                _statusBanner.value = "Rescheduled ${appointment.customerName} to $newDateIso at $newSlot."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Reschedule failed."
            }
        }
    }

    fun sendAppointmentReminder(appointment: Appointment, isTwoHour: Boolean) {
        viewModelScope.launch {
            val field = if (isTwoHour) "reminder2hSent" else "reminder24hSent"
            val label = if (isTwoHour) "2-hour" else "24-hour"
            val reminderBody = "Hi ${appointment.customerName}, $label reminder for your ${appointment.serviceName} at ${currentParlourName()} (${appointment.timeSlot}). Reply CONFIRM or RESCHEDULE!"
            val res = repository.updateAppointment(appointment.id, mapOf(field to true))
            res.onSuccess {
                repository.logWhatsAppMessage(
                    customerName = appointment.customerName,
                    customerPhone = appointment.customerPhone,
                    direction = "OUTBOUND_AI",
                    body = reminderBody,
                    deliveryStatus = "OPENED_WHATSAPP",
                    timestampLabel = "Today, ${currentTimeLabel()}",
                )
                bumpAutomationStat("auto_3_reminders")
                launchWhatsAppDirect(appointment.customerName, appointment.customerPhone, reminderBody, forceLaunch = true)
                _statusBanner.value = "Opening WhatsApp $label reminder for ${appointment.customerName}."
            }
        }
    }

    // --- Missed Calls ---

    fun simulateMissedCall(phone: String) {
        viewModelScope.launch {
            val cleanPhone = phone.trim().ifBlank { "+91 9820${(10000..99999).random()}" }
            val matchedCustomer = customers.value.firstOrNull {
                it.phone.replace(" ", "") == cleanPhone.replace(" ", "")
            }
            val missedAuto = automations.value.firstOrNull { it.ruleKey == "MISSED_CALL_BOOKING" }
            val autoEnabled = missedAuto?.enabled ?: true
            val pName = currentParlourName()
            val followUpBody = if (autoEnabled) {
                "Hello${matchedCustomer?.let { " ${it.name}" } ?: ""}! Sorry we missed your call. Welcome to $pName. Would you like to book an appointment? Reply here with your preferred time!"
            } else {
                ""
            }
            val res = repository.logMissedCall(
                callerPhone = cleanPhone,
                callerName = matchedCustomer?.name ?: "New Caller ($cleanPhone)",
                knownCustomer = matchedCustomer != null,
                callTimeLabel = "Today, ${currentTimeLabel()}",
                whatsappFollowUpSent = autoEnabled,
                followUpMessage = followUpBody,
            )
            res.onSuccess {
                if (autoEnabled) {
                    repository.logWhatsAppMessage(
                        customerName = matchedCustomer?.name ?: cleanPhone,
                        customerPhone = cleanPhone,
                        direction = "OUTBOUND_AI",
                        body = followUpBody,
                        deliveryStatus = "OPENED_WHATSAPP",
                        timestampLabel = "Today, ${currentTimeLabel()}",
                    )
                    bumpAutomationStat("auto_1_missed_call")
                    launchWhatsAppDirect(matchedCustomer?.name ?: cleanPhone, cleanPhone, followUpBody, forceLaunch = false)
                    _statusBanner.value = "Missed call logged — Opening WhatsApp booking message!"
                } else {
                    _statusBanner.value = "Missed call logged (Auto follow-up is paused)."
                }
            }
        }
    }

    fun triggerMissedCallFollowUp(call: MissedCallLog) {
        viewModelScope.launch {
            val msg = "Hello ${call.callerName}! Sorry we missed your call at ${currentParlourName()}. Would you like to book an appointment? Reply here and we'll confirm your slot!"
            repository.updateMissedCall(
                call.id,
                mapOf(
                    "whatsappFollowUpSent" to true,
                    "followUpMessage" to msg,
                    "conversionStatus" to "FOLLOWUP_SENT",
                ),
            ).onSuccess {
                repository.logWhatsAppMessage(
                    customerName = call.callerName,
                    customerPhone = call.callerPhone,
                    direction = "OUTBOUND_AI",
                    body = msg,
                    deliveryStatus = "OPENED_WHATSAPP",
                    timestampLabel = "Today, ${currentTimeLabel()}",
                )
                bumpAutomationStat("auto_1_missed_call")
                launchWhatsAppDirect(call.callerName, call.callerPhone, msg, forceLaunch = true)
                _statusBanner.value = "Opening WhatsApp follow-up for ${call.callerName}."
            }
        }
    }

    fun markMissedCallStatus(call: MissedCallLog, status: String) {
        viewModelScope.launch {
            val replied = status in listOf("REPLIED", "BOOKED")
            repository.updateMissedCall(
                call.id,
                mapOf(
                    "customerReplied" to replied,
                    "conversionStatus" to status,
                ),
            ).onSuccess {
                if (status == "BOOKED") {
                    val srv = services.value.firstOrNull()
                    val stf = staff.value.firstOrNull()
                    if (srv != null && stf != null) {
                        bookAppointment(
                            customerName = call.callerName,
                            customerPhone = call.callerPhone,
                            service = srv,
                            staffMember = stf,
                            dateIso = DemoSeedData.TODAY_ISO,
                            timeSlot = "4:00 PM",
                            source = "MISSED_CALL",
                            notes = "Converted from missed call ${call.callerPhone}",
                        )
                    }
                } else {
                    _statusBanner.value = "Updated missed call status to $status."
                }
            }
        }
    }

    // --- Automations ---

    fun toggleAutomation(rule: AutomationRule, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAutomationRule(
                rule.id,
                mapOf("enabled" to enabled, "lastRunLabel" to if (enabled) "Enabled just now" else "Paused"),
            ).onSuccess {
                _statusBanner.value = "${rule.title} ${if (enabled) "activated" else "paused"}."
            }
        }
    }

    fun saveAutomationTemplate(rule: AutomationRule, triggerCondition: String, messageTemplate: String) {
        viewModelScope.launch {
            repository.updateAutomationRule(
                rule.id,
                mapOf(
                    "triggerCondition" to triggerCondition.trim().take(160),
                    "messageTemplate" to messageTemplate.trim().take(800),
                ),
            ).onSuccess {
                _statusBanner.value = "Saved template for ${rule.title}."
            }
        }
    }

    private fun bumpAutomationStat(ruleId: String) {
        val rule = automations.value.firstOrNull { it.id == ruleId } ?: return
        viewModelScope.launch {
            repository.updateAutomationRule(
                rule.id,
                mapOf(
                    "totalSent" to (rule.totalSent + 1L),
                    "successCount" to (rule.successCount + 1L),
                    "lastRunLabel" to "Just now",
                ),
            )
            val currentRuns = currentParlour()?.automationRunsCount ?: 0L
            repository.updateParlourSettings(mapOf("automationRunsCount" to (currentRuns + 1L)))
        }
    }

    // --- Customers & Retention ---

    fun addCustomer(
        name: String,
        phone: String,
        birthdayMmDd: String,
        preferredStaff: String,
        notes: String,
        tier: String,
    ) {
        viewModelScope.launch {
            repository.addCustomer(name, phone, birthdayMmDd, preferredStaff, notes, tier)
                .onSuccess { _statusBanner.value = "Added $name to Customer CRM." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to add customer." }
        }
    }

    fun updateCustomer(customerId: String, notes: String, tier: String) {
        viewModelScope.launch {
            repository.updateCustomerNotesAndTier(customerId, notes, tier)
                .onSuccess { _statusBanner.value = "Customer profile updated." }
        }
    }

    // --- Campaigns & AI Copywriter ---

    fun createAndLaunchCampaign(
        title: String,
        type: String,
        festivalTag: String,
        segment: String,
        discountOffer: String,
        messageBody: String,
        scheduleLabel: String,
        sendNow: Boolean,
    ) {
        viewModelScope.launch {
            val audienceCount = when {
                segment.contains("Inactive", true) -> customers.value.count { it.lastVisitDaysAgo >= 30 }.coerceAtLeast(1)
                segment.contains("VIP", true) -> customers.value.count { it.loyaltyTier == "VIP" }.coerceAtLeast(1)
                segment.contains("Birthday", true) -> customers.value.count { it.birthdayMmDd.startsWith("12-") }.coerceAtLeast(1)
                else -> customers.value.size.coerceAtLeast(1)
            }.toLong()

            repository.createCampaign(
                title = title,
                campaignType = type,
                festivalTag = festivalTag,
                targetSegment = segment,
                discountOffer = discountOffer,
                messageBody = messageBody,
                scheduledDateLabel = if (sendNow) "Sent via WhatsApp" else scheduleLabel.ifBlank { "Scheduled" },
                status = if (sendNow) "SENT" else "SCHEDULED",
                recipientsCount = audienceCount,
            ).onSuccess {
                if (sendNow) {
                    repository.logWhatsAppMessage(
                        customerName = "$segment ($audienceCount guests)",
                        customerPhone = "Campaign Broadcast",
                        direction = "OUTBOUND_AI",
                        body = messageBody,
                        deliveryStatus = "OPENED_WHATSAPP",
                        timestampLabel = "Today, ${currentTimeLabel()}",
                    )
                    bumpAutomationStat(
                        when (type) {
                            "BIRTHDAY" -> "auto_7_birthday"
                            "WINBACK" -> "auto_6_winback"
                            else -> "auto_8_festival"
                        },
                    )
                    launchWhatsAppDirect(segment, "", messageBody, forceLaunch = true)
                }
                _statusBanner.value = if (sendNow) {
                    "Opening WhatsApp to share offer with $audienceCount customers!"
                } else {
                    "Campaign '$title' scheduled!"
                }
            }
        }
    }

    fun generateAiCopy(promptContext: String, onResult: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            _isGeneratingCopy.value = true
            _aiError.value = null
            try {
                val prompt = """
                    You are a warm, refined Indian beauty parlour marketing & hospitality writer for "${currentParlourName()}".
                    Write a concise, ready-to-send WhatsApp message (max 3 short sentences, warm feminine luxury tone, include ₹ if a discount is mentioned, no hashtags, no markdown).
                    Task: $promptContext
                """.trimIndent()
                val result = aiService.generateSalonCopy(prompt)
                if (result.isNotBlank()) {
                    _generatedCopyText.value = result
                    onResult?.invoke(result)
                } else {
                    _aiError.value = "AI returned an empty draft."
                }
            } catch (e: TimeoutCancellationException) {
                _aiError.value = "AI draft timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Copy generation failed", e)
                _aiError.value = e.localizedMessage ?: "Failed to generate AI message."
            } finally {
                _isGeneratingCopy.value = false
            }
        }
    }

    // --- Reviews ---

    fun addReview(customerName: String, phone: String, serviceName: String, rating: Long, comment: String) {
        viewModelScope.launch {
            repository.addReview(customerName, phone, serviceName, rating, comment)
                .onSuccess { _statusBanner.value = "Feedback logged for $customerName." }
        }
    }

    fun draftAiReviewReply(review: CustomerReview) {
        generateAiCopy(
            promptContext = "Write a personal, empathetic reply from the owner of ${currentParlourName()} to ${review.customerName} who gave ${review.rating}/5 stars for ${review.serviceName} with comment: '${review.comment}'. If rating <= 3, apologize sincerely and offer a complimentary touch-up or priority call.",
            onResult = { reply ->
                viewModelScope.launch {
                    repository.updateReview(review.id, mapOf("aiReplyDraft" to reply.take(800)))
                    _statusBanner.value = "Gemini drafted a reply for ${review.customerName}!"
                }
            },
        )
    }

    fun resolveReviewFollowUp(review: CustomerReview) {
        viewModelScope.launch {
            repository.updateReview(
                review.id,
                mapOf("followUpStatus" to "RESOLVED", "googleReviewSent" to true),
            ).onSuccess {
                _statusBanner.value = "Marked ${review.customerName}'s feedback resolved."
            }
        }
    }

    // --- Services, Staff, Settings, Admin ---

    fun addService(name: String, category: String, priceInr: Long, durationMins: Long, desc: String) {
        viewModelScope.launch {
            repository.addService(name, category, priceInr, durationMins, desc)
                .onSuccess { _statusBanner.value = "Added service '$name' (₹$priceInr)." }
        }
    }

    fun toggleServiceAvailability(service: SalonService, available: Boolean) {
        viewModelScope.launch {
            repository.toggleServiceAvailability(service.id, available)
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            repository.deleteSubDoc("services", serviceId)
                .onSuccess { _statusBanner.value = "Service removed." }
        }
    }

    fun addStaff(name: String, role: String, specialization: String, phone: String, hours: String, colorHex: String) {
        viewModelScope.launch {
            repository.addStaff(name, role, specialization, phone, hours, colorHex)
                .onSuccess { _statusBanner.value = "Added $name to your team." }
        }
    }

    fun toggleStaffActive(member: StaffMember, active: Boolean) {
        viewModelScope.launch {
            repository.toggleStaffActive(member.id, active)
        }
    }

    fun updateParlourConfig(updates: Map<String, Any>, message: String = "Parlour settings saved.") {
        viewModelScope.launch {
            repository.updateParlourSettings(updates)
                .onSuccess { _statusBanner.value = message }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update settings." }
        }
    }

    fun updateParlourSubscriptionAdmin(
        targetParlourId: String,
        plan: String,
        paymentStatus: String,
        accountStatus: String,
    ) {
        viewModelScope.launch {
            repository.updateParlourAdminState(targetParlourId, plan, paymentStatus, accountStatus)
                .onSuccess { _statusBanner.value = "Updated tenant plan to $plan ($accountStatus)." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Admin update failed." }
        }
    }

    fun sendManualWhatsAppMessage(customerName: String, phone: String, body: String) {
        if (body.isBlank()) return
        viewModelScope.launch {
            repository.logWhatsAppMessage(
                customerName = customerName,
                customerPhone = phone,
                direction = "OUTBOUND_HUMAN",
                body = body,
                deliveryStatus = "OPENED_WHATSAPP",
                humanHandover = true,
                timestampLabel = "Today, ${currentTimeLabel()}",
            ).onSuccess {
                launchWhatsAppDirect(customerName, phone, body, forceLaunch = true)
                _statusBanner.value = "Opening WhatsApp chat with $customerName..."
            }
        }
    }

    // --- 4-Pillar Autopilot Quick Actions (Video Workflow Parity) ---

    fun bookMissedCallWithCombo(
        missedCall: MissedCallLog?,
        customerName: String,
        customerPhone: String,
        primaryServiceName: String,
        comboAdded: Boolean,
        dateIso: String,
        timeSlot: String,
    ) {
        viewModelScope.launch {
            val matchedService = services.value.firstOrNull {
                it.name.contains(primaryServiceName, ignoreCase = true)
            } ?: services.value.firstOrNull()
            val staffMember = staff.value.firstOrNull { it.active } ?: staff.value.firstOrNull()
            val basePrice = matchedService?.priceInr ?: when {
                primaryServiceName.contains("Facial", true) -> 1499L
                primaryServiceName.contains("Hair", true) -> 1299L
                else -> 249L
            }
            val finalName = if (comboAdded) "$primaryServiceName + Eyebrow Combo" else (matchedService?.name ?: primaryServiceName)
            val finalPrice = if (comboAdded) (basePrice + 100L) else basePrice // Eyebrow ₹150 - ₹50 combo discount = +₹100
            val existingCust = customers.value.firstOrNull {
                it.name.equals(customerName, ignoreCase = true) ||
                    (customerPhone.isNotBlank() && it.phone == customerPhone)
            }
            val res = repository.createAppointment(
                customerId = existingCust?.id ?: "",
                customerName = customerName,
                customerPhone = customerPhone.ifBlank { existingCust?.phone ?: "+91 98200 11223" },
                serviceId = matchedService?.id ?: "",
                serviceName = finalName,
                servicePriceInr = finalPrice,
                staffId = staffMember?.id ?: "",
                staffName = staffMember?.name ?: "Ananya Verma",
                dateIso = dateIso,
                timeSlot = timeSlot,
                status = "CONFIRMED",
                source = "MISSED_CALL",
                notes = if (comboAdded) "Auto-booked from missed call + ₹50 combo upsell accepted" else "Auto-booked from missed call",
            )
            res.onSuccess {
                if (missedCall != null) {
                    repository.updateMissedCall(
                        missedCall.id,
                        mapOf("customerReplied" to true, "conversionStatus" to "BOOKED", "whatsappFollowUpSent" to true),
                    )
                }
                val confirmText = if (_hinglishMode.value) {
                    if (comboAdded) {
                        "Booking confirmed ✓ $finalName - kal $timeSlot (Combo ₹50 off applied!)"
                    } else {
                        "Booking confirmed ✓ $finalName - kal $timeSlot"
                    }
                } else {
                    if (comboAdded) {
                        "Booking confirmed ✓ $finalName tomorrow at $timeSlot (₹50 combo discount applied)"
                    } else {
                        "Booking confirmed ✓ $finalName tomorrow at $timeSlot"
                    }
                }
                val resolvedPhone = customerPhone.ifBlank { existingCust?.phone ?: "+91 98200 11223" }
                repository.logWhatsAppMessage(
                    customerName = customerName,
                    customerPhone = resolvedPhone,
                    direction = "OUTBOUND_AI",
                    body = confirmText,
                    deliveryStatus = "OPENED_WHATSAPP",
                    timestampLabel = "Today, ${currentTimeLabel()}",
                )
                bumpAutomationStat("auto_1_missed_call")
                launchWhatsAppDirect(customerName, resolvedPhone, confirmText, forceLaunch = false)
                _statusBanner.value = if (comboAdded) {
                    "Ek booking, do service! Opening WhatsApp confirmation for $customerName."
                } else {
                    "$customerName confirmed — Opening WhatsApp confirmation!"
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not confirm missed-call booking."
            }
        }
    }

    fun promoteWaitlistIntoSlot(
        waitlistCustomerName: String,
        waitlistCustomerPhone: String,
        waitlistAppointmentId: String?,
        serviceName: String,
        servicePriceInr: Long,
        dateIso: String,
        timeSlot: String,
    ) {
        viewModelScope.launch {
            val staffMember = staff.value.firstOrNull { it.active } ?: staff.value.firstOrNull()
            val result = if (!waitlistAppointmentId.isNullOrBlank()) {
                repository.updateAppointment(
                    waitlistAppointmentId,
                    mapOf(
                        "dateIso" to dateIso,
                        "timeSlot" to timeSlot,
                        "status" to "CONFIRMED",
                        "notes" to "Auto-filled from waitlist in minutes",
                    ),
                )
            } else {
                repository.createAppointment(
                    customerId = "",
                    customerName = waitlistCustomerName,
                    customerPhone = waitlistCustomerPhone.ifBlank { "+91 98192 55410" },
                    serviceId = "",
                    serviceName = serviceName,
                    servicePriceInr = servicePriceInr.coerceAtLeast(800L),
                    staffId = staffMember?.id ?: "",
                    staffName = staffMember?.name ?: "Ananya Verma",
                    dateIso = dateIso,
                    timeSlot = timeSlot,
                    status = "CONFIRMED",
                    source = "WHATSAPP",
                    notes = "Auto-filled from waitlist in minutes",
                ).map { Unit }
            }
            result.onSuccess {
                val msg = if (_hinglishMode.value) {
                    "Slot bhar gaya ⚡ $waitlistCustomerName ji, aapka $timeSlot slot confirm ho gaya!"
                } else {
                    "Slot filled ⚡ $waitlistCustomerName is now confirmed for $timeSlot!"
                }
                val resolvedPhone = waitlistCustomerPhone.ifBlank { "+91 98192 55410" }
                repository.logWhatsAppMessage(
                    customerName = waitlistCustomerName,
                    customerPhone = resolvedPhone,
                    direction = "OUTBOUND_AI",
                    body = msg,
                    deliveryStatus = "OPENED_WHATSAPP",
                    timestampLabel = "Today, ${currentTimeLabel()}",
                )
                bumpAutomationStat("auto_4_waitlist")
                launchWhatsAppDirect(waitlistCustomerName, resolvedPhone, msg, forceLaunch = false)
                _statusBanner.value = msg
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to fill slot from waitlist."
            }
        }
    }

    fun bookRepeatOrWinBack(
        customer: Customer,
        serviceLabel: String,
        dayChoice: String,
        isWinBack: Boolean,
        discountInr: Long,
    ) {
        viewModelScope.launch {
            val matchedService = services.value.firstOrNull {
                it.name.contains(serviceLabel, ignoreCase = true)
            } ?: services.value.firstOrNull()
            val staffMember = staff.value.firstOrNull { it.name.equals(customer.preferredStaffName, true) }
                ?: staff.value.firstOrNull()
            val dateIso = if (dayChoice.equals("Aaj", true) || dayChoice.equals("Today", true)) {
                DemoSeedData.TODAY_ISO
            } else {
                DemoSeedData.TOMORROW_ISO
            }
            val price = ((matchedService?.priceInr ?: 800L) - discountInr).coerceAtLeast(100L)
            val res = repository.createAppointment(
                customerId = customer.id,
                customerName = customer.name,
                customerPhone = customer.phone,
                serviceId = matchedService?.id ?: "",
                serviceName = serviceLabel,
                servicePriceInr = price,
                staffId = staffMember?.id ?: "",
                staffName = staffMember?.name ?: "Ananya Verma",
                dateIso = dateIso,
                timeSlot = if (isWinBack) "4:00 PM" else "5:30 PM",
                status = "CONFIRMED",
                source = "WHATSAPP",
                notes = if (isWinBack) "Win-back comeback booking (₹$discountInr off)" else "Repeat cycle ($dayChoice) auto-booking",
            )
            res.onSuccess {
                val msg = if (isWinBack) {
                    if (_hinglishMode.value) {
                        "${customer.name}, aapko miss kiya! 💗 ₹$discountInr off ke saath aapki booking confirm ho gayi ($dayChoice)."
                    } else {
                        "Welcome back ${customer.name}! 💗 Your comeback slot ($dayChoice) with ₹$discountInr off is confirmed."
                    }
                } else {
                    if (_hinglishMode.value) {
                        "Hi ${customer.name} 🌸 Aapki $serviceLabel $dayChoice ke liye book ho gayi hai!"
                    } else {
                        "Hi ${customer.name} 🌸 Your repeat $serviceLabel is booked for $dayChoice!"
                    }
                }
                repository.logWhatsAppMessage(
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    direction = "OUTBOUND_AI",
                    body = msg,
                    deliveryStatus = "OPENED_WHATSAPP",
                    timestampLabel = "Today, ${currentTimeLabel()}",
                )
                bumpAutomationStat(if (isWinBack) "auto_6_winback" else "auto_5_followup")
                launchWhatsAppDirect(customer.name, customer.phone, msg, forceLaunch = false)
                _statusBanner.value = if (isWinBack) {
                    "Wapas aa gayi 💗 Opening WhatsApp for ${customer.name}!"
                } else {
                    "Booked ✓ Opening WhatsApp confirmation for ${customer.name}!"
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save booking."
            }
        }
    }

    fun sendQuickStarReviewLink(customerName: String, phone: String, serviceName: String, stars: Int) {
        viewModelScope.launch {
            val reviewLink = currentParlour()?.googleReviewLink?.ifBlank { "https://g.page/r/glow-parlour/review" }
                ?: "https://g.page/r/glow-parlour/review"
            repository.addReview(
                customerName = customerName,
                customerPhone = phone,
                serviceName = serviceName,
                rating = stars.toLong(),
                comment = if (stars >= 4) "Loved the service! Shared Google review link." else "Needs quick manager follow-up.",
            )
            val body = if (stars >= 4) {
                if (_hinglishMode.value) {
                    "Thank you $customerName ji for $stars★! 💛 Please share a quick Google review: $reviewLink"
                } else {
                    "Thank you $customerName for rating us $stars★! 💛 Share a quick Google review: $reviewLink"
                }
            } else {
                "Sorry $customerName ji! Our salon manager will call you personally to make it right."
            }
            repository.logWhatsAppMessage(
                customerName = customerName,
                customerPhone = phone,
                direction = "OUTBOUND_AI",
                body = body,
                deliveryStatus = "OPENED_WHATSAPP",
                timestampLabel = "Today, ${currentTimeLabel()}",
            )
            bumpAutomationStat("auto_9_reviews")
            launchWhatsAppDirect(customerName, phone, body, forceLaunch = true)
            _statusBanner.value = if (stars >= 4) {
                "Opening WhatsApp to send Google review link to $customerName!"
            } else {
                "Opening WhatsApp manager follow-up for $customerName."
            }
        }
    }
}
