// Holds the ONE shared OkHttpClient and the Retrofit service.
// Everything that talks to the server (API, images, downloads) goes through here,
// so the login cookie is always sent.
package com.devcollab.app.network

import android.content.Context
import com.devcollab.app.models.UserCard
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // Real phone by USB: "adb reverse tcp:5000 tcp:5000" sends the phone's localhost:5000
    // to the computer. On an emulator, use http://10.0.2.2:5000/api/ instead.
    private const val BASE_URL = "http://localhost:5000/api/"

    lateinit var cookieJar: SavedCookieJar
        private set
    lateinit var httpClient: OkHttpClient
        private set
    lateinit var service: ApiService
        private set

    // Called once from DevCollabApp, before any screen opens
    fun init(context: Context, onSessionEnded: () -> Unit) {
        // MODE_PRIVATE: only this app can read the file
        val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        cookieJar = SavedCookieJar(prefs)

        val unauthorizedInterceptor = UnauthorizedInterceptor {
            cookieJar.clear()
            onSessionEnded()
        }

        httpClient = OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(OfflineInterceptor())
            .addInterceptor(unauthorizedInterceptor)
            .addInterceptor { chain -> waitLongerIfNeeded(chain) }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        service = createService(BASE_URL, httpClient)
    }

    // 30 seconds can be too short after a large upload, or while the AI is thinking
    private fun waitLongerIfNeeded(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.encodedPath.endsWith("/browse/assistant")) {
            return chain.withReadTimeout(1, TimeUnit.MINUTES).proceed(request)
        }
        if (request.body is MultipartBody) {
            return chain.withReadTimeout(3, TimeUnit.MINUTES).proceed(request)
        }
        return chain.proceed(request)
    }

    // Only for the UI tests: they send the requests to a fake server on the phone
    fun useTestServer(url: String) {
        service = createService(url, httpClient)
    }

    // The address of a picture. The server gives only its id.
    fun imageUrl(imageId: String?): String? {
        if (imageId == null) return null
        return BASE_URL + "images/" + imageId
    }

    // The address of a picture in a chat. Only the people in the chat can open it.
    fun chatPictureUrl(chatId: String, fileId: String?): String {
        return BASE_URL + "chat/conversations/" + chatId + "/files/" + fileId
    }

    // Separate function so the tests can use a fake server's address
    fun createService(baseUrl: String, client: OkHttpClient): ApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(createGson()))
            .build()
        return retrofit.create(ApiService::class.java)
    }

    // Gson needs help with people, who sometimes arrive as only an id
    fun createGson(): Gson {
        return GsonBuilder()
            .registerTypeAdapter(UserCard::class.java, UserCardDeserializer())
            .create()
    }
}
