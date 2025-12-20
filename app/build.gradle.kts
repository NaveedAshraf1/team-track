plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    id("com.google.dagger.hilt.android")
    id("kotlin-kapt")
    id("kotlin-parcelize")
    alias(libs.plugins.google.gms.google.services)
    id ("com.google.firebase.crashlytics")
}

android {
    namespace = "com.track.team"
    compileSdk = 35

    packagingOptions {
        exclude ("META-INF/DEPENDENCIES")
        exclude ("META-INF/NOTICE")
        exclude ("META-INF/LICENSE")
    }

    buildFeatures {
        viewBinding =  true // Enable data binding
    }

    defaultConfig {
        applicationId = "com.track.team"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {



    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.database)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // fragment
    implementation(libs.androidx.fragment.ktx)
    
    // swipe refresh layout
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // crashlistics
    implementation ("com.google.firebase:firebase-crashlytics-ktx:18.3.1")

    implementation (files("libs/mylib-release.aar"))
    implementation( "androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation ("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-android-compiler:2.48")
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")


    //     animated bottom bar
    implementation("nl.joery.animatedbottombar:library:1.1.0")
    // sdp ,  ssp
    implementation ("com.intuit.sdp:sdp-android:1.0.6")
    implementation ("com.intuit.ssp:ssp-android:1.0.6")

    // for notification sending
    // OAuth
    implementation ("com.google.auth:google-auth-library-oauth2-http:1.19.0")

    // Kotlin reflection (required by lycommons library)
    implementation("org.jetbrains.kotlin:kotlin-reflect:1.9.24")

    // DataStore for modern data persistence
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // WorkManager for background tasks
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // Glide for image loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    // Gson for JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // ZXing for QR code generation
    implementation("com.google.zxing:core:3.5.2")

    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // Location services
    implementation("com.google.android.gms:play-services-location:21.0.1")
    implementation("com.google.android.gms:play-services-maps:18.2.0")

    // Retrofit for networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // ViewPager2 for media sliders
    implementation("androidx.viewpager2:viewpager2:1.0.0")

    // ExoPlayer for video playback
    implementation("com.google.android.exoplayer:exoplayer:2.19.1")

    // Firebase messaging
    implementation("com.google.firebase:firebase-messaging-ktx:23.4.1")
}

kapt {
    correctErrorTypes = true
}