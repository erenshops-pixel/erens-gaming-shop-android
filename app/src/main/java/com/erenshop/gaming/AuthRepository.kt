package com.erenshop.gaming

class AuthRepository(
    private val api: ShopApi = ApiClient.api
) {
    suspend fun login(
        email: String,
        password: String
    ): Result<ApiResponse<Map<String, Any>>> {
        return try {
            val response = api.login(
                LoginRequest(
                    email = email.trim(),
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
}
