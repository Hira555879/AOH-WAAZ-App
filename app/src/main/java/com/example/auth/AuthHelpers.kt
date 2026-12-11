package com.example.auth

import android.content.Context
import android.util.Patterns
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

sealed class GoogleSignInOutcome {
  data class Success(
    val displayName: String,
    val email: String,
    val idToken: String,
  ) : GoogleSignInOutcome()

  data object Cancelled : GoogleSignInOutcome()

  data class MissingConfiguration(val message: String) : GoogleSignInOutcome()

  data class Error(val message: String) : GoogleSignInOutcome()
}

object AuthValidator {
  private val FALLBACK_EMAIL_REGEX =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

  fun isValidEmail(raw: String): Boolean {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return false
    return runCatching { Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() }
      .getOrElse { false } || FALLBACK_EMAIL_REGEX.matches(trimmed)
  }

  fun isValidDisplayName(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.length >= 2 && trimmed.any { it.isLetter() }
  }

  fun parseAgeOrNull(raw: String): Int? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val value = trimmed.toIntOrNull() ?: return null
    return value.takeIf { it in 14..99 }
  }
}

object GoogleAuthClient {
  fun isGoogleConfigured(): Boolean {
    val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
    return clientId.isNotEmpty() && clientId.endsWith(".apps.googleusercontent.com")
  }

  suspend fun signInWithGoogle(activityContext: Context): GoogleSignInOutcome {
    val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
    if (webClientId.isEmpty() || !webClientId.endsWith(".apps.googleusercontent.com")) {
      return GoogleSignInOutcome.MissingConfiguration(
        "Google Sign-In needs a Google Cloud OAuth Web Client ID set in GOOGLE_WEB_CLIENT_ID (AI Studio Secrets panel).",
      )
    }

    return try {
      val credentialManager = CredentialManager.create(activityContext)
      val option = GetSignInWithGoogleOption.Builder(webClientId).build()
      val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()

      val response = credentialManager.getCredential(
        context = activityContext,
        request = request,
      )
      val credential = response.credential
      if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
        val email = googleCred.id.trim()
        val name = googleCred.displayName?.trim()?.takeIf { it.isNotEmpty() }
          ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
        GoogleSignInOutcome.Success(
          displayName = name,
          email = email,
          idToken = googleCred.idToken,
        )
      } else {
        GoogleSignInOutcome.Error("Unsupported credential type returned by Google.")
      }
    } catch (_: GetCredentialCancellationException) {
      GoogleSignInOutcome.Cancelled
    } catch (_: NoCredentialException) {
      GoogleSignInOutcome.Error(
        "No Google account is currently available on this device or emulator. Add a Google account in device Settings or continue with Name & Email.",
      )
    } catch (e: Exception) {
      GoogleSignInOutcome.Error(
        e.localizedMessage ?: "Google Sign-In could not complete. Please try again.",
      )
    }
  }

  suspend fun signOut(context: Context) {
    runCatching {
      val credentialManager = CredentialManager.create(context)
      credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
  }
}
