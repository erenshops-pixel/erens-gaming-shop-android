
package com.erenshop.gaming

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ApiResult(
    val success: Boolean,
    val statusCode: Int,
    val body: String
)

private class PersistentCookieJar(
    context: Context
) : CookieJar {

    private val prefs = context.applicationContext
        .getSharedPreferences(
            "erws_sessions",
            Context.MODE_PRIVATE
        )

    companion object {
        const val SESSION_DURATION =
            3L * 24L * 60L * 60L * 1000L
    }

    @Synchronized
    fun markSessionStarted() {
        prefs.edit()
            .putLong(
                "session_started_at",
                System.currentTimeMillis()
            )
            .apply()
    }

    @Synchronized
    private fun isSessionExpired(): Boolean {
        val startedAt = prefs.getLong(
            "session_started_at",
            0L
        )

        if (startedAt == 0L) {
            return true
        }

        val expired =
            System.currentTimeMillis() - startedAt >=
                SESSION_DURATION

        if (expired) {
            clear()
        }

        return expired
    }

    @Synchronized
    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        val saved = prefs.getStringSet(
            "cookies",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        cookies.forEach { cookie ->

            saved.removeAll {
                it.substringBefore("=") == cookie.name
            }

            if (
                cookie.expiresAt > System.currentTimeMillis()
            ) {
                saved.add(cookie.toString())
            }
        }

        prefs.edit()
            .putStringSet("cookies", saved)
            .apply()
    }

    @Synchronized
    override fun loadForRequest(
        url: HttpUrl
    ): List<Cookie> {

        if (isSessionExpired()) {
            return emptyList()
        }

        val saved = prefs.getStringSet(
            "cookies",
            emptySet()
        ) ?: emptySet()

        val cookies = saved.mapNotNull {
            Cookie.parse(url, it)
        }.filter {
            it.expiresAt > System.currentTimeMillis()
        }

        return cookies
    }

    @Synchronized
    fun clear() {
        prefs.edit()
            .remove("cookies")
            .remove("session_started_at")
            .apply()
    }
}

object ApiClient {

    private const val BASE_URL =
        "https://eren-shop.cc.cd/"

    private var cookieJar: PersistentCookieJar? = null
    private var client: OkHttpClient? = null

    @Synchronized
    private fun getClient(
        context: Context
    ): OkHttpClient {

        if (client == null) {

            cookieJar = PersistentCookieJar(context)

            client = OkHttpClient.Builder()
                .cookieJar(cookieJar!!)
                .connectTimeout(
                    25,
                    TimeUnit.SECONDS
                )
                .readTimeout(
                    40,
                    TimeUnit.SECONDS
                )
                .writeTimeout(
                    40,
                    TimeUnit.SECONDS
                )
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }

        return client!!
    }

    @Synchronized
    fun markSessionStarted(
        context: Context
    ) {
        getClient(context)
        cookieJar?.markSessionStarted()
    }

    suspend fun request(
        context: Context,
        method: String,
        path: String,
        json: JSONObject? = null
    ): ApiResult = withContext(Dispatchers.IO) {

        try {

            val baseUrl = BASE_URL.toHttpUrl()

            val url = baseUrl.resolve(path)
                ?: return@withContext ApiResult(
                    false,
                    0,
                    "Invalid API URL"
                )

            val httpMethod = method.uppercase()

            val body = json?.toString()
                ?.toRequestBody(
                    "application/json; charset=utf-8"
                        .toMediaType()
                )

            val requestBody = when (httpMethod) {

                "GET", "HEAD" -> null

                "POST", "PUT", "PATCH" ->
                    body ?: ByteArray(0)
                        .toRequestBody(null)

                else -> body
            }

            val request = Request.Builder()
                .url(url)
                .header(
                    "Accept",
                    "application/json"
                )
                .header(
                    "X-Requested-With",
                    "XMLHttpRequest"
                )
                .method(
                    httpMethod,
                    requestBody
                )
                .build()

            getClient(context)
                .newCall(request)
                .execute()
                .use { response ->

                    ApiResult(
                        success = response.isSuccessful,
                        statusCode = response.code,
                        body = response.body
                            ?.string()
                            .orEmpty()
                    )
                }

        } catch (e: Exception) {

            ApiResult(
                success = false,
                statusCode = 0,
                body = e.message
                    ?: "Network connection failed"
            )
        }
    }

    @Synchronized
    fun logout(context: Context) {
        cookieJar?.clear()
        cookieJar = null
        client = null
    }
}
