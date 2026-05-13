plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.ap4"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.ap4"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    ndkVersion = "27.1.12297006"
}

dependencies {
// Android de base
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)

// Coroutines
    implementation(libs.kotlinx.coroutines.android)

// Retrofit (API REST)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation(libs.okhttp.logging.interceptor)
// RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

// Glide (Chargement d'images)
    implementation("com.github.bumptech.glide:glide:4.16.0")

// Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
