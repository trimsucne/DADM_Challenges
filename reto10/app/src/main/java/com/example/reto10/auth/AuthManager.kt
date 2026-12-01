package com.example.reto10.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import org.json.JSONObject
import java.io.InputStreamReader

class AuthManager(private val appContext: Context) {

    private fun getWebClientId(): String {
        return try {
            val inputStream = appContext.assets.open("oauth_credentials.json")
            val jsonString = InputStreamReader(inputStream).readText()
            val json = JSONObject(jsonString)

            when {
                json.has("web") -> json.getJSONObject("web").optString("client_id", "")
                json.has("installed") -> json.getJSONObject("installed").optString("client_id", "")
                json.has("client_id") -> json.optString("client_id", "")
                else -> {
                    val keys = json.keys()
                    var foundId = ""
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = json.opt(key)
                        if (value is JSONObject && value.has("client_id")) {
                            foundId = value.optString("client_id", "")
                            if (foundId.isNotBlank()) break
                        }
                    }
                    foundId
                }
            }
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun performGoogleSignIn(activityContext: Context): Result<AuthUser> {
        val webClientId = getWebClientId()
        if (webClientId.isBlank() || webClientId.contains("YOUR_WEB_CLIENT_ID_HERE")) {
            return Result.failure(Exception("Web Client ID no configurado en assets/oauth_credentials.json"))
        }

        return try {
            val credentialManager = CredentialManager.create(activityContext)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential

            if (credential is androidx.credentials.CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val authUser = AuthUser(
                    uid = googleIdTokenCredential.id,
                    displayName = googleIdTokenCredential.displayName ?: "Usuario Google",
                    email = googleIdTokenCredential.id,
                    photoUrl = googleIdTokenCredential.profilePictureUri?.toString() ?: "",
                    providerId = "google.com (Credential Manager)",
                    idToken = googleIdTokenCredential.idToken,
                    isAuthenticated = true
                )
                Result.success(authUser)
            } else {
                Result.failure(Exception("Tipo de credencial no soportado"))
            }
        } catch (e: GetCredentialException) {
            Result.failure(Exception("Error en Credential Manager: ${e.localizedMessage ?: e.type}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error de autenticación: ${e.localizedMessage}"))
        }
    }
}
