plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.ac_usomapstreetmap"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.ac_usomapstreetmap"
        minSdk = 28
        targetSdk = 36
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
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // CardView para diseño moderno
    implementation("androidx.cardview:cardview:1.0.0")
    
    // osmdroid para OpenStreetMap
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    // Volley para peticiones HTTP
    implementation("com.android.volley:volley:1.2.1")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}