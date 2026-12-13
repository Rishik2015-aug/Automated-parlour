package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

enum class WhatsAppAppPreference(val id: String, val label: String) {
    AUTO("AUTO", "Auto (Prefer Business)"),
    WHATSAPP_BUSINESS("WHATSAPP_BUSINESS", "WhatsApp Business"),
    WHATSAPP_PERSONAL("WHATSAPP_PERSONAL", "WhatsApp"),
    ;

    companion object {
        fun fromId(raw: String?): WhatsAppAppPreference =
            entries.firstOrNull { it.id == raw } ?: AUTO
    }
}

data class WhatsAppDeviceStatus(
    val whatsappBusinessInstalled: Boolean,
    val whatsappPersonalInstalled: Boolean,
) {
    val anyInstalled: Boolean
        get() = whatsappBusinessInstalled || whatsappPersonalInstalled

    fun activeLabel(preference: WhatsAppAppPreference): String = when {
        preference == WhatsAppAppPreference.WHATSAPP_BUSINESS && whatsappBusinessInstalled -> "WhatsApp Business"
        preference == WhatsAppAppPreference.WHATSAPP_PERSONAL && whatsappPersonalInstalled -> "WhatsApp"
        whatsappBusinessInstalled -> "WhatsApp Business"
        whatsappPersonalInstalled -> "WhatsApp"
        else -> "WhatsApp Web (wa.me)"
    }
}

data class WhatsAppLaunchRequest(
    val customerName: String,
    val phone: String,
    val message: String,
    val forceLaunch: Boolean = false,
)

data class WhatsAppLaunchResult(
    val launched: Boolean,
    val appUsed: String,
    val errorMessage: String? = null,
)

object WhatsAppBridge {
    const val PKG_WHATSAPP = "com.whatsapp"
    const val PKG_WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    private const val PREFS_NAME = "glowdesk_whatsapp_prefs"
    private const val KEY_APP_PREF = "preferred_whatsapp_app"
    private const val KEY_AUTO_OPEN = "auto_open_whatsapp"

    fun loadPreference(context: Context): WhatsAppAppPreference {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WhatsAppAppPreference.fromId(prefs.getString(KEY_APP_PREF, WhatsAppAppPreference.AUTO.id))
    }

    fun savePreference(context: Context, preference: WhatsAppAppPreference) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_APP_PREF, preference.id)
            .apply()
    }

    fun loadAutoOpen(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_OPEN, true)
    }

    fun saveAutoOpen(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_OPEN, enabled)
            .apply()
    }

    fun detectInstalledApps(context: Context): WhatsAppDeviceStatus {
        return WhatsAppDeviceStatus(
            whatsappBusinessInstalled = isPackageInstalled(context, PKG_WHATSAPP_BUSINESS),
            whatsappPersonalInstalled = isPackageInstalled(context, PKG_WHATSAPP),
        )
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun resolveTargetPackage(
        context: Context,
        preference: WhatsAppAppPreference = loadPreference(context),
    ): String? {
        val status = detectInstalledApps(context)
        return when (preference) {
            WhatsAppAppPreference.WHATSAPP_BUSINESS -> when {
                status.whatsappBusinessInstalled -> PKG_WHATSAPP_BUSINESS
                status.whatsappPersonalInstalled -> PKG_WHATSAPP
                else -> null
            }
            WhatsAppAppPreference.WHATSAPP_PERSONAL -> when {
                status.whatsappPersonalInstalled -> PKG_WHATSAPP
                status.whatsappBusinessInstalled -> PKG_WHATSAPP_BUSINESS
                else -> null
            }
            WhatsAppAppPreference.AUTO -> when {
                status.whatsappBusinessInstalled -> PKG_WHATSAPP_BUSINESS
                status.whatsappPersonalInstalled -> PKG_WHATSAPP
                else -> null
            }
        }
    }

    /**
     * Normalizes Indian and international phone strings into WhatsApp's pure-digit format (e.g. "919820011223").
     * Returns null for non-phone strings like "Campaign Broadcast" or blank values.
     */
    fun normalizePhone(rawPhone: String): String? {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.length < 10) return null
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    /**
     * Opens the real WhatsApp / WhatsApp Business app directly to the customer's chat with the
     * message pre-filled, or opens WhatsApp's contact picker if no phone number is provided.
     */
    fun openWhatsAppChat(
        context: Context,
        phone: String,
        message: String,
        preference: WhatsAppAppPreference = loadPreference(context),
    ): WhatsAppLaunchResult {
        val normalizedPhone = normalizePhone(phone)
        val targetPackage = resolveTargetPackage(context, preference)
        val friendlyApp = when (targetPackage) {
            PKG_WHATSAPP_BUSINESS -> "WhatsApp Business"
            PKG_WHATSAPP -> "WhatsApp"
            else -> "WhatsApp Web"
        }

        // Case 1: Specific customer phone number -> open direct customer chat via wa.me deep link
        if (normalizedPhone != null) {
            val encodedText = Uri.encode(message.trim())
            val deepLink = if (encodedText.isNotBlank()) {
                Uri.parse("https://wa.me/$normalizedPhone?text=$encodedText")
            } else {
                Uri.parse("https://wa.me/$normalizedPhone")
            }

            if (targetPackage != null) {
                val appIntent = Intent(Intent.ACTION_VIEW, deepLink).apply {
                    setPackage(targetPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(appIntent)
                    return WhatsAppLaunchResult(launched = true, appUsed = friendlyApp)
                } catch (_: ActivityNotFoundException) {
                    // Fall through to generic deep-link below
                } catch (_: Exception) {
                    // Fall through to generic deep-link below
                }
            }

            // Fallback: let Android open WhatsApp or browser wa.me link
            val fallbackIntent = Intent(Intent.ACTION_VIEW, deepLink).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(fallbackIntent)
                WhatsAppLaunchResult(launched = true, appUsed = friendlyApp)
            } catch (e: Exception) {
                WhatsAppLaunchResult(
                    launched = false,
                    appUsed = friendlyApp,
                    errorMessage = "Could not open WhatsApp: ${e.localizedMessage ?: "No browser or WhatsApp installed"}",
                )
            }
        }

        // Case 2: Broadcast / AI reply with no specific number -> open WhatsApp contact picker
        if (targetPackage != null) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message.trim())
                setPackage(targetPackage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(sendIntent)
                return WhatsAppLaunchResult(launched = true, appUsed = friendlyApp)
            } catch (_: Exception) {
                // Fall through to system chooser
            }
        }

        val shareChooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message.trim())
            },
            "Send via WhatsApp",
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(shareChooser)
            WhatsAppLaunchResult(launched = true, appUsed = "Share Sheet")
        } catch (e: Exception) {
            WhatsAppLaunchResult(
                launched = false,
                appUsed = friendlyApp,
                errorMessage = "Could not launch WhatsApp share: ${e.localizedMessage}",
            )
        }
    }

    /**
     * Launches the real WhatsApp / WhatsApp Business home screen directly.
     */
    fun openWhatsAppApp(
        context: Context,
        preference: WhatsAppAppPreference = loadPreference(context),
    ): WhatsAppLaunchResult {
        val targetPackage = resolveTargetPackage(context, preference)
        if (targetPackage != null) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackage)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return try {
                    context.startActivity(launchIntent)
                    WhatsAppLaunchResult(
                        launched = true,
                        appUsed = if (targetPackage == PKG_WHATSAPP_BUSINESS) "WhatsApp Business" else "WhatsApp",
                    )
                } catch (e: Exception) {
                    WhatsAppLaunchResult(false, "WhatsApp", e.localizedMessage)
                }
            }
        }
        return openWhatsAppChat(context, "", "Hello from GlowDesk!", preference)
    }

    /**
     * Reads text shared into GlowDesk from WhatsApp (Long-press message -> Share -> GlowDesk).
     */
    fun extractSharedWhatsAppText(intent: Intent?): String? {
        if (intent == null) return null
        if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
            if (!text.isNullOrBlank()) {
                return text
            }
        }
        return null
    }
}
