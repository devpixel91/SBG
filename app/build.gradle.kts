plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
    id("com.google.dagger.hilt.android")
    id("kotlin-kapt")
}

android {
    namespace = "com.vik.sbg"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vik.sbg"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {


    implementation("androidx.compose.material:material-icons-extended")


    implementation(libs.play.services.auth)

    // Core AndroidX and Lifecycle
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.runtime)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom)) // Compose BOM
    implementation(libs.androidx.activity.compose) // Activity support for Compose
    implementation(libs.androidx.ui) // UI Components
    implementation(libs.androidx.ui.graphics) // Graphics support
    implementation(libs.androidx.ui.tooling.preview) // Preview support
    implementation(libs.androidx.material3) // Material 3
    implementation(libs.androidx.material) // Material Components
    implementation(libs.androidx.navigation.compose) // Navigation for Compose

    // Firebase
    implementation(platform(libs.firebase.bom)) // Firebase BOM
    implementation(libs.firebase.auth.ktx) // Authentication
    implementation(libs.firebase.firestore.ktx) // Firestore Database
    implementation(libs.firebase.database.ktx) // Realtime Database
    implementation(libs.firebase.storage.ktx) // Storage

    // Retrofit and Gson
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.adapter.rxjava2)
    implementation(libs.logging.interceptor)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.navigation.compose)
    kapt(libs.hilt.compiler)

    // Room Database
    implementation(libs.androidx.room.common)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)

    // Coroutine Support
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // Image Loading (Coil)
    implementation(libs.coil.compose)

    // Logging (Timber)
    implementation(libs.timber)

    //lottie animations
    implementation (libs.lottie.compose)

    //datastore
    implementation (libs.androidx.datastore.preferences)
    
    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // Google AdMob
    implementation("com.google.android.gms:play-services-ads:24.5.0")

    // ExoPlayer for Audio
    implementation("androidx.media3:media3-exoplayer:1.2.1")
    implementation("androidx.media3:media3-session:1.2.1")
    implementation("androidx.media3:media3-ui:1.2.1")

    // Razorpay Payment Integration
    implementation("com.razorpay:razorpay-java:1.4.3")
    implementation("com.razorpay:checkout:1.6.33")

    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // Testing
    testImplementation(libs.junit)
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation("io.mockk:mockk-android:1.13.8")

    // Debugging and UI Testing
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}