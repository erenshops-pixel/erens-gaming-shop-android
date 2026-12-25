
package com.erenshop.gaming

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// ===============================
// API RESPONSE MODELS
// ===============================

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class LoginRequest(
    val identity: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val referral_code: String = "",
    val promo_code: String = ""
)

data class CheckIdRequest(
    val game: String,
    val game_key: String,
    val player_id: String,
    val server_id: String = ""
)

data class CheckIdResponse(
    val success: Boolean = false,
    val verified: Boolean? = null,
    val status: String? = null,
    val message: String? = null,
    val player_name: String? = null,
    val region: String? = null,
    val selected_region: String? = null,
    val region_from_provider: Boolean = false,
    val check_provider: String? = null
)

data class SessionResponse(
    val success: Boolean = false,
    val profile: Map<String, Any>? = null,
    val message: String? = null
)

// ===============================
// API ENDPOINTS
// ===============================

interface ShopApi {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiResponse<Map<String, Any>>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): ApiResponse<Map<String, Any>>

    @GET("api/me")
    suspend fun getSession(): SessionResponse

    @POST("logout")
    suspend fun logout(): retrofit2.Response<Unit>

    @POST("api/check-id")
    suspend fun checkId(
        @Body request: CheckIdRequest
    ): CheckIdResponse
}

// ===============================
// API CLIENT
// ===============================

object ApiClient {

    private lateinit var cookieJar: SessionCookieJar

    lateinit var api: ShopApi
        private set

    fun initialize(context: Context) {

        if (::api.isInitialized) return

        cookieJar = SessionCookieJar(
            context.applicationContext
        )

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        api = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ShopApi::class.java)
    }

    fun clearSession() {
        if (::cookieJar.isInitialized) {
            cookieJar.clear()
        }
    }
}
