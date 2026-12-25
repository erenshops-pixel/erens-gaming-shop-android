package com.erenshop.gaming

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class CheckIdRequest(
    val game: String,
    val game_key: String,
    val player_id: String,
    val server_id: String = ""
)

data class CheckIdResponse(
    val success: Boolean = false,
    val message: String? = null,
    val player_name: String? = null
)

interface ShopApi {

    @POST("api/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiResponse<Map<String, Any>>

    @POST("api/check-id")
    suspend fun checkId(
        @Body request: CheckIdRequest
    ): CheckIdResponse
}

object ApiClient {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()

    val api: ShopApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ShopApi::class.java)
}
