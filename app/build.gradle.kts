plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.croto.cleaner"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.croto.cleaner"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "0.1"
    }
}
