plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.ggtech.ggpadem"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.ggtech.ggpadem"
        minSdk = 24; targetSdk = 34
        versionCode = 1; versionName = "0.1"
        ndk { abiFilters += "arm64-v8a" }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    packaging { jniLibs { useLegacyPackaging = true } } // core .so must be extracted to disk
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.2")
    // Check jitpack.io/#Swordfish90/LibretroDroid for the latest version
    implementation("com.github.Swordfish90:LibretroDroid:0.13.0")
}
