// The Application class. Android creates it once, before any screen.
// It sets the dark or light theme and prepares the network client, the SQLite database and the image loader.
package com.devcollab.app

import android.app.Application
import android.content.Intent
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.devcollab.app.database.LocalData
import com.devcollab.app.network.ApiClient
import com.devcollab.app.ui.auth.AuthActivity
import com.devcollab.app.utils.applyTheme
import com.devcollab.app.utils.isDarkTheme

class DevCollabApp : Application() {

    override fun onCreate() {
        super.onCreate()
        applyTheme(isDarkTheme(this))
        ApiClient.init(this, ::openLogin)
        LocalData.init(this)
        setUpImages()
    }

    // Makes Coil load pictures with our shared OkHttpClient
    private fun setUpImages() {
        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .components { add(OkHttpNetworkFetcherFactory(ApiClient.httpClient)) }
                .build()
        }
    }

    // Called when the server says the session has ended (401)
    private fun openLogin() {
        val intent = Intent(this, AuthActivity::class.java)
        // Closes every open screen, so Back can't return to them
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
