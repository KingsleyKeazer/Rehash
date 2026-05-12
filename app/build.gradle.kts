plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.androidx.navigation.safe.args)
}
android {
    namespace = "com.example.rehash"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.rehash"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        vectorDrawables.useSupportLibrary = true
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
        vectorDrawables.useSupportLibrary = true
        manifestPlaceholders["pdftronLicenseKey"] = "PDFTRON_LICENSE_KEY"
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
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
    buildFeatures{
        viewBinding = true
    }
}

dependencies {
    implementation(libs.material.v120alpha05)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.ui)
    implementation(libs.legacy.support.v4)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.fragment)
    implementation(libs.navigation.fragment)
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    implementation(project(":carouselview"))
    implementation("com.github.CanHub:Android-Image-Cropper:4.5.0")
    implementation("com.github.Tapadoo:Alerter:7.2.4")
    implementation("com.github.HamidrezaAmz.OpenPDF:openpdf:1.3.23")
    implementation("com.github.mhiew:AndroidPdfViewer:3.1.0-beta.1")
    implementation("com.github.bumptech.glide:glide:5.0.5")
    implementation("com.pdftron:pdftron:11.0.0")
    implementation("com.pdftron:tools:11.0.0")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("com.google.mlkit:text-recognition:16.0.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("com.google.code.gson:gson:2.10.1")
}