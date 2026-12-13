package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

data class AuthDiagnosticError(
    val title: String,
    val message: String,
    val isSigningConfigLikely: Boolean = false,
    val installedSha1: String? = null,
)

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Computes the SHA-1 signing certificate fingerprint of the currently installed APK.
 * Useful when diagnosing OAuth / Google Sign-In errors on APKs built outside AI Studio.
 */
fun getInstalledApkSha1(context: Context): String? = runCatching {
    val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNING_CERTIFICATES,
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNATURES,
        )
    }
    val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val signingInfo = pkgInfo.signingInfo
        val sigs = if (signingInfo?.hasMultipleSigners() == true) {
            signingInfo.apkContentsSigners
        } else {
            signingInfo?.signingCertificateHistory
        }
        sigs?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        pkgInfo.signatures?.firstOrNull()?.toByteArray()
    } ?: return null

    val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
    digest.joinToString(":") { b -> "%02X".format(b) }
}.getOrNull()

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (AuthDiagnosticError) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError(
            AuthDiagnosticError(
                title = "Activity Unavailable",
                message = "Unable to launch Google Sign-In right now. Please reopen GlowDesk and try again.",
            ),
        )
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError(
            AuthDiagnosticError(
                title = "Firebase Config Missing",
                message = "Google Sign-In client ID (default_web_client_id) was not bundled in this build.",
            ),
        )
        return
    }
    if (clientId.isBlank()) {
        onAuthError(
            AuthDiagnosticError(
                title = "Firebase Config Incomplete",
                message = "default_web_client_id is empty. Check google-services.json in your build.",
            ),
        )
        return
    }

    scope.launch {
        try {
            val cred = requestGoogleCredentialWithFallback(activity, credentialManager, clientId)
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError(
                    AuthDiagnosticError(
                        title = "Unexpected Credential",
                        message = "Received an unsupported credential type (${cred.type}). Please select a Google account.",
                    ),
                )
            }
        } catch (e: GetCredentialCancellationException) {
            val rawMsg = e.message.orEmpty()
            Log.w("Auth", "Google Sign-In cancelled/dismissed: $rawMsg", e)
            // On many Android tablets, Play Services throws a cancellation exception with a numeric code
            // (e.g. [28436], developer error, or reauth failure) when the APK's SHA-1 does not match Firebase.
            val looksLikePlayServicesRejection = rawMsg.contains("28436", ignoreCase = true) ||
                rawMsg.contains("16:", ignoreCase = true) ||
                rawMsg.contains("10:", ignoreCase = true) ||
                rawMsg.contains("developer", ignoreCase = true) ||
                rawMsg.contains("reauth", ignoreCase = true) ||
                rawMsg.contains("caller", ignoreCase = true)

            if (looksLikePlayServicesRejection) {
                onAuthError(
                    AuthDiagnosticError(
                        title = "Google Sign-In Blocked by Signing Key (SHA-1)",
                        message = "This installed APK's signing fingerprint doesn't match the SHA-1 registered in Firebase ($rawMsg).",
                        isSigningConfigLikely = true,
                        installedSha1 = getInstalledApkSha1(context),
                    ),
                )
            } else {
                // Still show a gentle diagnostic hint if the account picker dismissed after tapping an account
                onAuthCancelled()
            }
        } catch (e: NoCredentialException) {
            Log.e("Auth", "No Google credential available", e)
            onAuthError(
                AuthDiagnosticError(
                    title = "No Eligible Google Account Found",
                    message = "Make sure a Google account is signed into your tablet Settings, and that this APK's SHA-1 matches Firebase. (${e.localizedMessage ?: "NoCredentialException"})",
                    isSigningConfigLikely = true,
                    installedSha1 = getInstalledApkSha1(context),
                ),
            )
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error", e)
            val detail = e.localizedMessage ?: e.javaClass.simpleName
            onAuthError(
                AuthDiagnosticError(
                    title = "Google Sign-In Could Not Complete",
                    message = "$detail. If you installed this APK from GitHub without DEBUG_KEYSTORE_BASE64, add the SHA-1 below to Firebase.",
                    isSigningConfigLikely = true,
                    installedSha1 = getInstalledApkSha1(context),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Firebase Google Sign-In failed", e)
            onAuthError(
                AuthDiagnosticError(
                    title = "Sign-In Failed",
                    message = e.localizedMessage ?: "Could not complete Google Sign-In. Please check your internet connection and retry.",
                    isSigningConfigLikely = true,
                    installedSha1 = getInstalledApkSha1(context),
                ),
            )
        }
    }
}

private suspend fun requestGoogleCredentialWithFallback(
    activity: Activity,
    credentialManager: CredentialManager,
    clientId: String,
): androidx.credentials.Credential {
    val buttonOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val buttonRequest = GetCredentialRequest.Builder()
        .addCredentialOption(buttonOption)
        .build()
    return try {
        credentialManager.getCredential(activity, buttonRequest).credential
    } catch (e: NoCredentialException) {
        Log.w("Auth", "GetSignInWithGoogleOption returned NoCredentialException; retrying with GetGoogleIdOption", e)
        val fallbackOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .build()
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        credentialManager.getCredential(activity, fallbackRequest).credential
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
