
package com.erenshop.gaming

import android.content.Context
import org.json.JSONObject

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: JSONObject? = null
)

object AuthRepository {

    suspend fun register(
        context: Context,
        username: String,
        email: String,
        password: String
    ): AuthResponse {

        if (
            username.isBlank() ||
            email.isBlank() ||
            password.isBlank()
        ) {
            return AuthResponse(
                false,
                "Please fill in all fields."
            )
        }

        if (password.length < 8) {
            return AuthResponse(
                false,
                "Password must contain at least 8 characters."
            )
        }

        val body = JSONObject().apply {
            put("username", username.trim())
            put("email", email.trim())
            put("password", password)
        }

        return sendAuthRequest(
            context,
            "/auth/register",
            body
        )
    }

    suspend fun login(
        context: Context,
        identity: String,
        password: String
    ): AuthResponse {

        if (
            identity.isBlank() ||
            password.isBlank()
        ) {
            return AuthResponse(
                false,
                "Enter your username or email and password."
            )
        }

        val body = JSONObject().apply {
            put("identity", identity.trim())
            put("password", password)
        }

        return sendAuthRequest(
            context,
            "/auth/login",
            body
        )
    }

    suspend fun checkLogin(
        context: Context
    ): AuthResponse {

        val result = ApiClient.request(
            context = context,
            method = "GET",
            path = "/auth-status"
        )

        return parseResponse(result)
    }

    suspend fun getProfile(
        context: Context
    ): AuthResponse {

        val result = ApiClient.request(
            context = context,
            method = "GET",
            path = "/api/me"
        )

        return parseResponse(result)
    }

    suspend fun logout(
        context: Context
    ): AuthResponse {

        val result = ApiClient.request(
            context = context,
            method = "POST",
            path = "/logout"
        )

        ApiClient.logout(context)

        return parseResponse(result)
    }

    private suspend fun sendAuthRequest(
        context: Context,
        path: String,
        body: JSONObject
    ): AuthResponse {

        val result = ApiClient.request(
            context = context,
            method = "POST",
            path = path,
            json = body
        )

        val response = parseResponse(result)

        // OkHttp persists the backend-issued session cookie. Session expiry is
        // intentionally controlled only by the backend, not by a local timer.
        return response
    }

    private fun parseResponse(
        result: ApiResult
    ): AuthResponse {

        return try {

            val json = JSONObject(result.body)

            val message = json.optString(
                "message",
                if (result.success) {
                    "Success"
                } else {
                    "Request failed."
                }
            )

            AuthResponse(
                success = result.success && json.optBoolean("success", true),
                message = message,
                data = json
            )

        } catch (_: Exception) {

            // A redirect or HTML login page can arrive with HTTP 200 after
            // OkHttp follows redirects. Never treat a non-JSON response as an
            // authenticated session.
            AuthResponse(
                success = false,
                message = result.body.ifBlank {
                    "Unable to verify the server response. Please sign in again."
                }
            )
        }
    }
}
