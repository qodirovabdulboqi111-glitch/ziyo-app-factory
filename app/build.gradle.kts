plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.ziyo.app.ziyoapp"; compileSdk = 34; defaultConfig { applicationId = "com.ziyo.app.ziyoapp"; minSdk = 24; targetSdk = 34; versionCode = 1; versionName = "1.0" }; compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }; kotlinOptions { jvmTarget = "17" } }
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("com.google.android.material:material:1.11.0")
}