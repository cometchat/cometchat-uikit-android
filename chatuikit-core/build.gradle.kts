
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    // no version: the root project loads the Dokka plugins on the classpath
    id("org.jetbrains.dokka")
    id("org.jetbrains.dokka-javadoc")
}

// Get version information from properties or environment

android {
    namespace = "com.cometchat.uikit.core"
    compileSdk = 36

    defaultConfig {
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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

    testOptions {
        unitTests.isReturnDefaultValues = true
        // ENG-57300: Robolectric tests read the core string resources per locale.
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.useJUnitPlatform()
            // The forked test worker, NOT the Gradle daemon: `org.gradle.jvmargs` in
            // gradle.properties sizes the daemon, so without this the worker runs on Gradle's
            // 512 MB default. The suite mocks heavily — Kotest property tests build thousands of
            // ByteBuddy-instrumented mocks — and CI died with "OutOfMemoryError: Java heap space"
            // inside Mockito's MockMethodAdvice, then hung until the job timed out.
            it.maxHeapSize = "2g"
            // ByteBuddy generates a class per mocked type; metaspace grows alongside the heap.
            it.jvmArgs("-XX:MaxMetaspaceSize=1g")
            // Recycle the worker every 100 test classes so Mockito's inline-mock bookkeeping and
            // ByteBuddy's generated classes cannot accumulate across the whole suite in one JVM.
            it.forkEvery = 100
            // Read META-INF/services for Main dispatcher factories, so UnitTestMainDispatcherFactory
            // gives resetMain() a dispatcher to restore instead of an absent one.
            it.systemProperty("kotlinx.coroutines.fast.service.loader", "false")
            it.testLogging {
                events("passed", "failed", "skipped")
                showStandardStreams = true
            }
        }
    }
}


dependencies {
    lintChecks(project(":lint-checks"))
    // CometChat SDKs – exposed to consumers
    api(libs.chat.sdk.android)
    compileOnly(libs.calls.sdk.android)
    implementation(libs.cards.android)

    // AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)
    api(libs.androidx.lifecycle.viewmodel.ktx)

    // Unit testing
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    // Real org.json for unit tests — the android.jar stub returns nulls under
    // returnDefaultValues, which breaks settings-file parsing tests.
    testImplementation("org.json:json:20240303")
    testImplementation(kotlin("reflect"))
    testImplementation("org.objenesis:objenesis:3.3")
    testImplementation(libs.androidx.core.testing)
    // ENG-57300: Robolectric for locale-qualified resource tests (GroupActionTextTest). The
    // vintage engine runs those JUnit 4 tests on the JUnit Platform, as in the kits.
    testImplementation(libs.robolectric)
    testRuntimeOnly(libs.junit.vintage.engine.v582)
    // Explicitly include SDK for unit test classpath (IDE test runner compatibility)
    testImplementation(libs.chat.sdk.android)
    testImplementation(libs.calls.sdk.android)

    // Android instrumented testing
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.mockito.core)
    androidTestImplementation(libs.mockito.kotlin)
    androidTestImplementation("org.mockito:mockito-android:5.21.0")
}

// ENG-38655 (X2): every declaration must state its visibility explicitly
kotlin {
    explicitApi()
}

// ENG-38658 (X6): package the Dokka javadoc output as a -javadoc.jar for
// publishing (wired into the publication by Track 2 / A2).
val dokkaJavadocJar: TaskProvider<Jar> = tasks.register("dokkaJavadocJar", Jar::class) {
    dependsOn(tasks.named("dokkaGeneratePublicationJavadoc"))
    from(tasks.named("dokkaGeneratePublicationJavadoc").map { it.outputs })
    archiveClassifier.set("javadoc")
}
