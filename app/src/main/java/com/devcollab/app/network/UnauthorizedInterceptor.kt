// The one place that handles 401 (session ended). OkHttp passes every request through here.
// Login is skipped: there, 401 only means a wrong password, and the login screen shows it.
package com.devcollab.app.network

import okhttp3.Interceptor
import okhttp3.Response

class UnauthorizedInterceptor(private val onSessionEnded: () -> Unit) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // Sends the request and waits for the answer
        val response = chain.proceed(request)

        val isLogin = request.url.encodedPath.endsWith("/auth/login")
        if (response.code == 401 && !isLogin) {
            onSessionEnded()
        }
        return response
    }
}
