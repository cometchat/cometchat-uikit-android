plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-parcelize")
    id("com.google.gms.google-services")
}

configurations.all {
    exclude(group = "org.jetbrains", module = "annotations-java5")
}

android {
    namespace = "com.cometchat.sampleapp.kotlin.push"
    compileSdk = 36


    defaultConfig {
        applicationId = "com.cometchat.sampleapp.kotlin.push"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        // ENG-38657 (B3): track the library release instead of drifting
        versionName = System.getenv("LIBRARY_VERSION") ?: "6.4.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
        viewBinding = true
        buildConfig = true
    }
    
    // Enable JUnit 5 for Kotest property-based testing
    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

dependencies {
    implementation(project(":chatuikit-kotlin"))
    implementation(libs.chatuikit.core.android)
    implementation(libs.chat.sdk.android)
    // ENG-41592 (D86): SQLCipher engine so offline encryption(true) can open an encrypted cache.
    implementation(libs.sqlcipher.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.process)
    
    // Gson for JSON serialization
    implementation(libs.gson)
    
    // OkHttp for network calls
    implementation(libs.okhttp)
    
    // FlexboxLayout for color palette in showcase property controls
    implementation(libs.flexbox)
    
    testImplementation(libs.junit)
    
    // Mockito for mocking in unit tests
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    
    // Robolectric for Android framework classes in unit tests
    testImplementation(libs.robolectric)
    
    // Kotest for property-based testing
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    
    // JUnit Vintage engine to run JUnit 4 tests alongside JUnit 5
    testRuntimeOnly(libs.junit.vintage.engine.v582)

    implementation(libs.calls.sdk.android)

    // CometChat Push Notifications SDK
    implementation(libs.push.notifications.android)
    // Push SDK calls module: rings incoming calls and opens CallAnswerActivity on answer
    implementation(libs.push.notifications.calls.android)

    // Firebase Cloud Messaging
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
