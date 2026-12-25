
package com.erenshop.gaming

class AuthRepository(
    private val api: ShopApi = ApiClient.api
) {

    suspend fun login(
        identity: String,
        password: String
    ): Result<ApiResponse<Map<String, Any>>> {
        return try {
            val response = api.login(
                LoginRequest(
                    identity = identity.trim(),
                    password = password
                )
            )

            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(
                    Exception(response.message ?: "Login failed")
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        referralCode: String = "",
        promoCode: String = ""
    ): Result<ApiResponse<Map<String, Any>>> {
        return try {
            val response = api.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password,
                    referral_code = referralCode.trim(),
                    promo_code = promoCode.trim()
                )
            )

            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(
                    Exception(response.message ?: "Registration failed")
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
