// Notices whether the server can be reached. Every request passes through here.
// MainActivity watches OfflineState and shows a bar when the app is offline.
package com.devcollab.app.network

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

object OfflineState {

    private val _isOffline = MutableLiveData(false)
    val isOffline: LiveData<Boolean> = _isOffline

    // postValue, because requests don't run on the main thread
    fun set(isOffline: Boolean) {
        if (_isOffline.value != isOffline) _isOffline.postValue(isOffline)
    }
}

class OfflineInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        try {
            val response = chain.proceed(chain.request())
            OfflineState.set(false)
            return response
        } catch (e: IOException) {
            // A request that the app itself stopped is not a problem with the connection
            if (!chain.call().isCanceled()) OfflineState.set(true)
            throw e
        }
    }
}
