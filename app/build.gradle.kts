// Build settings and libraries for the app module.
plugins {
    // This plugin also compiles Kotlin, so no separate Kotlin plugin is needed
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.devcollab.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.devcollab.app"
        minSdk = 26
        // 36, not 37: apps targeting 37 need an extra permission to reach a server on the local network
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // No code shrinking: it can rename the model classes that Gson fills in
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        // Creates a binding class for every layout, such as FragmentLoginBinding
        viewBinding = true
    }
}

dependencies {
    // Screens
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // Lists, images and Markdown text
    implementation(libs.androidx.recyclerview)
    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)
    implementation(libs.markwon.core)

    // ViewModel, LiveData and coroutines
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.kotlinx.coroutines.android)

    // Network
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)

    // Tests that run on the computer
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)

    // Tests that run on an emulator or phone
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    // The fake server for the feed test
    androidTestImplementation(libs.okhttp.mockwebserver)
}
