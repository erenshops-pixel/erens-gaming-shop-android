
package com.erenshop.gaming

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ApiResult(
    val success: Boolean,
    val statusCode: Int,
    val body: String
)

private class PersistentCookieJar(
    context: Context
) : CookieJar {

    private val preferences = context.applicationContext
        .getSharedPreferences("erws_sessions", Context.MODE_PRIVATE)

    @Synchronized
    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        val stored = preferences
            .getStringSet("cookies", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        cookies.forEach { cookie ->
            stored.removeAll {
                it.startsWith("${cookie.name}=")
            }

            if (!cookie.persistent || cookie.expiresAt > System.currentTimeMillis()) {
                stored.add(cookie.toString())
            }
        }

        preferences.edit()
            .putStringSet("cookies", stored)
            .apply()
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val stored = preferences
            .getStringSet("cookies", emptySet())
            ?: emptySet()

        val validCookies = stored.mapNotNull {
            Cookie.parse(url, it)
        }.filter {
            it.expiresAt > System.currentTimeMillis()
        }

        if (validCookies.size != stored.size) {
            preferences.edit()
                .putStringSet(
                    "cookies",
                    validCookies.map { it.toString() }.toSet()
                )
                .apply()
        }

        return validCookies
    }

    fun clear() {
        preferences.edit().remove("cookies").apply()
    }
}

object ApiClient {

    private const val BASE_URL = "https://eren-shop.cc.cd/"

    private var cookieJar: PersistentCookieJar? = null
    private var client: OkHttpClient? = null

    @Synchronized
    private fun getClient(context: Context): OkHttpClient {
        if (client == null) {
            cookieJar = PersistentCookieJar(context)

            client = OkHttpClient.Builder()
                .cookieJar(cookieJar!!)
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(40, TimeUnit.SECONDS)
                .writeTimeout(40, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }

        return client!!
    }

    suspend fun request(
        context: Context,
        method: String,
        path: String,
        json: JSONObject? = null
    ): ApiResult = withContext(Dispatchers.IO) {

        try {
            val base = BASE_URL.toHttpUrl()
            val url = base.resolve(path)
                ?: return@withContext ApiResult(
                    false, 0, "Invalid API URL"
                )

            val requestBody = json?.toString()
                ?.toRequestBody(
                    "application/json; charset=utf-8".toMediaType()
                )

            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("X-Requested-With", "XMLHttpRequest")
                .method(method.uppercase(), requestBody)
                .build()

            getClient(context).newCall(request).execute().use { response ->
                ApiResult(
                    success = response.isSuccessful,
                    statusCode = response.code,
                    body = response.body?.string().orEmpty()
                )
            }

        } catch (error: Exception) {
            ApiResult(
                success = false,
                statusCode = 0,
                body = error.message ?: "Network connection failed"
            )
        }
    }

    fun logout(context: Context) {
        synchronized(this) {
            cookieJar?.clear()
            cookieJar = null
            client = null
        }
    }
}
