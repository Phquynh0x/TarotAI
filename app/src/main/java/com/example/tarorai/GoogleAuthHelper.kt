package com.example.tarorai

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

object GoogleAuthHelper {

    private const val WEB_CLIENT_ID = "281866033406-9isuue6f61j5onjpieii6iqhttaqosi4.apps.googleusercontent.com"
    private const val TAG = "GoogleAuth"

    suspend fun signInWithGoogle(
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(WEB_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            handleSignInResult(result, onSuccess, onError)
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onError(e.message ?: "Google Sign-In failed")
        }
    }

    private suspend fun handleSignInResult(
        result: GetCredentialResponse,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val credential = result.credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken

                // Authenticate with Firebase
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = FirebaseAuth.getInstance()
                    .signInWithCredential(firebaseCredential)
                    .await()

                if (authResult.user != null) {
                    Log.d(TAG, "Firebase auth success: ${authResult.user?.email}")
                    onSuccess()
                } else {
                    onError("Firebase authentication returned null user")
                }
            } catch (e: GoogleIdTokenParsingException) {
                Log.e(TAG, "Google ID token parsing failed", e)
                onError("Invalid Google ID token")
            } catch (e: Exception) {
                Log.e(TAG, "Firebase auth failed", e)
                onError(e.message ?: "Firebase authentication failed")
            }
        } else {
            onError("Unexpected credential type")
        }
    }
}
