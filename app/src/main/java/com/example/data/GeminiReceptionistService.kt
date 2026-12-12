package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiReceptionist"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiReceptionistService {

    private val primaryCopyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
        )
    }

    private val fallbackCopyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
        )
    }

    private val bookingExtractionSchema = Schema.obj(
        properties = mapOf(
            "customerName" to Schema.string(description = "Customer name if mentioned, else 'WhatsApp Guest'"),
            "serviceName" to Schema.string(description = "Exact or closest matching salon service name"),
            "staffName" to Schema.string(description = "Preferred beautician/staff name if mentioned or recommended"),
            "dateIso" to Schema.string(description = "Appointment date in YYYY-MM-DD format"),
            "timeSlot" to Schema.string(description = "Time slot such as '4:00 PM' or '5:30 PM'"),
            "notes" to Schema.string(description = "Short summary of customer preference"),
        ),
    )

    private fun extractionConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = bookingExtractionSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryExtractionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = extractionConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackExtractionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = extractionConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun createReceptionistModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
    )

    fun buildReceptionistSystemInstruction(
        parlour: ParlourProfile?,
        services: List<SalonService>,
        staff: List<StaffMember>,
        appointments: List<Appointment>,
    ): String {
        val parlourName = parlour?.parlourName?.ifBlank { "Glow Beauty Parlour" } ?: "Glow Beauty Parlour"
        val hours = parlour?.operatingHours?.ifBlank { "10:00 AM - 8:30 PM" } ?: "10:00 AM - 8:30 PM"
        val address = listOfNotNull(
            parlour?.address?.takeIf { it.isNotBlank() },
            parlour?.city?.takeIf { it.isNotBlank() },
        ).joinToString(", ").ifBlank { "Bandra West, Mumbai" }

        val serviceCatalog = services.filter { it.available }.joinToString("\n") { s ->
            "- ${s.name} (${s.category}): ₹${s.priceInr}, ${s.durationMins} mins"
        }.ifBlank { "- Gold Radiance Facial: ₹1499, 60 mins" }

        val staffList = staff.filter { it.active }.joinToString("\n") { st ->
            "- ${st.name} (${st.role} — ${st.specialization}, Hours: ${st.workingHours})"
        }.ifBlank { "- Ananya Verma (Senior Aesthetician)" }

        val todayBooked = appointments
            .filter { it.dateIso == DemoSeedData.TODAY_ISO && it.status in listOf("CONFIRMED", "PENDING") }
            .map { "${it.timeSlot} (${it.staffName} - ${it.serviceName})" }
        val openTodaySlots = DemoSeedData.defaultTimeSlots.filter { slot ->
            appointments.none {
                it.dateIso == DemoSeedData.TODAY_ISO &&
                    it.timeSlot.equals(slot, ignoreCase = true) &&
                    it.status in listOf("CONFIRMED", "PENDING")
            }
        }

        return """
            You are the warm, polite, concise 24/7 AI WhatsApp Receptionist for "$parlourName" in India.
            Location: $address | Operating Hours: $hours | Today's Date: ${DemoSeedData.TODAY_ISO}.

            AVAILABLE SERVICES & PRICING (INR):
            $serviceCatalog

            BEAUTICIANS / STAFF:
            $staffList

            ALREADY BOOKED TODAY (NEVER DOUBLE-BOOK THESE SLOTS):
            ${todayBooked.joinToString(", ").ifBlank { "None yet" }}

            OPEN AVAILABLE SLOTS TODAY:
            ${openTodaySlots.joinToString(", ").ifBlank { "No slots left today — offer waitlist or tomorrow (${DemoSeedData.TOMORROW_ISO})" }}

            RULES:
            1. Greet warmly as "$parlourName" and keep replies concise (2-4 short sentences, WhatsApp-friendly).
            2. Help with service enquiries, INR prices, staff selection, slot availability, booking confirmations, rescheduling, and cancellations.
            3. Always propose 2-3 specific OPEN slots from the open list above. Never suggest an already-booked slot.
            4. Once the customer chooses a service and open time slot, warmly confirm the booking with service, price (₹), beautician, date, and slot, and mention reminders will be sent before their visit.
            5. If the customer asks for a human or raises a complaint, acknowledge empathetically and offer human handover.
        """.trimIndent()
    }

    suspend fun streamReceptionistReply(
        history: List<AiChatBubble>,
        userMessage: String,
        systemInstruction: String,
        onDelta: (String) -> Unit,
    ): String {
        val primary = createReceptionistModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        val fallback = createReceptionistModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)

        val sdkHistory: List<Content> = history
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .map { bubble ->
                content(if (bubble.isFromCustomer) "user" else "model") {
                    text(bubble.text)
                }
            }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }
    }

    suspend fun extractBookingFromConversation(
        bubbles: List<AiChatBubble>,
        services: List<SalonService>,
        staff: List<StaffMember>,
    ): ExtractedBookingDraft {
        val transcript = bubbles.joinToString("\n") { b ->
            val speaker = if (b.isFromCustomer) "Customer" else "Receptionist"
            "$speaker: ${b.text}"
        }
        val serviceNames = services.joinToString(", ") { it.name }
        val staffNames = staff.joinToString(", ") { it.name }
        val prompt = """
            Extract the beauty parlour appointment details from this WhatsApp booking chat.
            Today's date is ${DemoSeedData.TODAY_ISO} and tomorrow is ${DemoSeedData.TOMORROW_ISO}.
            Known services: $serviceNames
            Known staff: $staffNames
            Default open slot if unspecified: 4:00 PM.

            CONVERSATION:
            $transcript
        """.trimIndent()

        val rawJson = runWithFallback(primaryExtractionModel, fallbackExtractionModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(rawJson)
        return ExtractedBookingDraft(
            customerName = json.optString("customerName", "WhatsApp Guest").ifBlank { "WhatsApp Guest" },
            serviceName = json.optString("serviceName", services.firstOrNull()?.name ?: "Gold Radiance Facial"),
            staffName = json.optString("staffName", staff.firstOrNull()?.name ?: "Ananya Verma"),
            dateIso = json.optString("dateIso", DemoSeedData.TODAY_ISO).ifBlank { DemoSeedData.TODAY_ISO },
            timeSlot = json.optString("timeSlot", "4:00 PM").ifBlank { "4:00 PM" },
            notes = json.optString("notes", "Confirmed via AI Receptionist"),
        )
    }

    suspend fun generateSalonCopy(prompt: String): String {
        return runWithFallback(primaryCopyModel, fallbackCopyModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
    }
}
