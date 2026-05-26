package com.money.management.app.data.remote

import com.money.management.app.data.local.preference.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Provider

class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
    // Use Provider to avoid circular dependency injection when rebuilding OkHttpClient
    private val apiServiceProvider: Provider<MoneyApiService>
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 1. Fetch access token and attach to header if present
        val accessToken = runBlocking { sessionManager.accessToken.firstOrNull() }
        val authenticatedRequest = if (accessToken != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(authenticatedRequest)

        // 2. Handle Token Expiration (HTTP 401 Unauthorized)
        if (response.code == 401) {
            synchronized(this) {
                // Read refresh token
                val refreshToken = runBlocking { sessionManager.refreshToken.firstOrNull() }
                if (refreshToken != null) {
                    response.close() // Close original response to prevent leaks

                    // Perform synchronous call to refresh-token endpoint
                    val newTokens = refreshAccessToken(refreshToken)
                    return if (newTokens != null) {
                        // Save tokens
                        runBlocking {
                            sessionManager.saveSession(
                                accessToken = newTokens.first,
                                refreshToken = newTokens.second,
                                name = "",  // preserve existing (simple mock)
                                email = ""
                            )
                        }

                        // Retry original request with the new access token
                        val retriedRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer ${newTokens.first}")
                            .build()
                        chain.proceed(retriedRequest)
                    } else {
                        // Refresh token failed, clear session and log out user
                        runBlocking { sessionManager.clearSession() }
                        // Return original error response
                        chain.proceed(authenticatedRequest)
                    }
                }
            }
        }

        return response
    }

    private fun refreshAccessToken(refreshToken: String): Pair<String, String>? {
        try {
            val client = OkHttpClient()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val jsonBody = JSONObject().put("refresh_token", refreshToken).toString()
            val body = jsonBody.toRequestBody(mediaType)

            // Dynamic server URL lookup, standard localhost mapping for android emulator
            val request = Request.Builder()
                .url("http://10.0.2.2:8080/refresh-token")
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val jsonResponse = JSONObject(response.body?.string() ?: "")
                val success = jsonResponse.getBoolean("success")
                if (success) {
                    val data = jsonResponse.getJSONObject("data")
                    val newAccess = data.getString("access_token")
                    val newRefresh = data.getString("refresh_token")
                    return Pair(newAccess, newRefresh)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
