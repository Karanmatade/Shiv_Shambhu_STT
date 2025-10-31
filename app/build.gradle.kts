plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.example.shivshambhu"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.shivshambhu"
        minSdk = 26
        //noinspection OldTargetApi
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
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
    //room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    //navigation
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.navigation.compose)

    //splash screen
    implementation(libs.splash.screen)

    // retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)

    //chucker
    debugImplementation(libs.library)
    releaseImplementation(libs.library.no.op)

    // coroutines
    implementation(libs.kotlin.coroutines)

    // hilt
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // moshi
    implementation(libs.moshi.kotlin)
    ksp(libs.moshi.kotlin.codegen)

    // runtime permissions
    implementation(libs.accompanist.permissions)

    // accompanist navigation animation
    implementation("com.google.accompanist:accompanist-navigation-animation:0.34.0")

    // coil
    implementation(libs.coil.compose)

    // lottie
    implementation(libs.lottie.compose)

    //appcompat
    implementation(libs.androidx.appcompat)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.storage)

    // Biometric Authentication
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

    // Shimmer Effect for Loading Skeletons
    implementation("com.valentinilk.shimmer:compose-shimmer:1.2.0")

    // DataStore for Preferences
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Gson for JSON serialization
    implementation("com.google.code.gson:gson:2.10.1")

    // Paging 3 for infinite scrolling
    implementation("androidx.paging:paging-runtime:3.2.1")
    implementation("androidx.paging:paging-compose:3.2.1")

    // Palette for dynamic colors from images
    implementation("androidx.palette:palette-ktx:1.0.0")

    // WorkManager for background tasks
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // ML Kit for AI features
    implementation("com.google.mlkit:text-recognition:16.0.0")

    // Zoomable images
    implementation("me.saket.telephoto:zoomable-image-coil:0.7.1")

    // Swipe actions
    implementation("me.saket.swipe:swipe:1.2.0")

    // Razorpay Payment Gateway
    implementation("com.razorpay:checkout:1.6.33")

    // Charts for analytics
    implementation("com.patrykandpatrick.vico:compose-m3:1.13.1")

    // PDF Generation
    implementation("com.itextpdf:itext7-core:7.2.5")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material:material-icons-extended")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
