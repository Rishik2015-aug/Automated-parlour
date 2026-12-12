package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GlowDeskRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun parlourDoc(parlourId: String): DocumentReference =
        db.collection("parlours").document(parlourId)

    private inline fun <reified T : Any> observeSubcollection(
        parlourId: String,
        subcollection: String,
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "parlours/$parlourId/$subcollection"
        emitAll(
            parlourDoc(parlourId)
                .collection(subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeParlourProfile(parlourId: String): Flow<ParlourProfile?> = flow {
        val uid = requireUserId()
        val path = "parlours/$parlourId"
        emitAll(
            parlourDoc(parlourId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ParlourProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeServices(parlourId: String): Flow<List<SalonService>> =
        observeSubcollection(parlourId, "services")

    fun observeStaff(parlourId: String): Flow<List<StaffMember>> =
        observeSubcollection(parlourId, "staff")

    fun observeCustomers(parlourId: String): Flow<List<Customer>> =
        observeSubcollection(parlourId, "customers")

    fun observeAppointments(parlourId: String): Flow<List<Appointment>> =
        observeSubcollection(parlourId, "appointments")

    fun observeMissedCalls(parlourId: String): Flow<List<MissedCallLog>> =
        observeSubcollection(parlourId, "missedCalls")

    fun observeAutomations(parlourId: String): Flow<List<AutomationRule>> =
        observeSubcollection(parlourId, "automations")

    fun observeCampaigns(parlourId: String): Flow<List<MarketingCampaign>> =
        observeSubcollection(parlourId, "campaigns")

    fun observeReviews(parlourId: String): Flow<List<CustomerReview>> =
        observeSubcollection(parlourId, "reviews")

    fun observeMessages(parlourId: String): Flow<List<WhatsAppMessage>> =
        observeSubcollection(parlourId, "messages")

    fun observeAllParloursForAdmin(): Flow<List<ParlourProfile>> = flow {
        val uid = requireUserId()
        val path = "parlours"
        emitAll(
            db.collection("parlours")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ParlourProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun completeOnboardingAndSeed(
        parlourName: String,
        ownerName: String,
        ownerEmail: String,
        phone: String,
        address: String,
        city: String,
        latitude: Double,
        longitude: Double,
        operatingHours: String,
        logoUri: String,
        whatsappBusinessNumber: String,
        whatsappWebhookUrl: String,
        telephonyProvider: String,
        reminder24hEnabled: Boolean,
        reminder2hEnabled: Boolean,
        seedDemoData: Boolean,
    ): Result<Unit> {
        var docPath = "parlours/unauthenticated"
        return try {
            val uid = requireUserId()
            val pName = parlourName.trim().take(100).ifBlank { "Glow Beauty Parlour" }
            val oName = ownerName.trim().take(80).ifBlank { "Parlour Owner" }
            val docRef = parlourDoc(uid)
            docPath = docRef.path

            val batch = db.batch()
            val profilePayload = mapOf(
                "ownerUid" to uid,
                "parlourName" to pName,
                "ownerName" to oName,
                "ownerEmail" to ownerEmail.trim().take(120),
                "phone" to phone.trim().take(30),
                "address" to address.trim().take(240),
                "city" to city.trim().take(80).ifBlank { "Mumbai" },
                "latitude" to latitude.coerceIn(-90.0, 90.0),
                "longitude" to longitude.coerceIn(-180.0, 180.0),
                "operatingHours" to operatingHours.trim().take(120).ifBlank { "10:00 AM - 8:30 PM" },
                "logoUri" to logoUri.trim().take(500),
                "googleReviewLink" to "https://g.page/r/${pName.lowercase().replace(Regex("[^a-z0-9]+"), "-")}/review",
                "whatsappBusinessNumber" to whatsappBusinessNumber.trim().take(30),
                "whatsappWebhookUrl" to whatsappWebhookUrl.trim().take(300).ifBlank { "https://api.glowdesk.in/webhooks/whatsapp" },
                "whatsappMode" to "SANDBOX",
                "telephonyProvider" to telephonyProvider.trim().take(80).ifBlank { "Exotel India" },
                "telephonyMode" to "SANDBOX",
                "reminder24hEnabled" to reminder24hEnabled,
                "reminder2hEnabled" to reminder2hEnabled,
                "subscriptionPlan" to "PRO",
                "paymentStatus" to "TRIAL",
                "accountStatus" to "ACTIVE",
                "onboardingComplete" to true,
                "automationRunsCount" to if (seedDemoData) 520L else 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(docRef, profilePayload)

            // Always provision the 9 automation control cards
            DemoSeedData.starterAutomations(pName).forEach { (id, fields) ->
                val ref = docRef.collection("automations").document(id)
                batch.set(
                    ref,
                    fields + mapOf(
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            if (seedDemoData) {
                DemoSeedData.starterServices().forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("services").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterStaff().forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("staff").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterCustomers().forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("customers").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterAppointments().forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("appointments").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterMissedCalls(pName).forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("missedCalls").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterCampaigns(pName).forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("campaigns").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterReviews().forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("reviews").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                DemoSeedData.starterMessages(pName).forEach { (id, fields) ->
                    batch.set(
                        docRef.collection("messages").document(id),
                        fields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateParlourSettings(updates: Map<String, Any>): Result<Unit> {
        var docPath = "parlours/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid)
            docPath = ref.path
            ref.update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateParlourAdminState(
        targetParlourId: String,
        subscriptionPlan: String,
        paymentStatus: String,
        accountStatus: String,
    ): Result<Unit> {
        val docPath = "parlours/$targetParlourId"
        return try {
            requireUserId()
            require(targetParlourId.isNotBlank()) { "Parlour ID cannot be blank" }
            parlourDoc(targetParlourId).update(
                mapOf(
                    "subscriptionPlan" to subscriptionPlan,
                    "paymentStatus" to paymentStatus,
                    "accountStatus" to accountStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Services CRUD ---

    suspend fun addService(
        name: String,
        category: String,
        priceInr: Long,
        durationMins: Long,
        description: String,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/services"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("services").document()
            path = ref.path
            ref.set(
                mapOf(
                    "name" to name.trim().take(80).ifBlank { "Beauty Service" },
                    "category" to category.trim().take(50).ifBlank { "General" },
                    "priceInr" to priceInr.coerceIn(0L, 500000L),
                    "durationMins" to durationMins.coerceIn(5L, 480L),
                    "description" to description.trim().take(300),
                    "available" to true,
                    "bookingCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleServiceAvailability(serviceId: String, available: Boolean): Result<Unit> {
        var path = "parlours/unauthenticated/services/$serviceId"
        return try {
            val uid = requireUserId()
            require(serviceId.isNotBlank())
            val ref = parlourDoc(uid).collection("services").document(serviceId)
            path = ref.path
            ref.update(
                mapOf("available" to available, "updatedAt" to FieldValue.serverTimestamp()),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSubDoc(subcollection: String, docId: String): Result<Unit> {
        var path = "parlours/unauthenticated/$subcollection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            val ref = parlourDoc(uid).collection(subcollection).document(docId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Staff CRUD ---

    suspend fun addStaff(
        name: String,
        role: String,
        specialization: String,
        phone: String,
        workingHours: String,
        avatarColorHex: String,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/staff"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("staff").document()
            path = ref.path
            ref.set(
                mapOf(
                    "name" to name.trim().take(80).ifBlank { "Stylist" },
                    "role" to role.trim().take(60).ifBlank { "Beautician" },
                    "specialization" to specialization.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "workingHours" to workingHours.trim().take(80).ifBlank { "10:00 AM - 7:30 PM" },
                    "avatarColorHex" to avatarColorHex.trim().take(12).ifBlank { "#C96A80" },
                    "active" to true,
                    "appointmentsCompleted" to 0L,
                    "rating" to 4.9,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStaffActive(staffId: String, active: Boolean): Result<Unit> {
        var path = "parlours/unauthenticated/staff/$staffId"
        return try {
            val uid = requireUserId()
            require(staffId.isNotBlank())
            val ref = parlourDoc(uid).collection("staff").document(staffId)
            path = ref.path
            ref.update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Customer CRM ---

    suspend fun addCustomer(
        name: String,
        phone: String,
        birthdayMmDd: String,
        preferredStaffName: String,
        notes: String,
        loyaltyTier: String = "NEW",
    ): Result<String> {
        var path = "parlours/unauthenticated/customers"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("customers").document()
            path = ref.path
            ref.set(
                mapOf(
                    "name" to name.trim().take(80).ifBlank { "Guest" },
                    "phone" to phone.trim().take(30).ifBlank { "+91 98000 00000" },
                    "birthdayMmDd" to birthdayMmDd.trim().take(20),
                    "notes" to notes.trim().take(400),
                    "preferredStaffName" to preferredStaffName.trim().take(80),
                    "loyaltyTier" to LoyaltyTier.fromRaw(loyaltyTier).name,
                    "totalVisits" to 0L,
                    "totalSpentInr" to 0L,
                    "lastVisitDaysAgo" to 0L,
                    "lastVisitLabel" to "New Guest",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCustomerNotesAndTier(
        customerId: String,
        notes: String,
        loyaltyTier: String,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/customers/$customerId"
        return try {
            val uid = requireUserId()
            require(customerId.isNotBlank())
            val ref = parlourDoc(uid).collection("customers").document(customerId)
            path = ref.path
            ref.update(
                mapOf(
                    "notes" to notes.trim().take(400),
                    "loyaltyTier" to LoyaltyTier.fromRaw(loyaltyTier).name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Appointments & Waitlist ---

    suspend fun createAppointment(
        customerId: String,
        customerName: String,
        customerPhone: String,
        serviceId: String,
        serviceName: String,
        servicePriceInr: Long,
        staffId: String,
        staffName: String,
        dateIso: String,
        timeSlot: String,
        status: String,
        source: String,
        notes: String,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/appointments"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("appointments").document()
            path = ref.path
            ref.set(
                mapOf(
                    "customerId" to customerId.trim().take(128),
                    "customerName" to customerName.trim().take(80).ifBlank { "Walk-In Guest" },
                    "customerPhone" to customerPhone.trim().take(30),
                    "serviceId" to serviceId.trim().take(128),
                    "serviceName" to serviceName.trim().take(80).ifBlank { "Beauty Service" },
                    "servicePriceInr" to servicePriceInr.coerceIn(0L, 500000L),
                    "staffId" to staffId.trim().take(128),
                    "staffName" to staffName.trim().take(80).ifBlank { "Any Beautician" },
                    "dateIso" to dateIso.trim().take(30).ifBlank { DemoSeedData.TODAY_ISO },
                    "timeSlot" to timeSlot.trim().take(30).ifBlank { "4:00 PM" },
                    "status" to AppointmentStatus.fromRaw(status).name,
                    "source" to BookingSource.fromRaw(source).name,
                    "reminder24hSent" to false,
                    "reminder2hSent" to false,
                    "reviewRequested" to false,
                    "notes" to notes.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppointment(
        appointmentId: String,
        updates: Map<String, Any>,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            require(appointmentId.isNotBlank())
            val ref = parlourDoc(uid).collection("appointments").document(appointmentId)
            path = ref.path
            ref.update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Missed Calls ---

    suspend fun logMissedCall(
        callerPhone: String,
        callerName: String,
        knownCustomer: Boolean,
        callTimeLabel: String,
        whatsappFollowUpSent: Boolean,
        followUpMessage: String,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/missedCalls"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("missedCalls").document()
            path = ref.path
            ref.set(
                mapOf(
                    "callerPhone" to callerPhone.trim().take(30).ifBlank { "+91 98200 12345" },
                    "callerName" to callerName.trim().take(80).ifBlank { "New Caller" },
                    "knownCustomer" to knownCustomer,
                    "callTimeLabel" to callTimeLabel.trim().take(50).ifBlank { "Just now" },
                    "whatsappFollowUpSent" to whatsappFollowUpSent,
                    "followUpMessage" to followUpMessage.trim().take(600),
                    "customerReplied" to false,
                    "conversionStatus" to if (whatsappFollowUpSent) "FOLLOWUP_SENT" else "NEW",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMissedCall(callId: String, updates: Map<String, Any>): Result<Unit> {
        var path = "parlours/unauthenticated/missedCalls/$callId"
        return try {
            val uid = requireUserId()
            require(callId.isNotBlank())
            val ref = parlourDoc(uid).collection("missedCalls").document(callId)
            path = ref.path
            ref.update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Automations ---

    suspend fun updateAutomationRule(
        automationId: String,
        updates: Map<String, Any>,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/automations/$automationId"
        return try {
            val uid = requireUserId()
            require(automationId.isNotBlank())
            val ref = parlourDoc(uid).collection("automations").document(automationId)
            path = ref.path
            ref.update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Marketing Campaigns ---

    suspend fun createCampaign(
        title: String,
        campaignType: String,
        festivalTag: String,
        targetSegment: String,
        discountOffer: String,
        messageBody: String,
        scheduledDateLabel: String,
        status: String,
        recipientsCount: Long,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/campaigns"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("campaigns").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(100).ifBlank { "Beauty Campaign" },
                    "campaignType" to CampaignType.fromRaw(campaignType).name,
                    "festivalTag" to festivalTag.trim().take(60),
                    "targetSegment" to targetSegment.trim().take(80).ifBlank { "All Customers" },
                    "discountOffer" to discountOffer.trim().take(120),
                    "messageBody" to messageBody.trim().take(1000).ifBlank { "Special offer from our parlour!" },
                    "scheduledDateLabel" to scheduledDateLabel.trim().take(60),
                    "status" to CampaignStatus.fromRaw(status).name,
                    "recipientsCount" to recipientsCount.coerceIn(0L, 1000000L),
                    "responsesCount" to 0L,
                    "conversionsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCampaign(campaignId: String, updates: Map<String, Any>): Result<Unit> {
        var path = "parlours/unauthenticated/campaigns/$campaignId"
        return try {
            val uid = requireUserId()
            require(campaignId.isNotBlank())
            val ref = parlourDoc(uid).collection("campaigns").document(campaignId)
            path = ref.path
            ref.update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Reviews ---

    suspend fun addReview(
        customerName: String,
        customerPhone: String,
        serviceName: String,
        rating: Long,
        comment: String,
    ): Result<Unit> {
        var path = "parlours/unauthenticated/reviews"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("reviews").document()
            path = ref.path
            val clampedRating = rating.coerceIn(1L, 5L)
            ref.set(
                mapOf(
                    "customerName" to customerName.trim().take(80).ifBlank { "Guest" },
                    "customerPhone" to customerPhone.trim().take(30),
                    "serviceName" to serviceName.trim().take(80).ifBlank { "Salon Service" },
                    "rating" to clampedRating,
                    "comment" to comment.trim().take(600),
                    "followUpStatus" to if (clampedRating <= 3L) "NEEDS_FOLLOWUP" else "NONE",
                    "aiReplyDraft" to "",
                    "googleReviewSent" to (clampedRating >= 4L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReview(reviewId: String, updates: Map<String, Any>): Result<Unit> {
        var path = "parlours/unauthenticated/reviews/$reviewId"
        return try {
            val uid = requireUserId()
            require(reviewId.isNotBlank())
            val ref = parlourDoc(uid).collection("reviews").document(reviewId)
            path = ref.path
            ref.update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- WhatsApp Messages ---

    suspend fun logWhatsAppMessage(
        customerName: String,
        customerPhone: String,
        direction: String,
        body: String,
        deliveryStatus: String = "SANDBOX_QUEUED",
        humanHandover: Boolean = false,
        timestampLabel: String = "Just now",
    ): Result<Unit> {
        var path = "parlours/unauthenticated/messages"
        return try {
            val uid = requireUserId()
            val ref = parlourDoc(uid).collection("messages").document()
            path = ref.path
            ref.set(
                mapOf(
                    "customerName" to customerName.trim().take(80).ifBlank { "Guest" },
                    "customerPhone" to customerPhone.trim().take(30),
                    "direction" to direction,
                    "body" to body.trim().take(1500).ifBlank { "..." },
                    "deliveryStatus" to deliveryStatus,
                    "humanHandover" to humanHandover,
                    "timestampLabel" to timestampLabel.trim().take(50).ifBlank { "Just now" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
