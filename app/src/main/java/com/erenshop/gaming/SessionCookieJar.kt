
package com.erenshop.gaming

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import org.json.JSONArray
import org.json.JSONObject

class SessionCookieJar(context: Context) : CookieJar {

    private val preferences = context.applicationContext
        .getSharedPreferences("eren_shop_cookies", Context.MODE_PRIVATE)

    @Synchronized
    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        val storedCookies = loadStoredCookies().toMutableList()

        for (cookie in cookies) {
            storedCookies.removeAll {
                it.name == cookie.name &&
                it.domain == cookie.domain &&
                it.path == cookie.path
            }

            if (cookie.expiresAt > System.currentTimeMillis()) {
                storedCookies.add(cookie)
            }
        }

        saveCookies(storedCookies)
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()

        val storedCookies = loadStoredCookies()
        val validCookies = storedCookies.filter {
            it.expiresAt > now && it.matches(url)
        }

        if (validCookies.size != storedCookies.size) {
            saveCookies(storedCookies.filter {
                it.expiresAt > now
            })
        }

        return validCookies
    }

    private fun loadStoredCookies(): List<Cookie> {
        val json = preferences.getString("cookies", "[]")
            ?: "[]"

        val result = mutableListOf<Cookie>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                val builder = Cookie.Builder()
                    .name(item.getString("name"))
                    .value(item.getString("value"))
                    .path(item.getString("path"))

                val domain = item.getString("domain")

                if (item.getBoolean("hostOnly")) {
                    builder.hostOnlyDomain(domain)
                } else {
                    builder.domain(domain)
                }

                if (item.getBoolean("persistent")) {
                    builder.expiresAt(item.getLong("expiresAt"))
                }

                if (item.getBoolean("secure")) {
                    builder.secure()
                }

                if (item.getBoolean("httpOnly")) {
                    builder.httpOnly()
                }

                val cookie = builder.build()

                if (cookie.expiresAt > System.currentTimeMillis()) {
                    result.add(cookie)
                }
            }
        } catch (_: Exception) {
            preferences.edit().remove("cookies").apply()
        }

        return result
    }

    private fun saveCookies(cookies: List<Cookie>) {
        val array = JSONArray()

        for (cookie in cookies) {
            val item = JSONObject().apply {
                put("name", cookie.name)
                put("value", cookie.value)
                put("domain", cookie.domain)
                put("path", cookie.path)
                put("hostOnly", cookie.hostOnly)
                put("persistent", cookie.persistent)
                put("expiresAt", cookie.expiresAt)
                put("secure", cookie.secure)
                put("httpOnly", cookie.httpOnly)
            }

            array.put(item)
        }

        preferences.edit()
            .putString("cookies", array.toString())
            .apply()
    }

    @Synchronized
    fun clear() {
        preferences.edit()
            .remove("cookies")
            .apply()
    }
}
