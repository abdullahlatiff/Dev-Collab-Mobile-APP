// Keeps the login cookie (dc_token) in SharedPreferences, so the person stays
// logged in after closing the app. OkHttp calls the two override functions itself.
package com.devcollab.app.network

import android.content.SharedPreferences
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class SavedCookieJar(private val prefs: SharedPreferences) : CookieJar {

    // Runs after a response that has a Set-Cookie header
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        for (cookie in cookies) {
            if (cookie.name == COOKIE_NAME) {
                saveOrClear(url, cookie)
            }
        }
    }

    // Runs before every request: returns the cookies to send with it
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val savedText = prefs.getString(KEY_COOKIE, null) ?: return emptyList()
        // Never send the login cookie to a different server
        if (url.host != prefs.getString(KEY_HOST, null)) return emptyList()

        val cookie = Cookie.parse(url, savedText) ?: return emptyList()
        if (isExpired(cookie)) {
            clear()
            return emptyList()
        }
        return listOf(cookie)
    }

    fun hasCookie(): Boolean {
        return prefs.contains(KEY_COOKIE)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    // The server deletes a cookie by sending it empty with a date in the past
    private fun saveOrClear(url: HttpUrl, cookie: Cookie) {
        if (cookie.value.isEmpty() || isExpired(cookie)) {
            clear()
        } else {
            prefs.edit()
                .putString(KEY_COOKIE, cookie.toString())
                .putString(KEY_HOST, url.host)
                .apply()
        }
    }

    private fun isExpired(cookie: Cookie): Boolean {
        return cookie.expiresAt < System.currentTimeMillis()
    }

    companion object {
        private const val COOKIE_NAME = "dc_token"
        private const val KEY_COOKIE = "cookie"
        private const val KEY_HOST = "host"
    }
}
