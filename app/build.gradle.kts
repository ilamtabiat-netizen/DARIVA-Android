
plugins {
    id("com.android.application")
}

android {
    namespace = "com.dariva.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dariva.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}
