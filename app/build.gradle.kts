plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.tqqqwidget"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.tqqqwidget"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // BuildConfig values injected from gradle properties or CI
        buildConfigField("String", "GITHUB_OWNER", ""%s"" % (project.findProperty("owner") ?: project.findProperty("GITHUB_OWNER") ?: "owner_placeholder"))
        buildConfigField("String", "GITHUB_REPO", ""%s"" % (project.findProperty("repo") ?: project.findProperty("GITHUB_REPO") ?: "TQQQ200Widget"))
        buildConfigField("float", "ENV_PERCENT", "%sf" % (project.findProperty("envPercent") ?: project.findProperty("ENV_PERCENT") ?: "0.10"))
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}