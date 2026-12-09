plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.kemzy.dlsconfig"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kemzy.dlsconfig"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    // Exclave is a separate installed VPN client. This companion app launches it
    // and DLS but does not run a second VPN backend.
}
