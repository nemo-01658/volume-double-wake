plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android { namespace = "com.nemo.volumedoublewake"; compileSdk = 35
    defaultConfig { applicationId = "com.nemo.volumedoublewake"; minSdk = 26; targetSdk = 35; versionCode = 7; versionName = "1.0.7" }
    buildFeatures { buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
